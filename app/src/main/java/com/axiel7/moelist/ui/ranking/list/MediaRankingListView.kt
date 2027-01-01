package com.axiel7.moelist.ui.ranking.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.BaseRanking
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.media.RankingType
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.EmptyState
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.LoadingState
import com.axiel7.moelist.ui.composables.NEXT_PAGE_BUFFER
import com.axiel7.moelist.ui.composables.NEXT_PAGE_KEY
import com.axiel7.moelist.ui.composables.NextPageFooter
import com.axiel7.moelist.ui.composables.OnBottomReached
import com.axiel7.moelist.ui.composables.PosterSection
import com.axiel7.moelist.ui.composables.media.MediaItemRow
import com.axiel7.moelist.ui.composables.posterSharedKey
import com.axiel7.moelist.ui.composables.rememberLoadErrorState
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CloudOff
import com.axiel7.moelist.ui.icons.outlined.Inbox
import com.axiel7.moelist.ui.ranking.MediaRankingEvent
import com.axiel7.moelist.ui.ranking.MediaRankingUiState
import com.axiel7.moelist.ui.ranking.MediaRankingViewModel
import com.axiel7.moelist.ui.theme.MediaGridCellPadding
import com.axiel7.moelist.ui.theme.MinAutoSizeFontSize
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.utils.NumExtensions.format
import com.axiel7.moelist.utils.NumExtensions.toStringPositiveValueOrNull
import com.axiel7.moelist.utils.NumExtensions.toStringPositiveValueOrUnknown
import com.axiel7.moelist.utils.UNKNOWN_CHAR
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import com.axiel7.moelist.ui.theme.MediaGridMinCellWidth
import com.axiel7.moelist.ui.theme.tabular

@Composable
fun MediaRankingListView(
    mediaType: MediaType,
    rankingType: RankingType,
    isCompactScreen: Boolean,
    navActionManager: NavActionManager,
) {
    val viewModel: MediaRankingViewModel =
        koinViewModel(key = rankingType.name) { parametersOf(mediaType, rankingType) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MediaRankingListViewContent(
        uiState = uiState,
        event = viewModel,
        mediaType = mediaType,
        isCompactScreen = isCompactScreen,
        navActionManager = navActionManager,
    )
}

@Composable
private fun MediaRankingListViewContent(
    uiState: MediaRankingUiState,
    event: MediaRankingEvent?,
    mediaType: MediaType,
    isCompactScreen: Boolean,
    navActionManager: NavActionManager,
) {

    // Full-screen error stays until Retry (snackbar only when content is already showing)
    val loadError = rememberLoadErrorState(
        message = uiState.message,
        hasContent = uiState.mediaList.isNotEmpty(),
        onMessageConsumed = { event?.onMessageDisplayed() },
        onRetry = { event?.retry() },
    )

    @Composable
    fun ItemView(
        item: BaseRanking,
        index: Int = 0,
        count: Int = 1,
        horizontalPadding: Dp = ScreenPadding,
    ) {
        val status = item.node.myListStatus?.status
        val posterKey = posterSharedKey(PosterSection.RANKING, mediaType, item.node.id)
        val format = item.node.mediaFormat?.localized()
        val duration = if (item.node.totalDuration().toStringPositiveValueOrNull() != null) {
            item.node.durationText()
        } else null
        // Remembered: a new list on every call would keep the row from skipping
        val tags = remember(format, duration) { listOfNotNull(format, duration) }
        MediaItemRow(
            title = item.node.userPreferredTitle(),
            index = index,
            count = count,
            horizontalPadding = horizontalPadding,
            imageUrl = item.node.mainPicture?.large,
            posterKey = posterKey,
            topBadge = item.ranking?.rank?.let { rank ->
                { RankBadge(rank = rank) }
            },
            tags = tags,
            meanScore = if (!uiState.hideScore) item.node.mean.toStringPositiveValueOrUnknown() else null,
            members = item.node.numListUsers?.format() ?: UNKNOWN_CHAR,
            personalScore = item.node.myListStatus?.score ?: 0,
            status = status,
            onClick = dropUnlessResumed {
                navActionManager.toMediaDetails(
                    mediaType,
                    item.node.id,
                    posterUrl = item.node.mainPicture?.large,
                    posterKey = posterKey,
                    title = item.node.userPreferredTitle(),
                    secondaryTitle = item.node.secondaryTitle(),
                )
            }
        )
    }

    when {
        uiState.isLoading && uiState.mediaList.isEmpty() -> {
            LoadingState()
        }
        loadError.value != null && uiState.mediaList.isEmpty() -> {
            ErrorState(
                icon = Icons.Outlined.CloudOff,
                scrollable = true,
                message = loadError.value,
                onAction = {
                    loadError.value = null
                    // Was loadMore(), which does nothing after a failed first page
                    event?.retry()
                }
            )
        }
        !uiState.isLoading && uiState.mediaList.isEmpty() -> {
            EmptyState(
                icon = Icons.Outlined.Inbox,
                scrollable = true,
                title = stringResource(R.string.no_results),
                description = stringResource(R.string.ranking_empty_desc),
                actionLabel = stringResource(R.string.retry),
                onAction = { event?.retry() }
            )
        }
        else -> {
            if (!isCompactScreen) {
                val listState = rememberLazyGridState()
                listState.OnBottomReached(buffer = NEXT_PAGE_BUFFER) {
                    event?.loadMore()
                }
                LazyVerticalGrid(
                    // As many columns as fit: 2 on small tablets, more on large screens
                    columns = GridCells.Adaptive(minSize = MediaGridMinCellWidth),
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = ScreenPadding - MediaGridCellPadding,
                        top = Spacing8,
                        end = ScreenPadding - MediaGridCellPadding,
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing8),
                ) {
                    items(
                        items = uiState.mediaList,
                        key = { it.node.id },
                        contentType = { "media" }
                    ) { item ->
                        ItemView(item = item, horizontalPadding = MediaGridCellPadding)
                    }
                    if (uiState.nextPage != null) {
                        item(
                            key = NEXT_PAGE_KEY,
                            span = { GridItemSpan(maxLineSpan) },
                            contentType = "footer"
                        ) {
                            NextPageFooter(
                                isLoading = uiState.loadMore,
                                onRetry = { event?.loadMore() },
                                isStandalone = true,
                            )
                        }
                    }
                }
            } else {
                // The footer takes the last place in the connected group while there are more pages
                val rowCount = uiState.mediaList.size + if (uiState.nextPage != null) 1 else 0
                val listState = rememberLazyListState()
                listState.OnBottomReached(buffer = NEXT_PAGE_BUFFER) {
                    event?.loadMore()
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = Spacing8,
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    ),
                    state = listState
                ) {
                    itemsIndexed(
                        items = uiState.mediaList,
                        key = { _, item -> item.node.id },
                        contentType = { _, _ -> "media" }
                    ) { index, item ->
                        ItemView(item = item, index = index, count = rowCount)
                    }
                    if (uiState.nextPage != null) {
                        item(key = NEXT_PAGE_KEY, contentType = "footer") {
                            NextPageFooter(
                                isLoading = uiState.loadMore,
                                onRetry = { event?.loadMore() }
                            )
                        }
                    }
                }//:LazyColumn
            }
        }
    }
}

/**
 * Rank on the poster, in the M3 Expressive emphasized type styles.
 * The top 3 get a filled Expressive shape (sunny, 9- and 7-sided cookies) in the primary,
 * tertiary and secondary colours; every other rank sits on a quieter 4-sided cookie.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RankBadge(rank: Int) {
    val colors = MaterialTheme.colorScheme
    val isPodium = rank <= 3
    val (polygon, container, content) = when (rank) {
        1 -> Triple(MaterialShapes.Sunny, colors.primary, colors.onPrimary)
        2 -> Triple(MaterialShapes.Cookie9Sided, colors.tertiary, colors.onTertiary)
        3 -> Triple(MaterialShapes.Cookie7Sided, colors.secondary, colors.onSecondary)
        else -> Triple(MaterialShapes.Cookie4Sided, colors.surfaceContainerHighest, colors.onSurface)
    }
    val description = "${stringResource(R.string.ranked)} #$rank"
    val size = if (isPodium) RankPodiumSize else RankSize
    val style = if (isPodium) MaterialTheme.typography.titleLargeEmphasized
    else MaterialTheme.typography.titleSmallEmphasized
    // The shape doesn't grow with the font, so a large font or a long rank may not outgrow it
    val maxFontSize = with(LocalDensity.current) {
        minOf(style.fontSize.toPx(), (size * RANK_MAX_TEXT_HEIGHT).toPx()).toSp()
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(polygon.toShape())
            .background(container)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.size(size * RANK_TEXT_AREA),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = rank.toString(),
                style = style.tabular().copy(lineHeight = TextUnit.Unspecified),
                color = content,
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = minOf(MinAutoSizeFontSize.value, maxFontSize.value).sp,
                    maxFontSize = maxFontSize,
                ),
            )
        }
    }
}

private val RankPodiumSize = 48.dp
private val RankSize = 40.dp

/** How much of the badge's shape the number may fill, before it would touch the edges. */
private const val RANK_TEXT_AREA = 0.75f
private const val RANK_MAX_TEXT_HEIGHT = 0.5f

@Preview
@Composable
fun MediaRankingPreview() {
    MoeListTheme {
        Surface {
            MediaRankingListViewContent(
                uiState = MediaRankingUiState(rankingType = RankingType.SCORE),
                event = null,
                mediaType = MediaType.ANIME,
                isCompactScreen = true,
                navActionManager = NavActionManager.rememberNavActionManager()
            )
        }
    }
}
