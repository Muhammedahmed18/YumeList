package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.material3.Button
import com.axiel7.moelist.ui.composables.largeSegmentedShapes
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.ShapeLargeIncreased
import com.axiel7.moelist.ui.theme.ShapeMedium
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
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
internal val PlusOneButtonHeight = ButtonHeightMedium
internal val PlusOneButtonMinWidth = 64.dp

/**
 * One row of the user list, search results, rankings and recommendations: an M3 Expressive
 * [SegmentedListItem] with the list's own margins and colour. Rows sit [ListItemDefaults.SegmentedGap] (2dp) apart and read as one grouped surface:
 * 24dp corners at the two ends of the list, 8dp ones in between, all of them large while pressed.
 *
 * Use `index = 0, count = 1` for a standalone, fully rounded card (e.g. the tablet grid).
 *
 * @param onClick null makes the row non-interactive (used by the loading placeholders)
 * @param onLongClickLabel what long-pressing does, read by screen readers
 */
@Composable
fun ListSegment(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    horizontalPadding: Dp = ListSegmentHorizontalPadding,
    leadingContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val itemModifier = modifier
        .fillMaxWidth()
        .padding(horizontal = horizontalPadding)
        .padding(top = if (index <= 0) 0.dp else ListItemDefaults.SegmentedGap)
    val shapes = largeSegmentedShapes(index = index, count = count)
    val colors = ListItemDefaults.segmentedColors(containerColor = containerColor)
    val contentPadding = PaddingValues(Spacing12)

    if (onClick != null) {
        SegmentedListItem(
            onClick = onClick,
            shapes = shapes,
            modifier = itemModifier.semantics { role = Role.Button },
            leadingContent = leadingContent,
            verticalAlignment = Alignment.CenterVertically,
            onLongClick = onLongClick,
            onLongClickLabel = onLongClickLabel,
            colors = colors,
            contentPadding = contentPadding,
            content = content,
        )
    } else {
        SegmentedListItem(
            shapes = shapes,
            modifier = itemModifier,
            leadingContent = leadingContent,
            verticalAlignment = Alignment.CenterVertically,
            colors = colors,
            contentPadding = contentPadding,
            content = content,
        )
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
 * "+1" tonal button, a tall rounded square whose corners tighten while pressed (M3 Expressive).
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
        shapes = ButtonDefaults.shapes(shape = ShapeLargeIncreased, pressedShape = ShapeMedium),
        // A minimum, not a fixed height, so large fonts aren't clipped
        modifier = modifier
            .heightIn(min = PlusOneButtonHeight)
            .widthIn(min = PlusOneButtonMinWidth),
        contentPadding = PaddingValues(horizontal = Spacing12),
    ) {
        Text(
            text = stringResource(R.string.plus_one),
            style = MaterialTheme.typography.titleMediumEmphasized,
            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        )
    }
}
