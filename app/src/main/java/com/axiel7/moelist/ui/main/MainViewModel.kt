package com.axiel7.moelist.ui.main

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.App
import com.axiel7.moelist.R
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.data.repository.LoginRepository
import com.axiel7.moelist.data.repository.LoginResult
import com.axiel7.moelist.data.repository.UserRepository
import com.axiel7.moelist.ui.base.ColorPalette
import com.axiel7.moelist.ui.base.StartTab
import com.axiel7.moelist.ui.base.TabletMode
import com.axiel7.moelist.ui.base.ThemeStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SessionStatus {
    LOADING,
    LOGGED_IN,
    LOGGED_OUT
}

/**
 * Everything the first frame needs, read once from DataStore without blocking the main thread.
 */
data class StartupState(
    val theme: ThemeStyle,
    val pureBlack: Boolean,
    val colorPalette: ColorPalette,
    val tabletMode: TabletMode,
    val isOnboardingCompleted: Boolean,
    val welcomePending: Boolean,
    val startTab: StartTab?,
    val lastTab: Int,
    val isLoggedIn: Boolean,
)

class MainViewModel(
    private val loginRepository: LoginRepository,
    private val userRepository: UserRepository,
    private val defaultPreferencesRepository: DefaultPreferencesRepository
) : ViewModel() {

    val titleLanguage = defaultPreferencesRepository.titleLang

    val startTab = defaultPreferencesRepository.startTab

    val lastTab = defaultPreferencesRepository.lastTab

    fun saveLastTab(value: Int) = viewModelScope.launch {
        cachedStartupState = cachedStartupState?.copy(lastTab = value)
        defaultPreferencesRepository.setLastTab(value)
    }

    val pinnedNavBar = defaultPreferencesRepository.pinnedNavBar

    val tabletMode = defaultPreferencesRepository.tabletMode

    val theme = defaultPreferencesRepository.theme
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeStyle.FOLLOW_SYSTEM)

    val pureBlack = defaultPreferencesRepository.pureBlack
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val colorPalette = defaultPreferencesRepository.colorPalette
        .stateIn(viewModelScope, SharingStarted.Eagerly, ColorPalette.DYNAMIC)

    val isOnboardingCompleted = defaultPreferencesRepository.isOnboardingCompleted
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val accessToken = defaultPreferencesRepository.accessToken
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Null until the saved sign-in has been read (see [StartupState.isLoggedIn] for until then). */
    val isLoggedIn = defaultPreferencesRepository.accessToken
        .map<String?, Boolean?> { !it.isNullOrEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** A guest who has just logged in: show their stats once. */
    val welcomePending = defaultPreferencesRepository.welcomePending
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /**
     * Suspends (never blocks) until the preferences are loaded. Reads straight from the repository
     * instead of the stateIn() flows above, so the first frame gets the real saved values rather
     * than the stateIn() defaults (avoids a theme/palette flash on launch).
     */
    /** Kept across configuration changes so a recreated activity can draw its first frame instantly. */
    var cachedStartupState: StartupState? = null
        private set

    suspend fun loadStartupState(): StartupState {
        cachedStartupState?.let { return it }
        val prefs = defaultPreferencesRepository
        App.titleLanguage = prefs.titleLang.first()
        return StartupState(
            theme = prefs.theme.first(),
            pureBlack = prefs.pureBlack.first(),
            colorPalette = prefs.colorPalette.first(),
            tabletMode = prefs.tabletMode.first(),
            isOnboardingCompleted = prefs.isOnboardingCompleted.first(),
            welcomePending = prefs.welcomePending.first(),
            startTab = prefs.startTab.first(),
            lastTab = prefs.lastTab.first(),
            isLoggedIn = !prefs.accessToken.first().isNullOrEmpty(),
        ).also { cachedStartupState = it }
    }

    private val isParsingIntent = MutableStateFlow(false)

    val sessionStatus = combine(defaultPreferencesRepository.accessToken, isParsingIntent) { token, parsing ->
        if (parsing) SessionStatus.LOADING
        else if (token.isNullOrEmpty()) SessionStatus.LOGGED_OUT
        else SessionStatus.LOGGED_IN
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SessionStatus.LOADING)

    val useListTabs = defaultPreferencesRepository.useListTabs
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val profilePicture = defaultPreferencesRepository.profilePicture
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val username = defaultPreferencesRepository.username
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        // Sanity check: If we have a token but no profile picture, fetch it.
        viewModelScope.launch {
            combine(accessToken, profilePicture) { token, picture ->
                token != null && picture == null
            }.collectLatest { shouldFetch ->
                if (shouldFetch) {
                    fetchUserData()
                }
            }
        }
    }

    /** MAL ended the session: ask the user to sign in again. */
    val sessionExpired = defaultPreferencesRepository.sessionExpired
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun dismissSessionExpired() = viewModelScope.launch {
        defaultPreferencesRepository.dismissSessionExpired()
    }

    /** Logs out of YumeList only (the MAL session in the browser is untouched). */
    fun logOut() = viewModelScope.launch {
        loginRepository.logOut()
    }

    suspend fun generateLoginUrl(): String {
        return loginRepository.generateLoginUrl()
    }

    fun parseIntentData(uri: Uri) = viewModelScope.launch {
        isParsingIntent.value = true
        try {
            val result = loginRepository.completeLogin(
                code = uri.getQueryParameter("code"),
                state = uri.getQueryParameter("state"),
                error = uri.getQueryParameter("error"),
            )
            when (result) {
                LoginResult.SUCCESS -> fetchUserData()
                LoginResult.CANCELLED -> _loginError.value = R.string.login_cancelled
                LoginResult.NETWORK_ERROR -> _loginError.value = R.string.network_error
                LoginResult.FAILED -> _loginError.value = R.string.login_failed
                LoginResult.IGNORED -> Unit
            }
        } finally {
            isParsingIntent.value = false
        }
    }

    private val _loginError = MutableStateFlow<Int?>(null)

    /** Why the last login didn't work (a string resource), until it has been shown. */
    val loginError = _loginError.asStateFlow()

    fun onLoginErrorShown() {
        _loginError.value = null
    }

    private fun fetchUserData() = viewModelScope.launch {
        val sessionId = defaultPreferencesRepository.currentSessionId()
        val user = withContext(Dispatchers.IO) { userRepository.getMyUser() }
        defaultPreferencesRepository.saveProfile(sessionId, user?.picture, user?.name)
    }

    fun setTheme(value: ThemeStyle) = viewModelScope.launch {
        defaultPreferencesRepository.setTheme(value)
    }

    fun setPureBlack(value: Boolean) = viewModelScope.launch {
        defaultPreferencesRepository.setPureBlack(value)
    }

    fun setColorPalette(value: ColorPalette) = viewModelScope.launch {
        defaultPreferencesRepository.setColorPalette(value)
    }

    /** Finished the whole flow while logged in (stats + "make it yours" done). */
    fun completeOnboarding() = viewModelScope.launch {
        defaultPreferencesRepository.setWelcomePending(false)
        defaultPreferencesRepository.setOnboardingCompleted(true)
    }

    /**
     * A guest finished "Make it yours": on to Home. The stats step is kept for when they log
     * in later.
     */
    fun completeOnboardingAsGuest() = viewModelScope.launch {
        defaultPreferencesRepository.setWelcomePending(true)
        defaultPreferencesRepository.setOnboardingCompleted(true)
    }
}