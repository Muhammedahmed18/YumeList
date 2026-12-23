package com.axiel7.moelist.ui.season.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.MediaSort
import com.axiel7.moelist.ui.composables.GroupLabel
import com.axiel7.moelist.ui.composables.LargeActionButton
import com.axiel7.moelist.ui.composables.SheetHeader
import com.axiel7.moelist.ui.composables.media.PickerCheck
import com.axiel7.moelist.ui.composables.media.PickerOptionRow
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Autorenew
import com.axiel7.moelist.ui.icons.rounded.NewReleases
import com.axiel7.moelist.ui.icons.rounded.People
import com.axiel7.moelist.ui.icons.rounded.RestartAlt
import com.axiel7.moelist.ui.icons.rounded.Star
import com.axiel7.moelist.ui.season.SeasonChartEvent
import com.axiel7.moelist.ui.season.SeasonChartUiState
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Spacing24

private val DefaultSort = MediaSort.ANIME_NUM_USERS
private const val DEFAULT_IS_NEW = true

/**
 * Season chart filters: what to show (new / continuing) and how to sort.
 *
 * Season and year moved to their own sheet (the season name on the floating toolbar), so this
 * one is short. Choices are drafts until Apply, which is only enabled when something actually
 * changed (no pointless reload). Reset goes back to the defaults (New, Members).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeasonChartFilterSheet(
    uiState: SeasonChartUiState,
    event: SeasonChartEvent?,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState,
) {
    // Draft state: changes only commit to the ViewModel when Apply is pressed
    var draftSort by remember { mutableStateOf(uiState.sort) }
    var draftIsNew by remember { mutableStateOf(uiState.isNew) }
    val hasChanges = draftSort != uiState.sort || draftIsNew != uiState.isNew
    val isDefault = draftSort == DefaultSort && draftIsNew == DEFAULT_IS_NEW

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // Landscape and large fonts: Apply must stay reachable
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing16)
                .padding(bottom = Spacing16)
        ) {
            SheetHeader(
                title = stringResource(R.string.filters),
                action = {
                    TextButton(
                        onClick = {
                            draftSort = DefaultSort
                            draftIsNew = DEFAULT_IS_NEW
                        },
                        enabled = !isDefault,
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize)
                        )
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(text = stringResource(R.string.reset))
                    }
                }
            )

            GroupLabel(stringResource(R.string.show))
            OptionGroup(
                options = listOf(
                    FilterOption(stringResource(R.string.new_anime), Icons.Rounded.NewReleases),
                    FilterOption(stringResource(R.string.continuing_anime), Icons.Rounded.Autorenew),
                ),
                selectedIndex = if (draftIsNew) 0 else 1,
                onSelect = { draftIsNew = it == 0 },
            )

            GroupLabel(stringResource(R.string.sort_by))
            OptionGroup(
                options = listOf(
                    FilterOption(
                        label = stringResource(R.string.members),
                        icon = Icons.Rounded.People,
                        supportingText = stringResource(R.string.sort_order_highest),
                    ),
                    FilterOption(
                        label = stringResource(R.string.score),
                        icon = Icons.Rounded.Star,
                        supportingText = stringResource(R.string.sort_order_highest),
                    ),
                ),
                selectedIndex = if (draftSort == MediaSort.ANIME_SCORE) 1 else 0,
                onSelect = {
                    draftSort = if (it == 1) MediaSort.ANIME_SCORE else MediaSort.ANIME_NUM_USERS
                },
            )

            Spacer(Modifier.height(Spacing24))

            LargeActionButton(
                text = stringResource(R.string.apply),
                onClick = {
                    event?.onChangeSort(draftSort)
                    event?.onChangeIsNew(draftIsNew)
                    onApply()
                },
                enabled = hasChanges,
            )
        }
    }
}

private class FilterOption(
    val label: String,
    val icon: ImageVector,
    val supportingText: String? = null,
)

/** A connected single-choice group, with the same rows as the list sheets. */
@Composable
private fun OptionGroup(
    options: List<FilterOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = index == selectedIndex
            PickerOptionRow(
                label = option.label,
                supportingText = option.supportingText,
                icon = rememberVectorPainter(option.icon),
                selected = isSelected,
                index = index,
                count = options.size,
                onClick = { onSelect(index) },
                trailingContent = { PickerCheck(selected = isSelected) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun SeasonChartFilterSheetPreview() {
    MoeListTheme {
        Surface {
            SeasonChartFilterSheet(
                uiState = SeasonChartUiState(),
                event = null,
                onApply = {},
                onDismiss = {},
                sheetState = rememberBottomSheetState(SheetValue.Hidden),
            )
        }
    }
}
