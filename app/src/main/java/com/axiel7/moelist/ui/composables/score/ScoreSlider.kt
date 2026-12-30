package com.axiel7.moelist.ui.composables.score

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.scoreText
import kotlin.math.roundToInt
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.tabular

private const val MAX_SCORE = 10f

/** Converts a 0f..1f slider position to a whole 0..10 score. */
private fun Float.toScore() = (this * MAX_SCORE).roundToInt()

/** Score with its name on the left and the number on the right, over a slim slider. */
@Composable
fun ScoreSlider(
    score: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        // High-end Value Display (Compact Row)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Spacing4),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = score.scoreText().ifEmpty { "-" },
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (score > 0) score.toString() else "-",
                style = MaterialTheme.typography.headlineLargeEmphasized.tabular(),
                color = MaterialTheme.colorScheme.primary
            )
        }

        ScoreTrack(
            score = score,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            enabled = enabled,
        )
    }
}

/** The prominent version: [title] over the score's name, the number in a badge, a thick slider. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LargeScoreSlider(
    title: String,
    score: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing4),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = score.scoreText().ifEmpty { "-" },
                    style = MaterialTheme.typography.titleLargeEmphasized,
                )
            }
            Box(
                modifier = Modifier
                    // Grows with large text, and stays square so the shape keeps its form
                    .size(ScoreBadgeSize * LocalDensity.current.fontScale.coerceIn(1f, 1.5f))
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (score > 0) score.toString() else "-",
                    style = MaterialTheme.typography.headlineSmallEmphasized.tabular(),
                    color = colors.onPrimaryContainer,
                )
            }
        }

        ScoreTrack(
            score = score,
            onValueChange = onValueChange,
            enabled = enabled,
            isLarge = true,
        )
    }
}

private val ScoreBadgeSize = 56.dp

// M3 Expressive "Medium" slider
private val LargeTrackHeight = 40.dp
private val LargeTrackCorner = 12.dp
private val LargeThumbSize = DpSize(4.dp, 52.dp)

@Composable
private fun ScoreTrack(
    score: Int,
    onValueChange: (Int) -> Unit,
    enabled: Boolean,
    onValueChangeFinished: (() -> Unit)? = null,
    isLarge: Boolean = false,
) {
    val haptic = LocalHapticFeedback.current
    val scoreTextLabel = score.scoreText()
    // Screen readers say the score, not how far along the slider is
    val sliderLabel = stringResource(R.string.score)
    val sliderValue = if (score > 0) "$score, $scoreTextLabel"
    else stringResource(R.string.not_set)

    // material3 1.5's SliderState no longer takes a valueRange, so the slider works on the
    // default 0f..1f range and we map it to the 0..10 score (score / 10f <-> value * 10).
    // 9 steps = a stop at every whole score between 0 and 10.
    val sliderState = remember {
        SliderState(
            value = score / MAX_SCORE,
            steps = 9,
        )
    }

    // Keep the slider in sync when the score changes from outside (e.g. reset / loaded entry)
    LaunchedEffect(score) {
        if (sliderState.value.toScore() != score) {
            sliderState.value = score / MAX_SCORE
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val colors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.primary,
        activeTrackColor = MaterialTheme.colorScheme.primary,
        inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        activeTickColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f),
        inactiveTickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
    )

    // M3 Expressive slider: the thumb is a vertical handle that narrows while dragged,
    // the track is split around it with a gap, and a small dot marks every whole score.
    Slider(
        state = sliderState,
        enabled = enabled,
        modifier = Modifier.semantics {
            contentDescription = sliderLabel
            stateDescription = sliderValue
        },
        onValueChange = {
            sliderState.value = it
            val newValue = it.toScore()
            if (newValue != score) {
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onValueChange(newValue)
            }
        },
        onValueChangeFinished = onValueChangeFinished,
        colors = colors,
        interactionSource = interactionSource,
        thumb = {
            // The sliderState overload is hidden in material3 1.5 (binary compatibility
            // only); this one takes the orientation directly. Same expressive handle thumb.
            if (isLarge) {
                SliderDefaults.Thumb(
                    interactionSource = interactionSource,
                    isVertical = false,
                    colors = colors,
                    enabled = enabled,
                    thumbSize = LargeThumbSize,
                )
            } else {
                SliderDefaults.Thumb(
                    interactionSource = interactionSource,
                    isVertical = false,
                    colors = colors,
                    enabled = enabled,
                )
            }
        },
        track = { state ->
            if (isLarge) {
                SliderDefaults.Track(
                    sliderState = state,
                    trackCornerSize = LargeTrackCorner,
                    modifier = Modifier.height(LargeTrackHeight),
                    colors = colors,
                    enabled = enabled,
                )
            } else {
                SliderDefaults.Track(
                    sliderState = state,
                    colors = colors,
                    enabled = enabled,
                )
            }
        }
    )
}
