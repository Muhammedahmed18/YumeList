package com.axiel7.moelist.ui.details.sections

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Precision
import com.axiel7.moelist.ui.theme.Motion

/** Height of the blurred backdrop behind the top app bar and the hero. */
private val BackdropHeight: Dp = 440.dp

/** Pixels the poster is decoded at: enough under the blur, and small enough to reuse a loaded one. */
private const val BACKDROP_IMAGE_WIDTH = 200
private const val BACKDROP_IMAGE_HEIGHT = 300

private const val BACKDROP_ALPHA = 0.6f

/**
 * Blurred, color-tinted copy of the poster drawn behind the top app bar and the hero.
 *
 * - Decodes the poster small: it's blurred anyway, so it's cheap to load and draw. The poster tapped
 *   on the previous screen is usually still in memory at that size or larger.
 * - Fades in on a layer around the blur. Coil's own crossfade would change the image under the blur,
 *   which then has to be worked out again on every frame.
 * - Blur needs Android 12+ (RenderEffect). On older versions a soft primary-container tint is
 *   shown instead, so there's never an unblurred, noisy image behind the text.
 * - Fades out as the hero scrolls away. The scroll position is read inside `graphicsLayer`, so
 *   scrolling only redraws this layer and never recomposes the screen.
 * - Ends in the surface color, so it blends into the page (pure black in AMOLED mode).
 */
@Composable
fun DetailsBackdrop(
    imageUrl: String?,
    listState: LazyListState,
    // False while the page is opening: the first blur is slow enough to make that stutter
    isReady: Boolean,
    modifier: Modifier = Modifier,
) {
    val surface = MaterialTheme.colorScheme.surface
    val tint = MaterialTheme.colorScheme.primaryContainer
    val canBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(BackdropHeight)
            .graphicsLayer {
                val scrolled = if (listState.firstVisibleItemIndex == 0) {
                    listState.firstVisibleItemScrollOffset.toFloat()
                } else {
                    size.height
                }
                alpha = (1f - scrolled / size.height).coerceIn(0f, 1f)
            }
    ) {
        if (canBlur && !isReady) {
            // Nothing yet: the picture fades in once the page has opened
        } else if (canBlur && imageUrl != null) {
            val context = LocalContext.current
            val request = remember(context, imageUrl) {
                ImageRequest.Builder(context)
                    .data(imageUrl)
                    .size(BACKDROP_IMAGE_WIDTH, BACKDROP_IMAGE_HEIGHT)
                    .precision(Precision.INEXACT)
                    .crossfade(false)
                    .build()
            }
            // Saved, so coming back to the page doesn't fade it in again
            var isLoaded by rememberSaveable(imageUrl) { mutableStateOf(false) }
            val fade by animateFloatAsState(
                targetValue = if (isLoaded) 1f else 0f,
                animationSpec = Motion.effects(),
                label = "backdropFade",
            )
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onSuccess = { isLoaded = true },
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = BACKDROP_ALPHA * fade.coerceIn(0f, 1f) }
                    .blur(36.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(tint.copy(alpha = 0.35f))
            )
        }
        // Tint + fade into the page color
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to surface.copy(alpha = 0.25f),
                        0.55f to surface.copy(alpha = 0.7f),
                        1.0f to surface
                    )
                )
        )
    }
}
