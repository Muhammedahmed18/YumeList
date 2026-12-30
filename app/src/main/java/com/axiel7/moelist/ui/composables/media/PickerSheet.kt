package com.axiel7.moelist.ui.composables.media

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath
import com.axiel7.moelist.ui.composables.AppBottomSheet
import com.axiel7.moelist.ui.composables.SheetGroup
import com.axiel7.moelist.ui.composables.rememberAppSheetState
import com.axiel7.moelist.ui.composables.sheetRowColors
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.theme.IconContainerSize
import com.axiel7.moelist.ui.theme.IconSizeDefault
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.Spacing8
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * Building blocks of the single-choice sheets (format filter, sort), so they look and close
 * the same way.
 */

/** Time for the selection morph to be seen before the sheet slides away. */
private const val DismissDelayMillis = 220L

private const val DisabledAlpha = 0.38f

/**
 * A bottom sheet that closes itself once a choice is made.
 *
 * @param title title of the sheet
 * @param subtitle optional quiet line under the title
 * @param content receives `choose`: pass it the change to apply. The change runs straight away,
 * then the sheet hides and [onDismiss] is called. Later taps are ignored while it closes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerSheet(
    title: String,
    onDismiss: () -> Unit,
    subtitle: String? = null,
    content: @Composable ColumnScope.(choose: (apply: () -> Unit) -> Unit) -> Unit,
) {
    val sheetState = rememberAppSheetState()
    val scope = rememberCoroutineScope()
    var isClosing by remember { mutableStateOf(false) }

    AppBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        title = title,
        subtitle = subtitle,
    ) {
        content { apply ->
            if (!isClosing) {
                isClosing = true
                apply()
                scope.launch {
                    delay(DismissDelayMillis)
                    sheetState.hide()
                }.invokeOnCompletion { onDismiss() }
            }
        }
    }
}

/**
 * One choice of a connected single-choice group. Put the rows in a [SheetGroup] with
 * `selectableGroup()`. The picked row has a check at the end, after [trailingContent].
 *
 * @param index position of the row in its group, which decides its corners
 * @param count number of rows in the group
 * @param hasHaptic false when picking the row causes a haptic somewhere else
 */
@Composable
fun PickerOptionRow(
    label: String,
    icon: Painter,
    selected: Boolean,
    onClick: () -> Unit,
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    supportingText: String? = null,
    hasHaptic: Boolean = true,
    trailingContent: @Composable (() -> Unit)? = null,
) {
    val haptic = LocalHapticFeedback.current

    SegmentedListItem(
        selected = selected,
        onClick = {
            if (hasHaptic) haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onClick()
        },
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        modifier = modifier,
        enabled = enabled,
        colors = sheetRowColors(),
        leadingContent = {
            PickerOptionIcon(icon = icon, selected = selected, enabled = enabled)
        },
        supportingContent = supportingText?.let { text -> { Text(text = text) } },
        trailingContent = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                trailingContent?.invoke()
                PickerCheck(selected = selected)
            }
        },
    ) {
        Text(
            text = label,
            style = if (selected) MaterialTheme.typography.titleMediumEmphasized
            else MaterialTheme.typography.bodyLarge,
        )
    }
}

/** Shows which row is picked. Its space is always kept, so the text and counts don't move. */
@Composable
private fun PickerCheck(selected: Boolean) {
    Box(modifier = Modifier.size(IconSizeDefault)) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
            )
        }
    }
}

/**
 * Icon in a circle that morphs into the 4-sided cookie (with a quarter turn) when selected.
 * The icon itself stays upright.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PickerOptionIcon(
    icon: Painter,
    selected: Boolean,
    enabled: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie4Sided) }

    val morphProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = Motion.fastSpatial(),
        label = "iconMorph"
    )
    val rotation by animateFloatAsState(
        targetValue = if (selected) 90f else 0f,
        animationSpec = Motion.fastSpatial(),
        label = "iconRotation"
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.surfaceContainerHighest,
        animationSpec = Motion.fastEffects(),
        label = "iconContainerColor"
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            selected -> colors.onPrimary
            enabled -> colors.onSurfaceVariant
            else -> colors.onSurface.copy(alpha = DisabledAlpha)
        },
        animationSpec = Motion.fastEffects(),
        label = "iconColor"
    )

    Box(
        modifier = Modifier.size(IconContainerSize),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(IconContainerSize)
                .graphicsLayer { rotationZ = rotation }
                // Springs overshoot; keep the morph inside its valid 0..1 range
                .clip(MorphShape(morph, morphProgress.coerceIn(0f, 1f)))
                .background(containerColor)
        )
        Icon(
            painter = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(IconSizeMedium)
        )
    }
}

/** Shape that draws a [Morph] at a given progress, scaled to the layout size. */
private class MorphShape(
    private val morph: Morph,
    private val progress: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        // MaterialShapes are normalized to a 0..1 box, so scale to the layout size
        val path = morph.toPath(progress).asComposePath()
        path.transform(Matrix().apply { scale(size.width, size.height) })
        return Outline.Generic(path)
    }
}
