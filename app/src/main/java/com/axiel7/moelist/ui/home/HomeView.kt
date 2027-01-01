package com.axiel7.moelist.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import coil3.compose.AsyncImage
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.recommendation.ForYouResult
import com.axiel7.moelist.data.model.recommendation.RecommendedMedia
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.EmptyState
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.LargeActionButton
import com.axiel7.moelist.ui.composables.PosterSection
import com.axiel7.moelist.ui.composables.SectionHeader
import com.axiel7.moelist.ui.composables.ShapedIcon
import com.axiel7.moelist.ui.composables.YumeListPullToRefreshBox
import com.axiel7.moelist.ui.composables.isSessionExpiredMessage
import com.axiel7.moelist.ui.composables.media.MEDIA_ITEM_VERTICAL_HEIGHT
import com.axiel7.moelist.ui.composables.media.MediaItemVertical
import com.axiel7.moelist.ui.composables.media.MediaItemVerticalPlaceholder
import com.axiel7.moelist.ui.composables.media.MediaRowPosterWidth
import com.axiel7.moelist.ui.composables.posterSharedKey
import com.axiel7.moelist.ui.composables.rememberLoadErrorState
import com.axiel7.moelist.ui.home.composables.TodayCarousel
import com.axiel7.moelist.ui.icons.rounded.AutoAwesome
import com.axiel7.moelist.ui.icons.rounded.Person
import com.axiel7.moelist.ui.login.SignInSheet
import com.axiel7.moelist.ui.recommendations.composables.RECOMMENDATION_ROW_HEIGHT
import com.axiel7.moelist.ui.recommendations.composables.RecommendationActionSnackbar
import com.axiel7.moelist.ui.recommendations.composables.RecommendationPosterCard
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.ArrowBack
import com.axiel7.moelist.ui.icons.automirrored.rounded.MenuBook
import com.axiel7.moelist.ui.icons.automirrored.rounded.TrendingUp
import com.axiel7.moelist.ui.icons.outlined.CloudOff
import com.axiel7.moelist.ui.icons.outlined.EventBusy
import com.axiel7.moelist.ui.icons.outlined.LockReset
import com.axiel7.moelist.ui.icons.rounded.CalendarMonth
import com.axiel7.moelist.ui.icons.rounded.Close
import com.axiel7.moelist.ui.icons.rounded.Search
import com.axiel7.moelist.ui.search.SearchViewContent
import com.axiel7.moelist.ui.search.SearchViewModel
import com.axiel7.moelist.ui.theme.ConnectedGap
import com.axiel7.moelist.ui.theme.ContentMaxWidth
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.ShapeExtraLargeIncreased
import com.axiel7.moelist.ui.theme.ShapeMedium
import com.axiel7.moelist.ui.theme.Spacing20
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing2
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.connectedGridShape
import com.axiel7.moelist.utils.SeasonCalendar
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

// Today section states
private val SectionStateHeight = 140.dp

// Shortcut tiles
private val TileMinHeight = 88.dp
private val TileIconContainerSize = 48.dp
/** From this width the four shortcut tiles fit in one row. */
private val FourTileMinWidth = 720.dp

private val AvatarSize = 52.dp
private val LoginIconSize = 64.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeView(
    isLoggedIn: Boolean,
    isCompactScreen: Boolean,
    navActionManager: NavActionManager,
    padding: PaddingValues,
    searchActive: Boolean,
    onSearchActiveChange: (Boolean) -> Unit,
    profilePicture: String?,
    updateAvailable: Boolean,
    onAccountClick: () -> Unit,
) {
    val viewModel: HomeViewModel = koinViewModel()
    // Coming back to the app on a new day (e.g. left open overnight) rebuilds the Today row
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshTodayIfDayChanged()
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // The search ViewModel is NOT created here: it lives in HomeSearchResults, which only exists
    // while search is expanded, so opening Home doesn't start the search pipeline. A search typed
    // before the results were composed is kept in pendingSearch and run as soon as they are.
    //
    // Material 3's SearchBarState + TextFieldState API (the old query/expanded SearchBar is
    // deprecated). The results are shown inline in Home rather than in the library's
    // full-screen dialog (ExpandedFullScreenSearchBar): a dialog would stay on top while a
    // result's details screen opens, and would break the poster shared-element transition.
    val searchBarState = rememberSearchBarState()
    val textFieldState = rememberTextFieldState()
    val expanded = searchBarState.targetValue == SearchBarValue.Expanded
    val scope = rememberCoroutineScope()

    // The query whose results are on screen; typing anything else shows the history again
    var committedQuery by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingSearch by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingSaveHistory by rememberSaveable { mutableStateOf(false) }

    val keyboardController = LocalSoftwareKeyboardController.current

    fun collapse() {
        keyboardController?.hide()
        scope.launch { searchBarState.animateToCollapsed() }
    }

    // Report the state up (MainActivity hides the bottom bar while searching), and follow it
    // if the parent closes search
    LaunchedEffect(expanded) { onSearchActiveChange(expanded) }
    LaunchedEffect(searchActive) {
        if (!searchActive && searchBarState.targetValue == SearchBarValue.Expanded) {
            searchBarState.animateToCollapsed()
        }
    }

    BackHandler(enabled = expanded) { collapse() }

    // A closed search starts blank next time, however it was closed. Waits for the collapse to
    // finish; opening a result's details doesn't close search, so the text survives that.
    val fullyCollapsed = !expanded && searchBarState.currentValue == SearchBarValue.Collapsed
    LaunchedEffect(fullyCollapsed) {
        if (fullyCollapsed) {
            textFieldState.clearText()
            committedQuery = null
        }
    }

    val barColor = animateColorAsState(
        targetValue = if (expanded) MaterialTheme.colorScheme.surfaceContainerHighest
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = Motion.fastEffects(),
        label = "searchBarColor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            // Own opaque page colour, the same as the list tabs: tab switches crossfade content
            // only, and nothing changes colour when the old tab is removed at the end
            .background(MaterialTheme.colorScheme.surface)
            // No bottom: the content scrolls under the navigation bar
            .padding(
                start = padding.calculateStartPadding(LocalLayoutDirection.current),
                top = padding.calculateTopPadding(),
                end = padding.calculateEndPadding(LocalLayoutDirection.current),
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = ScreenPadding, vertical = Spacing8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val barShape = MaterialTheme.shapes.extraLarge
            Surface(
                shape = barShape,
                // Painted in drawBehind, so the colour animation only redraws the field
                color = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .drawBehind {
                        val outline = barShape.createOutline(size, layoutDirection, this)
                        drawOutline(outline, color = barColor.value)
                    },
            ) {
                SearchBarDefaults.InputField(
                    textFieldState = textFieldState,
                    searchBarState = searchBarState,
                    onSearch = {
                        if (it.isNotBlank()) {
                            pendingSearch = it
                            pendingSaveHistory = true
                            committedQuery = it
                        }
                        keyboardController?.hide()
                    },
                    placeholder = { Text(text = stringResource(R.string.search)) },
                    leadingIcon = {
                        if (expanded) {
                            FilledTonalIconButton(
                                onClick = { collapse() },
                                shapes = IconButtonDefaults.shapes(),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.back),
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null
                            )
                        }
                    },
                    trailingIcon = {
                        if (expanded && textFieldState.text.isNotEmpty()) {
                            IconButton(onClick = { textFieldState.clearText() }, shapes = IconButtonDefaults.shapes(),) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.clear),
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Package-qualified: the plain (non-scoped) overload, so the outer Column's
            // ColumnScope.AnimatedVisibility isn't picked up by the implicit receiver
            androidx.compose.animation.AnimatedVisibility(
                visible = !expanded,
                // The width animates too, so the search field grows as the avatar leaves. The gap
                // before the avatar is its own padding, so it collapses with it
                enter = fadeIn(Motion.fastEffects()) + scaleIn(Motion.fastSpatial()) +
                    expandHorizontally(Motion.fastSpatial()),
                exit = fadeOut(Motion.fastEffects()) + scaleOut(Motion.fastSpatial()) +
                    shrinkHorizontally(Motion.fastSpatial()),
            ) {
                val avatarDescription = stringResource(
                    if (updateAvailable) R.string.account_update_available else R.string.account
                )
                BadgedBox(
                    badge = {
                        if (updateAvailable) {
                            Badge(
                                // Onto the edge of the avatar's shape
                                modifier = Modifier.offset(x = -Spacing4, y = Spacing4),
                                containerColor = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    modifier = Modifier.padding(start = Spacing12),
                ) {
                    IconButton(
                        onClick = onAccountClick,
                        shapes = IconButtonDefaults.shapes(),
                        modifier = Modifier.size(AvatarSize),
                    ) {
                        if (isLoggedIn && profilePicture != null) {
                            AsyncImage(
                                model = profilePicture,
                                contentDescription = avatarDescription,
                                placeholder = painterResource(R.drawable.ic_round_account_circle_24),
                                error = painterResource(R.drawable.ic_round_account_circle_24),
                                contentScale = ContentScale.Crop,
                                // The same shape as the avatar on the profile
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(MaterialShapes.Cookie12Sided.toShape())
                            )
                        } else {
                            ShapedIcon(
                                icon = Icons.Rounded.Person,
                                shape = MaterialShapes.Cookie12Sided,
                                size = AvatarSize,
                                modifier = Modifier.semantics {
                                    contentDescription = avatarDescription
                                },
                            )
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            // Home stays composed underneath, so its scroll position and data survive a search
            HomeViewContent(
                uiState = uiState,
                event = viewModel,
                isLoggedIn = isLoggedIn,
                isCompactScreen = isCompactScreen,
                navActionManager = navActionManager,
                bottomBarPadding = padding.calculateBottomPadding(),
            )

            androidx.compose.animation.AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(Motion.effects()),
                exit = fadeOut(Motion.fastEffects()),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Read here, so typing doesn't recompose the whole of Home
                    val query = textFieldState.text.toString()
                    HomeSearchResults(
                        query = query,
                        isCompactScreen = isCompactScreen,
                        navActionManager = navActionManager,
                        showHistory = query.isEmpty() || committedQuery != query,
                        pendingSearch = pendingSearch,
                        pendingSaveHistory = pendingSaveHistory,
                        onPendingSearchHandled = {
                            pendingSearch = null
                            pendingSaveHistory = false
                        },
                        onHistoryItemClick = {
                            textFieldState.setTextAndPlaceCursorAtEnd(it)
                            // History items are already saved, so only search
                            pendingSearch = it
                            pendingSaveHistory = false
                            committedQuery = it
                            keyboardController?.hide()
                        }
                    )
                }
            }
        }
    }
}

/**
 * Search results inside the expanded search bar. Owns the search ViewModel, so it's only
 * created when search is first opened (the search bar composes its content only while expanded).
 */
@Composable
private fun HomeSearchResults(
    query: String,
    isCompactScreen: Boolean,
    navActionManager: NavActionManager,
    showHistory: Boolean,
    pendingSearch: String?,
    pendingSaveHistory: Boolean,
    onPendingSearchHandled: () -> Unit,
    onHistoryItemClick: (String) -> Unit,
) {
    val searchViewModel: SearchViewModel = koinViewModel()
    val searchUiState by searchViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(pendingSearch) {
        val pending = pendingSearch ?: return@LaunchedEffect
        searchViewModel.search(pending)
        if (pendingSaveHistory) searchViewModel.onSaveSearchHistory(pending)
        onPendingSearchHandled()
    }

    // The navigation bar is hidden while searching: only clear the system one
    val systemBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    SearchViewContent(
        uiState = searchUiState,
        contentPadding = PaddingValues(bottom = systemBarPadding),
        event = searchViewModel,
        query = query,
        isCompactScreen = isCompactScreen,
        navActionManager = navActionManager,
        showHistory = showHistory,
        onHistoryItemClick = onHistoryItemClick
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HomeViewContent(
    uiState: HomeUiState,
    event: HomeEvent?,
    isLoggedIn: Boolean,
    isCompactScreen: Boolean,
    navActionManager: NavActionManager,
    bottomBarPadding: Dp,
) {
    val seasonalListState = rememberLazyListState()

    // A section that couldn't load shows its own error (todayError / seasonError). What's left
    // in message is a failed reload of something already on screen: always a snackbar.
    rememberLoadErrorState(
        message = uiState.message,
        hasContent = true,
        onMessageConsumed = { event?.onMessageDisplayed() },
    )

    // Here rather than in the For You item, so scrolling it away keeps the snackbar and its Undo
    RecommendationActionSnackbar(
        result = uiState.recommendationAction,
        onShown = { event?.onRecommendationActionShown() },
        onUndoHide = { event?.undoHideRecommendation(it) },
        onUndoAdd = { event?.undoAddRecommendationToPlan(it) },
    )

    // Guest mode: adding needs an account, so ask to sign in instead of failing
    var showSignInSheet by remember { mutableStateOf(false) }
    if (showSignInSheet) {
        SignInSheet(onDismiss = { showSignInSheet = false })
    }

    // Home is rebuilt every time you come back to it: only load when nothing is loaded yet
    // (or the login state changed), so coming back doesn't flash the skeletons again
    LaunchedEffect(isLoggedIn) {
        event?.loadIfNeeded(isLoggedIn)
    }

    // Read here: Motion specs need a composable scope, AnimatedContent's transitionSpec isn't one
    val todayFadeSpec = Motion.effects<Float>()
    val todaySizeSpec = Motion.spatial<IntSize>()

    // Uses the app's own season artwork (same icons as the season chart), picked from the
    // current anime season, so the tile updates automatically every season
    val seasonalIcon = ImageVector.vectorResource(SeasonCalendar.currentSeason.icon)

    val seasonRowHeight = mediaRowHeight()

    // Phones scroll clear of the navigation bar. Beside the rail there is none, so the
    // list clears the system navigation bar
    val bottomInset = if (isCompactScreen) bottomBarPadding
    else WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    YumeListPullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = { event?.refresh(isLoggedIn) },
        modifier = Modifier.fillMaxSize(),
    ) {
        // Lazy root: sections are composed as they scroll into view (the old Column +
        // verticalScroll built everything up front)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = Spacing16 + bottomInset),
        ) {
            item(key = "title", contentType = "title") {
                Text(
                    text = stringResource(R.string.discover),
                    style = MaterialTheme.typography.headlineLargeEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(
                            start = ScreenPadding,
                            end = ScreenPadding,
                            top = Spacing8,
                            bottom = Spacing16,
                        )
                        .semantics { heading() }
                )
            }

            item(key = "shortcuts", contentType = "shortcuts") {
                val animeRankingTile: @Composable (Modifier, Shape) -> Unit = { modifier, shape ->
                    HomeNavTile(
                        title = stringResource(R.string.anime_ranking),
                        subtitle = stringResource(R.string.top_rated),
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        iconShape = MaterialShapes.Sunny,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        iconContainerColor = MaterialTheme.colorScheme.primary,
                        iconContentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = modifier,
                        shape = shape,
                        onClick = dropUnlessResumed {
                            navActionManager.toMediaRanking(MediaType.ANIME)
                        }
                    )
                }
                val seasonTile: @Composable (Modifier, Shape) -> Unit = { modifier, shape ->
                    HomeNavTile(
                        title = stringResource(R.string.seasonal_chart),
                        subtitle = SeasonCalendar.currentStartSeason.seasonYearText(),
                        icon = seasonalIcon,
                        iconShape = MaterialShapes.Flower,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        iconContainerColor = MaterialTheme.colorScheme.tertiary,
                        iconContentColor = MaterialTheme.colorScheme.onTertiary,
                        modifier = modifier,
                        shape = shape,
                        onClick = dropUnlessResumed {
                            navActionManager.toSeasonChart()
                        }
                    )
                }
                val calendarTile: @Composable (Modifier, Shape) -> Unit = { modifier, shape ->
                    HomeNavTile(
                        title = stringResource(R.string.calendar),
                        subtitle = stringResource(R.string.weekly_schedule),
                        icon = Icons.Rounded.CalendarMonth,
                        iconShape = MaterialShapes.Cookie4Sided,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = modifier,
                        shape = shape,
                        onClick = dropUnlessResumed {
                            navActionManager.toCalendar()
                        }
                    )
                }
                val mangaRankingTile: @Composable (Modifier, Shape) -> Unit = { modifier, shape ->
                    HomeNavTile(
                        title = stringResource(R.string.manga_ranking),
                        subtitle = stringResource(R.string.top_manga),
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        iconShape = MaterialShapes.Clover4Leaf,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = modifier,
                        shape = shape,
                        onClick = dropUnlessResumed {
                            navActionManager.toMediaRanking(MediaType.MANGA)
                        }
                    )
                }

                BoxWithConstraints(modifier = Modifier.padding(horizontal = ScreenPadding)) {
                    if (maxWidth >= FourTileMinWidth) {
                        HomeNavTileRow(
                            tiles = listOf(animeRankingTile, seasonTile, calendarTile, mangaRankingTile),
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(ConnectedGap)) {
                            HomeNavTileRow(
                                tiles = listOf(animeRankingTile, seasonTile),
                                row = 0,
                                rowCount = 2,
                            )
                            HomeNavTileRow(
                                tiles = listOf(calendarTile, mangaRankingTile),
                                row = 1,
                                rowCount = 2,
                            )
                        }
                    }
                }
            }

            item(key = "todayHeader", contentType = "header") {
                HomeSectionHeader(
                    title = stringResource(R.string.today),
                    onSeeAll = dropUnlessResumed { navActionManager.toCalendar() },
                )
            }

            item(key = "today", contentType = "today") {
                val todayState = when {
                    !isLoggedIn -> TodaySectionState.LOGIN
                    uiState.todayError != null && !uiState.isLoadingToday -> TodaySectionState.ERROR
                    uiState.todayAnimes.isNotEmpty() -> TodaySectionState.CONTENT
                    // Skeleton only before the first successful load; a reload keeps what's shown
                    uiState.isLoadingToday && !uiState.todayLoaded -> TodaySectionState.LOADING
                    else -> TodaySectionState.EMPTY
                }
                // The states have different heights (carousel 280dp, empty / error 140dp), so the
                // switch fades and resizes smoothly instead of snapping and jumping the list below
                AnimatedContent(
                    targetState = todayState,
                    transitionSpec = {
                        (fadeIn(todayFadeSpec) togetherWith fadeOut(todayFadeSpec))
                            .using(SizeTransform(clip = false) { _, _ -> todaySizeSpec })
                    },
                    label = "todaySection",
                ) { state ->
                    when (state) {
                        TodaySectionState.LOGIN -> LoginPrompt(
                            onClick = dropUnlessResumed { navActionManager.toLogin() },
                            modifier = Modifier
                                .cappedWidth()
                                .padding(horizontal = ScreenPadding)
                        )

                        TodaySectionState.ERROR -> SectionError(
                            message = uiState.todayError,
                            height = SectionStateHeight,
                            onRetry = { event?.initRequestChain(isLoggedIn) },
                            onSignIn = { navActionManager.toLogin() },
                        )

                        TodaySectionState.EMPTY -> EmptyState(
                            modifier = Modifier
                                .cappedWidth()
                                .heightIn(min = SectionStateHeight),
                            icon = Icons.Outlined.EventBusy,
                            title = stringResource(R.string.nothing_airing_today),
                            description = stringResource(R.string.nothing_airing_today_desc),
                            actionLabel = stringResource(R.string.calendar),
                            onAction = dropUnlessResumed { navActionManager.toCalendar() },
                            compact = true,
                        )

                        TodaySectionState.LOADING,
                        TodaySectionState.CONTENT -> TodayCarousel(
                            items = if (state == TodaySectionState.CONTENT) uiState.todayAnimes
                            else emptyList(),
                            isLoading = state == TodaySectionState.LOADING,
                            hideScore = uiState.hideScore,
                            posterKey = { posterSharedKey(PosterSection.HOME_TODAY, MediaType.ANIME, it.node.id) },
                            onClick = { item, posterKey ->
                                navActionManager.toMediaDetails(
                                    MediaType.ANIME,
                                    item.node.id,
                                    posterUrl = item.node.mainPicture?.large ?: item.node.mainPicture?.medium,
                                    posterKey = posterKey,
                                    title = item.node.userPreferredTitle(),
                                    secondaryTitle = item.node.secondaryTitle(),
                                )
                            },
                        )
                    }
                }
            }

            item(key = "seasonHeader", contentType = "header") {
                HomeSectionHeader(
                    title = stringResource(R.string.this_season),
                    onSeeAll = dropUnlessResumed { navActionManager.toSeasonChart() },
                )
            }

            item(key = "season", contentType = "season") {
                when {
                    uiState.seasonError != null && !uiState.isLoadingSeason ->
                        SectionError(
                            message = uiState.seasonError,
                            height = seasonRowHeight,
                            onRetry = { event?.initRequestChain(isLoggedIn) },
                            onSignIn = { navActionManager.toLogin() },
                        )

                    uiState.seasonalAnimes.isEmpty() &&
                        (uiState.seasonLoaded || !uiState.isLoadingSeason) -> EmptyState(
                        modifier = Modifier
                            .cappedWidth()
                            .heightIn(min = seasonRowHeight),
                        icon = Icons.Outlined.EventBusy,
                        title = stringResource(R.string.no_anime_this_season),
                        description = stringResource(R.string.no_anime_this_season_desc),
                        actionLabel = stringResource(R.string.seasonal_chart),
                        onAction = dropUnlessResumed { navActionManager.toSeasonChart() },
                        compact = true,
                    )

                    else -> HomeMediaRow(
                        height = seasonRowHeight,
                        state = seasonalListState,
                    ) {
                        items(
                            items = uiState.seasonalAnimes,
                            key = { it.node.id },
                            contentType = { "media" }
                        ) {
                            val score = it.node.mean
                            val posterKey = posterSharedKey(PosterSection.HOME_SEASON, MediaType.ANIME, it.node.id)
                            val posterUrl = it.node.mainPicture?.large ?: it.node.mainPicture?.medium
                            MediaItemVertical(
                                imageUrl = posterUrl,
                                posterKey = posterKey,
                                title = it.node.userPreferredTitle(),
                                status = it.node.myListStatus?.status,
                                score = score.takeUnless { uiState.hideScore },
                                minLines = 2,
                                posterWidth = MediaRowPosterWidth,
                                onClick = dropUnlessResumed {
                                    navActionManager.toMediaDetails(
                                        MediaType.ANIME,
                                        it.node.id,
                                        posterUrl = posterUrl,
                                        posterKey = posterKey,
                                        title = it.node.userPreferredTitle(),
                                        secondaryTitle = it.node.secondaryTitle(),
                                    )
                                }
                            )
                        }
                        // Placeholders only before the first successful load
                        if (uiState.isLoadingSeason && !uiState.seasonLoaded) {
                            mediaPlaceholders()
                        }
                    }
                }
            }

            if (uiState.showForYou) {
                item(key = "forYouHeader", contentType = "header") {
                    val kind = uiState.forYou?.kind
                        ?: if (isLoggedIn) ForYouResult.Kind.PERSONAL else ForYouResult.Kind.POPULAR
                    HomeSectionHeader(
                        title = stringResource(
                            when (kind) {
                                ForYouResult.Kind.PERSONAL -> R.string.for_you
                                ForYouResult.Kind.STARTER -> R.string.suggested_for_you
                                ForYouResult.Kind.POPULAR -> R.string.popular_right_now
                            }
                        ),
                        onSeeAll = dropUnlessResumed { navActionManager.toRecommendations(MediaType.ANIME) },
                    )
                }

                item(key = "forYou", contentType = "forYou") {
                    ForYouSection(
                        uiState = uiState,
                        event = event,
                        isLoggedIn = isLoggedIn,
                        onAddToPlan = { item ->
                            if (isLoggedIn) event?.addRecommendationToPlan(item)
                            else showSignInSheet = true
                        },
                        navActionManager = navActionManager,
                    )
                }
            }
        }
    }
}

/** A section that couldn't load: retry, or sign in again once the session has expired. */
@Composable
private fun SectionError(
    message: String?,
    height: Dp,
    onRetry: () -> Unit,
    onSignIn: () -> Unit,
    title: String = stringResource(R.string.something_went_wrong),
) {
    val sessionExpired = isSessionExpiredMessage(message)
    ErrorState(
        modifier = Modifier
            .cappedWidth()
            .heightIn(min = height),
        icon = if (sessionExpired) Icons.Outlined.LockReset else Icons.Outlined.CloudOff,
        title = title,
        message = message,
        actionLabel = if (sessionExpired) stringResource(R.string.sign_in_again)
        else stringResource(R.string.retry),
        onAction = if (sessionExpired) onSignIn else onRetry,
        compact = true,
    )
}

/**
 * Home's For You row: picks from the user's list, each with its "Because you liked …" reason.
 * Logged out (or nothing to build from yet) it shows popular titles, with a line saying why.
 * Long press a poster for Add to Plan to Watch / Not interested.
 */
@Composable
private fun ForYouSection(
    uiState: HomeUiState,
    event: HomeEvent?,
    isLoggedIn: Boolean,
    onAddToPlan: (RecommendedMedia) -> Unit,
    navActionManager: NavActionManager,
) {
    val forYouListState = rememberLazyListState()
    val result = uiState.forYou
    val picks = result?.items.orEmpty()
    // One height for every state, so the section doesn't jump when the picks arrive
    val rowHeight = mediaRowHeight(withReason = true)

    Column {
        if (result != null && !result.isPersonal && picks.isNotEmpty()) {
            if (result.kind == ForYouResult.Kind.POPULAR) {
                FilledTonalButton(
                    onClick = dropUnlessResumed { navActionManager.toLogin() },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.padding(
                        start = ScreenPadding,
                        end = ScreenPadding,
                        bottom = Spacing8,
                    ),
                ) {
                    Text(text = stringResource(R.string.for_you_login_hint))
                }
            } else {
                Text(
                    text = stringResource(R.string.for_you_starter_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(
                        start = ScreenPadding,
                        end = ScreenPadding,
                        bottom = Spacing8,
                    )
                )
            }
        }

        when {
            picks.isNotEmpty() -> HomeMediaRow(
                height = rowHeight,
                state = forYouListState,
            ) {
                items(
                    items = picks,
                    key = { it.id },
                    contentType = { "media" }
                ) { item ->
                    val posterKey = posterSharedKey(PosterSection.HOME_FOR_YOU, item.mediaType, item.id)
                    RecommendationPosterCard(
                        item = item,
                        posterKey = posterKey,
                        status = uiState.forYouStatuses[item.id],
                        hideScore = uiState.hideScore,
                        showReason = true,
                        onClick = dropUnlessResumed {
                            navActionManager.toMediaDetails(
                                item.mediaType,
                                item.id,
                                posterUrl = item.picture,
                                posterKey = posterKey,
                                title = item.userPreferredTitle(),
                                secondaryTitle = item.secondaryTitle(),
                            )
                        },
                        onAddToPlan = { onAddToPlan(item) },
                        onNotInterested = { event?.hideRecommendation(item) },
                    )
                }
            }

            uiState.forYouError != null && !uiState.isLoadingForYou -> SectionError(
                message = uiState.forYouError,
                height = rowHeight,
                title = stringResource(R.string.recommendations_error),
                onRetry = { event?.retryForYou(isLoggedIn) },
                onSignIn = { navActionManager.toLogin() },
            )

            uiState.forYouLoaded && !uiState.isLoadingForYou -> EmptyState(
                modifier = Modifier
                    .cappedWidth()
                    .heightIn(min = rowHeight),
                icon = Icons.Rounded.AutoAwesome,
                title = stringResource(R.string.no_recommendations),
                description = stringResource(R.string.no_recommendations_desc),
                actionLabel = stringResource(R.string.refresh),
                onAction = { event?.retryForYou(isLoggedIn) },
                compact = true,
            )

            // Loading (first time): poster placeholders
            else -> HomeMediaRow(
                height = rowHeight,
                userScrollEnabled = false,
            ) {
                mediaPlaceholders()
            }
        }
    }
}

/** A snapping row of poster cards, used by This Season and For You. */
@Composable
private fun HomeMediaRow(
    height: Dp,
    state: LazyListState = rememberLazyListState(),
    userScrollEnabled: Boolean = true,
    content: LazyListScope.() -> Unit,
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        state = state,
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        flingBehavior = rememberSnapFlingBehavior(lazyListState = state),
        horizontalArrangement = Arrangement.spacedBy(Spacing12),
        userScrollEnabled = userScrollEnabled,
        content = content,
    )
}

private fun LazyListScope.mediaPlaceholders() {
    items(5, contentType = { "placeholder" }) {
        MediaItemVerticalPlaceholder(posterWidth = MediaRowPosterWidth)
    }
}

/**
 * Height of a row of poster cards. It grows with the font size, so the two title lines (and the
 * recommendation reason) aren't clipped.
 */
@Composable
private fun mediaRowHeight(withReason: Boolean = false): Dp {
    val typography = MaterialTheme.typography
    val textHeight = with(LocalDensity.current) {
        val title = typography.labelLargeEmphasized.lineHeight.toDp() * 2
        if (withReason) title + typography.labelMedium.lineHeight.toDp() * 2 else title
    }
    val needed = RowPosterHeight + Spacing8 + Spacing2 + textHeight
    val usual = if (withReason) RECOMMENDATION_ROW_HEIGHT else MEDIA_ITEM_VERTICAL_HEIGHT
    return maxOf(needed, usual.dp)
}

/** The posters keep their 2:3 shape. */
private val RowPosterHeight = MediaRowPosterWidth * 1.5f

/** Full width up to [ContentMaxWidth], centred beyond that (cards on large screens). */
private fun Modifier.cappedWidth() = fillMaxWidth()
    .wrapContentWidth(Alignment.CenterHorizontally)
    .widthIn(max = ContentMaxWidth)
    .fillMaxWidth()

/**
 * Shortcut tiles side by side, all as tall as the tallest when a large font wraps text. The rows
 * form one connected block.
 */
@Composable
private fun HomeNavTileRow(
    tiles: List<@Composable (Modifier, Shape) -> Unit>,
    row: Int = 0,
    rowCount: Int = 1,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(ConnectedGap)
    ) {
        tiles.forEachIndexed { column, tile ->
            tile(
                Modifier.weight(1f),
                connectedGridShape(row = row, column = column, rows = rowCount, columns = tiles.size),
            )
        }
    }
}

/**
 * Shortcut tile. The icon sits in an M3 Expressive shape (sunny, flower, cookie, clover), each
 * tile with its own, and the tile's corners change while pressed (Expressive pressed shape).
 */
@Composable
private fun HomeNavTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconShape: RoundedPolygon,
    containerColor: Color,
    contentColor: Color,
    iconContainerColor: Color,
    iconContentColor: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    // A large font needs the whole width of the tile, so the icon goes over the text
    val isStacked = LocalDensity.current.fontScale > STACKED_TILE_FONT_SCALE
    val shapedIcon = @Composable {
        ShapedIcon(
            icon = icon,
            shape = iconShape,
            size = TileIconContainerSize,
            containerColor = iconContainerColor,
            contentColor = iconContentColor,
        )
    }

    ListItem(
        onClick = onClick,
        // Minimum, not fixed: two lines of text must not clip at large font sizes
        modifier = modifier
            .heightIn(min = TileMinHeight)
            .fillMaxHeight(),
        leadingContent = if (isStacked) null else shapedIcon,
        overlineContent = if (isStacked) shapedIcon else null,
        supportingContent = {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        verticalAlignment = Alignment.CenterVertically,
        shapes = ListItemDefaults.shapes(
            shape = shape,
            pressedShape = ShapeMedium,
        ),
        colors = ListItemDefaults.colors(
            containerColor = containerColor,
            contentColor = contentColor,
            supportingContentColor = contentColor.copy(alpha = TILE_SUBTITLE_ALPHA),
        ),
        contentPadding = PaddingValues(Spacing12),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmallEmphasized,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private const val TILE_SUBTITLE_ALPHA = 0.8f
private const val STACKED_TILE_FONT_SCALE = 1.3f

@Composable
private fun HomeSectionHeader(
    title: String,
    onSeeAll: () -> Unit,
) {
    // Screen readers hear which section each "See all" belongs to
    val seeAllDescription = stringResource(R.string.see_all_section, title)
    SectionHeader(
        title = title,
        // The button's 48dp touch target already adds space above and below what is visible
        contentPadding = PaddingValues(
            start = ScreenPadding,
            top = Spacing16,
            end = ScreenPadding,
            bottom = Spacing4,
        ),
        action = {
            FilledTonalButton(
                onClick = onSeeAll,
                shapes = ButtonDefaults.shapes(),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
                contentPadding = PaddingValues(horizontal = Spacing16),
            ) {
                Text(
                    text = stringResource(R.string.see_all),
                    modifier = Modifier.semantics { contentDescription = seeAllDescription },
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoginPrompt(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Not clickable itself: the Sign in button is the single target for this action, so screen
    // readers don't get two stops that do the same thing
    Card(
        modifier = modifier,
        shape = ShapeExtraLargeIncreased,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(Spacing20),
            verticalArrangement = Arrangement.spacedBy(Spacing16),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing16)
            ) {
                ShapedIcon(
                    icon = Icons.Rounded.Person,
                    shape = MaterialShapes.Cookie9Sided,
                    size = LoginIconSize,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
                Text(
                    text = stringResource(R.string.please_login_to_use_this_feature),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    modifier = Modifier.weight(1f),
                )
            }
            LargeActionButton(
                text = stringResource(R.string.sign_in),
                onClick = onClick,
            )
        }
    }
}

/** What the Today section shows. Each value is one AnimatedContent state. */
private enum class TodaySectionState { LOGIN, ERROR, LOADING, EMPTY, CONTENT }
