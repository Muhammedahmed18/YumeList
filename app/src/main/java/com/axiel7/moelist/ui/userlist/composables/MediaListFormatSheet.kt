package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.composables.media.AnimeFormatOptions
import com.axiel7.moelist.ui.composables.media.MangaFormatOptions
import com.axiel7.moelist.ui.composables.media.MediaFormatSheetContent
import com.axiel7.moelist.ui.userlist.UserMediaListEvent
import com.axiel7.moelist.ui.userlist.UserMediaListUiState
import kotlinx.coroutines.launch

/**
 * Format filter for the anime / manga lists, using the shared [MediaFormatSheetContent]
 * (same look as the season chart's sheet).
 *
 * The counts are for the status tab you're on, so the header shows that status ("Format ·
 * Watching"). Picking a row applies straight away, then the sheet slides away before closing
 * (it used to vanish without the slide).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaListFormatSheet(
    uiState: UserMediaListUiState,
    event: UserMediaListEvent?,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = remember { setOf(SheetValue.Hidden, SheetValue.Expanded) },
    )
    val scope = rememberCoroutineScope()

    fun close() {
        scope.launch { sheetState.hide() }.invokeOnCompletion { event?.toggleFormatSheet(false) }
    }

    ModalBottomSheet(
        onDismissRequest = { event?.toggleFormatSheet(false) },
        sheetState = sheetState,
    ) {
        MediaFormatSheetContent(
            options = if (uiState.mediaType == MediaType.ANIME) AnimeFormatOptions else MangaFormatOptions,
            selected = uiState.selectedFormat,
            counts = uiState.formatCounts,
            context = uiState.listStatus?.localized(),
            onSelect = { format ->
                if (format != uiState.selectedFormat) event?.onChangeFormat(format)
                close()
            },
        )
    }
}
