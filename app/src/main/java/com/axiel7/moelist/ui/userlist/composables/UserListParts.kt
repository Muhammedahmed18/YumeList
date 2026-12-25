package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.theme.ConnectedOuterCorner
import com.axiel7.moelist.ui.theme.ConnectedInnerCorner
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Motion

/*
 * Building blocks of the user list rows.
 */

// ---------------------------------------------------------------------------------------------
// Segmented list container
// ---------------------------------------------------------------------------------------------

/** Horizontal margin of the list items from the screen edge. */
val ListSegmentHorizontalPadding: Dp = Spacing12

/** Visible height of the +1 button, mirrored by the loading placeholder. */
internal val PlusOneButtonHeight = 40.dp
internal val PlusOneButtonMinWidth = 64.dp

/**
 * One row of an M3 Expressive *segmented* list: rows sit [ListItemDefaults.SegmentedGap] (2dp)
 * apart, only the first row has large top corners and only the last row has large bottom
 * corners, the rest use small 4dp corners, so the whole list reads as one grouped surface.
 *
 * - While pressed, all four corners animate to the large radius (the Expressive pressed shape).
 * - When rows are added, removed or reordered, the corners animate to their new position.
 * - The click ripple is clipped to the row's shape (no square ripple over the rounded card).
 *
 * Use `index = 0, count = 1` for a standalone, fully rounded card (e.g. the tablet grid).
 *
 * @param onClick null makes the row non-interactive (used by the loading placeholders)
 * @param onLongClickLabel what long-pressing does, read by screen readers
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListSegment(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFirst = index <= 0
    val isLast = index >= count - 1

    val cornerSpec = Motion.fastSpatial<Dp>()
    val topCorner = animateDpAsState(
        targetValue = if (isFirst || isPressed) ConnectedOuterCorner else ConnectedInnerCorner,
        animationSpec = cornerSpec,
        label = "segmentTopCorner"
    )
    val bottomCorner = animateDpAsState(
        targetValue = if (isLast || isPressed) ConnectedOuterCorner else ConnectedInnerCorner,
        animationSpec = cornerSpec,
        label = "segmentBottomCorner"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ListSegmentHorizontalPadding)
            .padding(top = if (isFirst) 0.dp else ListItemDefaults.SegmentedGap)
            // clip -> background -> clickable: the ripple is drawn inside the rounded shape
            // Corners are read in the layer block, so the animation doesn't recompose the row
            .graphicsLayer {
                shape = RoundedCornerShape(
                    topStart = topCorner.value,
                    topEnd = topCorner.value,
                    bottomStart = bottomCorner.value,
                    bottomEnd = bottomCorner.value,
                )
                clip = true
            }
            .background(containerColor)
            .then(
                if (onClick != null) {
                    Modifier.combinedClickable(
                        interactionSource = interactionSource,
                        indication = ripple(),
                        role = Role.Button,
                        onClick = onClick,
                        onLongClick = onLongClick,
                        onLongClickLabel = onLongClickLabel,
                    )
                } else Modifier
            )
    ) {
        content()
    }
}

// ---------------------------------------------------------------------------------------------
// Progress
// ---------------------------------------------------------------------------------------------

/** Thickness of the progress bar (the M3 default is 4dp). */
private val ProgressBarHeight = 12.dp

/**
 * Episode / chapter progress as a thick, rounded linear bar with a small gap before the track.
 * The fill grows smoothly when progress changes (e.g. after +1).
 *
 * @param progress 0..1
 */
@Composable
fun ListProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    height: Dp = ProgressBarHeight,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = Motion.spatial(),
        label = "listProgress"
    )
    LinearProgressIndicator(
        // The spring can overshoot slightly, keep it inside the track
        progress = { animatedProgress.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        color = color,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        strokeCap = StrokeCap.Round,
        gapSize = 3.dp,
        drawStopIndicator = {},
    )
}

// ---------------------------------------------------------------------------------------------
// +1 button
// ---------------------------------------------------------------------------------------------

/**
 * "+1" tonal button. Morphs to a rounded square while pressed (M3 Expressive pressed shape).
 *
 * @param description what it adds and to which title, read by screen readers instead of "+1"
 */
@Composable
fun PlusOneButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        // A minimum, not a fixed height, so large fonts aren't clipped
        modifier = modifier
            .heightIn(min = PlusOneButtonHeight)
            .widthIn(min = PlusOneButtonMinWidth),
        contentPadding = PaddingValues(horizontal = Spacing16),
    ) {
        Text(
            text = stringResource(R.string.plus_one),
            style = MaterialTheme.typography.titleSmallEmphasized,
            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        )
    }
}
