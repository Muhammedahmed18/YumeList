package com.axiel7.moelist.ui.fullposter

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.geometry.isUnspecified
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.center
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toOffset
import coil3.compose.AsyncImage
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.TonalBackButton
import com.axiel7.moelist.ui.composables.ViewInBrowserButton
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.ChevronLeft
import com.axiel7.moelist.ui.icons.rounded.ChevronRight
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Spacing20
import com.axiel7.moelist.ui.theme.tabular
import com.axiel7.moelist.utils.ContextExtensions.openLink
import kotlin.math.min
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Zoom limits of a picture; a double tap goes to [DOUBLE_TAP_ZOOM] and back. */
private const val MAX_ZOOM = 5f
private const val DOUBLE_TAP_ZOOM = 2.5f

/** Corner of a picture. */
private val PictureCorner = 28.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullPosterView(
    pictures: List<String>,
    navActionManager: NavActionManager,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState { pictures.size }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    TonalBackButton(onClick = navActionManager::goBack)
                },
                actions = {
                    ViewInBrowserButton(
                        onClick = {
                            pictures.getOrNull(pagerState.currentPage)?.let { url ->
                                context.openLink(url)
                            }
                        }
                    )
                }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .padding(it)
                .fillMaxSize()
        ) {
            HorizontalPager(
                modifier = Modifier.weight(1f),
                state = pagerState,
                pageSpacing = Spacing16,
                verticalAlignment = Alignment.CenterVertically
            ) { page ->
                ZoomablePicture(
                    url = pictures[page],
                    contentDescription = stringResource(
                        R.string.picture_position, page + 1, pictures.size
                    ),
                    isCurrentPage = pagerState.currentPage == page,
                )
            }

            if (pictures.size > 1) {
                PictureSelector(
                    current = pagerState.currentPage,
                    count = pictures.size,
                    onSelect = { page ->
                        scope.launch { pagerState.animateScrollToPage(page) }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = Spacing16),
                )
            }
        }//: Column
    }//: Scaffold
}

/** "2 / 12" between previous and next buttons: fits any number of pictures. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PictureSelector(
    current: Int,
    count: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier,
        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
    ) {
        IconButton(
            onClick = { onSelect(current - 1) },
            enabled = current > 0,
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = stringResource(R.string.previous_picture)
            )
        }
        val position = stringResource(R.string.picture_position, current + 1, count)
        Text(
            text = "${current + 1} / $count",
            style = MaterialTheme.typography.titleMediumEmphasized.tabular(),
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .padding(horizontal = Spacing20)
                .clearAndSetSemantics { contentDescription = position }
        )
        IconButton(
            onClick = { onSelect(current + 1) },
            enabled = current < count - 1,
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = stringResource(R.string.next_picture)
            )
        }
    }
}

/**
 * A picture that zooms with a pinch or a double tap and can be dragged while zoomed. At its
 * normal size one-finger drags are left to the pager, so swiping between pictures still works.
 */
@Composable
private fun ZoomablePicture(
    url: String,
    contentDescription: String,
    isCurrentPage: Boolean,
) {
    val scope = rememberCoroutineScope()
    val zoomSpec = Motion.spatial<Float>()
    var size by remember { mutableStateOf(IntSize.Zero) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var zoomJob by remember { mutableStateOf<Job?>(null) }
    // Known once the picture has loaded
    var pictureSize by remember { mutableStateOf(Size.Unspecified) }

    /** Keeps the picture's edges from being dragged inside the screen. */
    fun Offset.limitedTo(scale: Float): Offset {
        val maxX = size.width * (scale - 1f) / 2f
        val maxY = size.height * (scale - 1f) / 2f
        return Offset(x.coerceIn(-maxX, maxX), y.coerceIn(-maxY, maxY))
    }

    // Back to normal once another picture is showing
    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage) {
            zoomJob?.cancel()
            scale = 1f
            offset = Offset.Zero
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .onSizeChanged {
                size = it
                offset = offset.limitedTo(scale)
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var dragged = Offset.Zero
                    do {
                        val event = awaitPointerEvent()
                        val isPinch = event.changes.count { it.pressed } > 1
                        val pan = event.calculatePan()
                        dragged += pan
                        // A tap moves a little too: only a real drag counts
                        val isDrag = scale > 1f &&
                                dragged.getDistance() > viewConfiguration.touchSlop
                        if (isPinch || isDrag) {
                            zoomJob?.cancel()
                            val newScale = (scale * event.calculateZoom()).coerceIn(1f, MAX_ZOOM)
                            // Zooms around the fingers, not around the middle
                            val fingers = event.calculateCentroid(useCurrent = false)
                                .takeIf { it.isSpecified }
                                ?.minus(size.center.toOffset())
                                ?: Offset.Zero
                            offset = ((offset - fingers) * (newScale / scale) + fingers + pan)
                                .limitedTo(newScale)
                            scale = newScale
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { tap ->
                        val startScale = scale
                        val startOffset = offset
                        val endScale = if (startScale > 1f) 1f else DOUBLE_TAP_ZOOM
                        val endOffset = ((tap - size.center.toOffset()) * (1f - endScale))
                            .limitedTo(endScale)
                        zoomJob?.cancel()
                        zoomJob = scope.launch {
                            animate(0f, 1f, animationSpec = zoomSpec) { progress, _ ->
                                // The spring overshoots a little: never below the normal size
                                scale = (startScale + (endScale - startScale) * progress)
                                    .coerceAtLeast(1f)
                                offset = lerp(startOffset, endOffset, progress).limitedTo(scale)
                            }
                        }
                    }
                )
            }
    ) {
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
                // Inside the zoomed layer, so the margin and the corners grow with the picture
                .padding(horizontal = Spacing16)
                .clip(FittedPictureShape(pictureSize)),
            onSuccess = { pictureSize = it.painter.intrinsicSize },
            contentScale = ContentScale.Fit
        )
    }
}

/**
 * Rounds the corners of the picture itself: [ContentScale.Fit] leaves empty space beside or above
 * it, so the corners of the whole area are not the picture's.
 */
private data class FittedPictureShape(private val pictureSize: Size) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        if (pictureSize.isUnspecified || pictureSize.isEmpty()) {
            return Outline.Rectangle(size.toRect())
        }
        val scale = min(size.width / pictureSize.width, size.height / pictureSize.height)
        val fitted = pictureSize * scale
        val topLeft = Offset(
            x = (size.width - fitted.width) / 2f,
            y = (size.height - fitted.height) / 2f,
        )
        val corner = with(density) { PictureCorner.toPx() }
        return Outline.Rounded(RoundRect(Rect(topLeft, fitted), CornerRadius(corner)))
    }
}

@Preview
@Composable
fun FullPosterPreview() {
    MoeListTheme {
        Surface {
            FullPosterView(
                pictures = listOf("", ""),
                navActionManager = NavActionManager.rememberNavActionManager()
            )
        }
    }
}
