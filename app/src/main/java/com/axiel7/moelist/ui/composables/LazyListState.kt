package com.axiel7.moelist.ui.composables

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow

/** How many items before the end the next page is asked for, so a fast scroll doesn't wait for it. */
const val NEXT_PAGE_BUFFER = 10

/**
 * Extension function to load more items when the bottom is reached
 * @param buffer Tells how many items before it reaches the bottom of the list to call `onLoadMore`. This value should be >= 0
 * @param onLoadMore The code to execute when it reaches the bottom of the list
 * @author Manav Tamboli
 */
@Composable
fun LazyListState.OnBottomReached(
    buffer: Int = 0,
    onLoadMore: suspend () -> Unit
) {
    // Buffer must be positive.
    // Or our list will never reach the bottom.
    require(buffer >= 0) { "buffer cannot be negative, but was $buffer" }

    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
                ?: return@derivedStateOf true

            // subtract buffer from the total items
            lastVisibleItem.index >= layoutInfo.totalItemsCount - 1 - buffer
        }
    }

    // Always call the latest lambda, even though the effect below only starts once
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)

    LaunchedEffect(shouldLoadMore) {
        snapshotFlow { shouldLoadMore.value }
            .collect { if (it) currentOnLoadMore() }
    }
}

/**
 * Extension function to load more items when the bottom is reached
 * @param buffer Tells how many items before it reaches the bottom of the list to call `onLoadMore`. This value should be >= 0
 * @param onLoadMore The code to execute when it reaches the bottom of the list
 * @author Manav Tamboli
 */
@Composable
fun LazyGridState.OnBottomReached(
    buffer: Int = 0,
    onLoadMore: suspend () -> Unit
) {
    // Buffer must be positive.
    // Or our list will never reach the bottom.
    require(buffer >= 0) { "buffer cannot be negative, but was $buffer" }

    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
                ?: return@derivedStateOf true

            // subtract buffer from the total items
            lastVisibleItem.index >= layoutInfo.totalItemsCount - 1 - buffer
        }
    }

    // Always call the latest lambda, even though the effect below only starts once
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)

    LaunchedEffect(shouldLoadMore) {
        snapshotFlow { shouldLoadMore.value }
            .collect { if (it) currentOnLoadMore() }
    }
}