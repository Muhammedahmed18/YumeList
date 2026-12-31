package com.axiel7.moelist.ui.details.sections

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.ui.composables.ShapedIcon
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.connectedGridShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import com.axiel7.moelist.data.model.media.BaseMediaDetails
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.TrendingUp
import com.axiel7.moelist.ui.icons.rounded.EmojiEvents
import com.axiel7.moelist.ui.icons.rounded.Group
import com.axiel7.moelist.ui.icons.rounded.Star
import com.axiel7.moelist.utils.NumExtensions.format
import com.axiel7.moelist.utils.StringExtensions.toStringOrNull
import com.axiel7.moelist.utils.UNKNOWN_CHAR
import com.axiel7.moelist.ui.theme.IconSizeEmphasized
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.tabular
import com.axiel7.moelist.ui.theme.MinAutoSizeFontSize

private val ScoreIconSize = 48.dp
private val StatTileMinHeight = 52.dp

/** Width of the score tile, compared to the tiles beside it. */
private const val SCORE_TILE_WEIGHT = 0.8f

/**
 * The community score as the headline tile, with rank, popularity and members stacked beside it.
 * The four are **connected tiles**: 2dp apart, with large corners on the outside of the group and
 * small ones between tiles, so they read as one.
 *
 * Values shrink to fit (auto-size), so a long number like "1,234,567" never wraps or clips.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailsStatTiles(
    details: BaseMediaDetails?,
    hideScore: Boolean,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val tiles = listOf(
        StatTile(
            value = details?.rank?.let { "#$it" } ?: UNKNOWN_CHAR,
            label = stringResource(R.string.top_ranked),
            icon = Icons.Rounded.EmojiEvents,
        ),
        StatTile(
            value = details?.popularity?.let { "#$it" } ?: UNKNOWN_CHAR,
            label = stringResource(R.string.popularity),
            icon = Icons.AutoMirrored.Rounded.TrendingUp,
        ),
        StatTile(
            value = details?.numListUsers?.format() ?: UNKNOWN_CHAR,
            label = stringResource(R.string.members),
            icon = Icons.Rounded.Group,
        ),
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DetailsHorizontalPadding)
            // The score is as tall as the three tiles beside it
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(DetailsTileGap)
    ) {
        ScoreTile(
            value = details?.mean?.takeUnless { hideScore }.toStringOrNull() ?: UNKNOWN_CHAR,
            isLoading = isLoading,
            modifier = Modifier
                .weight(SCORE_TILE_WEIGHT)
                .fillMaxHeight()
                .clip(connectedGridShape(row = 0, column = 0, rows = 1, columns = 2)),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DetailsTileGap)
        ) {
            tiles.forEachIndexed { index, tile ->
                StatTileView(
                    tile = tile,
                    isLoading = isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(
                            connectedGridShape(
                                row = index,
                                column = 1,
                                rows = tiles.size,
                                columns = 2
                            )
                        )
                )
            }
        }
    }
}

private data class StatTile(
    val value: String,
    val label: String,
    val icon: ImageVector,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ScoreTile(
    value: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(R.string.score)
    val valueStyle = MaterialTheme.typography.displaySmallEmphasized
    Column(
        modifier = modifier
            .background(colors.tertiaryContainer)
            .defaultPlaceholder(visible = isLoading)
            // Read as one item by TalkBack: "Score, 8.61"
            .clearAndSetSemantics { if (!isLoading) contentDescription = "$label, $value" }
            .padding(Spacing12),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Same star colour as every other score in the app (PosterScoreChip)
        ShapedIcon(
            icon = Icons.Rounded.Star,
            shape = MaterialShapes.Sunny,
            size = ScoreIconSize,
            containerColor = colors.tertiary,
            contentColor = colors.onTertiary,
        )
        Text(
            text = value,
            style = valueStyle.tabular(),
            color = colors.onTertiaryContainer,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(
                minFontSize = MinAutoSizeFontSize,
                maxFontSize = valueStyle.fontSize
            ),
            modifier = Modifier.padding(top = Spacing4),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = colors.onTertiaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StatTileView(
    tile: StatTile,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val valueStyle = MaterialTheme.typography.titleMediumEmphasized
    Row(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .defaultPlaceholder(visible = isLoading)
            // Read as one item by TalkBack: "Popularity, #12"
            .clearAndSetSemantics {
                if (!isLoading) contentDescription = "${tile.label}, ${tile.value}"
            }
            .heightIn(min = StatTileMinHeight)
            .padding(horizontal = Spacing16, vertical = Spacing8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing12)
    ) {
        Icon(
            imageVector = tile.icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(IconSizeEmphasized)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tile.value,
                style = valueStyle.tabular(),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = MinAutoSizeFontSize,
                    maxFontSize = valueStyle.fontSize
                )
            )
            Text(
                text = tile.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
