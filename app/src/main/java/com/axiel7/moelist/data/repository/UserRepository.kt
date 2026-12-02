package com.axiel7.moelist.data.repository

import com.axiel7.moelist.data.model.Response
import com.axiel7.moelist.data.model.User
import com.axiel7.moelist.data.model.UserStats
import com.axiel7.moelist.data.model.manga.UserMangaList
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.network.Api
import com.axiel7.moelist.data.network.JikanApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.roundToInt

class UserRepository(
    private val api: Api,
    private val jikanApi: JikanApi,
    private val mangaRepository: MangaRepository,
    private val defaultPreferencesRepository: DefaultPreferencesRepository,
) {

    private val userLock = Mutex()

    /** The latest profile answer and the login it was for. Guarded by [userLock]. */
    private var lastUser: Pair<String?, User?>? = null

    /** How many profile requests have been answered. */
    @Volatile
    private var userAnswers = 0

    companion object {
        private const val USER_FIELDS = "id,name,gender,location,joined_at,anime_statistics,manga_statistics"
    }

    /**
     * The logged-in user's profile. Callers that ask while a request is running get its answer
     * instead of sending another one: right after a login several of them ask at once.
     */
    suspend fun getMyUser(): User? {
        val sessionId = defaultPreferencesRepository.currentSessionId()
        val answersBefore = userAnswers
        return userLock.withLock {
            val answer = lastUser
            if (answer != null && userAnswers != answersBefore && answer.first == sessionId) {
                return@withLock answer.second
            }
            requestMyUser().also {
                lastUser = sessionId to it
                userAnswers++
            }
        }
    }

    private suspend fun requestMyUser(): User? {
        return try {
            api.getUser(USER_FIELDS)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getUserStats(
        username: String
    ): Response<UserStats> {
        return try {
            jikanApi.getUserStats(username)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message)
        }
    }

    /**
     * Manga statistics of the logged-in user, counted from their own MAL manga list (every
     * status, NSFW included, like MAL's profile page). MAL's official API has no manga
     * statistics, so this replaces depending on Jikan for them.
     *
     * `days` is left `null`: MAL doesn't return it per entry. The caller fills it from Jikan.
     * On failure the [Response] carries the real error (HTTP code / network message).
     */
    suspend fun getMyMangaStats(forceRefresh: Boolean = false): Response<UserStats.MangaStats> {
        val response = mangaRepository.getFullUserList(forceRefresh)
        val entries = response.data
            ?: return Response(error = response.error, message = response.message)
        return Response(data = entries.toMangaStats())
    }

    private fun List<UserMangaList>.toMangaStats(): UserStats.MangaStats {
        val statuses = mapNotNull { it.listStatus }
        val scores = statuses.map { it.score }.filter { it > 0 }
        return UserStats.MangaStats(
            days = null,
            // MAL shows the mean of scored entries, to two decimals
            meanScore = if (scores.isEmpty()) 0f else (scores.average() * 100).roundToInt() / 100f,
            current = statuses.count { it.status == ListStatus.READING },
            completed = statuses.count { it.status == ListStatus.COMPLETED },
            onHold = statuses.count { it.status == ListStatus.ON_HOLD },
            dropped = statuses.count { it.status == ListStatus.DROPPED },
            planned = statuses.count { it.status == ListStatus.PLAN_TO_READ },
            totalEntries = statuses.size,
            repeat = statuses.sumOf { it.repeatCount ?: 0 },
            chaptersRead = statuses.sumOf { it.progress ?: 0 },
            volumesRead = statuses.sumOf { it.numVolumesRead },
        )
    }
}
