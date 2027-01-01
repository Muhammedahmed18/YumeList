package com.axiel7.moelist.ui.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.SearchHistory
import com.axiel7.moelist.data.model.anime.AnimeList
import com.axiel7.moelist.data.model.manga.MangaList
import com.axiel7.moelist.data.model.media.BaseMediaList
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.EmptyState
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.LoadingState
import com.axiel7.moelist.ui.composables.NEXT_PAGE_BUFFER
import com.axiel7.moelist.ui.composables.NEXT_PAGE_KEY
import com.axiel7.moelist.ui.composables.NextPageFooter
import com.axiel7.moelist.ui.composables.OnBottomReached
import com.axiel7.moelist.ui.composables.PosterSection
import com.axiel7.moelist.ui.composables.SectionHeader
import com.axiel7.moelist.ui.composables.ShapedIcon
import com.axiel7.moelist.ui.composables.largeSegmentedShapes
import com.axiel7.moelist.ui.composables.media.MediaItemRow
import com.axiel7.moelist.ui.composables.media.MediaTypeSelector
import com.axiel7.moelist.ui.composables.posterSharedKey
import com.axiel7.moelist.ui.composables.preferences.settingsItemColors
import com.axiel7.moelist.ui.composables.rememberLoadErrorState
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CloudOff
import com.axiel7.moelist.ui.icons.outlined.SearchOff
import com.axiel7.moelist.ui.icons.rounded.Close
import com.axiel7.moelist.ui.icons.rounded.Search
import com.axiel7.moelist.ui.theme.MediaGridCellPadding
import com.axiel7.moelist.ui.theme.MediaGridMinCellWidth
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.utils.DateUtils.parseDateAndLocalize
import com.axiel7.moelist.utils.NumExtensions.toStringPositiveValueOrNull
import com.axiel7.moelist.utils.NumExtensions.toStringPositiveValueOrUnknown

private val HistoryRowMinHeight = 64.dp

/**
 * Recent searches. While something is typed, only the ones containing it are listed, as
 * suggestions.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SearchHistoryList(
    history: List<SearchHistory>,
    query: String,
    contentPadding: PaddingValues,
    onHistoryItemClick: (String) -> Unit,
    onHistoryItemRemove: (SearchHistory) -> Unit
) {
    val typed = query.trim()
    val matches = remember(history, typed) {
        history.filter { it.keyword.contains(typed, ignoreCase = true) }
    }

    if (matches.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.Search,
            title = stringResource(
                if (typed.isEmpty()) R.string.no_recent_searches
                else R.string.no_matching_recent_searches
            ),
            description = if (typed.isEmpty()) stringResource(R.string.no_recent_searches_desc)
            else stringResource(R.string.submit_search_hint, typed),
            compact = true
        )
        return
    }

    val removeLabel = stringResource(R.string.remove_from_history)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = contentPadding) {
        // Not a String, so it can't collide with a keyword key
        item(key = 0) {
            SectionHeader(
                title = stringResource(R.string.recent_searches),
                contentPadding = PaddingValues(
                    start = ScreenPadding,
                    end = ScreenPadding,
                    top = Spacing12,
                    bottom = Spacing12,
                ),
            )
        }
        // Keyed, so removing an entry animates instead of making the rows below jump
        itemsIndexed(matches, key = { _, item -> item.keyword }) { index, item ->
            val haptic = LocalHapticFeedback.current
            SegmentedListItem(
                onClick = { onHistoryItemClick(item.keyword) },
                shapes = largeSegmentedShapes(index = index, count = matches.size),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .animateItem()
                    .padding(horizontal = ScreenPadding)
                    .padding(bottom = ListItemDefaults.SegmentedGap)
                    .heightIn(min = HistoryRowMinHeight)
                    .semantics { role = Role.Button },
                // Long-press still works as a shortcut; the ✕ button makes removal visible
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onHistoryItemRemove(item)
                },
                onLongClickLabel = removeLabel,
                colors = settingsItemColors(),
                leadingContent = {
                    ShapedIcon(
                        painter = painterResource(R.drawable.ic_history_24),
                        shape = MaterialShapes.Circle,
                    )
                },
                trailingContent = {
                    IconButton(
                        onClick = { onHistoryItemRemove(item) },
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(
                                R.string.remove_keyword_from_history,
                                item.keyword
                            ),
                        )
                    }
                },
            ) {
                Text(
                    text = item.keyword,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SearchViewContent(
    uiState: SearchUiState,
    event: SearchEvent?,
    query: String,
    isCompactScreen: Boolean,
    navActionManager: NavActionManager,
    contentPadding: PaddingValues = PaddingValues(),
    showHistory: Boolean = false,
    onHistoryItemClick: (String) -> Unit = {}
) {

    // Full-screen error stays until Retry (snackbar only when content is already showing)
    val loadError = rememberLoadErrorState(
        message = uiState.message,
        hasContent = uiState.mediaList.isNotEmpty(),
        onMessageConsumed = { event?.onMessageDisplayed() },
        onRetry = {
            if (uiState.nextPage != null) event?.loadMore()
            else event?.search(query)
        },
    )

    // A new search replaces whatever error the previous one left on screen
    LaunchedEffect(uiState.isLoading) {
        if (uiState.isLoading) loadError.value = null
    }

    // Read outside the click below: capturing the whole state there would recompose every row on
    // each change to it
    val mediaType = uiState.mediaType

    @Composable
    fun ItemView(
        item: BaseMediaList,
        index: Int = 0,
        count: Int = 1,
        horizontalPadding: Dp = ScreenPadding,
    ) {
        val userScore = item.node.myListStatus?.score ?: 0
        val status = item.node.myListStatus?.status
        val showScore = !uiState.hideScore

        val format = item.node.mediaFormat?.localized()
        val episodes = if (item.node.totalDuration().toStringPositiveValueOrNull() != null) {
            item.node.durationText()
        } else null
        val date = when (item) {
            is AnimeList -> item.node.startSeason?.seasonYearText()
            is MangaList -> remember(item.node.startDate) { item.node.startDate?.parseDateAndLocalize() }
            else -> null
        }

        // Remembered: a new list on every call would keep the row from skipping
        val tags = remember(format, episodes, date) { listOfNotNull(format, episodes, date) }

        val posterKey = posterSharedKey(PosterSection.SEARCH, mediaType, item.node.id)
        MediaItemRow(
            title = item.node.userPreferredTitle(),
            index = index,
            count = count,
            horizontalPadding = horizontalPadding,
            imageUrl = item.node.mainPicture?.large,
            posterKey = posterKey,
            tags = tags,
            meanScore = if (showScore) item.node.mean.toStringPositiveValueOrUnknown() else null,
            personalScore = userScore,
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

    Column(modifier = Modifier.fillMaxSize()) {
        MediaTypeSelector(
            selected = uiState.mediaType,
            onSelect = { event?.onChangeMediaType(it) }
        )

        if (showHistory) {
            SearchHistoryList(
                history = uiState.searchHistoryList,
                query = query,
                contentPadding = contentPadding,
                onHistoryItemClick = onHistoryItemClick,
                onHistoryItemRemove = { event?.onRemoveSearchHistory(it) }
            )
        } else {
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
                            event?.search(query)
                        }
                    )
                }
                uiState.noResults -> {
                    EmptyState(
                        icon = Icons.Outlined.SearchOff,
                        scrollable = true,
                        title = stringResource(R.string.no_matches_for_query),
                        description = stringResource(R.string.try_different_keywords, query),
                        actionLabel = stringResource(
                            R.string.search_other_media_type,
                            stringResource(
                                if (uiState.mediaType == MediaType.ANIME) R.string.manga
                                else R.string.anime
                            )
                        ),
                        onAction = {
                            event?.onChangeMediaType(
                                if (uiState.mediaType == MediaType.ANIME) MediaType.MANGA
                                else MediaType.ANIME
                            )
                        }
                    )
                }
                uiState.mediaList.isNotEmpty() -> {
                    val listPadding = PaddingValues(
                        top = Spacing8,
                        bottom = contentPadding.calculateBottomPadding() + Spacing8,
                    )
                    if (!isCompactScreen) {
                        val gridState = rememberLazyGridState()
                        gridState.OnBottomReached(buffer = NEXT_PAGE_BUFFER) { event?.loadMore() }
                        LazyVerticalGrid(
                            // As many columns as fit: 2 on small tablets, more on large screens
                            columns = GridCells.Adaptive(minSize = MediaGridMinCellWidth),
                            modifier = Modifier.fillMaxSize(),
                            state = gridState,
                            contentPadding = PaddingValues(
                                start = ScreenPadding - MediaGridCellPadding,
                                top = listPadding.calculateTopPadding(),
                                end = ScreenPadding - MediaGridCellPadding,
                                bottom = listPadding.calculateBottomPadding(),
                            ),
                            verticalArrangement = Arrangement.spacedBy(Spacing8),
                        ) {
                            items(
                                items = uiState.mediaList,
                                key = { it.node.id },
                                contentType = { "media" }
                            ) {
                                ItemView(item = it, horizontalPadding = MediaGridCellPadding)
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
                        // The footer takes the last place in the connected group while there are
                        // more pages
                        val rowCount = uiState.mediaList.size + if (uiState.nextPage != null) 1 else 0
                        val listState = rememberLazyListState()
                        listState.OnBottomReached(buffer = NEXT_PAGE_BUFFER) { event?.loadMore() }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState,
                            contentPadding = listPadding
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
                        }
                    }
                }
            }
        }
    }
}
