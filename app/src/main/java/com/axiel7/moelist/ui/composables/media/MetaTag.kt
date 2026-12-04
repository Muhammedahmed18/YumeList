package com.axiel7.moelist.ui.composables.media

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import com.axiel7.moelist.ui.theme.Spacing10
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.ShapeChip
import com.axiel7.moelist.ui.theme.BadgeIconSize
import com.axiel7.moelist.ui.theme.BadgeVerticalPadding

/**
 * Metadata tag (format, episodes, season, airing state...). Neutral by default; pass tonal
 * [containerColor]/[contentColor] only to highlight a temporal state (e.g. airing).
 */
@Composable
fun MetaTag(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(
        modifier = modifier
            .clip(ShapeChip)
            .background(containerColor)
            .padding(horizontal = Spacing10, vertical = BadgeVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing4),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(BadgeIconSize),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Relation of a related entry (Sequel, Prequel, Side story...). */
@Composable
fun RelationTag(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmallEmphasized,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(ShapeChip)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = Spacing8, vertical = BadgeVerticalPadding)
    )
}
