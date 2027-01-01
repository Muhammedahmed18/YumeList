package com.axiel7.moelist.ui.main

import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import com.axiel7.moelist.ui.composables.LocalNavMotion
import com.axiel7.moelist.ui.composables.NavMotionKind
import com.axiel7.moelist.ui.composables.NavMotionState
import com.axiel7.moelist.ui.composables.PredictiveBackNavDisplay
import com.axiel7.moelist.ui.composables.cardGesturePopEnter
import com.axiel7.moelist.ui.composables.cardGesturePopExit
import com.axiel7.moelist.ui.composables.cardPopEnter
import com.axiel7.moelist.ui.composables.cardPopExit
import com.axiel7.moelist.ui.composables.cardPushEnter
import com.axiel7.moelist.ui.composables.cardPushExit
import com.axiel7.moelist.ui.composables.rememberPredictiveBackDecorator
import com.axiel7.moelist.ui.composables.rememberPredictiveBackState
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.base.BottomDestination
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.base.navigation.NavigationState
import com.axiel7.moelist.ui.base.navigation.Navigator
import com.axiel7.moelist.ui.base.navigation.Route
import com.axiel7.moelist.ui.calendar.CalendarView
import com.axiel7.moelist.ui.composables.DefaultScaffoldWithTopAppBar
import com.axiel7.moelist.ui.composables.LocalSharedTransitionScope
import com.axiel7.moelist.ui.composables.ProvideNavAnimatedScope
import com.axiel7.moelist.ui.details.MediaDetailsView
import com.axiel7.moelist.ui.fullposter.FullPosterView
import com.axiel7.moelist.ui.home.HomeView
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.MenuBook
import com.axiel7.moelist.ui.icons.filled.Tv
import com.axiel7.moelist.ui.login.LoginView
import com.axiel7.moelist.ui.more.about.AboutView
import com.axiel7.moelist.ui.more.credits.CreditsView
import com.axiel7.moelist.ui.more.notifications.NotificationsView
import com.axiel7.moelist.ui.more.settings.SettingsView
import com.axiel7.moelist.ui.more.settings.appearance.AppearanceView
import com.axiel7.moelist.ui.more.settings.content.ContentSettingsView
import com.axiel7.moelist.ui.more.settings.navigation.NavigationSettingsView
import com.axiel7.moelist.ui.news.NewsView
import com.axiel7.moelist.ui.profile.ProfileView
import com.axiel7.moelist.ui.ranking.MediaRankingView
import com.axiel7.moelist.ui.recommendations.RecommendationsView
import com.axiel7.moelist.ui.season.SeasonChartView
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.update.UpdateView
import com.axiel7.moelist.ui.userlist.UserMediaListWithTabsView

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MainNavigation(
    navigationState: NavigationState,
    navigator: Navigator,
    navActionManager: NavActionManager,
    lastTabOpened: Int,
    isLoggedIn: Boolean,
    isCompactScreen: Boolean,
    useListTabs: Boolean,
    modifier: Modifier,
    padding: PaddingValues,
    // True when the bottom bar is pinned (shown on every screen, not only the tabs)
    barOnAllScreens: Boolean = false,
    onSortClickTrigger: (() -> Unit) -> Unit = {}, // Added
    searchActive: Boolean = false,
    onSearchActiveChange: (Boolean) -> Unit = {},
    profilePicture: String? = null,
    // Marks the avatar on Home while a newer version of the app is out
    updateAvailable: Boolean = false,
    // Opens the Account sheet (tapping the avatar on Home)
    onAccountClick: () -> Unit = {},
    // Media id and type from a link, widget or notification that still has to be opened
    pendingDetails: Pair<Int, String>? = null,
    onDetailsOpened: () -> Unit = {},
) {
    // NavDisplay transition lambdas aren't @Composable, so read the theme's motion specs here.
    // These are for the crossfades; the card motion has its own timing (see NavMotion.kt).
    val screenFade = Motion.effects<Float>()
    val tabFade = Motion.fastEffects<Float>()
    val navMotion = remember { NavMotionState() }

    val predictiveBack = rememberPredictiveBackState()
    DisposableEffect(navigator, predictiveBack) {
        navigator.onNavigate = predictiveBack::onNavigate
        onDispose { navigator.onNavigate = {} }
    }

    // NavDisplay keeps each entry's content lambda until the back stack changes, so anything
    // the screens read has to come through state
    val loggedIn by rememberUpdatedState(isLoggedIn)
    val compact by rememberUpdatedState(isCompactScreen)
    val listTabs by rememberUpdatedState(useListTabs)
    val screenPadding by rememberUpdatedState(padding)
    val pinnedBar by rememberUpdatedState(barOnAllScreens)
    val isSearchActive by rememberUpdatedState(searchActive)
    val avatar by rememberUpdatedState(profilePicture)
    val hasUpdate by rememberUpdatedState(updateAvailable)

    // Shared element (hero) transitions, e.g. a poster flying from a list into details.
    // Destinations that take part provide their animation scope via ProvideNavAnimatedScope.
    SharedTransitionLayout {
        CompositionLocalProvider(
            LocalSharedTransitionScope provides this,
            LocalNavMotion provides navMotion,
            // With a pinned bar, the pages above the tabs stop short of it
            LocalPinnedBarPadding provides
                    if (barOnAllScreens && isCompactScreen) padding.calculateBottomPadding()
                    else 0.dp,
        ) {
            val entries = entryProvider<NavKey> {
                entry<Route.Tab.Home>(metadata = TabMetadata) {
                    NavScreen(isTab = true) {
                        HomeView(
                            isLoggedIn = loggedIn,
                            isCompactScreen = compact,
                            navActionManager = navActionManager,
                            padding = screenPadding,
                            searchActive = isSearchActive,
                            onSearchActiveChange = onSearchActiveChange,
                            profilePicture = avatar,
                            updateAvailable = hasUpdate,
                            onAccountClick = onAccountClick,
                        )
                    }
                }

                entry<Route.Tab.Anime>(metadata = TabMetadata) {
                    NavScreen(isTab = true) {
                        if (!loggedIn) {
                            // Guest: say what signing in unlocks here
                            LoginView(
                                modifier = Modifier.padding(
                                    bottom = screenPadding.forListTab(compact)
                                        .calculateBottomPadding()
                                ),
                                title = stringResource(R.string.guest_anime_title),
                                subtitle = stringResource(R.string.guest_anime_desc),
                                icon = Icons.Filled.Tv,
                            )
                        } else {
                            UserMediaListWithTabsView(
                                mediaType = MediaType.ANIME,
                                isCompactScreen = compact,
                                navActionManager = navActionManager,
                                padding = screenPadding.forListTab(compact),
                                useListTabs = listTabs,
                                onSortClickTrigger = onSortClickTrigger
                            )
                        }
                    }
                }

                entry<Route.Tab.Manga>(metadata = TabMetadata) {
                    NavScreen(isTab = true) {
                        if (!loggedIn) {
                            LoginView(
                                modifier = Modifier.padding(
                                    bottom = screenPadding.forListTab(compact)
                                        .calculateBottomPadding()
                                ),
                                title = stringResource(R.string.guest_manga_title),
                                subtitle = stringResource(R.string.guest_manga_desc),
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                            )
                        } else {
                            UserMediaListWithTabsView(
                                mediaType = MediaType.MANGA,
                                isCompactScreen = compact,
                                navActionManager = navActionManager,
                                padding = screenPadding.forListTab(compact),
                                useListTabs = listTabs,
                                onSortClickTrigger = onSortClickTrigger
                            )
                        }
                    }
                }

                entry<Route.MediaRanking> {
                    NavScreen {
                        val args = it

                        MediaRankingView(
                            mediaType = args.mediaType,
                            isCompactScreen = compact,
                            navActionManager = navActionManager,
                        )
                    }
                }

                entry<Route.Recommendations> {
                    NavScreen {
                        val args = it
                        RecommendationsView(
                            mediaType = args.mediaType,
                            isLoggedIn = loggedIn,
                            navActionManager = navActionManager,
                        )
                    }
                }

                entry<Route.Calendar> {
                    NavScreen {
                        CalendarView(
                            navActionManager = navActionManager
                        )
                    }
                }

                entry<Route.SeasonChart> {
                    NavScreen {
                        SeasonChartView(
                            isLoggedIn = loggedIn,
                            navActionManager = navActionManager
                        )
                    }
                }

                entry<Route.News> {
                    NavScreen {
                        NewsView(
                            navActionManager = navActionManager
                        )
                    }
                }

                entry<Route.Settings> {
                    NavScreen {
                        SettingsView(
                            navActionManager = navActionManager
                        )
                    }
                }

                entry<Route.Appearance> {
                    NavScreen {
                        AppearanceView(
                            navActionManager = navActionManager
                        )
                    }
                }

                entry<Route.NavigationSettings> {
                    NavScreen {
                        NavigationSettingsView(
                            navActionManager = navActionManager
                        )
                    }
                }

                entry<Route.ContentSettings> {
                    NavScreen {
                        ContentSettingsView(
                            navActionManager = navActionManager
                        )
                    }
                }

                entry<Route.Notifications> {
                    NavScreen {
                        NotificationsView(
                            navActionManager = navActionManager
                        )
                    }
                }

                entry<Route.About> {
                    NavScreen {
                        AboutView(
                            navActionManager = navActionManager,
                        )
                    }
                }

                entry<Route.Credits> {
                    NavScreen {
                        CreditsView(
                            navActionManager = navActionManager
                        )
                    }
                }

                entry<Route.AppUpdate> {
                    NavScreen {
                        UpdateView(
                            navActionManager = navActionManager
                        )
                    }
                }

                entry<Route.MediaDetails> {
                    NavScreen {
                        val args = it
                        MediaDetailsView(
                            mediaType = args.mediaType,
                            mediaId = args.mediaId,
                            isLoggedIn = loggedIn,
                            navActionManager = navActionManager,
                            // The poster tapped on the previous screen (shared poster transition)
                            initialPosterUrl = args.posterUrl,
                            initialPosterKey = args.posterKey,
                            initialTitle = args.title,
                            initialSecondaryTitle = args.secondaryTitle,
                        )
                    }
                }

                entry<Route.UserList> {
                    NavScreen {
                        val args = it
                        UserMediaListWithTabsView(
                            mediaType = args.mediaType,
                            isCompactScreen = compact,
                            navActionManager = navActionManager,
                            // With a pinned bar NavScreen already pads this page above it
                            padding = screenPadding.withBottom(
                                if (pinnedBar) 0.dp
                                else WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                            ),
                            useListTabs = listTabs,
                            onSortClickTrigger = onSortClickTrigger,
                            initialStatus = args.status,
                        )
                    }
                }

                entry<Route.FullPoster>(metadata = FullPosterMetadata) {
                    val args = it

                    Box(Modifier.padding(bottom = LocalPinnedBarPadding.current)) {
                        FullPosterView(
                            pictures = args.pictures,
                            navActionManager = navActionManager
                        )
                    }
                }

                entry<Route.Profile> {
                    NavScreen {
                        if (!loggedIn) {
                            DefaultScaffoldWithTopAppBar(
                                title = stringResource(R.string.title_profile),
                                navigateBack = navActionManager::goBack
                            ) { padding ->
                                LoginView(
                                    modifier = Modifier.padding(padding),
                                    title = stringResource(R.string.guest_profile_title),
                                    subtitle = stringResource(R.string.guest_profile_desc),
                                )
                            }
                        } else {
                            ProfileView(
                                navActionManager = navActionManager
                            )
                        }
                    }
                }
            }

            PredictiveBackNavDisplay(
                state = predictiveBack,
                entries = navigationState.toEntries(
                    pageDecorator = rememberPredictiveBackDecorator(predictiveBack),
                    entryProvider = entries,
                ),
                onBack = navigator::goBack,
                // Back swipes: every screen shrinks and follows the finger (see PredictiveBack.kt)
                onGesture = { navMotion.kind = NavMotionKind.Gesture },
                // A page sliding out must not draw over the navigation rail
                modifier = modifier.clipToBounds(),
                // Otherwise: stacked cards for every screen (see NavMotion.kt). Switching tabs and the
                // full-screen poster viewer crossfade instead, in both directions; on back the
                // screen underneath stays opaque.
                transitionSpec = {
                    if (isFadeTransition()) {
                        navMotion.kind = NavMotionKind.Fade
                        fadeIn(animationSpec = tabFade) togetherWith
                                ExitTransition.KeepUntilTransitionsFinished
                    } else {
                        navMotion.kind = NavMotionKind.Push
                        cardPushEnter() togetherWith cardPushExit()
                    }
                },
                popTransitionSpec = {
                    if (isFadeTransition()) {
                        navMotion.kind = NavMotionKind.Fade
                        EnterTransition.None togetherWith fadeOut(animationSpec = screenFade)
                    } else {
                        navMotion.kind = NavMotionKind.Pop
                        cardPopEnter() togetherWith cardPopExit()
                    }
                },
                buttonPopTransitionSpec = {
                    if (isFadeTransition()) {
                        navMotion.kind = NavMotionKind.Fade
                        EnterTransition.None togetherWith fadeOut(animationSpec = screenFade)
                    } else {
                        navMotion.kind = NavMotionKind.Pop
                        cardGesturePopEnter() togetherWith cardGesturePopExit()
                    }
                },
            )
        }
    }//:NavDisplay

    // The two effects below must stay in this order.

    LaunchedEffect(pendingDetails) {
        val (mediaId, mediaType) = pendingDetails ?: return@LaunchedEffect
        navActionManager.toMediaDetails(MediaType.valueOf(mediaType), mediaId)
        onDetailsOpened()
    }

    // Reopen the last used tab on top of Home, once per launch (not after rotation / recreation).
    // Skipped if something else already navigated (e.g. a widget opening a details screen).
    var restoredLastTab by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (restoredLastTab) return@LaunchedEffect
        restoredLastTab = true
        val lastTab = BottomDestination.values.getOrNull(lastTabOpened)
        if (lastTab != null && navigationState.currentRoute == Route.Tab.Home) {
            navigator.navigate(lastTab.route)
        }
    }
}

private const val TabKey = "tab"
private const val FullPosterKey = "fullPoster"
private val TabMetadata = mapOf<String, Any>(TabKey to true)
private val FullPosterMetadata = mapOf<String, Any>(FullPosterKey to true)

/** Tab switches and the full-screen poster viewer crossfade; everything else stacks like cards. */
private fun AnimatedContentTransitionScope<Scene<NavKey>>.isFadeTransition(): Boolean {
    val from = initialState.entries.last().metadata
    val to = targetState.entries.last().metadata
    return (TabKey in from && TabKey in to) || FullPosterKey in from || FullPosterKey in to
}

/** Space the pinned bottom bar takes from the pages above the tabs; 0 when it isn't pinned. */
private val LocalPinnedBarPadding = compositionLocalOf { 0.dp }

/**
 * A destination's content, with its animation scope provided (see ProvideNavAnimatedScope).
 * The tabs draw under the navigation bar and pad their own lists; other pages stop above it
 * while it's pinned, so their bottom controls aren't covered.
 */
@Composable
private fun NavScreen(
    isTab: Boolean = false,
    content: @Composable () -> Unit,
) {
    val bottom = if (isTab) 0.dp else LocalPinnedBarPadding.current
    LocalNavAnimatedContentScope.current.ProvideNavAnimatedScope {
        Box(
            modifier = Modifier
                .fillMaxSize()
                // Opaque, so the page underneath doesn't show through during transitions
                .then(
                    if (bottom > 0.dp) Modifier.background(MaterialTheme.colorScheme.surface)
                    else Modifier
                )
                .padding(bottom = bottom),
        ) {
            content()
        }
    }
}

/**
 * Bottom space of the Anime / Manga tabs: the system navigation bar beside the tablet rail
 * (nothing else applies it there), and the bottom bar's height otherwise.
 */
@Composable
private fun PaddingValues.forListTab(isCompactScreen: Boolean): PaddingValues = withBottom(
    if (isCompactScreen) calculateBottomPadding()
    else WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
)

@Composable
private fun PaddingValues.withBottom(bottom: Dp): PaddingValues {
    val dir = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(dir),
        top = calculateTopPadding(),
        end = calculateEndPadding(dir),
        bottom = bottom,
    )
}
