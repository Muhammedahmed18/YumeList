package com.axiel7.moelist.ui.season.composables

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.MediaSort
import com.axiel7.moelist.ui.composables.AppBottomSheet
import com.axiel7.moelist.ui.composables.GroupLabel
import com.axiel7.moelist.ui.composables.LargeActionButton
import com.axiel7.moelist.ui.composables.SheetChoiceGroup
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Autorenew
import com.axiel7.moelist.ui.icons.rounded.NewReleases
import com.axiel7.moelist.ui.icons.rounded.People
import com.axiel7.moelist.ui.icons.rounded.RestartAlt
import com.axiel7.moelist.ui.icons.rounded.Star
import com.axiel7.moelist.ui.season.SeasonChartEvent
import com.axiel7.moelist.ui.season.SeasonChartUiState
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Spacing8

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

    AppBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        title = stringResource(R.string.filters),
        action = {
            FilledTonalButton(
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
        },
        bottomBar = {
            LargeActionButton(
                text = stringResource(R.string.apply),
                onClick = {
                    event?.onChangeSort(draftSort)
                    event?.onChangeIsNew(draftIsNew)
                    onApply()
                },
                enabled = hasChanges,
            )
        },
    ) {
        GroupLabel(
            text = stringResource(R.string.show),
            // The header already leaves a gap
            contentPadding = PaddingValues(start = Spacing8, bottom = Spacing8),
        )
        FilterChoices(
            options = listOf(
                FilterOption(true, stringResource(R.string.new_anime), Icons.Rounded.NewReleases),
                FilterOption(false, stringResource(R.string.continuing_anime), Icons.Rounded.Autorenew),
            ),
            selected = draftIsNew,
            onSelect = { draftIsNew = it },
        )

        // Both sort from highest to lowest, so the direction is named once
        GroupLabel(
            text = stringResource(R.string.sort_by) + " · " + stringResource(R.string.sort_order_highest)
        )
        FilterChoices(
            options = listOf(
                FilterOption(MediaSort.ANIME_NUM_USERS, stringResource(R.string.members), Icons.Rounded.People),
                FilterOption(MediaSort.ANIME_SCORE, stringResource(R.string.score), Icons.Rounded.Star),
            ),
            selected = if (draftSort == MediaSort.ANIME_SCORE) draftSort else MediaSort.ANIME_NUM_USERS,
            onSelect = { draftSort = it },
        )
    }
}

private class FilterOption<T>(
    val value: T,
    val label: String,
    val icon: ImageVector,
)

@Composable
private fun <T> FilterChoices(
    options: List<FilterOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val haptic = LocalHapticFeedback.current

    SheetChoiceGroup(
        options = options,
        selected = options.first { it.value == selected },
        onSelect = {
            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onSelect(it.value)
        },
        icon = { option ->
            Icon(
                imageVector = option.icon,
                contentDescription = null,
                modifier = Modifier.size(IconSizeMedium),
            )
        },
    ) { option ->
        Text(text = option.label)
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
