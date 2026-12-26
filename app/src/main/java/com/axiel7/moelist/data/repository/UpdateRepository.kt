package com.axiel7.moelist.data.repository

import android.os.Build
import com.axiel7.moelist.BuildConfig
import com.axiel7.moelist.data.model.AppRelease
import com.axiel7.moelist.data.model.GitHubAsset
import com.axiel7.moelist.data.model.GitHubRelease
import com.axiel7.moelist.data.network.GitHubService
import com.axiel7.moelist.data.network.NetworkJson
import com.axiel7.moelist.data.network.bodyOrThrow
import com.axiel7.moelist.utils.isNewerVersion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

/** Finds new versions of the app on GitHub, and notices when one has been installed. */
class UpdateRepository(
    private val gitHubService: GitHubService,
    private val preferences: DefaultPreferencesRepository,
) {
    private val latestRelease: Flow<AppRelease?> = preferences.latestRelease.map { json ->
        json?.let { runCatching { NetworkJson.decodeFromString<AppRelease>(it) }.getOrNull() }
    }

    /** The latest release while it's newer than the installed version, otherwise null. */
    val availableUpdate: Flow<AppRelease?> = latestRelease.map { release ->
        release?.takeIf { isNewerVersion(it.version, BuildConfig.VERSION_NAME) }
    }

    /** [availableUpdate], until its dialog has been answered. */
    val updateToAnnounce: Flow<AppRelease?> =
        combine(availableUpdate, preferences.announcedUpdate) { release, announced ->
            release?.takeIf { it.version != announced }
        }

    suspend fun setAnnounced(version: String) = preferences.setAnnouncedUpdate(version)

    /**
     * Asks GitHub for the latest release, at most once a day unless [force] is set.
     *
     * @return false if GitHub couldn't be reached
     */
    suspend fun checkForUpdate(force: Boolean = false): Boolean {
        val sinceLastCheck = System.currentTimeMillis() - preferences.lastUpdateCheck.first()
        // Negative when the clock was set back: check again
        if (!force && sinceLastCheck in 0 until CHECK_INTERVAL_MILLIS) return true
        return try {
            // Null while the APKs are still being attached. Not saved, so the next launch asks again
            gitHubService.getLatestRelease().bodyOrThrow().toAppRelease()?.let {
                preferences.saveUpdateCheck(
                    release = NetworkJson.encodeToString(AppRelease.serializer(), it),
                    time = System.currentTimeMillis(),
                )
            }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Whether this is the first launch after an update. True on every launch until
     * [setVersionSeen] is called.
     *
     * @param isExistingUser tells an update from a version that didn't save its number yet apart
     * from a new install
     */
    suspend fun wasJustUpdated(isExistingUser: Boolean): Boolean {
        val lastSeen = preferences.lastSeenVersion.first() ?: return isExistingUser
        return isNewerVersion(BuildConfig.VERSION_NAME, lastSeen)
    }

    suspend fun setVersionSeen() = preferences.setLastSeenVersion(BuildConfig.VERSION_NAME)

    /** GitHub's notes for [version], if it was found by an update check before it was installed. */
    suspend fun savedNotes(version: String): String? =
        latestRelease.first()?.takeIf { it.version == version }?.notes

    private fun GitHubRelease.toAppRelease(): AppRelease? {
        val apk = assets.filter { it.state == "uploaded" }.findApkForDevice() ?: return null
        return AppRelease(
            version = tagName.removePrefix("v"),
            pageUrl = htmlUrl,
            notes = body.orEmpty(),
            publishedAt = publishedAt,
            apkName = apk.name,
            apkSize = apk.size,
        )
    }

    /** Names end in "-arm64-v8a-release.apk", "-universal-release.apk"... */
    private fun List<GitHubAsset>.findApkForDevice(): GitHubAsset? =
        (Build.SUPPORTED_ABIS.toList() + "universal").firstNotNullOfOrNull { abi ->
            find { it.name.endsWith("-$abi-release.apk") }
        }

    private companion object {
        val CHECK_INTERVAL_MILLIS = TimeUnit.DAYS.toMillis(1)
    }
}
