package com.axiel7.moelist.ui.details.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.Stat
import com.axiel7.moelist.ui.composables.ShapedIcon
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.connectedGridShape
import com.axiel7.moelist.ui.theme.connectedRowShape
import com.axiel7.moelist.ui.theme.tabular
import com.axiel7.moelist.utils.NumExtensions.format

private val DistributionBarHeight = 40.dp
private val DistributionRowMinHeight = 56.dp
private val DistributionIconSize = 32.dp

/** Smallest share of the bar a status gets, so a tiny one can still be seen. */
private const val MIN_BAR_SHARE = 0.02f

private const val PLACEHOLDER_ROWS = 5

/**
 * Community status distribution (watching / completed / on hold / dropped / planned): one thick
 * bar split by status, over a list with each status's count and percentage.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailsStatusDistribution(
    stats: List<Stat<ListStatus>>?,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!isLoading && stats == null) return
    Column(modifier = modifier) {
        DetailsSectionTitle(text = stringResource(R.string.status_distribution))
        Column(
            modifier = Modifier.padding(horizontal = DetailsHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(DetailsTileGap),
        ) {
            if (isLoading || stats == null) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(DistributionBarHeight)
                        .clip(CircleShape)
                        .defaultPlaceholder(visible = true)
                )
                Spacer(modifier = Modifier.height(Spacing8))
                repeat(PLACEHOLDER_ROWS) { index ->
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(DistributionRowMinHeight)
                            .clip(connectedGridShape(index, column = 0, PLACEHOLDER_ROWS, columns = 1))
                            .defaultPlaceholder(visible = true)
                    )
                }
            } else {
                val total = remember(stats) { stats.sumOf { it.value.toDouble() } }
                if (total > 0) {
                    DistributionBar(stats = stats, total = total)
                    Spacer(modifier = Modifier.height(Spacing8))
                }
                stats.forEachIndexed { index, stat ->
                    StatusRow(
                        stat = stat,
                        total = total,
                        shape = connectedGridShape(index, column = 0, stats.size, columns = 1),
                    )
                }
            }
        }
    }
}

/** The whole community as one bar. Decorative: the list under it says the same. */
@Composable
private fun DistributionBar(
    stats: List<Stat<ListStatus>>,
    total: Double,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(DistributionBarHeight),
        horizontalArrangement = Arrangement.spacedBy(DetailsTileGap),
    ) {
        stats.forEachIndexed { index, stat ->
            Box(
                modifier = Modifier
                    .weight((stat.value.toDouble() / total).toFloat().coerceAtLeast(MIN_BAR_SHARE))
                    .fillMaxHeight()
                    .background(
                        color = stat.type.primaryColor(),
                        shape = connectedRowShape(
                            isFirst = index == 0,
                            isLast = index == stats.lastIndex,
                            outer = CornerSize(DistributionBarHeight / 2),
                        ),
                    )
            )
        }
    }
}

/** One status with its icon, count and share. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatusRow(
    stat: Stat<ListStatus>,
    total: Double,
    shape: Shape,
) {
    val percent = if (total > 0) stat.value.toDouble() / total * 100 else 0.0
    val count = stat.value.toInt()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, shape)
            .heightIn(min = DistributionRowMinHeight)
            .padding(horizontal = Spacing16, vertical = Spacing8)
            // One TalkBack item per status: label, count and percentage together
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing16),
    ) {
        ShapedIcon(
            icon = stat.type.icon,
            shape = MaterialShapes.Circle,
            size = DistributionIconSize,
            containerColor = stat.type.primaryColor(),
            contentColor = stat.type.onPrimaryColor(),
        )
        // Wraps with a large font: the numbers go under the name
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stat.type.localized(),
                style = MaterialTheme.typography.titleSmallEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing8),
            ) {
                Text(
                    text = count.format() ?: count.toString(),
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "%.1f%%".format(percent),
                    style = MaterialTheme.typography.titleMediumEmphasized.tabular(),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    // The percentages line up under each other
                    modifier = Modifier.widthIn(min = PercentMinWidth),
                )
            }
        }
    }
}

private val PercentMinWidth = 64.dp
