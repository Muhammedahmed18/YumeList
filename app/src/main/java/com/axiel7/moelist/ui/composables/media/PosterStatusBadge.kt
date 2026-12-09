package com.axiel7.moelist.ui.composables.media

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.ui.theme.IconSizeInline
import com.axiel7.moelist.ui.theme.ShapeChip
import com.axiel7.moelist.ui.theme.Spacing4

private val StatusBadgePadding = Spacing4

/**
 * List status over a poster: icon-only chip filled with the status colour.
 * Always placed at the top-end corner of the poster.
 */
@Composable
fun PosterStatusBadge(
    status: ListStatus,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = ShapeChip,
        color = status.primaryColor(),
        contentColor = status.onPrimaryColor(),
    ) {
        Icon(
            imageVector = status.icon,
            contentDescription = status.localized(),
            modifier = Modifier
                .padding(StatusBadgePadding)
                .size(IconSizeInline),
        )
    }
}
