package com.axiel7.moelist.ui.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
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
import com.axiel7.moelist.ui.composables.OnBottomReached
import com.axiel7.moelist.ui.composables.PosterSection
import com.axiel7.moelist.ui.composables.media.MediaItemRow
import com.axiel7.moelist.ui.composables.media.MediaItemRowPlaceholder
import com.axiel7.moelist.ui.composables.media.MediaTypeSelector
import com.axiel7.moelist.ui.composables.posterSharedKey
import com.axiel7.moelist.ui.composables.rememberLoadErrorState
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CloudOff
import com.axiel7.moelist.ui.icons.outlined.SearchOff
import com.axiel7.moelist.ui.icons.rounded.Close
import com.axiel7.moelist.ui.icons.rounded.Search
import com.axiel7.moelist.ui.theme.MediaGridMinCellWidth
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.utils.DateUtils.parseDateAndLocalize
import com.axiel7.moelist.utils.NumExtensions.toStringPositiveValueOrNull
import com.axiel7.moelist.utils.NumExtensions.toStringPositiveValueOrUnknown

private const val NEXT_PAGE_KEY = "next_page"

/**
 * Recent searches. While something is typed, only the ones containing it are listed, as
 * suggestions.
 */
@OptIn(ExperimentalFoundationApi::class)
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
            Text(
                text = stringResource(R.string.recent_searches),
                style = MaterialTheme.typography.titleSmallEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(horizontal = ScreenPadding, vertical = Spacing8)
                    .semantics { heading() }
            )
        }
        // Keyed, so removing an entry animates instead of making the rows below jump
        items(matches, key = { it.keyword }) { item ->
            val haptic = LocalHapticFeedback.current
            // A plain ListItem (not the onClick overload) so the long-press shortcut still works
            ListItem(
                modifier = Modifier
                    .animateItem()
                    .combinedClickable(
                        role = Role.Button,
                        onClick = { onHistoryItemClick(item.keyword) },
                        // Long-press still works as a shortcut; the ✕ button makes removal visible
                        onLongClickLabel = removeLabel,
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onHistoryItemRemove(item)
                        }
                    ),
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                leadingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_history_24),
                        contentDescription = null,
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
                headlineContent = {
                    Text(
                        text = item.keyword,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}

/**
 * Last item of the results while there are more pages. It stays in the list whether the page is
 * loading or has failed: changing the item count would make OnBottomReached ask again by itself.
 */
@Composable
private fun NextPageFooter(
    isLoading: Boolean,
    onRetry: () -> Unit,
) {
    if (isLoading) {
        MediaItemRowPlaceholder()
    } else {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            TextButton(onClick = onRetry, shapes = ButtonDefaults.shapes()) {
                Text(text = stringResource(R.string.retry))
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

    @Composable
    fun ItemView(item: BaseMediaList) {
        val userScore = item.node.myListStatus?.score ?: 0
        val status = item.node.myListStatus?.status
        val showScore = !uiState.hideScore

        val format = item.node.mediaFormat?.localized()
        val episodes = if (item.node.totalDuration().toStringPositiveValueOrNull() != null) {
            item.node.durationText()
        } else null
        val date = when (item) {
            is AnimeList -> item.node.startSeason?.seasonYearText()
            is MangaList -> item.node.startDate?.parseDateAndLocalize()
            else -> null
        }

        val posterKey = posterSharedKey(PosterSection.SEARCH, uiState.mediaType, item.node.id)
        MediaItemRow(
            title = item.node.userPreferredTitle(),
            imageUrl = item.node.mainPicture?.large,
            posterKey = posterKey,
            tags = listOfNotNull(format, episodes, date),
            meanScore = if (showScore) item.node.mean.toStringPositiveValueOrUnknown() else null,
            personalScore = userScore,
            status = status,
            onClick = dropUnlessResumed {
                navActionManager.toMediaDetails(
                    uiState.mediaType,
                    item.node.id,
                    posterUrl = item.node.mainPicture?.large,
                    posterKey = posterKey,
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
                    if (!isCompactScreen) {
                        val gridState = rememberLazyGridState()
                        gridState.OnBottomReached(buffer = 4) { event?.loadMore() }
                        LazyVerticalGrid(
                            // As many columns as fit: 2 on small tablets, more on large screens
                            columns = GridCells.Adaptive(minSize = MediaGridMinCellWidth),
                            modifier = Modifier.fillMaxSize(),
                            state = gridState,
                            contentPadding = contentPadding
                        ) {
                            items(
                                items = uiState.mediaList,
                                key = { it.node.id },
                                contentType = { "media" }
                            ) {
                                ItemView(item = it)
                            }
                            if (uiState.nextPage != null) {
                                item(
                                    key = NEXT_PAGE_KEY,
                                    span = { GridItemSpan(maxLineSpan) },
                                    contentType = "footer"
                                ) {
                                    NextPageFooter(
                                        isLoading = uiState.loadMore,
                                        onRetry = { event?.loadMore() }
                                    )
                                }
                            }
                        }
                    } else {
                        val listState = rememberLazyListState()
                        listState.OnBottomReached(buffer = 3) { event?.loadMore() }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState,
                            contentPadding = contentPadding
                        ) {
                            items(
                                items = uiState.mediaList,
                                key = { it.node.id },
                                contentType = { "media" }
                            ) {
                                ItemView(item = it)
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
