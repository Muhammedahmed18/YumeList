package com.axiel7.moelist.ui.main

import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.axiel7.moelist.ui.composables.LocalNavMotion
import com.axiel7.moelist.ui.composables.NavMotionKind
import com.axiel7.moelist.ui.composables.NavMotionState
import com.axiel7.moelist.ui.composables.cardGesturePopEnter
import com.axiel7.moelist.ui.composables.cardGesturePopExit
import com.axiel7.moelist.ui.composables.cardPopEnter
import com.axiel7.moelist.ui.composables.cardPopExit
import com.axiel7.moelist.ui.composables.cardPushEnter
import com.axiel7.moelist.ui.composables.cardPushExit
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.base.BottomDestination
import com.axiel7.moelist.ui.base.navigation.NavActionManager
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
import com.axiel7.moelist.ui.profile.ProfileView
import com.axiel7.moelist.ui.ranking.MediaRankingView
import com.axiel7.moelist.ui.recommendations.RecommendationsView
import com.axiel7.moelist.ui.season.SeasonChartView
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.userlist.UserMediaListWithTabsView
import kotlin.reflect.typeOf

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MainNavigation(
    navController: NavHostController,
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
    // Opens the Account sheet (tapping the avatar on Home)
    onAccountClick: () -> Unit = {},
    // Media id and type from a link, widget or notification that still has to be opened
    pendingDetails: Pair<Int, String>? = null,
    onDetailsOpened: () -> Unit = {},
) {
    // NavHost transition lambdas aren't @Composable, so read the theme's motion specs here.
    // These are for the crossfades; the card motion has its own timing (see NavMotion.kt).
    val screenFade = Motion.effects<Float>()
    val tabFade = Motion.fastEffects<Float>()
    val navMotion = remember { NavMotionState() }

    // Shared element (hero) transitions, e.g. a poster flying from a list into details.
    // Destinations that take part provide their animation scope via ProvideNavAnimatedScope.
    SharedTransitionLayout {
        CompositionLocalProvider(
            LocalSharedTransitionScope provides this,
            LocalNavMotion provides navMotion,
        ) {
            NavHost(
                navController = navController,
                // Home is always the base of the stack, so back always ends on Home and only Home
                // closes the app. The last used tab is opened on top of it (see below).
                startDestination = BottomDestination.Home.route,
                // A page sliding out must not draw over the navigation rail
                modifier = modifier.clipToBounds(),
                // Stacked cards for every screen (see NavMotion.kt). Switching tabs and the
                // full-screen poster viewer crossfade instead, in both directions; on back the
                // screen underneath stays opaque.
                enterTransition = {
                    if (isFadeTransition()) {
                        navMotion.kind = NavMotionKind.Fade
                        fadeIn(animationSpec = tabFade)
                    } else {
                        navMotion.kind = NavMotionKind.Push
                        cardPushEnter()
                    }
                },
                exitTransition = {
                    if (isFadeTransition()) ExitTransition.KeepUntilTransitionsFinished
                    else cardPushExit()
                },
                popEnterTransition = {
                    if (isFadeTransition()) {
                        navMotion.kind = NavMotionKind.Fade
                        EnterTransition.None
                    } else {
                        navMotion.kind = NavMotionKind.Pop
                        cardPopEnter()
                    }
                },
                popExitTransition = {
                    if (isFadeTransition()) fadeOut(animationSpec = screenFade)
                    else cardPopExit()
                },
                predictivePopEnterTransition = {
                    if (isFadeTransition()) {
                        navMotion.kind = NavMotionKind.Fade
                        EnterTransition.None
                    } else {
                        navMotion.kind = NavMotionKind.Pop
                        cardGesturePopEnter()
                    }
                },
                predictivePopExitTransition = { swipeEdge ->
                    if (isFadeTransition()) fadeOut(animationSpec = screenFade)
                    else cardGesturePopExit(swipeEdge)
                },
            ) {
                composable<Route.Tab.Home> {
                    ProvideNavAnimatedScope {
                        HomeView(
                            isLoggedIn = isLoggedIn,
                            isCompactScreen = isCompactScreen,
                            navActionManager = navActionManager,
                            padding = padding,
                            searchActive = searchActive,
                            onSearchActiveChange = onSearchActiveChange,
                            profilePicture = profilePicture,
                            onAccountClick = onAccountClick,
                        )
                    }
                }

                composable<Route.Tab.Anime> {
                    ProvideNavAnimatedScope {
                        if (!isLoggedIn) {
                            // Guest: say what signing in unlocks here
                            LoginView(
                                title = stringResource(R.string.guest_anime_title),
                                subtitle = stringResource(R.string.guest_anime_desc),
                                icon = Icons.Filled.Tv,
                            )
                        } else {
                            UserMediaListWithTabsView(
                                mediaType = MediaType.ANIME,
                                isCompactScreen = isCompactScreen,
                                navActionManager = navActionManager,
                                padding = padding.forListTab(isCompactScreen, barOnAllScreens),
                                useListTabs = useListTabs,
                                onSortClickTrigger = onSortClickTrigger
                            )
                        }
                    }
                }

                composable<Route.Tab.Manga> {
                    ProvideNavAnimatedScope {
                        if (!isLoggedIn) {
                            LoginView(
                                title = stringResource(R.string.guest_manga_title),
                                subtitle = stringResource(R.string.guest_manga_desc),
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                            )
                        } else {
                            UserMediaListWithTabsView(
                                mediaType = MediaType.MANGA,
                                isCompactScreen = isCompactScreen,
                                navActionManager = navActionManager,
                                padding = padding.forListTab(isCompactScreen, barOnAllScreens),
                                useListTabs = useListTabs,
                                onSortClickTrigger = onSortClickTrigger
                            )
                        }
                    }
                }

                composable<Route.MediaRanking>(
                    typeMap = mapOf(typeOf<MediaType>() to MediaType.navType)
                ) {
                    ProvideNavAnimatedScope {
                        val args = it.toRoute<Route.MediaRanking>()

                        MediaRankingView(
                            mediaType = args.mediaType,
                            isCompactScreen = isCompactScreen,
                            navActionManager = navActionManager,
                        )
                    }
                }

                composable<Route.Recommendations>(
                    typeMap = mapOf(typeOf<MediaType>() to MediaType.navType)
                ) {
                    ProvideNavAnimatedScope {
                        val args = it.toRoute<Route.Recommendations>()
                        RecommendationsView(
                            mediaType = args.mediaType,
                            isLoggedIn = isLoggedIn,
                            navActionManager = navActionManager,
                        )
                    }
                }

                composable<Route.Calendar> {
                    ProvideNavAnimatedScope {
                        CalendarView(
                            navActionManager = navActionManager
                        )
                    }
                }

                composable<Route.SeasonChart> {
                    ProvideNavAnimatedScope {
                        SeasonChartView(
                            navActionManager = navActionManager
                        )
                    }
                }

                composable<Route.Settings> {
                    ProvideNavAnimatedScope {
                        SettingsView(
                            navActionManager = navActionManager
                        )
                    }
                }

                composable<Route.Appearance> {
                    ProvideNavAnimatedScope {
                        AppearanceView(
                            navActionManager = navActionManager
                        )
                    }
                }

                composable<Route.NavigationSettings> {
                    ProvideNavAnimatedScope {
                        NavigationSettingsView(
                            navActionManager = navActionManager
                        )
                    }
                }

                composable<Route.ContentSettings> {
                    ProvideNavAnimatedScope {
                        ContentSettingsView(
                            navActionManager = navActionManager
                        )
                    }
                }

                composable<Route.Notifications> {
                    ProvideNavAnimatedScope {
                        NotificationsView(
                            navActionManager = navActionManager
                        )
                    }
                }

                composable<Route.About> {
                    ProvideNavAnimatedScope {
                        AboutView(
                            navActionManager = navActionManager,
                        )
                    }
                }

                composable<Route.Credits> {
                    ProvideNavAnimatedScope {
                        CreditsView(
                            navActionManager = navActionManager
                        )
                    }
                }

                composable<Route.MediaDetails>(
                    typeMap = mapOf(typeOf<MediaType>() to MediaType.navType)
                ) {
                    ProvideNavAnimatedScope {
                        val args = it.toRoute<Route.MediaDetails>()
                        MediaDetailsView(
                            mediaType = args.mediaType,
                            mediaId = args.mediaId,
                            isLoggedIn = isLoggedIn,
                            navActionManager = navActionManager,
                            // The poster tapped on the previous screen (shared poster transition)
                            initialPosterUrl = args.posterUrl,
                            initialPosterKey = args.posterKey,
                        )
                    }
                }

                composable<Route.UserList>(
                    typeMap = mapOf(
                        typeOf<MediaType>() to MediaType.navType,
                        typeOf<ListStatus?>() to ListStatus.navType
                    )
                ) {
                    ProvideNavAnimatedScope {
                        val args = it.toRoute<Route.UserList>()
                        UserMediaListWithTabsView(
                            mediaType = args.mediaType,
                            isCompactScreen = isCompactScreen,
                            navActionManager = navActionManager,
                            // With a pinned bar the NavHost is already padded above it
                            padding = padding.withBottom(
                                if (barOnAllScreens) 0.dp
                                else WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                            ),
                            useListTabs = useListTabs,
                            onSortClickTrigger = onSortClickTrigger,
                            initialStatus = args.status,
                        )
                    }
                }

                composable<Route.FullPoster> {
                    val args = it.toRoute<Route.FullPoster>()

                    FullPosterView(
                        pictures = args.pictures,
                        navActionManager = navActionManager
                    )
                }

                composable<Route.Profile> {
                    ProvideNavAnimatedScope {
                        if (!isLoggedIn) {
                            DefaultScaffoldWithTopAppBar(
                                title = stringResource(R.string.title_profile),
                                navigateBack = { navController.popBackStack() }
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
        }
    }//:NavHost

    // The two effects below must stay after NavHost, which sets the navigation graph, and in
    // this order.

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
        val stillOnHome = navController.currentBackStackEntry?.destination
            ?.hasRoute<Route.Tab.Home>() == true
        if (lastTab != null && lastTab != BottomDestination.Home && stillOnHome) {
            navController.navigate(lastTab.route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
}

/** Tab switches and the full-screen poster viewer crossfade; everything else stacks like cards. */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.isFadeTransition(): Boolean {
    val from = initialState.destination
    val to = targetState.destination
    return (from.isTab() && to.isTab()) ||
        from.hasRoute<Route.FullPoster>() || to.hasRoute<Route.FullPoster>()
}

private fun NavDestination.isTab(): Boolean =
    hasRoute<Route.Tab.Home>() || hasRoute<Route.Tab.Anime>() ||
        hasRoute<Route.Tab.Manga>()

/**
 * Bottom space of the Anime / Manga tabs: none when the pinned bar already pads the NavHost,
 * the system navigation bar beside the tablet rail (nothing else applies it there), and the
 * bottom bar's height otherwise.
 */
@Composable
private fun PaddingValues.forListTab(
    isCompactScreen: Boolean,
    barOnAllScreens: Boolean,
): PaddingValues = withBottom(
    when {
        barOnAllScreens -> 0.dp
        !isCompactScreen -> WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        else -> calculateBottomPadding()
    }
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
