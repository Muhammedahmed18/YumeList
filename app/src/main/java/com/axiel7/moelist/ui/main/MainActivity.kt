package com.axiel7.moelist.ui.main

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.account.AccountSheet
import com.axiel7.moelist.ui.base.BottomDestination.Companion.toBottomDestinationIndex
import com.axiel7.moelist.ui.base.TabletMode
import com.axiel7.moelist.ui.base.ThemeStyle
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.base.navigation.NavigationState
import com.axiel7.moelist.ui.base.navigation.Navigator
import com.axiel7.moelist.ui.base.navigation.Route
import com.axiel7.moelist.ui.base.navigation.rememberNavigationState
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.AppSnackbarHost
import com.axiel7.moelist.ui.composables.LocalSnackbarOffset
import com.axiel7.moelist.ui.composables.SnackbarOffsetState
import com.axiel7.moelist.ui.login.SignInSheet
import com.axiel7.moelist.ui.main.composables.MainBottomNavBar
import com.axiel7.moelist.ui.main.composables.MainNavigationRail
import com.axiel7.moelist.ui.onboarding.OnboardingView
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.update.UpdatePrompts
import com.axiel7.moelist.utils.ContextExtensions.openLink
import com.axiel7.moelist.utils.ContextExtensions.showToast
import com.axiel7.moelist.utils.MOELIST_PAGELINK
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
class MainActivity : AppCompatActivity() {

    val viewModel by viewModel<MainViewModel>()

    /** Null until preferences are loaded. The splash screen stays on screen while it's null. */
    private var startupState by mutableStateOf<StartupState?>(null)
    private var lastTabOpened = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { startupState == null }

        // A recreated activity, or one reopened from Recents, still holds the intent it started
        // with: its login callback has been dealt with
        val isFromRecents = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        val isReplayedIntent = savedInstanceState != null || isFromRecents
        if (!isReplayedIntent) checkLoginIntent(intent)

        // A details link is still read after a recreation, since it may be waiting for
        // onboarding to finish. AppRoot remembers whether it has been opened.
        val linkedMedia = if (isFromRecents) null
        else findMediaIdAndTypeFromIntent(openUnsupportedLinks = !isReplayedIntent)

        val cached = viewModel.cachedStartupState
        if (cached != null) {
            // Activity recreated (e.g. dark mode toggled): reuse what the ViewModel already loaded
            lastTabOpened = findLastTabOpened(cached)
            startupState = cached
        } else {
            // Cold start: load preferences in a coroutine (no main-thread blocking before the first frame)
            lifecycleScope.launch {
                val state = viewModel.loadStartupState()
                lastTabOpened = findLastTabOpened(state)
                startupState = state
            }
        }

        setContent {
            val startup = startupState
            if (startup != null) {
                AppRoot(
                    startup = startup,
                    linkedMedia = linkedMedia,
                )
            }
        }
    }

    @Composable
    private fun AppRoot(
        startup: StartupState,
        linkedMedia: Pair<Int, String>?,
    ) {
        var linkOpened by rememberSaveable { mutableStateOf(false) }
        val theme by viewModel.theme.collectAsStateWithLifecycle(initialValue = startup.theme)
        val pureBlack by viewModel.pureBlack.collectAsStateWithLifecycle(initialValue = startup.pureBlack)
        val colorPalette by viewModel.colorPalette.collectAsStateWithLifecycle(
            initialValue = startup.colorPalette
        )
        val isOnboardingCompleted by viewModel.isOnboardingCompleted.collectAsStateWithLifecycle(
            initialValue = startup.isOnboardingCompleted
        )
        val welcomePending by viewModel.welcomePending.collectAsStateWithLifecycle(
            initialValue = startup.welcomePending
        )
        val isDark = when (theme) {
            ThemeStyle.FOLLOW_SYSTEM -> isSystemInDarkTheme()
            ThemeStyle.LIGHT -> false
            ThemeStyle.DARK -> true
        }

        // Kept here, outside MainView, so the back stacks survive onboarding replacing it
        val navigationState = rememberNavigationState()
        val navigator = remember(navigationState) { Navigator(navigationState) }
        val navActionManager = remember(navigator) { NavActionManager(navigator) }

        val tabletMode by viewModel.tabletMode.collectAsStateWithLifecycle(startup.tabletMode)
        val windowSizeClass = calculateWindowSizeClass(this)
        val isCompactScreen = when (tabletMode) {
            TabletMode.AUTO -> windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact
            TabletMode.ALWAYS -> false
            TabletMode.LANDSCAPE -> LocalConfiguration.current.orientation != Configuration.ORIENTATION_LANDSCAPE
            TabletMode.NEVER -> true
        }

        val savedLogin by viewModel.isLoggedIn.collectAsStateWithLifecycle()
        val isLoggedIn = savedLogin ?: startup.isLoggedIn
        val useListTabs by viewModel.useListTabs.collectAsStateWithLifecycle()
        val sessionExpired by viewModel.sessionExpired.collectAsStateWithLifecycle()
        val loginError by viewModel.loginError.collectAsStateWithLifecycle()
        // A toast, since login can fail on onboarding too, which has no snackbar host
        LaunchedEffect(loginError) {
            loginError?.let {
                showToast(it)
                viewModel.onLoginErrorShown()
            }
        }
        val profilePicture by viewModel.profilePicture.collectAsStateWithLifecycle()
        val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
        val isOnTab by remember(navigationState) {
            derivedStateOf { navigationState.currentRoute is Route.Tab }
        }
        val pinnedNavBar by viewModel.pinnedNavBar.collectAsStateWithLifecycle(false)

        MoeListTheme(
            darkTheme = isDark,
            // Pure black whenever the app is dark (Dark mode, or System at night)
            useBlackColors = isDark && pureBlack,
            colorPalette = colorPalette,
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                // First run, or a guest who just logged in (their stats, once)
                if (!isOnboardingCompleted || (isLoggedIn && welcomePending)) {
                    OnboardingView(
                        viewModel = viewModel,
                        onFinished = viewModel::completeOnboarding,
                        onContinueAsGuest = viewModel::completeOnboardingAsGuest,
                        statsOnly = isOnboardingCompleted,
                    )
                } else {
                    MainView(
                        isCompactScreen = isCompactScreen,
                        isLoggedIn = isLoggedIn,
                        useListTabs = useListTabs,
                        navigationState = navigationState,
                        navigator = navigator,
                        navActionManager = navActionManager,
                        lastTabOpened = lastTabOpened,
                        saveLastTab = viewModel::saveLastTab,
                        pinnedNavBar = pinnedNavBar,
                        profilePicture = profilePicture,
                        updateAvailable = availableUpdate != null,
                        pendingDetails = linkedMedia.takeUnless { linkOpened },
                        onDetailsOpened = { linkOpened = true },
                    )
                    val askToSignIn = sessionExpired && !isLoggedIn
                    UpdatePrompts(
                        viewModel = viewModel,
                        canShow = isOnTab && !askToSignIn,
                        onViewUpdate = navActionManager::toAppUpdate,
                    )
                    if (askToSignIn) {
                        SignInSheet(
                            onDismiss = { viewModel.dismissSessionExpired() },
                            title = stringResource(R.string.session_expired),
                            subtitle = stringResource(R.string.session_expired_desc),
                        )
                    }
                }

                DisposableEffect(isDark) {
                    this@MainActivity.enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.auto(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        ) { isDark },
                        navigationBarStyle = SystemBarStyle.auto(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        ) { isDark },
                    )
                    onDispose {}
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        checkLoginIntent(intent)
    }

    private fun checkLoginIntent(intent: Intent?) {
        if (intent?.data?.toString()?.startsWith(MOELIST_PAGELINK) == true) {
            intent.data?.let { viewModel.parseIntentData(it) }
        }
    }

    private fun findLastTabOpened(startup: StartupState): Int {
        val fromIntentOrSetting =
            intent.action?.toBottomDestinationIndex()
                ?: startup.startTab?.value?.toBottomDestinationIndex()

        return if (fromIntentOrSetting == null) {
            startup.lastTab
        } else { // opened from intent or start tab setting
            viewModel.saveLastTab(fromIntentOrSetting)
            fromIntentOrSetting
        }
    }

    private fun findMediaIdAndTypeFromIntent(openUnsupportedLinks: Boolean): Pair<Int, String>? {
        if (intent.action == "details") {
            val mediaId = intent.getIntExtra("media_id", 0)
            val mediaType = intent.getStringExtra("media_type")?.uppercase()
            if (mediaId != 0 && mediaType != null) return mediaId to mediaType
        } else if (intent.data != null) {
            val malSchemeIndex = intent.dataString?.indexOf("myanimelist.net")
            if (malSchemeIndex != null && malSchemeIndex != -1) {
                val isMainDetails = intent.data?.pathSegments?.any {
                    when (it) {
                        "character", "episode", "video", "reviews", "stacks", "news", "forum",
                        "clubs", "moreinfo" -> true
                        else -> false
                    }
                } == false
                if (!isMainDetails) {
                    if (openUnsupportedLinks) intent.dataString?.let { openLink(it) }
                    return null
                }

                val linkSplit = intent.dataString?.substring(malSchemeIndex)?.split('/').orEmpty()
                val mediaType = linkSplit.getOrNull(1)?.uppercase()
                val mediaId = linkSplit.getOrNull(2)?.toIntOrNull()
                if (mediaType != null && mediaId != null) return mediaId to mediaType
            }
        }
        return null
    }
}

@Composable
fun MainView(
    isCompactScreen: Boolean,
    isLoggedIn: Boolean,
    useListTabs: Boolean,
    navigationState: NavigationState,
    navigator: Navigator,
    navActionManager: NavActionManager,
    lastTabOpened: Int,
    saveLastTab: (Int) -> Unit,
    pinnedNavBar: Boolean,
    profilePicture: String?,
    updateAvailable: Boolean,
    pendingDetails: Pair<Int, String>?,
    onDetailsOpened: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Screens can lift snackbars above their own bottom controls (see ProvideSnackbarOffset)
    val snackbarOffset = remember { SnackbarOffsetState() }

    val isBottomDestination by remember {
        derivedStateOf { navigationState.currentRoute is Route.Tab }
    }

    // Step 1: Logic to show sort icon and handle clicks
    val isUserListTab by remember {
        derivedStateOf {
            val route = navigationState.currentRoute
            route is Route.Tab.Anime || route is Route.Tab.Manga || route is Route.UserList
        }
    }
    var sortTrigger by remember { mutableStateOf<(() -> Unit)?>(null) }

    // Hoisted in-place search state for HomeView. Lives here so the bottom nav can hide
    // while expanded and BackHandler/system back work consistently.
    var searchActive by rememberSaveable { mutableStateOf(false) }

    // Hide bottom nav while the Home search bar is expanded
    val isBottomBarVisible = (isBottomDestination || pinnedNavBar) && !searchActive

    // Account sheet (opened from the avatar on Home). Replaces the old "More" tab.
    var showAccountSheet by rememberSaveable { mutableStateOf(false) }
    if (showAccountSheet) {
        AccountSheet(
            isLoggedIn = isLoggedIn,
            navActionManager = navActionManager,
            onDismiss = { showAccountSheet = false },
        )
    }

    CompositionLocalProvider(
        LocalSnackbarHostState provides snackbarHostState,
        LocalSnackbarOffset provides snackbarOffset,
    ) {
    Scaffold(
        bottomBar = {
            if (isCompactScreen) {
                MainBottomNavBar(
                    navigator = navigator,
                    // Hide bottom nav while the Home search bar is expanded
                    isVisible = isBottomBarVisible,
                    onItemSelected = saveLastTab,
                )
            }
        },
        snackbarHost = {
            // Above the bottom bar when it's shown; otherwise clear the system navigation bar
            // ourselves (this Scaffold only applies horizontal insets)
            AppSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .then(
                        if (isCompactScreen && isBottomBarVisible) Modifier
                        else Modifier.navigationBarsPadding()
                    ),
                bottomOffset = snackbarOffset.bottom,
            )
        },
        contentWindowInsets = WindowInsets.systemBars
            .only(WindowInsetsSides.Horizontal)
    ) { padding ->
        if (!isCompactScreen) {
            Row(
                modifier = Modifier
                    .padding(padding)
                    // The rail applies its own system-bar insets; don't let them double up
                    .consumeWindowInsets(padding)
            ) {
                MainNavigationRail(
                    navigator = navigator,
                    onItemSelected = saveLastTab,
                )
                MainNavigation(
                    navigationState = navigationState,
                    navigator = navigator,
                    navActionManager = navActionManager,
                    lastTabOpened = lastTabOpened,
                    isLoggedIn = isLoggedIn,
                    isCompactScreen = false,
                    useListTabs = useListTabs,
                    modifier = Modifier.statusBarsPadding(),
                    padding = PaddingValues(),
                    onSortClickTrigger = { sortTrigger = it },
                    searchActive = searchActive,
                    onSearchActiveChange = { searchActive = it },
                    // Was missing on tablets, so Home showed the default avatar there
                    profilePicture = profilePicture,
                    updateAvailable = updateAvailable,
                    onAccountClick = { showAccountSheet = true },
                    pendingDetails = pendingDetails,
                    onDetailsOpened = onDetailsOpened,
                )
            }
        } else {
            MainNavigation(
                navigationState = navigationState,
                navigator = navigator,
                navActionManager = navActionManager,
                lastTabOpened = lastTabOpened,
                isLoggedIn = isLoggedIn,
                isCompactScreen = true,
                useListTabs = useListTabs,
                modifier = Modifier.padding(
                    start = padding.calculateStartPadding(LocalLayoutDirection.current),
                    end = padding.calculateEndPadding(LocalLayoutDirection.current),
                    // No bottom: screens draw under the navigation bar (see MainNavigation)
                ),
                padding = PaddingValues(
                    start = padding.calculateStartPadding(LocalLayoutDirection.current),
                    end = padding.calculateEndPadding(LocalLayoutDirection.current),
                    top = if (isUserListTab) 0.dp else padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding()
                ),
                barOnAllScreens = pinnedNavBar,
                onSortClickTrigger = { sortTrigger = it },
                searchActive = searchActive,
                onSearchActiveChange = { searchActive = it },
                profilePicture = profilePicture,
                updateAvailable = updateAvailable,
                onAccountClick = { showAccountSheet = true },
                pendingDetails = pendingDetails,
                onDetailsOpened = onDetailsOpened,
            )
        }
    }
    } // CompositionLocalProvider
}
