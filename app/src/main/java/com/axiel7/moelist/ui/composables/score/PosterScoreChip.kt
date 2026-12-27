package com.axiel7.moelist.ui.composables.score

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.axiel7.moelist.ui.theme.AlphaPosterScrim
import com.axiel7.moelist.ui.theme.ImageScrim
import com.axiel7.moelist.ui.theme.OnImage
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Star
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.BadgeIconSize
import com.axiel7.moelist.ui.theme.tabular

/** The community score over a poster: an M3 [Badge] with a star. */
@Composable
fun PosterScoreChip(
    score: Float,
    modifier: Modifier = Modifier,
) {
    Badge(
        modifier = modifier,
        containerColor = ImageScrim.copy(alpha = AlphaPosterScrim),
    ) {
        Row(
            // On top of the badge's own 4dp sides
            modifier = Modifier.padding(horizontal = Spacing4, vertical = Spacing4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing4),
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                modifier = Modifier.size(BadgeIconSize),
                tint = MaterialTheme.colorScheme.tertiary,
            )
            Text(
                text = "%.1f".format(score),
                style = MaterialTheme.typography.labelSmallEmphasized.tabular(),
                color = OnImage,
            )
        }
    }
}
