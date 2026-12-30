package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.ui.composables.AppBottomSheet
import com.axiel7.moelist.ui.composables.SheetGroup
import com.axiel7.moelist.ui.composables.media.PickerOptionRow
import com.axiel7.moelist.ui.composables.rememberAppSheetState
import kotlinx.coroutines.launch

/**
 * List status picker, opened by the floating button when the list tabs are off.
 *
 * Picking a row applies straight away, then the sheet slides away before closing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusPickerSheet(
    statuses: List<ListStatus>,
    selected: ListStatus,
    onSelect: (ListStatus) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAppSheetState()
    val scope = rememberCoroutineScope()

    AppBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        title = stringResource(R.string.status),
    ) {
        SheetGroup(modifier = Modifier.selectableGroup()) {
            statuses.forEachIndexed { index, status ->
                PickerOptionRow(
                    label = status.localized(),
                    icon = rememberVectorPainter(status.icon),
                    selected = status == selected,
                    index = index,
                    count = statuses.size,
                    // The haptic comes when the pager settles on the new page
                    hasHaptic = false,
                    onClick = {
                        onSelect(status)
                        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                    },
                )
            }
        }
    }
}
