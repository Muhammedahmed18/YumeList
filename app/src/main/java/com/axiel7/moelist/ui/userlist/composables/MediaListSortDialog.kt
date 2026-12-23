package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.MediaSort
import com.axiel7.moelist.data.model.media.MediaSort.Companion.animeListSortItems
import com.axiel7.moelist.data.model.media.MediaSort.Companion.mangaListSortItems
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.composables.SheetHeader
import com.axiel7.moelist.ui.composables.media.PickerCheck
import com.axiel7.moelist.ui.composables.media.PickerOptionRow
import com.axiel7.moelist.ui.composables.media.PickerSheet
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.userlist.UserMediaListEvent
import com.axiel7.moelist.ui.userlist.UserMediaListUiState

@Composable
fun MediaListSortDialog(
    uiState: UserMediaListUiState,
    event: UserMediaListEvent?,
) {
    val sortOptions = remember(uiState.mediaType) {
        if (uiState.mediaType == MediaType.ANIME) animeListSortItems.toList()
        else mangaListSortItems.toList()
    }

    PickerSheet(onDismiss = { event?.toggleSortDialog(false) }) { choose ->
        MediaListSortContent(
            sortOptions = sortOptions,
            selectedSort = uiState.listSort,
            context = uiState.listStatus?.localized(),
            onSortClick = { sort -> choose { event?.onChangeSort(sort) } },
        )
    }
}

/**
 * Header, then one row per sort option with the direction it sorts in.
 *
 * @param context optional list status the choice is saved for, shown under the title
 */
@Composable
fun MediaListSortContent(
    sortOptions: List<MediaSort>,
    selectedSort: MediaSort?,
    onSortClick: (MediaSort) -> Unit,
    context: String? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // Landscape and large fonts: the options can be taller than the sheet
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing16)
            .padding(bottom = Spacing16)
    ) {
        SheetHeader(
            title = stringResource(R.string.sort_by),
            subtitle = context?.let { stringResource(R.string.sort_saved_for, it) },
        )

        Column(
            modifier = Modifier
                .padding(top = Spacing8)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            sortOptions.forEachIndexed { index, sort ->
                val isSelected = selectedSort == sort
                PickerOptionRow(
                    label = sort.localized(),
                    supportingText = sort.directionLabel(),
                    icon = sort.getIconPainter(),
                    selected = isSelected,
                    index = index,
                    count = sortOptions.size,
                    onClick = { onSortClick(sort) },
                    trailingContent = { PickerCheck(selected = isSelected) },
                )
            }
        }
    }
}

/** Which way the list is ordered; must match the sorting in the list ViewModel. */
@Composable
private fun MediaSort.directionLabel() = stringResource(
    when (this) {
        MediaSort.ANIME_TITLE, MediaSort.MANGA_TITLE -> R.string.sort_order_a_to_z
        MediaSort.SCORE, MediaSort.ANIME_SCORE, MediaSort.ANIME_NUM_USERS ->
            R.string.sort_order_highest
        MediaSort.UPDATED, MediaSort.ANIME_START_DATE, MediaSort.MANGA_START_DATE ->
            R.string.sort_order_newest
    }
)

@Composable
private fun MediaSort.getIconPainter(): Painter {
    return when (this) {
        MediaSort.ANIME_TITLE, MediaSort.MANGA_TITLE -> painterResource(R.drawable.round_title_24)
        MediaSort.SCORE, MediaSort.ANIME_SCORE -> painterResource(R.drawable.ic_round_details_star_24)
        MediaSort.UPDATED -> painterResource(R.drawable.ic_history_24)
        MediaSort.ANIME_START_DATE, MediaSort.MANGA_START_DATE -> painterResource(R.drawable.round_calendar_today_24)
        MediaSort.ANIME_NUM_USERS -> painterResource(R.drawable.ic_round_group_24)
    }
}

@Preview(showBackground = true)
@Composable
fun MediaListSortDialogPreview() {
    MoeListTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            MediaListSortContent(
                sortOptions = animeListSortItems.toList(),
                selectedSort = MediaSort.SCORE,
                onSortClick = {}
            )
        }
    }
}
