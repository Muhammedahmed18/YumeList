package com.axiel7.moelist.ui.composables.media

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.ui.theme.IconSizeInline
import com.axiel7.moelist.ui.theme.Spacing4

/** Above and below the icon. The badge adds the same 4dp on its sides, so it stays a circle. */
private val StatusBadgePadding = Spacing4

/**
 * List status over a poster: icon-only M3 [Badge] filled with the status colour.
 * Always placed at the top-end corner of the poster.
 */
@Composable
fun PosterStatusBadge(
    status: ListStatus,
    modifier: Modifier = Modifier,
) {
    Badge(
        modifier = modifier,
        containerColor = status.primaryColor(),
        contentColor = status.onPrimaryColor(),
    ) {
        Icon(
            imageVector = status.icon,
            contentDescription = status.localized(),
            modifier = Modifier
                .padding(vertical = StatusBadgePadding)
                .size(IconSizeInline),
        )
    }
}
