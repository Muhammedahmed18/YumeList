package com.axiel7.moelist.ui.season

import androidx.compose.foundation.layout.Row
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.ShapeMedium
import com.axiel7.moelist.ui.theme.ShapeSmall
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberFloatingToolbarState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.TonalBackButton
import com.axiel7.moelist.ui.composables.EmptyState
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.LoadingState
import com.axiel7.moelist.ui.composables.LocalSnackbarHostState
import com.axiel7.moelist.ui.composables.PosterSection
import com.axiel7.moelist.ui.composables.ProvideSnackbarOffset
import com.axiel7.moelist.ui.composables.SnackbarType
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_SMALL_WIDTH
import com.axiel7.moelist.ui.composables.media.MediaItemVertical
import com.axiel7.moelist.ui.composables.media.PosterStatusBadge
import com.axiel7.moelist.ui.composables.posterSharedKey
import com.axiel7.moelist.ui.composables.rememberLoadErrorState
import com.axiel7.moelist.ui.composables.showAppSnackbar
import com.axiel7.moelist.ui.editmedia.EditMediaSheet
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CloudOff
import com.axiel7.moelist.ui.icons.outlined.EventBusy
import com.axiel7.moelist.ui.icons.rounded.Add
import com.axiel7.moelist.ui.icons.rounded.ChevronLeft
import com.axiel7.moelist.ui.icons.rounded.ChevronRight
import com.axiel7.moelist.ui.icons.rounded.Tune
import com.axiel7.moelist.ui.login.SignInSheet
import com.axiel7.moelist.ui.season.composables.SeasonChartFilterSheet
import com.axiel7.moelist.ui.season.composables.SeasonChartFormatSheet
import com.axiel7.moelist.ui.season.composables.SeasonChartSeasonSheet
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Motion
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun SeasonChartView(
    isLoggedIn: Boolean,
    navActionManager: NavActionManager
) {
    val viewModel: SeasonChartViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SeasonChartViewContent(
        uiState = uiState,
        event = viewModel,
        isLoggedIn = isLoggedIn,
        navActionManager = navActionManager
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SeasonChartViewContent(
    uiState: SeasonChartUiState,
    event: SeasonChartEvent?,
    isLoggedIn: Boolean,
    navActionManager: NavActionManager?
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val sheetValues = remember { setOf(SheetValue.Hidden, SheetValue.Expanded) }
    val filterSheetState = rememberBottomSheetState(SheetValue.Hidden, sheetValues)
    var showFilterSheet by remember { mutableStateOf(false) }
    fun hideFilterSheet() {
        scope.launch { filterSheetState.hide() }.invokeOnCompletion { showFilterSheet = false }
    }

    var showFormatSheet by remember { mutableStateOf(false) }

    val seasonSheetState = rememberBottomSheetState(SheetValue.Hidden, sheetValues)
    var showSeasonSheet by remember { mutableStateOf(false) }
    fun hideSeasonSheet() {
        scope.launch { seasonSheetState.hide() }.invokeOnCompletion { showSeasonSheet = false }
    }

    // The id is saved rather than the item, so the sheet survives the activity being recreated
    var animeIdForEdit by rememberSaveable { mutableStateOf<Int?>(null) }
    val selectedAnimeForEdit = animeIdForEdit?.let { id ->
        uiState.animes.firstOrNull { it.node.id == id }
    }

    // Guest mode: adding or editing needs an account, so ask to sign in instead of failing
    var showSignInSheet by remember { mutableStateOf(false) }
    if (showSignInSheet) {
        SignInSheet(onDismiss = { showSignInSheet = false })
    }

    val filteredAnimes = uiState.filteredAnimes

    val bottomBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val toolbarState = rememberFloatingToolbarState()
    val toolbarScrollBehavior = FloatingToolbarDefaults.exitAlwaysScrollBehavior(
        exitDirection = FloatingToolbarExitDirection.Bottom,
        state = toolbarState,
    )

    if (showFilterSheet) {
        SeasonChartFilterSheet(
            uiState = uiState,
            event = event,
            onApply = {
                hideFilterSheet()
                event?.onApplyFilters()
            },
            onDismiss = { hideFilterSheet() },
            sheetState = filterSheetState,
        )
    }

    if (showFormatSheet) {
        SeasonChartFormatSheet(
            uiState = uiState,
            event = event,
            onDismiss = { showFormatSheet = false },
        )
    }

    if (showSeasonSheet) {
        SeasonChartSeasonSheet(
            current = uiState.season,
            onSelect = { season ->
                hideSeasonSheet()
                if (season != uiState.season) {
                    event?.setSeason(season = season.season, year = season.year)
                    event?.onApplyFilters()
                }
            },
            onDismiss = { hideSeasonSheet() },
            sheetState = seasonSheetState,
        )
    }

    selectedAnimeForEdit?.let { anime ->
        EditMediaSheet(
            mediaInfo = anime.node,
            myListStatus = event?.getMyListStatusOf(anime.node.id),
            onEdited = { _, _ -> animeIdForEdit = null },
            onDismissed = { animeIdForEdit = null }
        )
    }

    // Quick-add feedback through the app's shared snackbar (lifted above the floating toolbar
    // by ProvideSnackbarOffset below)
    val snackbarHostState = LocalSnackbarHostState.current
    val addedText = stringResource(R.string.added_to_plan_to_watch)
    val undoText = stringResource(R.string.undo)
    val addFailedText = stringResource(R.string.add_to_list_failed)
    LaunchedEffect(uiState.quickAddResult) {
        val result = uiState.quickAddResult ?: return@LaunchedEffect
        val title = uiState.animes.find { it.node.id == result.animeId }?.node?.userPreferredTitle()
        event?.onQuickAddResultShown()
        haptic.performHapticFeedback(
            if (result.success) HapticFeedbackType.Confirm else HapticFeedbackType.Reject
        )
        // Separate scope: clearing the result restarts this effect, which must not cancel the
        // snackbar that's showing
        scope.launch {
            if (result.success) {
                val action = snackbarHostState.showAppSnackbar(
                    message = addedText,
                    type = SnackbarType.SUCCESS,
                    highlight = title,
                    actionLabel = undoText,
                )
                if (action == SnackbarResult.ActionPerformed) {
                    event?.onUndoQuickAdd(result.animeId)
                }
            } else {
                snackbarHostState.showAppSnackbar(
                    message = result.errorMessage ?: addFailedText,
                    type = SnackbarType.ERROR,
                )
            }
        }
    }

    // Snackbars sit above the floating toolbar while it's shown, and drop down when it hides on
    // scroll. Keyed on shown/hidden only, so scrolling doesn't recompose every frame
    val toolbarHidden by remember {
        derivedStateOf {
            val limit = toolbarState.offsetLimit
            limit != 0f && toolbarState.offset / limit > 0.5f
        }
    }
    // Only the target: the snackbar host animates to it
    ProvideSnackbarOffset(bottom = if (toolbarHidden) 0.dp else SnackbarAboveToolbar)

    // Full-screen error stays until Retry (snackbar only when content is already showing)
    val loadError = rememberLoadErrorState(
        message = uiState.message,
        hasContent = uiState.animes.isNotEmpty(),
        onMessageConsumed = { event?.onMessageDisplayed() },
        onRetry = { event?.onApplyFilters() },
    )

    val topAppBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
        topBar = {
            MediumFlexibleTopAppBar(
                title = {
                    // The same lambda draws the large (expanded) and the small (collapsed) title
                    val typography = MaterialTheme.typography
                    val isExpandedTitle =
                        LocalTextStyle.current.fontSize >= typography.headlineSmall.fontSize
                    Text(
                        text = stringResource(R.string.seasonal_chart),
                        style = if (isExpandedTitle) typography.headlineLargeEmphasized
                        else LocalTextStyle.current,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                // Season + count stay readable while the toolbar is hidden. The top bar's own
                // subtitle slot, so it gets the M3 subtitle style and spacing
                subtitle = {
                    Text(
                        text = buildString {
                            append(uiState.season.seasonYearText())
                            if (uiState.animes.isNotEmpty()) {
                                append(" · ")
                                append(stringResource(R.string.anime_count, filteredAnimes.size))
                            }
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    TonalBackButton(onClick = { navActionManager?.goBack() })
                },
                scrollBehavior = topAppBarScrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        contentWindowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                // The toolbar hides while scrolling down and comes back on scroll up
                .nestedScroll(toolbarScrollBehavior)
        ) {
            // Animate only when the *kind* of content changes (loading / error / empty / grid).
            // Keying AnimatedContent on the whole uiState re-created the grid on every state
            // update (filter change, quick-add...), crossfading the screen and resetting scroll.
            val contentKind = when {
                uiState.isLoading && uiState.animes.isEmpty() -> SeasonChartContentKind.LOADING
                loadError.value != null && uiState.animes.isEmpty() -> SeasonChartContentKind.ERROR
                !uiState.isLoading && uiState.animes.isEmpty() -> SeasonChartContentKind.EMPTY
                // The season has titles, but none in the chosen format
                !uiState.isLoading && filteredAnimes.isEmpty() -> SeasonChartContentKind.EMPTY_FORMAT
                else -> SeasonChartContentKind.GRID
            }
            // Bring the toolbar back whenever the grid is replaced (new season, retry...)
            LaunchedEffect(contentKind) {
                if (contentKind != SeasonChartContentKind.GRID) toolbarState.offset = 0f
            }
            // Read here: AnimatedContent's transitionSpec isn't @Composable
            val contentFade = Motion.effects<Float>()

            AnimatedContent(
                targetState = contentKind,
                transitionSpec = {
                    fadeIn(animationSpec = contentFade) togetherWith fadeOut(animationSpec = contentFade)
                },
                label = "SeasonChartContent"
            ) { kind ->
                when (kind) {
                    SeasonChartContentKind.LOADING -> {
                        LoadingState(modifier = Modifier.fillMaxSize())
                    }
                    SeasonChartContentKind.ERROR -> {
                        ErrorState(
                            modifier = Modifier.fillMaxSize(),
                            icon = Icons.Outlined.CloudOff,
                            message = loadError.value,
                            onAction = {
                                loadError.value = null
                                event?.onApplyFilters()
                            }
                        )
                    }
                    SeasonChartContentKind.EMPTY -> {
                        EmptyState(
                            modifier = Modifier.fillMaxSize(),
                            icon = Icons.Outlined.EventBusy,
                            title = stringResource(R.string.no_anime_found),
                            description = stringResource(R.string.no_anime_found_desc),
                            actionLabel = stringResource(R.string.filters),
                            onAction = { showFilterSheet = true },
                        )
                    }
                    SeasonChartContentKind.EMPTY_FORMAT -> {
                        EmptyState(
                            modifier = Modifier.fillMaxSize(),
                            icon = Icons.Outlined.EventBusy,
                            title = stringResource(R.string.no_anime_found),
                            description = stringResource(R.string.season_format_empty_desc),
                            actionLabel = stringResource(R.string.show_all_formats),
                            onAction = { event?.onChangeFormat(null) },
                        )
                    }
                    SeasonChartContentKind.GRID -> {
                        // New and continuing are different titles: each starts at the top
                        key(uiState.isNew) {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = MEDIA_POSTER_SMALL_WIDTH.dp),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = ScreenPadding,
                                    top = Spacing8,
                                    end = ScreenPadding,
                                    bottom = bottomBarPadding + ToolbarClearance
                                ),
                                verticalArrangement = Arrangement.spacedBy(Spacing16),
                                horizontalArrangement = Arrangement.spacedBy(Spacing12)
                            ) {
                                items(
                                    items = filteredAnimes,
                                    key = { it.node.id },
                                    contentType = { "media" }
                                ) { item ->
                                    val score = item.node.mean
                                    val listStatus = item.node.myListStatus?.status
                                    val quickAddState = uiState.quickAdd[item.node.id]
                                    val posterKey = posterSharedKey(PosterSection.SEASON_CHART, MediaType.ANIME, item.node.id)
                                    MediaItemVertical(
                                        imageUrl = item.node.mainPicture?.large,
                                        posterKey = posterKey,
                                        title = item.node.userPreferredTitle(),
                                        // The status badge is drawn by QuickAddCorner below, so the
                                        // quick-add button can turn into it
                                        status = null,
                                        // Respects the "hide scores" setting like every other screen
                                        score = score.takeUnless { uiState.hideScore },
                                        minLines = 2,
                                        // Fills its column
                                        posterWidth = null,
                                        posterOverlay = {
                                            QuickAddCorner(
                                                state = quickAddState,
                                                status = listStatus,
                                                onClick = {
                                                    if (isLoggedIn) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                                        event?.onQuickAddPlanToWatch(item.node.id)
                                                    } else showSignInSheet = true
                                                },
                                                modifier = Modifier.align(Alignment.TopEnd)
                                            )
                                        },
                                        onClick = dropUnlessResumed {
                                            navActionManager?.toMediaDetails(
                                                MediaType.ANIME,
                                                item.node.id,
                                                posterUrl = item.node.mainPicture?.large,
                                                posterKey = posterKey,
                                                title = item.node.userPreferredTitle(),
                                                secondaryTitle = item.node.secondaryTitle(),
                                            )
                                        },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            if (isLoggedIn) animeIdForEdit = item.node.id
                                            else showSignInSheet = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            SeasonChartToolbar(
                uiState = uiState,
                scrollBehavior = toolbarScrollBehavior,
                onPreviousSeason = {
                    val season = uiState.season.previous()
                    event?.setSeason(season = season.season, year = season.year)
                    event?.onApplyFilters()
                },
                onNextSeason = {
                    val season = uiState.season.next()
                    event?.setSeason(season = season.season, year = season.year)
                    event?.onApplyFilters()
                },
                onSeasonClick = { showSeasonSheet = true },
                onFormatClick = { showFormatSheet = true },
                onFiltersClick = { showFilterSheet = true },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = Spacing8, end = Spacing8, bottom = bottomBarPadding)
                    .offset(y = -FloatingToolbarDefaults.ScreenOffset)
                    .zIndex(1f)
            )
        }
    }
}

/**
 * Snackbar lift on this screen while the floating toolbar is shown: the toolbar (64dp) plus its
 * 16dp margin. Drops to 0 while the toolbar is hidden.
 */
private val SnackbarAboveToolbar = 80.dp

/** What the top-end corner of a season poster shows. */
private sealed interface CornerState {
    data object Add : CornerState
    data object Adding : CornerState
    data class Status(val status: ListStatus) : CornerState
}

/**
 * Top-end corner of a season poster: the quick-add button while the anime isn't in the list (or
 * is being added), then its list status badge. On success the loading indicator pops straight
 * into the badge (fast spatial spring); undoing brings the "+" back the same way.
 */
@Composable
private fun QuickAddCorner(
    state: QuickAddState?,
    status: ListStatus?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val corner = when {
        state == QuickAddState.ADDING -> CornerState.Adding
        status != null -> CornerState.Status(status)
        else -> CornerState.Add
    }
    val pop = Motion.fastSpatial<Float>()
    val fade = Motion.fastEffects<Float>()

    AnimatedOnceChanged(
        targetState = corner,
        modifier = modifier,
        transitionSpec = {
            (scaleIn(pop, initialScale = 0.4f) + fadeIn(fade)) togetherWith fadeOut(fade)
        },
        contentAlignment = Alignment.TopEnd,
        // "+" -> loading is animated inside the button, which stays in place
        contentKey = { it is CornerState.Status },
        label = "quickAddCorner"
    ) { current ->
        when (current) {
            is CornerState.Status -> PosterStatusBadge(
                status = current.status,
                modifier = Modifier.padding(Spacing8),
                size = QuickAddSize,
            )
            else -> QuickAddButton(
                state = if (current == CornerState.Adding) QuickAddState.ADDING else null,
                onClick = onClick,
            )
        }
    }
}

/**
 * The "+" on a poster. While the request runs it shows an M3 Expressive loading indicator (and
 * ignores taps).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QuickAddButton(
    state: QuickAddState?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val addLabel = stringResource(R.string.add)
    val busyLabel = stringResource(R.string.loading)
    val pop = Motion.fastSpatial<Float>()
    val fade = Motion.fastEffects<Float>()

    val colors = MaterialTheme.colorScheme

    // M3's extra small icon button: 32dp to look at, centred in its own 48dp tap area
    FilledIconButton(
        onClick = onClick,
        shapes = IconButtonDefaults.shapes(
            shape = ShapeMedium,
            pressedShape = ShapeSmall,
        ),
        modifier = modifier
            .semantics {
                contentDescription = addLabel
                if (state == QuickAddState.ADDING) stateDescription = busyLabel
            }
            .minimumInteractiveComponentSize()
            .size(QuickAddSize),
        enabled = state == null,
        // Same colours while it adds: it's busy, not unavailable
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.primary,
            disabledContentColor = colors.onPrimary,
        ),
    ) {
        AnimatedOnceChanged(
            targetState = state,
            transitionSpec = {
                (scaleIn(pop, initialScale = 0.4f) + fadeIn(fade)) togetherWith fadeOut(fade)
            },
            contentAlignment = Alignment.Center,
            label = "quickAdd"
        ) { current ->
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                when (current) {
                    null -> Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(IconButtonDefaults.extraSmallIconSize)
                    )
                    QuickAddState.ADDING -> LoadingIndicator(
                        modifier = Modifier.size(QuickAddSpinnerSize),
                        color = colors.onPrimary
                    )
                }
            }
        }
    }
}

/**
 * An [AnimatedContent] that costs nothing until there's something to animate: until [targetState]
 * first changes (by [contentKey]) it's just [content] in a box. The grid shows dozens of posters,
 * and most of them never change.
 */
@Composable
private fun <S> AnimatedOnceChanged(
    targetState: S,
    transitionSpec: AnimatedContentTransitionScope<S>.() -> ContentTransform,
    contentAlignment: Alignment,
    label: String,
    modifier: Modifier = Modifier,
    contentKey: (S) -> Any? = { it },
    content: @Composable (S) -> Unit,
) {
    val still = remember { StillContent(targetState) }
    if (contentKey(targetState) != contentKey(still.state)) still.hasChanged = true
    if (!still.hasChanged) {
        still.state = targetState
        Box(modifier = modifier, contentAlignment = contentAlignment) { content(targetState) }
        return
    }

    // Starts from what was on screen, so the first change animates too
    val transitionState = remember { MutableTransitionState(still.state) }
    transitionState.targetState = targetState
    rememberTransition(transitionState, label = label).AnimatedContent(
        modifier = modifier,
        transitionSpec = transitionSpec,
        contentAlignment = contentAlignment,
        contentKey = contentKey,
    ) { content(it) }
}

/** What [AnimatedOnceChanged] shows before its first change. Not state: only it reads this. */
private class StillContent<S>(var state: S) {
    var hasChanged = false
}

/** Size of the "+" on a poster, and of the status badge that takes its place. */
private val QuickAddSize = 32.dp

/** The spinner shown in the quick-add button while adding. */
private val QuickAddSpinnerSize = 24.dp

// Toolbar labels are capped so long names don't push the other controls off screen
private val SeasonLabelMaxWidth = 136.dp
private val FormatLabelMaxWidth = 72.dp

/**
 * What the toolbar's controls share the screen width with: the screen margins and the toolbar's
 * own padding (8dp a side each), and the filters button (56dp) with its 8dp gap.
 */
private val ToolbarSurroundings = 96.dp

/** Screens narrower than this hide the title count in the toolbar. */
private val ToolbarCountMinScreenWidth = 400.dp

/** Space under the grid so the last row can scroll above the floating toolbar. */
private val ToolbarClearance = 96.dp

/**
 * M3 Expressive floating toolbar for the season chart: step to the previous / next season,
 * jump to any season from the season label or pick a format, with the filters (show / sort) as a
 * button of their own beside it.
 * It slides away while scrolling down and returns on scroll up.
 */
@Composable
private fun SeasonChartToolbar(
    uiState: SeasonChartUiState,
    scrollBehavior: FloatingToolbarScrollBehavior,
    onPreviousSeason: () -> Unit,
    onNextSeason: () -> Unit,
    onSeasonClick: () -> Unit,
    onFormatClick: () -> Unit,
    onFiltersClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val formatText = uiState.selectedFormat?.localized() ?: stringResource(R.string.all)
    val count = uiState.formatCounts[uiState.selectedFormat] ?: 0
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    // Small phones have no room for it; the top bar's subtitle shows the same number
    val showCount = screenWidth >= ToolbarCountMinScreenWidth
    val contentMaxWidth = screenWidth - ToolbarSurroundings

    HorizontalFloatingToolbar(
        expanded = true,
        floatingActionButton = {
            FloatingToolbarDefaults.VibrantFloatingActionButton(onClick = onFiltersClick) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.filters)
                )
            }
        },
        modifier = modifier,
        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
        scrollBehavior = scrollBehavior,
    ) {
        // Bounded here, as the toolbar itself lets its content grow past the screen
        Row(
            modifier = Modifier.widthIn(max = contentMaxWidth),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onPreviousSeason,
                enabled = !uiState.isLoading,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = stringResource(R.string.previous_season)
                )
            }
            TextButton(
                onClick = onSeasonClick,
                shapes = ButtonDefaults.shapes(),
                colors = ButtonDefaults.textButtonColors(contentColor = LocalContentColor.current),
                contentPadding = PaddingValues(horizontal = Spacing4),
                // Shortens first when the toolbar doesn't fit, so every control stays on screen
                modifier = Modifier.weight(1f, fill = false),
            ) {
                Text(
                    text = uiState.season.seasonYearText(),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = SeasonLabelMaxWidth)
                )
            }
            IconButton(
                onClick = onNextSeason,
                enabled = !uiState.isLoading,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = stringResource(R.string.next_season)
                )
            }

            Spacer(Modifier.width(Spacing4))

            Button(
                onClick = onFormatClick,
                shapes = ButtonDefaults.shapes(),
                contentPadding = PaddingValues(horizontal = Spacing12),
            ) {
                Text(
                    text = formatText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = FormatLabelMaxWidth)
                )
                if (showCount) {
                    Spacer(Modifier.width(Spacing8))
                    Badge(
                        containerColor = MaterialTheme.colorScheme.onPrimary,
                        contentColor = MaterialTheme.colorScheme.primary,
                    ) {
                        Text(text = count.toString())
                    }
                }
            }
        }
    }
}

/** What the season chart is currently showing; AnimatedContent animates between these. */
private enum class SeasonChartContentKind { LOADING, ERROR, EMPTY, EMPTY_FORMAT, GRID }

@Preview
@Composable
fun SeasonChartViewPreview() {
    MoeListTheme {
        SeasonChartViewContent(
            uiState = SeasonChartUiState(),
            event = null,
            isLoggedIn = true,
            navActionManager = null
        )
    }
}
