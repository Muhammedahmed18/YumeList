package com.axiel7.moelist.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.ShapeLargeIncreased
import com.axiel7.moelist.ui.theme.ShapeMedium
import com.axiel7.moelist.ui.theme.ShapeSmall
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.connectedRowShape

/*
 * Rows and buttons for the inside of an AppBottomSheet. A sheet is surfaceContainerLow, so these
 * sit on surfaceContainerHigh: one step up (surfaceContainer) is hard to tell from the sheet.
 */

/** Colours of the grouped rows of a sheet, both plain and single-choice. */
@Composable
fun sheetRowColors(): ListItemColors {
    val colors = MaterialTheme.colorScheme
    return ListItemDefaults.segmentedColors(
        containerColor = colors.surfaceContainerHigh,
        supportingContentColor = colors.onSurfaceVariant,
        trailingContentColor = colors.onSurfaceVariant,
        disabledContainerColor = colors.surfaceContainerHigh.copy(alpha = 0.5f),
        selectedContainerColor = colors.secondaryContainer,
        selectedContentColor = colors.onSecondaryContainer,
        selectedSupportingContentColor = colors.onSecondaryContainer,
        selectedTrailingContentColor = colors.onSecondaryContainer,
    )
}

/** A block of grouped rows, with the M3 Expressive 2dp gap between them. */
@Composable
fun SheetGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        content = content,
    )
}

@Composable
fun sheetToggleColors(): ToggleButtonColors = ToggleButtonDefaults.colors(
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
)

/**
 * Shapes of button [index] of [count] in a sheet's connected group. The corners are fixed rather
 * than fully round: these buttons are tall, and a round one would turn into a circle.
 */
@Composable
fun sheetButtonShapes(index: Int, count: Int): ToggleButtonShapes = ToggleButtonShapes(
    shape = connectedRowShape(
        isFirst = index == 0,
        isLast = index == count - 1,
        outer = ShapeLargeIncreased.topStart,
        inner = ShapeSmall.topStart,
    ),
    pressedShape = ShapeMedium,
    checkedShape = ShapeLargeIncreased,
)

/** [ConnectedChoiceGroup] in a sheet's colours, shapes and size. */
@Composable
fun <T> SheetChoiceGroup(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minButtonHeight: Dp = ButtonHeightMedium,
    icon: (@Composable (T) -> Unit)? = null,
    content: @Composable RowScope.(T) -> Unit,
) {
    ConnectedChoiceGroup(
        options = options,
        selected = selected,
        onSelect = onSelect,
        modifier = modifier,
        enabled = enabled,
        minButtonHeight = minButtonHeight,
        icon = icon,
        contentPadding = PaddingValues(horizontal = Spacing4, vertical = Spacing8),
        colors = sheetToggleColors(),
        shapes = { index, count -> sheetButtonShapes(index, count) },
        content = content,
    )
}
