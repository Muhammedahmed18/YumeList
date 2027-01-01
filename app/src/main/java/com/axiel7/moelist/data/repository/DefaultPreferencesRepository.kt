package com.axiel7.moelist.data.repository

import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.axiel7.moelist.App
import com.axiel7.moelist.data.model.AccessToken
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaSort
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.media.TitleLanguage
import com.axiel7.moelist.di.getValue
import com.axiel7.moelist.di.setValue
import com.axiel7.moelist.ui.base.ColorPalette
import com.axiel7.moelist.ui.base.StartTab
import com.axiel7.moelist.ui.base.TabletMode
import com.axiel7.moelist.ui.base.ThemeStyle
import com.axiel7.moelist.utils.NumExtensions.toInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

// A DataStore emits on a write to any of its keys: only pass on changes to the one read
private fun <T> DataStore<Preferences>.distinctValue(key: Preferences.Key<T>) =
    getValue(key).distinctUntilChanged()

private fun <T> DataStore<Preferences>.distinctValue(key: Preferences.Key<T>, default: T) =
    getValue(key, default).distinctUntilChanged()

/**
 * The stored sign-in, read in one go. [id] changes with every login and survives token refreshes;
 * it's null when logged out, or for a login saved by an older version.
 */
class MalSession(
    val id: String?,
    val accessToken: String?,
    val refreshToken: String?,
) {
    val isLoggedIn get() = !accessToken.isNullOrEmpty()
}

/**
 * App preferences, kept in two files:
 * - [accountStore]: the sign-in and what was fetched for that account. It's encrypted (see
 *   [com.axiel7.moelist.data.local.AccountDataStore]) and left out of Android
 *   backup and device transfer (see res/xml/backup_rules.xml and data_extraction_rules.xml).
 * - [dataStore]: everything else, which is backed up.
 */
class DefaultPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
    private val accountStore: DataStore<Preferences>,
) {
    val accessToken = accountStore.distinctValue(ACCESS_TOKEN_KEY)

    val session = accountStore.data.map {
        MalSession(it[SESSION_ID_KEY], it[ACCESS_TOKEN_KEY], it[REFRESH_TOKEN_KEY])
    }

    /** The current session, then a new value on each login or logout (not on token refreshes). */
    val loginChanges = session.distinctUntilChanged { old, new ->
        old.id == new.id && old.isLoggedIn == new.isLoggedIn
    }

    /** Take this before requesting account data, and pass it back when saving the result. */
    suspend fun currentSessionId(): String? = session.first().id

    /**
     * Runs [block] only while the login identified by [sessionId] is still the current one, so a
     * late answer can't save one account's data after a logout or under another account.
     *
     * @return whether [block] ran
     */
    private suspend fun editInSession(
        sessionId: String?,
        block: (MutablePreferences) -> Unit,
    ): Boolean {
        var applied = false
        accountStore.edit {
            if (it[ACCESS_TOKEN_KEY] != null && it[SESSION_ID_KEY] == sessionId) {
                block(it)
                applied = true
            }
        }
        return applied
    }

    /** Saves the tokens of a new login. */
    suspend fun saveTokens(value: AccessToken) {
        accountStore.edit {
            it[SESSION_ID_KEY] = UUID.randomUUID().toString()
            it.putTokens(value)
            it.remove(SESSION_EXPIRED_KEY)
        }
    }

    /**
     * Saves the result of refreshing [usedRefreshToken]. Does nothing if that token is no longer
     * the stored one (logged out, or logged in again, while the refresh was running).
     *
     * @return whether the tokens were saved
     */
    suspend fun saveRefreshedTokens(usedRefreshToken: String, value: AccessToken): Boolean {
        var saved = false
        accountStore.edit {
            if (it[REFRESH_TOKEN_KEY] == usedRefreshToken) {
                it.putTokens(value)
                saved = true
            }
        }
        return saved
    }

    private fun MutablePreferences.putTokens(value: AccessToken) {
        value.accessToken?.let { this[ACCESS_TOKEN_KEY] = it }
        value.refreshToken?.let { this[REFRESH_TOKEN_KEY] = it }
    }

    suspend fun clearUserData() {
        accountStore.edit {
            it.removeUserData()
            it.remove(SESSION_EXPIRED_KEY)
        }
        removeHiddenRecommendations()
    }

    /** True after MAL ended the session, until the user signs in again or dismisses the prompt. */
    val sessionExpired = accountStore.distinctValue(SESSION_EXPIRED_KEY, false)

    /**
     * Signs out because MAL rejected [rejectedRefreshToken]. Does nothing if another refresh or
     * login has replaced that token meanwhile.
     */
    suspend fun expireSession(rejectedRefreshToken: String) {
        var expired = false
        accountStore.edit {
            if (it[REFRESH_TOKEN_KEY] == rejectedRefreshToken) {
                it.removeUserData()
                it[SESSION_EXPIRED_KEY] = true
                expired = true
            }
        }
        if (expired) removeHiddenRecommendations()
    }

    suspend fun dismissSessionExpired() {
        accountStore.edit { it.remove(SESSION_EXPIRED_KEY) }
    }

    /** "Not interested" choices belong to the account too, but are worth backing up. */
    private suspend fun removeHiddenRecommendations() {
        dataStore.edit {
            it.remove(HIDDEN_ANIME_RECOMMENDATIONS_KEY)
            it.remove(HIDDEN_MANGA_RECOMMENDATIONS_KEY)
        }
    }

    private fun MutablePreferences.removeUserData() {
        remove(ACCESS_TOKEN_KEY)
        remove(REFRESH_TOKEN_KEY)
        remove(SESSION_ID_KEY)
        remove(CODE_VERIFIER_KEY)
        remove(OAUTH_STATE_KEY)
        remove(PROFILE_PICTURE_KEY)
        remove(USERNAME_KEY)
        // Recommendations belong to the account that was logged in
        remove(FOR_YOU_ANIME_CACHE_KEY)
        remove(FOR_YOU_MANGA_CACHE_KEY)
        // So do the list sizes
        ListStatus.entries.forEach {
            remove(listCountKey(MediaType.ANIME, it))
            remove(listCountKey(MediaType.MANGA, it))
        }
    }

    /** Remembers the login that's about to open in the browser, replacing any earlier one. */
    suspend fun saveLoginAttempt(attempt: LoginAttempt) {
        accountStore.edit {
            it[CODE_VERIFIER_KEY] = attempt.codeVerifier
            it[OAUTH_STATE_KEY] = attempt.state
        }
    }

    suspend fun getLoginAttempt(): LoginAttempt? {
        val prefs = accountStore.data.first()
        val codeVerifier = prefs[CODE_VERIFIER_KEY] ?: return null
        val state = prefs[OAUTH_STATE_KEY] ?: return null
        return LoginAttempt(codeVerifier, state)
    }

    /**
     * Removes [attempt] if it's still the pending one.
     *
     * @return false when someone else already used it, or a new login attempt replaced it
     */
    suspend fun consumeLoginAttempt(attempt: LoginAttempt): Boolean {
        var consumed = false
        accountStore.edit {
            if (it[CODE_VERIFIER_KEY] == attempt.codeVerifier) {
                it.remove(CODE_VERIFIER_KEY)
                it.remove(OAUTH_STATE_KEY)
                consumed = true
            }
        }
        return consumed
    }

    val nsfw = dataStore.distinctValue(NSFW_KEY, false)
    suspend fun nsfwInt() = nsfw.first().toInt()
    suspend fun setNsfw(value: Boolean) {
        dataStore.setValue(NSFW_KEY, value)
    }

    val hideScores = dataStore.distinctValue(HIDE_SCORES_KEY, false)
    suspend fun setHideScores(value: Boolean) {
        dataStore.setValue(HIDE_SCORES_KEY, value)
    }

    /**
     * IDs of media entries for which the user explicitly skipped the
     * "set score on finish" reminder dialog. Once skipped, the reminder
     * should never be shown again for that entry.
     *
     * Anime and manga IDs overlap, so each type has its own set. Older versions saved both in
     * what is now the anime set, so manga reads that one too.
     */
    fun dismissedScoreReminderIds(mediaType: MediaType): Flow<Set<String>> {
        val anime = dataStore.distinctValue(DISMISSED_SCORE_REMINDER_IDS_KEY, emptySet())
        if (mediaType == MediaType.ANIME) return anime
        val manga = dataStore.distinctValue(DISMISSED_MANGA_SCORE_REMINDER_IDS_KEY, emptySet())
        return combine(anime, manga) { shared, own -> shared + own }
    }

    suspend fun addDismissedScoreReminderId(mediaType: MediaType, mediaId: Int) {
        val key = if (mediaType == MediaType.ANIME) DISMISSED_SCORE_REMINDER_IDS_KEY
        else DISMISSED_MANGA_SCORE_REMINDER_IDS_KEY
        dataStore.edit { prefs ->
            prefs[key] = (prefs[key] ?: emptySet()) + mediaId.toString()
        }
    }

    /** The theme name as saved: one of [ThemeStyle], or [LEGACY_AMOLED] from older versions. */
    private val savedThemeName = dataStore.distinctValue(THEME_KEY, ThemeStyle.FOLLOW_SYSTEM.name)

    /**
     * Theme mode: System / Light / Dark. The old AMOLED mode is now Dark + [pureBlack], so a saved
     * "AMOLED" reads as DARK here (no migration step needed).
     */
    val theme = savedThemeName.map {
        if (it == LEGACY_AMOLED) ThemeStyle.DARK
        else ThemeStyle.valueOfOrNull(it) ?: ThemeStyle.FOLLOW_SYSTEM
    }

    suspend fun setTheme(value: ThemeStyle) {
        dataStore.edit { prefs ->
            // Keep pure black for someone moving off the old AMOLED mode
            if (prefs[THEME_KEY] == LEGACY_AMOLED && prefs[PURE_BLACK_KEY] == null) {
                prefs[PURE_BLACK_KEY] = true
            }
            prefs[THEME_KEY] = value.name
        }
    }

    /**
     * Pure black backgrounds whenever the app is dark (Dark mode, or System at night).
     * Never set yet -> on if the old AMOLED mode was saved.
     */
    val pureBlack = combine(savedThemeName, dataStore.distinctValue(PURE_BLACK_KEY)) { saved, pureBlack ->
        pureBlack ?: (saved == LEGACY_AMOLED)
    }.distinctUntilChanged()

    suspend fun setPureBlack(value: Boolean) {
        dataStore.edit { prefs ->
            prefs[PURE_BLACK_KEY] = value
            if (prefs[THEME_KEY] == LEGACY_AMOLED) prefs[THEME_KEY] = ThemeStyle.DARK.name
        }
    }

    val colorPalette = dataStore.distinctValue(COLOR_PALETTE_KEY, ColorPalette.DYNAMIC.name)
        .map { ColorPalette.valueOfOrNull(it) ?: ColorPalette.DYNAMIC }
    suspend fun setColorPalette(value: ColorPalette) {
        dataStore.setValue(COLOR_PALETTE_KEY, value.name)
    }

    val isOnboardingCompleted = dataStore.distinctValue(ONBOARDING_COMPLETED_KEY, false)
    suspend fun setOnboardingCompleted(value: Boolean) {
        dataStore.setValue(ONBOARDING_COMPLETED_KEY, value)
    }

    /**
     * True for someone who finished onboarding as a guest. When they log in later, the
     * "your stats" and "make it yours" steps are shown once, then this is cleared.
     */
    val welcomePending = dataStore.distinctValue(WELCOME_PENDING_KEY, false)
    suspend fun setWelcomePending(value: Boolean) {
        dataStore.setValue(WELCOME_PENDING_KEY, value)
    }

    val lastTab = dataStore.distinctValue(LAST_TAB_KEY, 0)
    suspend fun setLastTab(value: Int) {
        dataStore.setValue(LAST_TAB_KEY, value)
    }

    val pinnedNavBar = dataStore.distinctValue(PINNED_NAV_BAR_KEY, false)
    suspend fun setPinnedNavBar(value: Boolean) {
        dataStore.setValue(PINNED_NAV_BAR_KEY, value)
    }

    /** The latest release found on GitHub, as JSON (see UpdateRepository). */
    val latestRelease = dataStore.distinctValue(LATEST_RELEASE_KEY)
    val lastUpdateCheck = dataStore.distinctValue(LAST_UPDATE_CHECK_KEY, 0L)
    suspend fun saveUpdateCheck(release: String, time: Long) {
        dataStore.edit {
            it[LATEST_RELEASE_KEY] = release
            it[LAST_UPDATE_CHECK_KEY] = time
        }
    }

    /** The version whose update dialog has been answered. */
    val announcedUpdate = dataStore.distinctValue(ANNOUNCED_UPDATE_KEY)
    suspend fun setAnnouncedUpdate(value: String) {
        dataStore.setValue(ANNOUNCED_UPDATE_KEY, value)
    }

    /** The version whose What's new sheet has been seen; null before 3.6.0 and on a new install. */
    val lastSeenVersion = dataStore.distinctValue(LAST_SEEN_VERSION_KEY)
    suspend fun setLastSeenVersion(value: String) {
        dataStore.setValue(LAST_SEEN_VERSION_KEY, value)
    }

    val profilePicture = accountStore.distinctValue(PROFILE_PICTURE_KEY)
    val username = accountStore.distinctValue(USERNAME_KEY)

    /** Saves the profile fetched during [sessionId]; null values are left as they were. */
    suspend fun saveProfile(sessionId: String?, picture: String?, name: String?) {
        editInSession(sessionId) { prefs ->
            picture?.let { prefs[PROFILE_PICTURE_KEY] = it }
            name?.let { prefs[USERNAME_KEY] = it }
        }
    }

    val animeListStatus = dataStore.distinctValue(ANIME_LIST_STATUS_KEY, ListStatus.WATCHING.name)
        .map { name -> ListStatus.entries.find { it.name == name } ?: ListStatus.WATCHING }

    suspend fun setAnimeListStatus(value: ListStatus) {
        dataStore.setValue(ANIME_LIST_STATUS_KEY, value.name)
    }

    val mangaListStatus = dataStore.distinctValue(MANGA_LIST_STATUS_KEY, ListStatus.READING.name)
        .map { name -> ListStatus.entries.find { it.name == name } ?: ListStatus.READING }

    suspend fun setMangaListStatus(value: ListStatus) {
        dataStore.setValue(MANGA_LIST_STATUS_KEY, value.name)
    }

    val animeListSort = dataStore.distinctValue(ANIME_LIST_SORT_KEY, MediaSort.ANIME_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.ANIME_TITLE }

    suspend fun setAnimeListSort(value: MediaSort) {
        dataStore.setValue(ANIME_LIST_SORT_KEY, value.value)
    }

    val mangaListSort = dataStore.distinctValue(MANGA_LIST_SORT_KEY, MediaSort.MANGA_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.MANGA_TITLE }

    suspend fun setMangaListSort(value: MediaSort) {
        dataStore.setValue(MANGA_LIST_SORT_KEY, value.value)
    }

    val animeWatchingSort = dataStore.distinctValue(ANIME_WATCHING_SORT_KEY, MediaSort.ANIME_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.ANIME_TITLE }

    suspend fun setAnimeWatchingSort(value: MediaSort) {
        dataStore.setValue(ANIME_WATCHING_SORT_KEY, value.value)
    }

    val animePlannedSort = dataStore.distinctValue(ANIME_PLANNED_SORT_KEY, MediaSort.ANIME_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.ANIME_TITLE }

    suspend fun setAnimePlannedSort(value: MediaSort) {
        dataStore.setValue(ANIME_PLANNED_SORT_KEY, value.value)
    }

    val animeCompletedSort = dataStore.distinctValue(ANIME_COMPLETED_SORT_KEY, MediaSort.ANIME_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.ANIME_TITLE }

    suspend fun setAnimeCompletedSort(value: MediaSort) {
        dataStore.setValue(ANIME_COMPLETED_SORT_KEY, value.value)
    }

    val animePausedSort = dataStore.distinctValue(ANIME_PAUSED_SORT_KEY, MediaSort.ANIME_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.ANIME_TITLE }

    suspend fun setAnimePausedSort(value: MediaSort) {
        dataStore.setValue(ANIME_PAUSED_SORT_KEY, value.value)
    }

    val animeDroppedSort = dataStore.distinctValue(ANIME_DROPPED_SORT_KEY, MediaSort.ANIME_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.ANIME_TITLE }

    suspend fun setAnimeDroppedSort(value: MediaSort) {
        dataStore.setValue(ANIME_DROPPED_SORT_KEY, value.value)
    }

    val mangaReadingSort = dataStore.distinctValue(MANGA_READING_SORT_KEY, MediaSort.MANGA_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.MANGA_TITLE }

    suspend fun setMangaReadingSort(value: MediaSort) {
        dataStore.setValue(MANGA_READING_SORT_KEY, value.value)
    }

    val mangaPlannedSort = dataStore.distinctValue(MANGA_PLANNED_SORT_KEY, MediaSort.MANGA_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.MANGA_TITLE }

    suspend fun setMangaPlannedSort(value: MediaSort) {
        dataStore.setValue(MANGA_PLANNED_SORT_KEY, value.value)
    }

    val mangaCompletedSort = dataStore.distinctValue(MANGA_COMPLETED_SORT_KEY, MediaSort.MANGA_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.MANGA_TITLE }

    suspend fun setMangaCompletedSort(value: MediaSort) {
        dataStore.setValue(MANGA_COMPLETED_SORT_KEY, value.value)
    }

    val mangaPausedSort = dataStore.distinctValue(MANGA_PAUSED_SORT_KEY, MediaSort.MANGA_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.MANGA_TITLE }

    suspend fun setMangaPausedSort(value: MediaSort) {
        dataStore.setValue(MANGA_PAUSED_SORT_KEY, value.value)
    }

    val mangaDroppedSort = dataStore.distinctValue(MANGA_DROPPED_SORT_KEY, MediaSort.MANGA_TITLE.value)
        .map { MediaSort.valueOf(malValue = it) ?: MediaSort.MANGA_TITLE }

    suspend fun setMangaDroppedSort(value: MediaSort) {
        dataStore.setValue(MANGA_DROPPED_SORT_KEY, value.value)
    }

    /** How many entries a list status had when it last loaded, null if it never did. */
    fun listCount(mediaType: MediaType, status: ListStatus) =
        accountStore.distinctValue(listCountKey(mediaType, status))

    /** Saves the size of a list loaded during [sessionId]. */
    suspend fun setListCount(
        sessionId: String?,
        mediaType: MediaType,
        status: ListStatus,
        count: Int,
    ) {
        editInSession(sessionId) { it[listCountKey(mediaType, status)] = count }
    }

    val startTab = dataStore.distinctValue(START_TAB_KEY, StartTab.LAST_USED.value)
        .map { StartTab.valueOf(tabName = it) }
    suspend fun setStartTab(value: StartTab) {
        dataStore.setValue(START_TAB_KEY, value.value)
    }

    val tabletMode = dataStore.distinctValue(TABLET_MODE_KEY, TabletMode.AUTO.name)
        .map { name -> TabletMode.entries.find { it.name == name } ?: TabletMode.AUTO }
    suspend fun setTabletMode(value: TabletMode) {
        dataStore.setValue(TABLET_MODE_KEY, value.name)
    }

    val titleLang = dataStore.distinctValue(TITLE_LANG_KEY, TitleLanguage.ROMAJI.name)
        .map { name -> TitleLanguage.entries.find { it.name == name } ?: TitleLanguage.ROMAJI }

    suspend fun setTitleLang(value: TitleLanguage) {
        // Set first, so whoever reacts to the saved value already formats titles with it
        App.titleLanguage = value
        dataStore.setValue(TITLE_LANG_KEY, value.name)
    }

    val useListTabs = dataStore.distinctValue(USE_LIST_TABS_KEY, false)
    suspend fun setUseListTabs(value: Boolean) {
        dataStore.setValue(USE_LIST_TABS_KEY, value)
    }

    val loadCharacters = dataStore.distinctValue(LOAD_CHARACTERS_KEY, false)
    suspend fun setLoadCharacters(value: Boolean) {
        dataStore.setValue(LOAD_CHARACTERS_KEY, value)
    }

    val randomListEntryEnabled = dataStore.distinctValue(RANDOM_LIST_ENTRY_KEY, false)
    suspend fun setRandomListEntryEnabled(value: Boolean) {
        dataStore.setValue(RANDOM_LIST_ENTRY_KEY, value)
    }

    /** Show the "For You" section on Home. */
    val showForYou = dataStore.distinctValue(SHOW_FOR_YOU_KEY, true)
    suspend fun setShowForYou(value: Boolean) {
        dataStore.setValue(SHOW_FOR_YOU_KEY, value)
    }

    /** Last "For You" result as JSON (see RecommendationRepository), null if none yet. */
    suspend fun getForYouCache(mediaType: MediaType): String? =
        accountStore.distinctValue(forYouCacheKey(mediaType)).first()

    /** @return false when [sessionId] is no longer the current login, so nothing was saved */
    suspend fun setForYouCache(sessionId: String?, mediaType: MediaType, json: String): Boolean =
        editInSession(sessionId) { it[forYouCacheKey(mediaType)] = json }

    /** Titles the user marked "Not interested": never recommended again. */
    fun hiddenRecommendationIds(mediaType: MediaType) =
        dataStore.distinctValue(hiddenRecommendationsKey(mediaType), emptySet())
            .map { ids -> ids.mapNotNull { it.toIntOrNull() }.toSet() }
            .distinctUntilChanged()

    suspend fun addHiddenRecommendation(mediaType: MediaType, id: Int) {
        dataStore.edit { prefs ->
            val key = hiddenRecommendationsKey(mediaType)
            prefs[key] = (prefs[key] ?: emptySet()) + id.toString()
        }
    }

    suspend fun removeHiddenRecommendation(mediaType: MediaType, id: Int) {
        dataStore.edit { prefs ->
            val key = hiddenRecommendationsKey(mediaType)
            prefs[key] = (prefs[key] ?: emptySet()) - id.toString()
        }
    }

    companion object {

        private val SHOW_FOR_YOU_KEY = booleanPreferencesKey("show_for_you")
        private val FOR_YOU_ANIME_CACHE_KEY = stringPreferencesKey("for_you_cache_anime")
        private val FOR_YOU_MANGA_CACHE_KEY = stringPreferencesKey("for_you_cache_manga")
        private val HIDDEN_ANIME_RECOMMENDATIONS_KEY =
            stringSetPreferencesKey("hidden_recommendations_anime")
        private val HIDDEN_MANGA_RECOMMENDATIONS_KEY =
            stringSetPreferencesKey("hidden_recommendations_manga")

        private fun forYouCacheKey(mediaType: MediaType) =
            if (mediaType == MediaType.ANIME) FOR_YOU_ANIME_CACHE_KEY else FOR_YOU_MANGA_CACHE_KEY

        private fun listCountKey(mediaType: MediaType, status: ListStatus) =
            intPreferencesKey("list_count_${mediaType.name}_${status.name}")

        private fun hiddenRecommendationsKey(mediaType: MediaType) =
            if (mediaType == MediaType.ANIME) HIDDEN_ANIME_RECOMMENDATIONS_KEY
            else HIDDEN_MANGA_RECOMMENDATIONS_KEY

        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val CODE_VERIFIER_KEY = stringPreferencesKey("code_verifier")
        private val OAUTH_STATE_KEY = stringPreferencesKey("oauth_state")
        private val SESSION_EXPIRED_KEY = booleanPreferencesKey("session_expired")
        private val SESSION_ID_KEY = stringPreferencesKey("session_id")

        private val NSFW_KEY = booleanPreferencesKey("nsfw")
        private val HIDE_SCORES_KEY = booleanPreferencesKey("hide_scores")
        private val DISMISSED_SCORE_REMINDER_IDS_KEY =
            stringSetPreferencesKey("dismissed_score_reminder_ids")
        private val DISMISSED_MANGA_SCORE_REMINDER_IDS_KEY =
            stringSetPreferencesKey("dismissed_score_reminder_ids_manga")
        private val THEME_KEY = stringPreferencesKey("theme")
        private val COLOR_PALETTE_KEY = stringPreferencesKey("color_palette")
        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
        private val LAST_TAB_KEY = intPreferencesKey("last_tab")
        private val WELCOME_PENDING_KEY = booleanPreferencesKey("welcome_pending")
        private val PINNED_NAV_BAR_KEY = booleanPreferencesKey("pinned_nav_bar")
        private val LATEST_RELEASE_KEY = stringPreferencesKey("latest_release")
        private val LAST_UPDATE_CHECK_KEY = longPreferencesKey("last_update_check")
        private val ANNOUNCED_UPDATE_KEY = stringPreferencesKey("announced_update")
        private val LAST_SEEN_VERSION_KEY = stringPreferencesKey("last_seen_version")
        private val PURE_BLACK_KEY = booleanPreferencesKey("pure_black")

        /** The removed AMOLED theme as older versions saved it (now DARK + pure black). */
        private const val LEGACY_AMOLED = "AMOLED"
        private val PROFILE_PICTURE_KEY = stringPreferencesKey("profile_picture")
        private val USERNAME_KEY = stringPreferencesKey("username")

        private val ANIME_LIST_STATUS_KEY = stringPreferencesKey("anime_list_status")
        private val MANGA_LIST_STATUS_KEY = stringPreferencesKey("manga_list_status")
        private val ANIME_LIST_SORT_KEY = stringPreferencesKey("anime_list_sort")
        private val MANGA_LIST_SORT_KEY = stringPreferencesKey("manga_list_sort")
        private val ANIME_WATCHING_SORT_KEY = stringPreferencesKey("anime_watching_sort")
        private val ANIME_PLANNED_SORT_KEY = stringPreferencesKey("anime_planned_sort")
        private val ANIME_COMPLETED_SORT_KEY = stringPreferencesKey("anime_completed_sort")
        private val ANIME_PAUSED_SORT_KEY = stringPreferencesKey("anime_paused_sort")
        private val ANIME_DROPPED_SORT_KEY = stringPreferencesKey("anime_dropped_sort")
        private val MANGA_READING_SORT_KEY = stringPreferencesKey("manga_reading_sort")
        private val MANGA_PLANNED_SORT_KEY = stringPreferencesKey("manga_planned_sort")
        private val MANGA_COMPLETED_SORT_KEY = stringPreferencesKey("manga_completed_sort")
        private val MANGA_PAUSED_SORT_KEY = stringPreferencesKey("manga_paused_sort")
        private val MANGA_DROPPED_SORT_KEY = stringPreferencesKey("manga_dropped_sort")

        private val START_TAB_KEY = stringPreferencesKey("start_tab")
        private val TABLET_MODE_KEY = stringPreferencesKey("tablet_mode")
        private val TITLE_LANG_KEY = stringPreferencesKey("title_lang")
        private val USE_LIST_TABS_KEY = booleanPreferencesKey("use_list_tabs")
        private val LOAD_CHARACTERS_KEY = booleanPreferencesKey("load_characters")
        private val RANDOM_LIST_ENTRY_KEY = booleanPreferencesKey("random_list_entry_enabled")

        /** What lives in the account file. Declared last: the keys above must exist first. */
        private val ACCOUNT_KEYS: List<Preferences.Key<*>> = listOf(
            ACCESS_TOKEN_KEY,
            REFRESH_TOKEN_KEY,
            CODE_VERIFIER_KEY,
            SESSION_ID_KEY,
            SESSION_EXPIRED_KEY,
            PROFILE_PICTURE_KEY,
            USERNAME_KEY,
            FOR_YOU_ANIME_CACHE_KEY,
            FOR_YOU_MANGA_CACHE_KEY,
        )

        /**
         * Moves the account data that older versions saved among the [settings] into the account
         * file. The old copy is only removed once the new one is on disk.
         */
        fun accountDataMigration(settings: DataStore<Preferences>) =
            object : DataMigration<Preferences> {
                override suspend fun shouldMigrate(currentData: Preferences): Boolean {
                    val old = settings.data.first()
                    return ACCOUNT_KEYS.any { old.contains(it) }
                }

                override suspend fun migrate(currentData: Preferences): Preferences {
                    // Copied on an earlier start that stopped before cleanUp: keep what's here
                    if (currentData[ACCESS_TOKEN_KEY] != null) return currentData
                    val old = settings.data.first()
                    val new = currentData.toMutablePreferences()
                    ACCOUNT_KEYS.forEach { new.copyFrom(old, it) }
                    return new.toPreferences()
                }

                override suspend fun cleanUp() {
                    settings.edit { prefs -> ACCOUNT_KEYS.forEach { prefs.remove(it) } }
                }
            }

        /**
         * Moves the account data out of the unencrypted [plain] file into the encrypted one. The
         * old copy is only removed once the new one is on disk.
         */
        fun accountEncryptionMigration(plain: DataStore<Preferences>) =
            object : DataMigration<Preferences> {
                override suspend fun shouldMigrate(currentData: Preferences): Boolean =
                    plain.data.first().asMap().isNotEmpty()

                override suspend fun migrate(currentData: Preferences): Preferences {
                    val old = plain.data.first()
                    // A sign-in there is the newer one: it's from an older version, or from a
                    // start that couldn't read the key
                    return if (old[ACCESS_TOKEN_KEY] == null && currentData[ACCESS_TOKEN_KEY] != null) {
                        currentData
                    } else old
                }

                override suspend fun cleanUp() {
                    plain.edit { it.clear() }
                }
            }

        /** What's left when the encrypted account file can't be read anymore: asks to sign in again. */
        val lostAccountData: Preferences get() = preferencesOf(SESSION_EXPIRED_KEY to true)

        private fun <T> MutablePreferences.copyFrom(source: Preferences, key: Preferences.Key<T>) {
            source[key]?.let { this[key] = it }
        }
    }
}