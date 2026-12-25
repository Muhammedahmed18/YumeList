package com.axiel7.moelist.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.TaskStackBuilder
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.MediaStatus
import com.axiel7.moelist.data.model.media.WeekDay
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.ui.main.MainActivity
import com.axiel7.moelist.utils.BroadcastSchedule
import com.axiel7.moelist.utils.DateUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

class NotificationWorker(
    context: Context,
    params: WorkerParameters,
    private val animeRepository: AnimeRepository,
    private val notificationWorkerManager: NotificationWorkerManager,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (isStopped) return Result.success()

        val animeTitle = inputData.getString("anime_title")
        val animeId = inputData.getInt("anime_id", 1)

        // No answer (offline, server error...) says nothing about the show: keep the reminder
        // and try again later
        val status = animeRepository.getAnimeAiringStatus(animeId)?.status
            ?: return Result.retry()

        val isStartReminder = inputData.getString("type") == "start"
        if (isStartReminder) {
            // MAL doesn't have it as started yet (or it was postponed): ask again later
            if (status == MediaStatus.NOT_AIRED) return Result.retry()
        } else if (status != MediaStatus.AIRING) {
            // remove periodic worker if anime ended
            notificationWorkerManager.removeWeeklyNotification(animeId)
            return Result.success()
        }

        val resultPendingIntent = TaskStackBuilder.create(applicationContext).run {
            // Add the intent, which inflates the back stack
            addNextIntentWithParentStack(
                Intent(applicationContext, MainActivity::class.java).apply {
                    action = "details"
                    putExtra("media_id", animeId)
                    putExtra("media_type", "anime")
                }
            )
            // Get the PendingIntent containing the entire back stack. One per anime: with a
            // shared request code, a new notification would replace the anime older ones open
            getPendingIntent(
                animeId,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val builder = NotificationCompat.Builder(applicationContext, AIRING_ANIME_CHANNEL_ID)
            .setContentTitle(applicationContext.getString(R.string.airing))
            .setContentText(animeTitle.orEmpty())
            .setSmallIcon(R.drawable.ic_moelist_logo_white)
            .setAutoCancel(true)
            .setContentIntent(resultPendingIntent)

        // Show the notification
        with(NotificationManagerCompat.from(applicationContext)) {
            if (ActivityCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return Result.retry()
            }
            notify(animeId, builder.build())
        }
        // Only forgotten once it has been shown
        if (isStartReminder) notificationWorkerManager.removeStartAiringAnimeNotification(animeId)

        return Result.success()
    }
}

class NotificationWorkerManager(
    private val context: Context,
    private val dataStore: DataStore<Preferences>,
) {
    private val workManager get() = WorkManager.getInstance(context)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Reminders restored from a backup are saved but have no job, so queue one that schedules
     * them again. Call once when the app starts.
     */
    fun restoreMissingNotifications() {
        scope.launch {
            try {
                if (unscheduledReminders().isEmpty()) return@launch
                workManager.enqueueUniqueWork(
                    RESTORE_WORK_NAME,
                    ExistingWorkPolicy.KEEP,
                    OneTimeWorkRequestBuilder<NotificationRestoreWorker>()
                        .setConstraints(networkConstraints)
                        .build()
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Best effort: tried again on the next app start
            }
        }
    }

    /** The saved reminders that have no job waiting or running. */
    suspend fun unscheduledReminders(): List<SavedReminder> =
        dataStore.data.first().asMap()
            .mapNotNull { (key, value) -> SavedReminder.of(key.name, value as? String) }
            .filterNot { reminder ->
                workManager.getWorkInfosForUniqueWorkFlow(reminder.workName).first()
                    .any { !it.state.isFinished }
            }

    /**
     * When each saved reminder goes off next (epoch millis), by its saved key. Those without a
     * known time (being scheduled again, or waiting for a connection) are left out.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun nextReminderTimes(): Flow<Map<String, Long>> = dataStore.data
        .map { saved ->
            saved.asMap().mapNotNull { (key, value) -> SavedReminder.of(key.name, value as? String) }
        }
        .flatMapLatest { reminders ->
            if (reminders.isEmpty()) return@flatMapLatest flowOf(emptyMap())
            val times = reminders.map { reminder ->
                workManager.getWorkInfosForUniqueWorkFlow(reminder.workName).map { infos ->
                    reminder.key to infos
                        .firstOrNull { it.state == WorkInfo.State.ENQUEUED }
                        ?.nextScheduleTimeMillis
                        ?.takeIf { it > System.currentTimeMillis() && it != Long.MAX_VALUE }
                }
            }
            combine(times) { pairs ->
                buildMap<String, Long> { pairs.forEach { (key, time) -> if (time != null) put(key, time) } }
            }
        }

    /** Saves deleted [reminders] again (Undo); they're scheduled like those from a backup. */
    suspend fun restoreReminders(reminders: List<SavedReminder>) {
        dataStore.edit { saved ->
            reminders.forEach { saved[stringPreferencesKey(it.key)] = it.title }
        }
        restoreMissingNotifications()
    }

    /** False once the user removed [reminder]. */
    suspend fun isSaved(reminder: SavedReminder): Boolean =
        dataStore.data.first().contains(stringPreferencesKey(reminder.key))

    /** The worker asks MAL whether the show is still airing, so it waits for a connection. */
    private val networkConstraints
        get() = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

    suspend fun scheduleAiringAnimeNotification(
        title: String,
        animeId: Int,
        weekDay: WeekDay,
        jpHour: LocalTime,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createAiringAnimeNotificationChannel(context)
        }

        // Exactly the time until the next real airing in the user's time zone (never negative,
        // never a day off), worked out from the Japan day/time
        val now = ZonedDateTime.now(ZoneId.systemDefault())
        val nextAiring = BroadcastSchedule.nextAiring(
            day = DayOfWeek.of(weekDay.ordinal + 1),
            jpTime = jpHour,
            now = now,
        )
        val delay = BroadcastSchedule.secondsBetween(now, nextAiring)

        val inputData = Data.Builder()
            .putInt("anime_id", animeId)
            .putString("anime_title", title)
            .build()

        //store notification setting
        dataStore.edit {
            it[stringPreferencesKey(animeId.toString())] = title
        }

        val notificationWorkRequest =
            PeriodicWorkRequestBuilder<NotificationWorker>(7, TimeUnit.DAYS)
                .setInitialDelay(delay, TimeUnit.SECONDS)
                .setInputData(inputData)
                .setConstraints(networkConstraints)
                .build()

        workManager.enqueueUniquePeriodicWork(
            weeklyWorkName(animeId),
            ExistingPeriodicWorkPolicy.UPDATE,
            notificationWorkRequest
        )
    }

    /** Turns off every reminder of [animeId]: the weekly one and the "starts airing" one. */
    suspend fun removeAiringAnimeNotification(animeId: Int) {
        removeStartAiringAnimeNotification(animeId)
        workManager.cancelUniqueWork(startWorkName(animeId))
        removeWeeklyNotification(animeId)
    }

    suspend fun removeWeeklyNotification(animeId: Int) {
        // Forgotten first: the weekly worker calls this, and cancelling stops it
        dataStore.edit {
            it.remove(stringPreferencesKey(animeId.toString()))
        }
        workManager.cancelUniqueWork(weeklyWorkName(animeId))
    }

    /** Forgets the "starts airing" reminder without touching its job. */
    suspend fun removeStartAiringAnimeNotification(animeId: Int) {
        dataStore.edit {
            it.remove(stringPreferencesKey(startKey(animeId)))
        }
    }

    suspend fun scheduleAnimeStartNotification(
        title: String,
        animeId: Int,
        startDate: LocalDate,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createAiringAnimeNotificationChannel(context)
        }

        val delay = startDate.atStartOfDay().toEpochSecond(DateUtils.defaultZoneOffset) -
                LocalDateTime.now().toEpochSecond(DateUtils.defaultZoneOffset)

        val inputData = Data.Builder()
            .putInt("anime_id", animeId)
            .putString("anime_title", title)
            .putString("type", "start")
            .build()

        //store start notification setting
        dataStore.edit {
            it[stringPreferencesKey(startKey(animeId))] = title
        }

        val notificationWorkRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInitialDelay(delay, TimeUnit.SECONDS)
            .setInputData(inputData)
            .setConstraints(networkConstraints)
            .build()

        workManager.enqueueUniqueWork(
            startWorkName(animeId),
            ExistingWorkPolicy.REPLACE,
            notificationWorkRequest
        )
    }

    suspend fun removeAllNotifications() {
        workManager.cancelUniqueWork(RESTORE_WORK_NAME)
        // WorkManager tags every job with its worker's class name; other work is left alone
        workManager.cancelAllWorkByTag(NotificationWorker::class.java.name)
        dataStore.edit {
            it.clear()
        }
    }

    fun getNotification(mediaId: Int) = dataStore.data.map {
        it[stringPreferencesKey(mediaId.toString())]
    }

    fun getStartNotification(mediaId: Int) = dataStore.data.map {
        it[stringPreferencesKey(startKey(mediaId))]
    }
}

const val AIRING_ANIME_CHANNEL_ID = "airing_notifications"

/** Marks the saved key of a "starts airing" reminder; a weekly one is just the anime id. */
private const val START_KEY_PREFIX = "start_"
private const val RESTORE_WORK_NAME = "notification_restore"

private fun startKey(animeId: Int) = "$START_KEY_PREFIX$animeId"
private fun weeklyWorkName(animeId: Int) = "notification_$animeId"
private fun startWorkName(animeId: Int) = "notification_start_$animeId"

/** A reminder as saved in the notifications DataStore. */
data class SavedReminder(
    val animeId: Int,
    val isStart: Boolean,
    val title: String,
) {
    val key get() = if (isStart) startKey(animeId) else animeId.toString()
    val workName get() = if (isStart) startWorkName(animeId) else weeklyWorkName(animeId)

    companion object {
        fun animeIdOf(key: String): Int? = key.removePrefix(START_KEY_PREFIX).toIntOrNull()

        fun of(key: String, title: String?): SavedReminder? {
            val animeId = animeIdOf(key) ?: return null
            return SavedReminder(animeId, key.startsWith(START_KEY_PREFIX), title.orEmpty())
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun createAiringAnimeNotificationChannel(context: Context) {
    val importance = NotificationManager.IMPORTANCE_DEFAULT
    val channel =
        NotificationChannel(AIRING_ANIME_CHANNEL_ID, context.getString(R.string.airing), importance)
    channel.description = ""
    // Register the channel with the system
    val notificationManager: NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    notificationManager.createNotificationChannel(channel)
}
