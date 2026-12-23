package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.runtime.Composable
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.composables.media.AnimeFormatOptions
import com.axiel7.moelist.ui.composables.media.MangaFormatOptions
import com.axiel7.moelist.ui.composables.media.MediaFormatSheetContent
import com.axiel7.moelist.ui.composables.media.PickerSheet
import com.axiel7.moelist.ui.userlist.UserMediaListEvent
import com.axiel7.moelist.ui.userlist.UserMediaListUiState

/**
 * Format filter for the anime / manga lists, using the shared [MediaFormatSheetContent]
 * (same look as the season chart's sheet).
 *
 * The counts are for the status tab you're on, so the header names that status. Picking a row
 * applies straight away, then the sheet closes.
 */
@Composable
fun MediaListFormatSheet(
    uiState: UserMediaListUiState,
    event: UserMediaListEvent?,
) {
    PickerSheet(onDismiss = { event?.toggleFormatSheet(false) }) { choose ->
        MediaFormatSheetContent(
            options = if (uiState.mediaType == MediaType.ANIME) AnimeFormatOptions else MangaFormatOptions,
            selected = uiState.selectedFormat,
            counts = uiState.formatCounts,
            context = uiState.listStatus?.localized(),
            onSelect = { format -> choose { event?.onChangeFormat(format) } },
        )
    }
}
