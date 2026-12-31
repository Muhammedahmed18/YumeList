package com.axiel7.moelist.ui.composables.media

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.unit.Dp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.ui.composables.SkeletonBox
import com.axiel7.moelist.ui.composables.score.PosterScoreChip
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing2
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Motion
import com.axiel7.moelist.ui.theme.ShapePoster
import com.axiel7.moelist.ui.theme.ShapeExtraSmall

const val MEDIA_ITEM_VERTICAL_HEIGHT = 220

private const val PosterAspectRatio =
    MEDIA_POSTER_SMALL_WIDTH.toFloat() / MEDIA_POSTER_SMALL_HEIGHT

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaItemVertical(
    title: String,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    // Shared-transition key of the poster (see posterSharedKey); null = no shared transition
    posterKey: String? = null,
    posterOverlay: @Composable (BoxScope.() -> Unit)? = null,
    // List status, shown as a coloured icon chip at the top-end corner of the poster
    status: ListStatus? = null,
    // Community mean score, shown as a chip at the bottom-start corner (null or 0 = hidden)
    score: Float? = null,
    subtitle: @Composable (() -> Unit)? = null,
    subtitle2: @Composable (() -> Unit)? = null,
    minLines: Int = 1,
    // Width of the poster, which keeps its 2:3 shape; null = as wide as the space it's given
    posterWidth: Dp? = MEDIA_POSTER_SMALL_WIDTH.dp,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    // What a long press does, for screen readers
    onLongClickLabel: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    // Press feedback: fast expressive spring so the poster "squishes" and bounces back
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = Motion.fastSpatial(),
        label = "scale"
    )

    Column(
        modifier = modifier
            .then(if (posterWidth != null) Modifier.width(posterWidth) else Modifier.fillMaxWidth())
            .sizeIn(minHeight = MEDIA_ITEM_VERTICAL_HEIGHT.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClickLabel = onLongClickLabel,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier.padding(bottom = Spacing8),
            contentAlignment = Alignment.BottomStart
        ) {
            // MediaPoster clips itself (ShapePoster), so the corners stay rounded in the transition
            MediaPoster(
                url = imageUrl,
                showShadow = false,
                sharedKey = posterKey,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(PosterAspectRatio)
            )

            if (score != null && score > 0f) {
                PosterScoreChip(
                    score = score,
                    modifier = Modifier
                        .padding(Spacing8)
                        .align(Alignment.BottomStart),
                )
            }

            posterOverlay?.invoke(this)

            if (status != null) {
                PosterStatusBadge(
                    status = status,
                    modifier = Modifier
                        .padding(Spacing8)
                        .align(Alignment.TopEnd),
                )
            }
        }

        Text(
            text = title,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing4),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelLargeEmphasized,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
            minLines = minLines
        )

        Column(
            modifier = Modifier.padding(top = Spacing2, start = Spacing4, end = Spacing4),
        ) {
            subtitle?.let { it() }
            subtitle2?.let { it() }
        }
    }
}

/** Loading skeleton of [MediaItemVertical]. [posterWidth] works the same way. */
@Composable
fun MediaItemVerticalPlaceholder(
    modifier: Modifier = Modifier,
    posterWidth: Dp? = MEDIA_POSTER_SMALL_WIDTH.dp,
) {
    Column(
        modifier = modifier
            .then(if (posterWidth != null) Modifier.width(posterWidth) else Modifier.fillMaxWidth())
            .sizeIn(minHeight = MEDIA_ITEM_VERTICAL_HEIGHT.dp),
        horizontalAlignment = Alignment.Start
    ) {
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(PosterAspectRatio),
            shape = ShapePoster,
        )

        Spacer(modifier = Modifier.height(Spacing8))

        repeat(2) { line ->
            SkeletonBox(
                modifier = Modifier
                    .padding(start = Spacing4, end = Spacing4, bottom = Spacing8)
                    .size(width = if (line == 0) 88.dp else 56.dp, height = 12.dp),
                shape = ShapeExtraSmall,
            )
        }
    }
}

@Preview
@Composable
fun MediaItemVerticalPreview() {
    MoeListTheme {
        Surface {
            Row(modifier = Modifier.padding(Spacing16)) {
                MediaItemVertical(
                    imageUrl = null,
                    title = "Modern Anime Title",
                    onClick = {}
                )
            }
        }
    }
}
