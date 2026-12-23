package com.axiel7.moelist.data.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.Cache

/**
 * Drops what the app still holds about an account once its session ends, however it ended
 * (logout, expiry or another login). What's saved in DataStore is removed by
 * [DefaultPreferencesRepository] itself.
 */
class SessionCleaner(
    private val defaultPreferencesRepository: DefaultPreferencesRepository,
    private val animeRepository: AnimeRepository,
    private val mangaRepository: MangaRepository,
    private val recommendationRepository: RecommendationRepository,
    private val httpCache: Cache?,
    private val refreshWidget: suspend () -> Unit,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Watches for logins and logouts for as long as the app runs. Call once. */
    fun start() {
        scope.launch {
            var previous: MalSession? = null
            defaultPreferencesRepository.loginChanges.collect { session ->
                previous?.let { onSessionChanged(it) }
                previous = session
            }
        }
    }

    private suspend fun onSessionChanged(previous: MalSession) {
        // Nothing account-specific is held for a guest, so only clear when leaving an account
        if (previous.isLoggedIn) {
            animeRepository.clearUserList()
            mangaRepository.clearUserList()
            recommendationRepository.clearMemory()
        }
        ignoringFailure { httpCache?.evictAll() }
        ignoringFailure { refreshWidget() }
    }

    /** Best-effort cleanup: a failure is ignored, cancellation is not. */
    private inline fun ignoringFailure(block: () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }
}
