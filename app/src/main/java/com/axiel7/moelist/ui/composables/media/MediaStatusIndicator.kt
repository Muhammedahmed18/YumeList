package com.axiel7.moelist.ui.composables.media

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.ui.theme.IconSizeSmall
import com.axiel7.moelist.ui.theme.Spacing4

/**
 * Inline list-status indicator (icon + localized label) used in the metadata
 * row of detailed media cards. Rendered on the card surface so it stays legible,
 * unlike [PosterStatusBadge] which overlays the poster art.
 */
@Composable
fun MediaStatusIndicator(
    status: ListStatus,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = status.icon,
            contentDescription = status.localized(),
            tint = status.primaryColor(),
            modifier = Modifier.size(IconSizeSmall),
        )
        Spacer(modifier = Modifier.width(Spacing4))
        Text(
            text = status.localized(),
            style = MaterialTheme.typography.bodySmall,
            color = status.primaryColor(),
        )
    }
}
