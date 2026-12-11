package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import kotlinx.coroutines.launch

/**
 * List status picker, opened by the floating button when the list tabs are off. Same grouped
 * single-choice rows as the format sheet.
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
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val colors = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing16)
                .padding(bottom = Spacing16 + bottomPadding),
        ) {
            Text(
                text = stringResource(R.string.status),
                style = MaterialTheme.typography.titleLargeEmphasized,
                modifier = Modifier.padding(start = Spacing8, bottom = Spacing8),
            )

            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                statuses.forEachIndexed { index, status ->
                    val isSelected = status == selected
                    SegmentedListItem(
                        selected = isSelected,
                        onClick = {
                            // The haptic comes when the pager settles on the new page
                            onSelect(status)
                            scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                        },
                        shapes = ListItemDefaults.segmentedShapes(index = index, count = statuses.size),
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = colors.surfaceContainer,
                            selectedContainerColor = colors.secondaryContainer,
                            selectedContentColor = colors.onSecondaryContainer,
                            selectedLeadingContentColor = colors.primary,
                        ),
                        leadingContent = {
                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.Check else status.icon,
                                contentDescription = null,
                            )
                        },
                    ) {
                        Text(
                            text = status.localized(),
                            style = if (isSelected) MaterialTheme.typography.labelLargeEmphasized
                            else MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
