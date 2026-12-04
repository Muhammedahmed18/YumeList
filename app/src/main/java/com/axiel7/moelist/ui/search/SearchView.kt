package com.axiel7.moelist.ui.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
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
import com.axiel7.moelist.ui.composables.media.MediaItemRowPlaceholder
import com.axiel7.moelist.ui.composables.media.MediaItemRow
import com.axiel7.moelist.ui.composables.posterSharedKey
import com.axiel7.moelist.ui.composables.rememberLoadErrorState
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CloudOff
import com.axiel7.moelist.ui.icons.outlined.SearchOff
import com.axiel7.moelist.ui.icons.rounded.Close
import com.axiel7.moelist.utils.DateUtils.parseDateAndLocalize
import com.axiel7.moelist.utils.NumExtensions.toStringPositiveValueOrNull
import com.axiel7.moelist.utils.NumExtensions.toStringPositiveValueOrUnknown
import com.axiel7.moelist.ui.theme.IconSizeCompact
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.MediaGridMinCellWidth

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SearchHistoryList(
    history: List<SearchHistory>,
    onHistoryItemClick: (String) -> Unit,
    onHistoryItemRemove: (SearchHistory) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        // Keyed, so removing an entry animates instead of making the rows below jump
        items(history, key = { it.keyword }) { item ->
            val haptic = LocalHapticFeedback.current
            Row(
                modifier = Modifier
                    .animateItem()
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = { onHistoryItemClick(item.keyword) },
                        // Long-press still works as a shortcut; the ✕ button makes removal visible
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onHistoryItemRemove(item)
                        }
                    )
                    .padding(start = Spacing16, end = Spacing4, top = Spacing4, bottom = Spacing4),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_history_24),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(Spacing16))
                Text(
                    text = item.keyword,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onHistoryItemRemove(item) }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.remove_from_history),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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

    @Composable
    fun FilterRow() {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing12, horizontal = Spacing16),
            horizontalArrangement = Arrangement.spacedBy(Spacing8)
        ) {
            MediaType.entries.forEach {
                FilterChip(
                    selected = uiState.mediaType == it,
                    onClick = { event?.onChangeMediaType(it) },
                    label = {
                        Text(
                            text = it.localized(),
                            fontWeight = if (uiState.mediaType == it) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    leadingIcon = if (uiState.mediaType == it) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.round_check_24),
                                contentDescription = null,
                                modifier = Modifier.size(IconSizeCompact)
                            )
                        }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    border = null,
                    shape = MaterialTheme.shapes.medium
                )
            }
        }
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
        FilterRow()
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        if (showHistory) {
            SearchHistoryList(
                history = uiState.searchHistoryList,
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
                        description = stringResource(R.string.try_different_keywords, query)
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
                                contentType = { "media" }
                            ) {
                                ItemView(item = it)
                            }
                            if (uiState.isLoading) {
                                items(4, contentType = { "placeholder" }) {
                                    MediaItemRowPlaceholder()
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
                                contentType = { "media" }
                            ) {
                                ItemView(item = it)
                            }
                            if (uiState.isLoading) {
                                items(5, contentType = { "placeholder" }) {
                                    MediaItemRowPlaceholder()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
