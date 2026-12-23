package com.axiel7.moelist.ui.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.ui.theme.Motion
import kotlinx.coroutines.delay

/**
 * Fades and lifts the element in with an expressive spring, [index] steps after the screen
 * appears. Done in the draw phase, so the layout never shifts while things appear. Plays once:
 * coming back to the screen shows everything straight away.
 */
@Composable
fun Modifier.revealOnEnter(index: Int): Modifier {
    // Previews don't run the animation: show everything there
    val isPreview = LocalInspectionMode.current
    var revealed by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (isPreview || revealed) 1f else 0f) }
    val spec = Motion.spatial<Float>()
    LaunchedEffect(Unit) {
        if (!revealed) {
            delay(120L + index * 90L)
            progress.animateTo(1f, spec)
            revealed = true
        }
    }
    return graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * 24.dp.toPx()
    }
}
