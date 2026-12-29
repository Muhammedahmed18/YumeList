package com.axiel7.moelist.ui.composables

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ShapeSmall
import com.axiel7.moelist.ui.theme.ShapeFull
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8

/** A pulsing block that stands in for content still loading. [modifier] gives it its size. */
@Composable
fun SkeletonBox(
    modifier: Modifier,
    shape: Shape = ShapeSmall,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .skeleton()
    )
}

/**
 * Lightweight loading skeleton: covers the element with a softly pulsing surface color.
 *
 * Replaces the `placeholder-material3` shimmer library and the old `composed {}` shimmer
 * modifiers. It's a [Modifier.Node], so the pulse only re-draws (no recomposition every
 * frame, no per-modifier composition), and it stops animating as soon as [visible] is false.
 *
 * @param visible when true the content is hidden behind the pulsing skeleton
 * @param shape outline of the skeleton (use [RectangleShape] if the element is already clipped)
 */
@Composable
fun Modifier.skeleton(
    visible: Boolean = true,
    shape: Shape = RectangleShape,
): Modifier = skeleton(visible = { visible }, shape = shape)

/**
 * Same, for a [visible] that is state and changes often (e.g. an image loading): it's read by the
 * modifier itself, so a change only redraws the element instead of recomposing it.
 */
@Composable
fun Modifier.skeleton(
    visible: () -> Boolean,
    shape: Shape = RectangleShape,
): Modifier = this then SkeletonElement(
    visible = visible,
    baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    highlightColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    shape = shape,
)

private data class SkeletonElement(
    val visible: () -> Boolean,
    val baseColor: Color,
    val highlightColor: Color,
    val shape: Shape,
) : ModifierNodeElement<SkeletonNode>() {
    override fun create() = SkeletonNode(visible, baseColor, highlightColor, shape)

    override fun update(node: SkeletonNode) {
        node.update(visible, baseColor, highlightColor, shape)
    }
}

private class SkeletonNode(
    private var visible: () -> Boolean,
    private var baseColor: Color,
    private var highlightColor: Color,
    private var shape: Shape,
) : Modifier.Node(), DrawModifierNode, ObserverModifierNode {

    private val pulse = Animatable(0f)
    private var pulseJob: Job? = null
    private var isVisible = false

    override fun onAttach() {
        readVisible()
    }

    override fun onObservedReadsChanged() {
        readVisible()
    }

    override fun onDetach() {
        // The node's coroutineScope is cancelled automatically on detach
        pulseJob = null
    }

    fun update(visible: () -> Boolean, baseColor: Color, highlightColor: Color, shape: Shape) {
        this.visible = visible
        this.baseColor = baseColor
        this.highlightColor = highlightColor
        this.shape = shape
        readVisible()
    }

    private fun readVisible() {
        if (!isAttached) return
        observeReads { isVisible = visible() }
        if (isVisible) {
            startPulse()
        } else {
            pulseJob?.cancel()
            pulseJob = null
        }
        invalidateDraw()
    }

    private fun startPulse() {
        if (pulseJob?.isActive == true) return
        pulseJob = coroutineScope.launch {
            pulse.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(Motion.DurationPulseMillis, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
            )
        }
    }

    override fun ContentDrawScope.draw() {
        if (!isVisible) {
            drawContent()
            return
        }
        // Reading pulse.value here only invalidates the draw phase
        val color = lerp(baseColor, highlightColor, pulse.value)
        if (shape === RectangleShape) {
            drawRect(color)
        } else {
            drawOutline(shape.createOutline(size, layoutDirection, this), color)
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun SkeletonBoxPreview() {
    MoeListTheme {
        Surface {
            Column(
                modifier = Modifier.padding(Spacing16),
                verticalArrangement = Arrangement.spacedBy(Spacing8),
            ) {
                SkeletonBox(modifier = Modifier.size(width = 180.dp, height = 20.dp))
                SkeletonBox(modifier = Modifier.size(width = 120.dp, height = 16.dp))
                SkeletonBox(
                    modifier = Modifier
                        .width(72.dp)
                        .height(32.dp),
                    shape = ShapeFull,
                )
            }
        }
    }
}
