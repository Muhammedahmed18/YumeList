package com.axiel7.moelist.ui.profile.composables

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.ShapedIcon
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import com.axiel7.moelist.ui.composables.largeSegmentedShapes
import com.axiel7.moelist.ui.composables.preferences.SettingsGroup
import com.axiel7.moelist.ui.composables.preferences.settingsItemColors
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.MenuBook
import com.axiel7.moelist.ui.icons.outlined.CloudOff
import com.axiel7.moelist.ui.icons.rounded.Schedule
import com.axiel7.moelist.ui.theme.ConnectedGap
import com.axiel7.moelist.ui.theme.ShapeCardLarge
import com.axiel7.moelist.ui.theme.ShapeFull
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing20
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.connectedGridShape
import com.axiel7.moelist.ui.theme.connectedRowShape
import com.axiel7.moelist.ui.theme.tabular
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

/*
 * The statistics of one media type on the profile:
 *
 *   ┌ 128.4 days ─────────────┐  the time spent, or the chapters read
 *   ├────────┬───────┬────────┤  episodes / volumes, mean score, finish rate
 *   └────────┴───────┴────────┘
 *   ████████████████▓▓▒░          how the list splits between the statuses
 *   ┌ Watching        5   1% ┐
 *   │ ...                    │  one row per status; each opens that list
 *   └ Dropped        12   2% ┘
 */

/** One number of the summary. [value] is already formatted. */
data class ProfileMetric(
    @StringRes val labelRes: Int,
    val value: String,
)

private val DistributionBarHeight = 40.dp
private val HeadlineIconSize = 72.dp
private val StatusIconSize = 36.dp
private val StatusRowMinHeight = 60.dp
private val PercentMinWidth = 36.dp

/** Font scale above which three tiles no longer fit side by side. */
private const val STACKED_TILES_FONT_SCALE = 1.3f

/** Smallest share of the bar a non-empty status gets, so one title out of 800 still shows. */
private const val MinSegmentFraction = 0.02f
private val ErrorMinHeight = 240.dp

/** Both media types list the two "current" statuses first. */
fun profileStatuses(mediaType: MediaType): List<ListStatus> =
    ListStatus.listStatusValues(mediaType).toList()

/**
 * Summary, distribution bar and status rows.
 *
 * - Loading: the same layout with placeholders where the numbers go (nothing jumps on load).
 * - Error: one card with a Retry button.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProfileStats(
    mediaType: MediaType,
    counts: Map<ListStatus, Int>,
    metrics: List<ProfileMetric>,
    isLoading: Boolean,
    isError: Boolean,
    onRetry: () -> Unit,
    onStatusClick: (ListStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isError && !isLoading) {
        StatsError(onRetry = onRetry, modifier = modifier)
        return
    }

    val statuses = profileStatuses(mediaType)
    val total = statuses.sumOf { counts[it] ?: 0 }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing16),
    ) {
        Summary(
            icon = if (mediaType == MediaType.ANIME) Icons.Rounded.Schedule
            else Icons.AutoMirrored.Rounded.MenuBook,
            metrics = metrics,
            isLoading = isLoading,
        )
        DistributionBar(
            statuses = statuses,
            counts = counts,
            total = if (isLoading) 0 else total,
        )
        SettingsGroup {
            statuses.forEachIndexed { index, status ->
                val count = counts[status] ?: 0
                SegmentedListItem(
                    onClick = { onStatusClick(status) },
                    enabled = !isLoading,
                    modifier = Modifier.heightIn(min = StatusRowMinHeight),
                    verticalAlignment = Alignment.CenterVertically,
                    shapes = largeSegmentedShapes(index = index, count = statuses.size),
                    colors = settingsItemColors(),
                    leadingContent = {
                        ShapedIcon(
                            icon = status.icon,
                            shape = MaterialShapes.Circle,
                            size = StatusIconSize,
                            containerColor = status.primaryColor(),
                            contentColor = status.onPrimaryColor(),
                        )
                    },
                    trailingContent = {
                        StatusValue(count = count, total = total, isLoading = isLoading)
                    },
                ) {
                    Text(
                        text = status.localized(),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                    )
                }
            }
        }
    }
}

/**
 * Numbers about the list, in one connected block: the first of [metrics] big, the others in a row
 * under it (or below each other with a large font).
 */
@Composable
private fun Summary(
    icon: ImageVector,
    metrics: List<ProfileMetric>,
    isLoading: Boolean,
) {
    val others = metrics.drop(1)

    Column(verticalArrangement = Arrangement.spacedBy(ConnectedGap)) {
        HeadlineMetric(icon = icon, metric = metrics.first(), isLoading = isLoading)
        if (LocalDensity.current.fontScale > STACKED_TILES_FONT_SCALE) {
            others.forEachIndexed { index, metric ->
                MetricTile(
                    metric = metric,
                    isLoading = isLoading,
                    // The headline is the block's first row
                    shape = connectedGridShape(
                        row = index + 1,
                        column = 0,
                        rows = metrics.size,
                        columns = 1,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(ConnectedGap),
            ) {
                others.forEachIndexed { index, metric ->
                    MetricTile(
                        metric = metric,
                        isLoading = isLoading,
                        shape = connectedGridShape(
                            row = 1,
                            column = index,
                            rows = 2,
                            columns = others.size,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeadlineMetric(
    icon: ImageVector,
    metric: ProfileMetric,
    isLoading: Boolean,
) {
    val valueStyle = MaterialTheme.typography.displayMediumEmphasized
    Surface(
        shape = connectedGridShape(row = 0, column = 0, rows = 2, columns = 1),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing20, vertical = Spacing12),
            horizontalArrangement = Arrangement.spacedBy(Spacing12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // One TalkBack stop per number
            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {},
            ) {
                if (isLoading) {
                    ValuePlaceholder(width = 144.dp, height = 44.dp)
                } else {
                    Text(
                        text = metric.value,
                        style = valueStyle,
                        maxLines = 1,
                        // A long number in a large font gets smaller instead of being cut off
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = MaterialTheme.typography.titleLarge.fontSize,
                            maxFontSize = valueStyle.fontSize,
                        ),
                    )
                }
                Text(
                    text = stringResource(metric.labelRes),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            ShapedIcon(
                icon = icon,
                shape = MaterialShapes.Sunny,
                size = HeadlineIconSize,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun MetricTile(
    metric: ProfileMetric,
    isLoading: Boolean,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .semantics(mergeDescendants = true) {}
                .padding(horizontal = Spacing8, vertical = Spacing12),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isLoading) {
                ValuePlaceholder(width = 56.dp, height = 20.dp)
            } else {
                Text(
                    text = metric.value,
                    style = MaterialTheme.typography.titleLargeEmphasized.tabular(),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = stringResource(metric.labelRes),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ValuePlaceholder(width: Dp, height: Dp) {
    Box(
        modifier = Modifier
            .padding(vertical = Spacing4)
            .size(width = width, height = height)
            .defaultPlaceholder(visible = true)
    )
}

/** Decorative: the rows below say the same in text. */
@Composable
private fun DistributionBar(
    statuses: List<ListStatus>,
    counts: Map<ListStatus, Int>,
    total: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(DistributionBarHeight),
        horizontalArrangement = Arrangement.spacedBy(ConnectedGap),
    ) {
        if (total == 0) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest, ShapeFull)
            )
        } else {
            val shown = statuses.filter { (counts[it] ?: 0) > 0 }
            shown.forEachIndexed { index, status ->
                val share = (counts[status] ?: 0).toFloat() / total
                Box(
                    modifier = Modifier
                        .weight(share.coerceAtLeast(MinSegmentFraction))
                        .fillMaxHeight()
                        .background(
                            color = status.primaryColor(),
                            shape = connectedRowShape(
                                isFirst = index == 0,
                                isLast = index == shown.lastIndex,
                                outer = CornerSize(DistributionBarHeight / 2),
                            ),
                        )
                )
            }
        }
    }
}

/** A row's count and its share of the whole list. */
@Composable
private fun StatusValue(
    count: Int,
    total: Int,
    isLoading: Boolean,
) {
    if (isLoading) {
        Box(
            modifier = Modifier
                .size(width = 48.dp, height = 20.dp)
                .defaultPlaceholder(visible = true)
        )
        return
    }

    val percent = if (total == 0) 0 else (count * 100f / total).roundToInt()
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLargeEmphasized.tabular(),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            // A few titles in a long list would otherwise read as 0%
            text = if (count > 0 && percent == 0) "<1%" else "$percent%",
            style = MaterialTheme.typography.labelLarge.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            // The counts of all rows line up
            modifier = Modifier.widthIn(min = PercentMinWidth),
        )
    }
}

/** Replaces the whole block when the stats can't be loaded. */
@Composable
private fun StatsError(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = ShapeCardLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ErrorMinHeight),
            contentAlignment = Alignment.Center,
        ) {
            ErrorState(
                icon = Icons.Outlined.CloudOff,
                onAction = onRetry,
                compact = true,
            )
        }
    }
}
