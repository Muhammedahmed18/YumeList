package com.axiel7.moelist.ui.composables.media

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.ui.composables.score.MeanScore
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Close
import com.axiel7.moelist.ui.theme.ContentMaxWidth
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.ShapeCard
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8

/**
 * The frame of a full-width media card: the poster on the left, [content] vertically centered
 * beside it and optional [trailing] actions at the end. The card is as tall as the poster.
 *
 * @param posterKey shared-transition key of the poster (see posterSharedKey); null = none
 * @param contentSpacing vertical space between the items of [content]
 * @param posterOverlay badges drawn over the poster; align them inside the Box
 * @param trailing actions in a full-height column at the end of the card
 */
@Composable
fun MediaCardRow(
    imageUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    posterKey: String? = null,
    contentSpacing: Dp = Spacing8,
    posterOverlay: @Composable BoxScope.() -> Unit = {},
    trailing: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    MediaCardFrame(onClick = onClick, modifier = modifier) {
        Row(modifier = Modifier.height(MEDIA_POSTER_SMALL_HEIGHT.dp)) {
            Box(
                modifier = Modifier.size(
                    width = MEDIA_POSTER_SMALL_WIDTH.dp,
                    height = MEDIA_POSTER_SMALL_HEIGHT.dp
                )
            ) {
                // MediaPoster clips itself (ShapePoster), so the corners stay rounded in the transition
                MediaPoster(
                    url = imageUrl,
                    showShadow = false,
                    sharedKey = posterKey,
                    modifier = Modifier.fillMaxSize()
                )
                posterOverlay()
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(
                        start = Spacing16,
                        // The trailing actions bring their own space
                        end = if (trailing == null) Spacing16 else 0.dp,
                        top = Spacing12,
                        bottom = Spacing12,
                    ),
                verticalArrangement = Arrangement.spacedBy(contentSpacing, Alignment.CenterVertically),
                content = content,
            )

            if (trailing != null) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        // Keeps any trailing action at least 48dp wide, even with a small icon
                        .widthIn(min = MinTouchTarget)
                        .padding(Spacing4),
                    verticalArrangement = Arrangement.SpaceBetween,
                    content = trailing,
                )
            }
        }
    }
}

/**
 * The card container of [MediaCardRow]: shape, tonal fill and outer margins. The loading
 * placeholder uses it with `onClick = null`, so both always look the same.
 */
@Composable
internal fun MediaCardFrame(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Full width on phones; capped at ContentMaxWidth and centred on tablets / foldables
    val frameModifier = modifier
        .fillMaxWidth()
        .wrapContentWidth(Alignment.CenterHorizontally)
        .widthIn(max = ContentMaxWidth)
        .fillMaxWidth()
        .padding(horizontal = ScreenPadding, vertical = Spacing8)
    val colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    )
    if (onClick != null) {
        Card(
            onClick = onClick,
            shape = ShapeCard,
            colors = colors,
            modifier = frameModifier,
            content = content,
        )
    } else {
        Card(
            shape = ShapeCard,
            colors = colors,
            modifier = frameModifier,
            content = content,
        )
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun MediaCardRowPreview() {
    MoeListTheme {
        Surface {
            MediaCardRow(
                imageUrl = null,
                onClick = {},
                trailing = {
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = null)
                    }
                },
            ) {
                Text(
                    text = "Frieren: Beyond Journey's End",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
                MeanScore(score = "9.31")
            }
        }
    }
}
