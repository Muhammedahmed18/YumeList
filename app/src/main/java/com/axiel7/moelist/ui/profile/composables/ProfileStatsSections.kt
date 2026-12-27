package com.axiel7.moelist.ui.profile.composables

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.composables.ErrorState
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import com.axiel7.moelist.ui.composables.preferences.SettingsGroup
import com.axiel7.moelist.ui.composables.preferences.settingsItemColors
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CloudOff
import com.axiel7.moelist.ui.theme.CardPadding
import com.axiel7.moelist.ui.theme.IconSizeDefault
import com.axiel7.moelist.ui.theme.ShapeCardLarge
import com.axiel7.moelist.ui.theme.ShapeProgressBar
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing2
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import kotlin.math.roundToInt

/*
 * The statistics of one media type on the profile:
 *
 *   ┌ Summary ────────────────┐  mean score, days / chapters... (2 x 2)
 *   └─────────────────────────┘
 *   ████████████████▓▓▒░          how the list splits between the statuses
 *   ┌ Watching        5   1% ┐
 *   │ ...                    │  one row per status; each opens that list
 *   └ Dropped        12   2% ┘
 */

/** One number of the summary card. [value] is already formatted. */
data class ProfileMetric(
    @StringRes val labelRes: Int,
    val value: String,
)

private val DistributionBarHeight = 12.dp
/** Smallest share of the bar a non-empty status gets, so one title out of 800 still shows. */
private const val MinSegmentFraction = 0.02f
private val ErrorMinHeight = 240.dp

/** Both media types list the two "current" statuses first. */
fun profileStatuses(mediaType: MediaType): List<ListStatus> =
    ListStatus.listStatusValues(mediaType).toList()

/**
 * Summary card, distribution bar and status rows.
 *
 * - Loading: the same layout with placeholders where the numbers go (nothing jumps on load).
 * - Error: one card with a Retry button.
 */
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
        SummaryCard(metrics = metrics, isLoading = isLoading)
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
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = statuses.size),
                    colors = settingsItemColors(),
                    leadingContent = {
                        Icon(
                            imageVector = status.icon,
                            contentDescription = null,
                            tint = status.primaryColor(),
                            modifier = Modifier.size(IconSizeDefault),
                        )
                    },
                    trailingContent = {
                        StatusValue(count = count, total = total, isLoading = isLoading)
                    },
                ) {
                    Text(text = status.localized())
                }
            }
        }
    }
}

/** Four numbers about the list, two per row. */
@Composable
private fun SummaryCard(
    metrics: List<ProfileMetric>,
    isLoading: Boolean,
) {
    Card(
        shape = ShapeCardLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(CardPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing16),
        ) {
            metrics.chunked(2).forEach { rowMetrics ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing12),
                ) {
                    rowMetrics.forEach { metric ->
                        Column(
                            // One TalkBack stop per number
                            modifier = Modifier
                                .weight(1f)
                                .semantics(mergeDescendants = true) {},
                        ) {
                            if (isLoading) {
                                Box(
                                    modifier = Modifier
                                        .padding(vertical = Spacing4)
                                        .size(width = 56.dp, height = 24.dp)
                                        .defaultPlaceholder(visible = true)
                                )
                            } else {
                                Text(
                                    text = metric.value,
                                    style = MaterialTheme.typography.headlineSmallEmphasized,
                                )
                            }
                            Text(
                                text = stringResource(metric.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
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
            .height(DistributionBarHeight)
            .clip(ShapeProgressBar),
        horizontalArrangement = Arrangement.spacedBy(Spacing2),
    ) {
        if (total == 0) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            )
        } else {
            statuses.forEach { status ->
                val count = counts[status] ?: 0
                if (count > 0) {
                    Box(
                        modifier = Modifier
                            .weight((count.toFloat() / total).coerceAtLeast(MinSegmentFraction))
                            .fillMaxHeight()
                            .background(status.primaryColor())
                    )
                }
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
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            // A few titles in a long list would otherwise read as 0%
            text = if (count > 0 && percent == 0) "<1%" else "$percent%",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
