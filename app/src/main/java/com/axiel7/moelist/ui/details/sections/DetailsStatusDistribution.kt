package com.axiel7.moelist.ui.details.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import com.axiel7.moelist.ui.details.MediaDetailsUiState
import com.axiel7.moelist.utils.NumExtensions.format
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.ShapeExtraSmall

private val DistributionBarHeight = 8.dp

/**
 * Community status distribution (watching / completed / on hold / dropped / planned), as
 * colored bars with percentages. Rank, popularity and members moved up to [DetailsStatTiles].
 */
@Composable
fun DetailsStatusDistribution(
    uiState: MediaDetailsUiState,
    modifier: Modifier = Modifier,
) {
    if (!uiState.isLoadingStatusDistribution && uiState.statusDistribution == null) return
    Column(modifier = modifier) {
        DetailsSectionTitle(text = stringResource(R.string.status_distribution))
        DetailsSectionCard(verticalArrangement = Arrangement.spacedBy(Spacing16)) {
            val stats = uiState.statusDistribution
            if (uiState.isLoadingStatusDistribution || stats == null) {
                repeat(5) { StatusDistributionShimmerRow() }
            } else {
                val total = remember(stats) { stats.sumOf { it.value.toDouble() } }
                stats.forEach { stat ->
                    StatusBarRow(
                        color = stat.type.primaryColor(),
                        label = stat.type.localized(),
                        value = stat.value.toDouble(),
                        total = total
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusDistributionShimmerRow() {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing8)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing12)
        ) {
            Spacer(
                modifier = Modifier
                    .size(DetailsStatusDotSize)
                    .clip(CircleShape)
                    .defaultPlaceholder(visible = true)
            )
            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .height(16.dp)
                    .clip(ShapeExtraSmall)
                    .defaultPlaceholder(visible = true)
            )
            Spacer(
                modifier = Modifier
                    .width(52.dp)
                    .height(16.dp)
                    .clip(ShapeExtraSmall)
                    .defaultPlaceholder(visible = true)
            )
        }
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(DistributionBarHeight)
                .clip(CircleShape)
                .defaultPlaceholder(visible = true)
        )
    }
}

/**
 * A single status-distribution row: colored dot + label, a progress bar, and a
 * trailing percentage with raw count.
 */
@Composable
private fun StatusBarRow(
    color: Color,
    label: String,
    value: Double,
    total: Double,
) {
    val fraction = if (total > 0) (value / total).toFloat() else 0f
    val percentString = (fraction * 100).format() ?: "0"
    // One TalkBack item per status: label, percentage and count together
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(Spacing8)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = color,
                modifier = Modifier.size(DetailsStatusDotSize)
            ) {}
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = Spacing12)
            )
            Text(
                text = "$percentString%",
                style = MaterialTheme.typography.labelLargeEmphasized,
            )
            Text(
                text = " (${value.toInt().format() ?: value.toInt().toString()})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(DistributionBarHeight)
                .clip(CircleShape),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            gapSize = (-1).dp,
            drawStopIndicator = {}
        )
    }
}
