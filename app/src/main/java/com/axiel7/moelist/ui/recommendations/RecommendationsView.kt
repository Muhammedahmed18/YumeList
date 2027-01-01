package com.axiel7.moelist.ui.recommendations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.recommendation.ForYouResult
import com.axiel7.moelist.data.model.recommendation.RecommendationEngine
import com.axiel7.moelist.data.model.recommendation.RecommendationGroup
import com.axiel7.moelist.data.model.recommendation.RecommendedMedia
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.DefaultScaffoldWithTopAppBar
import com.axiel7.moelist.ui.composables.EmptyState
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.LoadingState
import com.axiel7.moelist.ui.composables.PosterSection
import com.axiel7.moelist.ui.composables.SectionHeader
import com.axiel7.moelist.ui.composables.YumeListPullToRefreshBox
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_SMALL_WIDTH
import com.axiel7.moelist.ui.composables.media.MediaPoster
import com.axiel7.moelist.ui.composables.media.MediaTypeSelector
import com.axiel7.moelist.ui.composables.posterSharedKey
import com.axiel7.moelist.ui.composables.rememberLoadErrorState
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CloudOff
import com.axiel7.moelist.ui.icons.rounded.AutoAwesome
import com.axiel7.moelist.ui.login.SignInSheet
import com.axiel7.moelist.ui.recommendations.composables.RecommendationActionSnackbar
import com.axiel7.moelist.ui.recommendations.composables.RecommendationListItem
import com.axiel7.moelist.ui.recommendations.composables.RecommendationPosterCard
import com.axiel7.moelist.ui.theme.Spacing24
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4

/** How many picks are shown as full cards before the "Because you liked" rows. */
private const val TOP_PICKS = 10

/**
 * Recommendations screen ("See all" of Home's For You): Anime or Manga, each with the top
 * picks, a "Because you liked …" row per favourite, then the rest. Pull down to rebuild.
 */
@Composable
fun RecommendationsView(
    mediaType: MediaType,
    isLoggedIn: Boolean,
    navActionManager: NavActionManager,
) {
    var selectedType by rememberSaveable { mutableStateOf(mediaType) }
    // Keeps each type's scroll positions while the other one is shown
    val stateHolder = rememberSaveableStateHolder()

    DefaultScaffoldWithTopAppBar(
        title = stringResource(R.string.recommendations),
        navigateBack = navActionManager::goBack,
        contentWindowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            MediaTypeSelector(
                selected = selectedType,
                onSelect = { selectedType = it },
            )
            Box(modifier = Modifier.weight(1f)) {
                stateHolder.SaveableStateProvider(selectedType.name) {
                    RecommendationsPage(
                        mediaType = selectedType,
                        isLoggedIn = isLoggedIn,
                        navActionManager = navActionManager,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendationsPage(
    mediaType: MediaType,
    isLoggedIn: Boolean,
    navActionManager: NavActionManager,
) {
    val viewModel: RecommendationsViewModel =
        koinViewModel(key = "recommendations_${mediaType.name}") { parametersOf(mediaType) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(isLoggedIn) { viewModel.load(isLoggedIn) }

    RecommendationsPageContent(
        uiState = uiState,
        event = viewModel,
        isLoggedIn = isLoggedIn,
        navActionManager = navActionManager,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecommendationsPageContent(
    uiState: RecommendationsUiState,
    event: RecommendationsEvent?,
    isLoggedIn: Boolean,
    navActionManager: NavActionManager,
) {
    val loadError = rememberLoadErrorState(
        message = uiState.message,
        hasContent = uiState.hasContent,
        onMessageConsumed = { event?.onMessageDisplayed() },
        onRetry = { event?.refresh(isLoggedIn) },
    )

    RecommendationActionSnackbar(
        result = uiState.actionResult,
        onShown = { event?.onActionResultShown() },
        onUndoHide = { event?.undoNotInterested(it) },
        onUndoAdd = { event?.undoAddToPlan(it) },
    )

    // Guest mode: adding needs an account, so ask to sign in instead of failing
    var showSignInSheet by remember { mutableStateOf(false) }
    if (showSignInSheet) {
        SignInSheet(onDismiss = { showSignInSheet = false })
    }

    val result = uiState.result
    when {
        uiState.isLoading && !uiState.hasContent -> LoadingState()

        loadError.value != null && !uiState.hasContent -> ErrorState(
            icon = Icons.Outlined.CloudOff,
            scrollable = true,
            message = loadError.value,
            onAction = {
                loadError.value = null
                event?.refresh(isLoggedIn)
            },
        )

        result == null || result.items.isEmpty() -> EmptyState(
            icon = Icons.Rounded.AutoAwesome,
            scrollable = true,
            title = stringResource(R.string.no_recommendations),
            description = stringResource(R.string.no_recommendations_desc),
            actionLabel = stringResource(R.string.retry),
            onAction = { event?.refresh(isLoggedIn) },
        )

        else -> YumeListPullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { event?.refresh(isLoggedIn) },
            modifier = Modifier.fillMaxSize(),
        ) {
            RecommendationsList(
                uiState = uiState,
                result = result,
                event = event,
                onAddToPlan = { item ->
                    if (isLoggedIn) event?.addToPlan(item) else showSignInSheet = true
                },
                navActionManager = navActionManager,
            )
        }
    }
}

/**
 * What the screen shows, with every title in exactly one place: the top picks first, then each
 * "Because you liked" row with only titles not shown yet (rows left with too few are dropped),
 * then everything that's still left.
 */
@Immutable
private class RecommendationsLayout(
    val top: List<RecommendedMedia>,
    val rows: List<Pair<RecommendationGroup, List<RecommendedMedia>>>,
    val more: List<RecommendedMedia>,
)

private fun ForYouResult.toLayout(): RecommendationsLayout {
    val top = items.take(TOP_PICKS)
    val shown = top.mapTo(mutableSetOf()) { it.id }
    val rows = groups.mapNotNull { group ->
        val rowItems = itemsOf(group).filterNot { it.id in shown }
        if (rowItems.size < RecommendationEngine.MIN_GROUP_SIZE) {
            null
        } else {
            rowItems.forEach { shown += it.id }
            group to rowItems
        }
    }
    val more = items.filterNot { it.id in shown }
    return RecommendationsLayout(top = top, rows = rows, more = more)
}

@Composable
private fun RecommendationsList(
    uiState: RecommendationsUiState,
    result: ForYouResult,
    event: RecommendationsEvent?,
    onAddToPlan: (RecommendedMedia) -> Unit,
    navActionManager: NavActionManager,
) {
    val mediaType = uiState.mediaType
    val layout = remember(result) { result.toLayout() }

    fun openDetails(item: RecommendedMedia, posterKey: String) {
        navActionManager.toMediaDetails(
            item.mediaType,
            item.id,
            posterUrl = item.picture,
            posterKey = posterKey,
            title = item.userPreferredTitle(),
            secondaryTitle = item.secondaryTitle(),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // As many poster columns as fit (at least 3), for the More picks grid
        val columns = ((maxWidth - GridHorizontalPadding * 2 + GridSpacing) /
            (MEDIA_POSTER_SMALL_WIDTH.dp + GridSpacing)).toInt().coerceAtLeast(3)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = Spacing8,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + Spacing16
            ),
        ) {
            if (!result.isPersonal) {
                item(key = "hint", contentType = "hint") {
                    HintCard(
                        text = stringResource(
                            if (result.kind == ForYouResult.Kind.POPULAR) R.string.for_you_login_hint
                            else R.string.for_you_starter_hint
                        ),
                        onClick = if (result.kind == ForYouResult.Kind.POPULAR) {
                            { navActionManager.toLogin() }
                        } else null,
                    )
                }
            }

            // ── Top picks: full cards ────────────────────────────────────────
            if (layout.top.isNotEmpty()) {
                item(key = "topTitle", contentType = "title") {
                    ListSectionTitle(
                        text = stringResource(
                            when (result.kind) {
                                ForYouResult.Kind.PERSONAL -> R.string.top_picks_for_you
                                ForYouResult.Kind.STARTER -> R.string.suggested_for_you
                                ForYouResult.Kind.POPULAR -> R.string.popular_right_now
                            }
                        )
                    )
                }
                itemsIndexed(
                    items = layout.top,
                    key = { _, item -> "top-${item.id}" },
                    contentType = { _, _ -> "pick" },
                ) { index, item ->
                    val posterKey = posterSharedKey(PosterSection.recommendations("top"), mediaType, item.id)
                    RecommendationListItem(
                        item = item,
                        index = index,
                        count = layout.top.size,
                        posterKey = posterKey,
                        status = uiState.statuses[item.id],
                        hideScore = uiState.hideScore,
                        onClick = dropUnlessResumed { openDetails(item, posterKey) },
                        onAddToPlan = { onAddToPlan(item) },
                        onNotInterested = { event?.notInterested(item) },
                    )
                }
            }

            // ── "Because you liked …": one row per favourite ─────────────────
            layout.rows.forEach { (group, rowItems) ->
                item(key = "group-${group.seedId}", contentType = "group") {
                    val section = PosterSection.recommendations("group_${group.seedId}")
                    Column {
                        GroupTitle(group = group)
                        // No fixed height: the row is exactly as tall as its cards
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = GridHorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(GridSpacing),
                        ) {
                            items(
                                items = rowItems,
                                key = { it.id },
                                contentType = { "poster" },
                            ) { item ->
                                val posterKey = posterSharedKey(section, mediaType, item.id)
                                RecommendationPosterCard(
                                    item = item,
                                    posterKey = posterKey,
                                    status = uiState.statuses[item.id],
                                    hideScore = uiState.hideScore,
                                    showReason = false,
                                    onClick = dropUnlessResumed { openDetails(item, posterKey) },
                                    onAddToPlan = { onAddToPlan(item) },
                                    onNotInterested = { event?.notInterested(item) },
                                )
                            }
                        }
                    }
                }
            }

            // ── More picks: poster grid ──────────────────────────────────────
            if (layout.more.isNotEmpty()) {
                item(key = "moreTitle", contentType = "title") {
                    ListSectionTitle(text = stringResource(R.string.more_picks))
                }
                items(
                    items = layout.more.chunked(columns),
                    key = { row -> "more-${row.first().id}" },
                    contentType = { "moreRow" },
                ) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = GridHorizontalPadding, vertical = Spacing8),
                        horizontalArrangement = Arrangement.spacedBy(GridSpacing),
                        verticalAlignment = Alignment.Top,
                    ) {
                        row.forEach { item ->
                            val posterKey = posterSharedKey(
                                PosterSection.recommendations("more"), mediaType, item.id
                            )
                            RecommendationPosterCard(
                                item = item,
                                posterKey = posterKey,
                                status = uiState.statuses[item.id],
                                hideScore = uiState.hideScore,
                                showReason = true,
                                // The posters fill their columns
                                posterWidth = null,
                                modifier = Modifier.weight(1f),
                                onClick = dropUnlessResumed { openDetails(item, posterKey) },
                                onAddToPlan = { onAddToPlan(item) },
                                onNotInterested = { event?.notInterested(item) },
                            )
                        }
                        // Keep a short last row aligned with the columns above
                        repeat(columns - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/** Space around the poster rows and grid, and between posters. */
private val GridHorizontalPadding = ScreenPadding
private val GridSpacing = Spacing12

/** Same spacing above and below every section title. */
private val SectionTitleTop = Spacing24
private val SectionTitleBottom = Spacing12

// Small poster of the title a recommendation group is based on
private val SeedPosterWidth = 48.dp
private val SeedPosterHeight = 72.dp
private val SeedPosterCorner = 12.dp

@Composable
private fun ListSectionTitle(text: String) {
    SectionHeader(
        title = text,
        contentPadding = PaddingValues(
            start = ScreenPadding,
            end = ScreenPadding,
            top = SectionTitleTop,
            bottom = SectionTitleBottom
        ),
        maxLines = 1,
    )
}

/** "Because you liked" + the favourite's title (up to two lines), next to its small poster. */
@Composable
private fun GroupTitle(group: RecommendationGroup) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = ScreenPadding,
                end = ScreenPadding,
                top = SectionTitleTop,
                bottom = SectionTitleBottom,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing16),
    ) {
        MediaPoster(
            url = group.seedPicture,
            showShadow = false,
            shape = RoundedCornerShape(SeedPosterCorner),
            modifier = Modifier.size(width = SeedPosterWidth, height = SeedPosterHeight)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.because_you_liked_header),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
            Text(
                text = group.seedPreferredTitle(),
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HintCard(
    text: String,
    onClick: (() -> Unit)?,
) {
    val modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = ScreenPadding, vertical = Spacing4)
    val colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
    )
    val content = @Composable {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(Spacing16)
        )
    }
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = MaterialTheme.shapes.large,
            colors = colors,
        ) { content() }
    } else {
        Card(
            modifier = modifier,
            shape = MaterialTheme.shapes.large,
            colors = colors,
        ) { content() }
    }
}
