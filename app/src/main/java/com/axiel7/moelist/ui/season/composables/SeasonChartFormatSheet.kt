package com.axiel7.moelist.ui.season.composables

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.axiel7.moelist.R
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
    PickerSheet(
        title = stringResource(R.string.format),
        subtitle = stringResource(R.string.format_counts_for, uiState.season.seasonYearText()),
        onDismiss = onDismiss,
    ) { choose ->
        MediaFormatSheetContent(
            options = AnimeFormatOptions,
            selected = uiState.selectedFormat,
            counts = uiState.formatCounts,
            onSelect = { format -> choose { event?.onChangeFormat(format) } },
        )
    }
}
