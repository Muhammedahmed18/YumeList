package com.axiel7.moelist.ui.composables.score

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.axiel7.moelist.ui.theme.AlphaPosterScrim
import com.axiel7.moelist.ui.theme.ImageScrim
import com.axiel7.moelist.ui.theme.OnImage
import com.axiel7.moelist.ui.theme.Spacing6
import com.axiel7.moelist.ui.theme.ShapeChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Star
import com.axiel7.moelist.ui.theme.BadgeContentSpacing
import com.axiel7.moelist.ui.theme.BadgeIconSize
import com.axiel7.moelist.ui.theme.BadgeVerticalPadding

@Composable
fun PosterScoreChip(
    score: Float,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = ShapeChip,
        color = ImageScrim.copy(alpha = AlphaPosterScrim),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing6, vertical = BadgeVerticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BadgeContentSpacing),
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                modifier = Modifier.size(BadgeIconSize),
                tint = MaterialTheme.colorScheme.tertiary,
            )
            Text(
                text = "%.1f".format(score),
                style = MaterialTheme.typography.labelSmallEmphasized,
                color = OnImage,
            )
        }
    }
}
