package com.axiel7.moelist.ui.composables.score

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.theme.IconSizeCompact
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ShapeChip
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.tabular

/** The community mean score of a media row: a star and the number on a tertiary pill. */
@Composable
fun MeanScore(
    score: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = ShapeChip,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(start = Spacing8, end = Spacing12, top = Spacing4, bottom = Spacing4),
            horizontalArrangement = Arrangement.spacedBy(Spacing4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_round_details_star_24),
                contentDescription = stringResource(R.string.mean_score),
                modifier = Modifier.size(IconSizeCompact),
            )
            Text(
                text = score,
                style = MaterialTheme.typography.titleSmallEmphasized.tabular(),
            )
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun MeanScorePreview() {
    MoeListTheme {
        Surface {
            MeanScore(score = "8.53")
        }
    }
}
