package com.axiel7.moelist.ui.season.composables

import androidx.compose.runtime.Composable
import com.axiel7.moelist.ui.composables.media.AnimeFormatOptions
import com.axiel7.moelist.ui.composables.media.MediaFormatSheetContent
import com.axiel7.moelist.ui.composables.media.PickerSheet
import com.axiel7.moelist.ui.season.SeasonChartEvent
import com.axiel7.moelist.ui.season.SeasonChartUiState

/**
 * Format filter for the season chart. The list itself is the shared
 * [MediaFormatSheetContent] (same as the anime / manga lists): picking a row applies straight
 * away, then the sheet closes (filtering is local, no reload).
 */
@Composable
fun SeasonChartFormatSheet(
    uiState: SeasonChartUiState,
    event: SeasonChartEvent?,
    onDismiss: () -> Unit,
) {
    PickerSheet(onDismiss = onDismiss) { choose ->
        MediaFormatSheetContent(
            options = AnimeFormatOptions,
            selected = uiState.selectedFormat,
            counts = uiState.formatCounts,
            context = uiState.season.seasonYearText(),
            onSelect = { format -> choose { event?.onChangeFormat(format) } },
        )
    }
}
