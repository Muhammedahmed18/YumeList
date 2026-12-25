package com.axiel7.moelist.ui.composables

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.tabular
import kotlin.math.roundToInt

/**
 * A number whose digits roll when it changes. Until the first change it's a single plain [Text]: a
 * list shows many of these, and most never change, so they don't pay for one animation per digit.
 */
@Composable
fun RollingNumberText(
    targetValue: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle.Default,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified
) {
    // The number on screen. It trails targetValue by one composition, so that on the first change
    // the animated digits are first composed with the old number and have something to roll from
    var shownValue by remember { mutableIntStateOf(targetValue) }
    var isIncreasing by remember { mutableStateOf(true) }
    var hasRolled by remember { mutableStateOf(false) }
    // Baseline of the plain number, kept for the rolling one: its sliding digits would move it
    var baseline by remember { mutableIntStateOf(0) }

    LaunchedEffect(targetValue) {
        if (targetValue != shownValue) {
            isIncreasing = targetValue > shownValue
            shownValue = targetValue
            hasRolled = true
        }
    }

    val targetString = shownValue.toString()
    // Tabular figures: every digit has the same width, so the number doesn't jitter as it rolls
    val digitStyle = remember(style) { style.tabular() }

    if (!hasRolled && targetValue == shownValue) {
        Text(
            text = targetString,
            modifier = modifier,
            style = digitStyle,
            fontWeight = fontWeight,
            color = color,
            onTextLayout = { baseline = it.firstBaseline.roundToInt() }
        )
        return
    }

    // Read once here: AnimatedContent's transitionSpec isn't @Composable.
    // Small element -> fast specs; the slide gets a subtle expressive bounce.
    val digitSlide = Motion.fastSpatial<IntOffset>()
    val digitFade = Motion.fastEffects<Float>()

    Row(
        modifier = modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            val lines: Map<AlignmentLine, Int> =
                if (baseline > 0) mapOf(FirstBaseline to baseline) else emptyMap()
            layout(placeable.width, placeable.height, lines) { placeable.place(0, 0) }
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        targetString.forEachIndexed { index, char ->
            // Use the index and total length as a key logic to keep digits aligned from the right
            // This ensures that when 1157 becomes 1158, only the last digit's state changes
            val key = targetString.length - index
            AnimatedContent(
                targetState = char to key,
                transitionSpec = {
                    if (isIncreasing) {
                        (slideInVertically(digitSlide) { height -> height } + fadeIn(digitFade))
                            .togetherWith(slideOutVertically(digitSlide) { height -> -height } + fadeOut(digitFade))
                    } else {
                        (slideInVertically(digitSlide) { height -> -height } + fadeIn(digitFade))
                            .togetherWith(slideOutVertically(digitSlide) { height -> height } + fadeOut(digitFade))
                    }
                },
                label = "digitAnimation"
            ) { (animatedDigit, _) ->
                Text(
                    text = animatedDigit.toString(),
                    style = digitStyle,
                    fontWeight = fontWeight,
                    color = color
                )
            }
        }
    }
}
