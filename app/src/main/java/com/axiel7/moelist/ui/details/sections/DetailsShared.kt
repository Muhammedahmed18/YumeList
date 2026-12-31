package com.axiel7.moelist.ui.details.sections

import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.ShapeCardLarge
import com.axiel7.moelist.ui.theme.Spacing20
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.MediaStatus
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.KeyboardArrowDown
import com.axiel7.moelist.ui.theme.IconSizeCompact
import com.axiel7.moelist.ui.theme.IconSizeInline
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Motion
import androidx.compose.foundation.shape.CornerSize
import com.axiel7.moelist.ui.theme.ConnectedGap
import com.axiel7.moelist.ui.theme.connectedRowShape

private val ExpandButtonMinHeight = MinTouchTarget

// Information and connected pills
private val PillHorizontalPadding = Spacing16
private val PillVerticalPadding = Spacing8
private val ConnectedPillMinHeight = 32.dp

/*
 * Small helpers shared by the media details sections.
 */

/** Gap above a section title. */
private val DetailsSectionSpacing = 28.dp

/** Horizontal margin of every details section. */
internal val DetailsHorizontalPadding: Dp = ScreenPadding

/** Inner padding of every details section card. */
internal val DetailsCardPadding: Dp = Spacing20

/** Gap between connected tiles (same as the M3 Expressive connected button group). */
internal val DetailsTileGap: Dp = ConnectedGap

/** Width of the posters in the horizontal rows (timeline, related, recommendations). */
internal val DetailsRowPosterWidth: Dp = 120.dp

/** Font scale above which side by side content gets a row of its own. */
internal const val DETAILS_LARGE_FONT_SCALE = 1.3f

/**
 * Title above a details section. Every section uses this one, so the gap between sections and
 * the gap between a title and its card are the same all the way down the screen.
 */
@Composable
internal fun DetailsSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLargeEmphasized,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .padding(
                start = DetailsHorizontalPadding,
                end = DetailsHorizontalPadding,
                top = DetailsSectionSpacing,
                bottom = Spacing12
            )
            .semantics { heading() },
    )
}

/**
 * Rounded card that holds the text of a details section, on a soft `surfaceContainerLow` fill.
 */
@Composable
internal fun DetailsSectionCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(DetailsCardPadding),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        shape = ShapeCardLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DetailsHorizontalPadding)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = verticalArrangement,
            content = content
        )
    }
}

/**
 * Full-width tonal button that toggles "Show more" / "Show less", with an arrow that flips while
 * expanded. Squishes on press like the other Expressive buttons.
 */
@Composable
internal fun DetailsExpandButton(
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = Motion.fastSpatial(),
        label = "detailsExpandArrow"
    )
    FilledTonalButton(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        contentPadding = PaddingValues(start = Spacing16, end = Spacing12),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ExpandButtonMinHeight),
    ) {
        Text(
            text = if (expanded) stringResource(R.string.show_less)
            else stringResource(R.string.show_more),
        )
        Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            modifier = Modifier
                .size(IconSizeCompact)
                .graphicsLayer { rotationZ = arrowRotation }
        )
    }
}

/** One filter of a row of M3 Expressive toggle buttons, like the status tabs of the lists. */
@Composable
internal fun DetailsFilterButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ToggleButton(
        checked = selected,
        onCheckedChange = { onClick() },
        modifier = modifier
            .heightIn(min = MinTouchTarget)
            .semantics { role = Role.RadioButton },
        colors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Container and content colours that represent a media's airing / publishing status. */
@Composable
internal fun MediaStatus.statusColors(): Pair<Color, Color> {
    val colors = MaterialTheme.colorScheme
    return when (this) {
        MediaStatus.AIRING, MediaStatus.PUBLISHING -> colors.primary to colors.onPrimary
        MediaStatus.NOT_AIRED -> colors.tertiary to colors.onTertiary
        MediaStatus.HIATUS -> colors.secondary to colors.onSecondary
        MediaStatus.DISCONTINUED -> colors.error to colors.onError
        MediaStatus.FINISHED_AIRING, MediaStatus.FINISHED ->
            colors.secondaryContainer to colors.onSecondaryContainer
    }
}

/**
 * Non-interactive, fully rounded information pill (genre...). A plain [Surface] with no
 * click handling, so it never shows a ripple or reads as a button.
 */
@Composable
internal fun DetailsPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = PillHorizontalPadding, vertical = PillVerticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing8)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(IconSizeInline)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * M3 Expressive connected pill group: segments sit side by side as one shape, with fully
 * rounded outer ends and small inner corners. The first segment is the accent.
 * e.g. [ TV | 2026 | 12 episodes ]
 */
@Composable
internal fun DetailsConnectedPills(
    segments: List<String>,
    modifier: Modifier = Modifier,
    accentFirst: Boolean = true,
) {
    val last = segments.lastIndex
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ConnectedGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        segments.forEachIndexed { index, text ->
            val isAccent = accentFirst && index == 0
            Surface(
                // Pill ends (50%), inner corners at 15% of the height
                shape = connectedRowShape(
                    isFirst = index == 0,
                    isLast = index == last,
                    outer = CornerSize(50),
                    inner = CornerSize(15),
                ),
                color = if (isAccent) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (isAccent) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
                // Only the last (longest) segment may shrink, so short ones never get cut
                modifier = if (index == last) Modifier.weight(1f, fill = false) else Modifier
            ) {
                Row(
                    modifier = Modifier.padding(
                        start = if (index == 0) Spacing12 else Spacing8,
                        end = if (index == last) Spacing12 else Spacing8
                    ).heightIn(min = ConnectedPillMinHeight),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = text,
                        style = if (isAccent) MaterialTheme.typography.labelLargeEmphasized
                        else MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
