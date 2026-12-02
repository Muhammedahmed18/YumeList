package com.axiel7.moelist.data.repository

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * One request whose answer several screens need. Callers asking at the same time share it, and a
 * successful answer is kept in memory for [maxAgeMillis].
 */
internal class SharedRequest<T>(private val maxAgeMillis: Long = 5 * 60 * 1000L) {

    private class Answer<T>(
        val key: Any?,
        val version: Int,
        val requestedAt: Long,
        val value: T,
    )

    private val lock = Mutex()

    /** Goes up on each [clear]: answers to earlier requests are no longer used. */
    @Volatile
    private var version = 0

    /** Guarded by [lock]. */
    private var answer: Answer<T>? = null

    fun clear() {
        version++
    }

    /**
     * @param key what the answer depends on (login, settings); another key means another request
     * @param forceRefresh don't use an answer requested before this call
     * @param isSuccess only successful answers are kept
     */
    suspend fun get(
        key: Any?,
        forceRefresh: Boolean,
        isSuccess: (T) -> Boolean,
        request: suspend () -> T,
    ): T {
        val calledAt = now()
        return lock.withLock {
            val kept = answer
            if (kept != null && kept.key == key && kept.version == version) {
                val isUsable = if (forceRefresh) kept.requestedAt > calledAt
                else now() - kept.requestedAt < maxAgeMillis
                if (isUsable) return@withLock kept.value
            }
            val requestVersion = version
            val requestedAt = now()
            request().also {
                if (isSuccess(it)) answer = Answer(key, requestVersion, requestedAt, it)
            }
        }
    }

    // Unaffected by changes to the device's clock
    private fun now() = System.nanoTime() / 1_000_000
}
