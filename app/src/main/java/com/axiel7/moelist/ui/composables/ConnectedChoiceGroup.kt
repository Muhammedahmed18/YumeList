package com.axiel7.moelist.ui.composables

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.MoeListTheme

/**
 * Shapes for button [index] of [count] in a connected button group. A button on its own is
 * fully rounded.
 */
@Composable
fun connectedButtonShapes(index: Int, count: Int): ToggleButtonShapes = when {
    count == 1 -> ToggleButtonShapes(
        shape = CircleShape,
        pressedShape = ButtonGroupDefaults.connectedMiddleButtonPressShape,
        checkedShape = CircleShape,
    )

    index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    index == count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
}

/**
 * An M3 Expressive connected button group for a single choice: equal-width toggle buttons that
 * touch, with the outer corners fully rounded. The checked one fills with the accent colour and
 * its corners morph. All buttons are as tall as the tallest one.
 *
 * @param icon optional leading icon of a button, in the button's own icon slot
 * @param content the rest of a button, usually its label
 */
@Composable
fun <T> ConnectedChoiceGroup(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minButtonHeight: Dp = MinTouchTarget,
    icon: (@Composable (T) -> Unit)? = null,
    contentPadding: PaddingValues = ToggleButtonDefaults.contentPaddingFor(
        buttonSize = ToggleButtonDefaults.size,
        hasStartIcon = icon != null,
    ),
    colors: ToggleButtonColors = ToggleButtonDefaults.colors(),
    shapes: @Composable (index: Int, count: Int) -> ToggleButtonShapes = { index, count ->
        connectedButtonShapes(index, count)
    },
    content: @Composable RowScope.(T) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            // As tall as the tallest button, so they stay level when a label wraps
            .height(IntrinsicSize.Min)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        options.forEachIndexed { index, option ->
            ToggleButton(
                checked = selected == option,
                onCheckedChange = { onSelect(option) },
                enabled = enabled,
                shapes = shapes(index, options.size),
                colors = colors,
                icon = if (icon != null) {
                    { icon(option) }
                } else null,
                contentPadding = contentPadding,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = minButtonHeight)
                    // A one-of-several choice: TalkBack reads "radio button"
                    .semantics { role = Role.RadioButton },
            ) {
                content(option)
            }
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun ConnectedChoiceGroupPreview() {
    MoeListTheme {
        Surface {
            ConnectedChoiceGroup(
                options = listOf("Romaji", "English", "Japanese"),
                selected = "English",
                onSelect = {},
            ) { option ->
                Text(text = option, maxLines = 1)
            }
        }
    }
}
