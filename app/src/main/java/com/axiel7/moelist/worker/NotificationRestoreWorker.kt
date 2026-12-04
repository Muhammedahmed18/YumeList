package com.axiel7.moelist.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.axiel7.moelist.data.model.anime.AnimeDetails
import com.axiel7.moelist.data.model.media.MediaStatus
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.utils.DateUtils.parseDate
import java.time.LocalDate
import java.time.LocalTime

/**
 * Schedules saved reminders that have no job, as after a restore from backup. Only the title is
 * saved, so the air day or start date is asked from MAL again.
 */
class NotificationRestoreWorker(
    context: Context,
    params: WorkerParameters,
    private val animeRepository: AnimeRepository,
    private val notificationWorkerManager: NotificationWorkerManager,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        var unanswered = false
        notificationWorkerManager.unscheduledReminders().forEach { reminder ->
            val anime = animeRepository.getAnimeAiringStatus(reminder.animeId)
            if (anime?.status == null) unanswered = true
            // The user may have removed it while MAL was being asked
            else if (notificationWorkerManager.isSaved(reminder)) restore(reminder, anime)
        }
        // Those already scheduled are skipped on the next try
        return if (unanswered) Result.retry() else Result.success()
    }

    private suspend fun restore(reminder: SavedReminder, anime: AnimeDetails) {
        if (anime.status == MediaStatus.FINISHED_AIRING) {
            if (reminder.isStart) {
                notificationWorkerManager.removeStartAiringAnimeNotification(reminder.animeId)
            } else {
                notificationWorkerManager.removeWeeklyNotification(reminder.animeId)
            }
        } else if (reminder.isStart) {
            // Started already, or no full date: today, and the reminder's worker takes it from there
            val startDate = anime.startDate
                ?.takeIf { anime.status == MediaStatus.NOT_AIRED }
                ?.parseDate()
                ?: LocalDate.now()
            notificationWorkerManager.scheduleAnimeStartNotification(
                title = reminder.title,
                animeId = reminder.animeId,
                startDate = startDate,
            )
        } else if (anime.status == MediaStatus.AIRING) {
            val broadcast = anime.broadcast ?: return
            val weekDay = broadcast.dayOfTheWeek ?: return
            val jpHour = broadcast.startTime
                ?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
                ?: return
            notificationWorkerManager.scheduleAiringAnimeNotification(
                title = reminder.title,
                animeId = reminder.animeId,
                weekDay = weekDay,
                jpHour = jpHour,
            )
        }
    }
}
