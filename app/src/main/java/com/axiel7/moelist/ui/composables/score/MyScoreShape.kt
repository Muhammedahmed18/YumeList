package com.axiel7.moelist.ui.composables.score

import androidx.compose.ui.unit.TextUnit
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.theme.MinAutoSizeFontSize
import com.axiel7.moelist.ui.theme.tabular

/** Size of [MyScoreShape] over a poster. */
val MyScorePosterSize = 40.dp

/** How much of the shape the number may fill, before it would touch the scallops. */
private const val TEXT_AREA = 0.7f

/**
 * The user's own score on a scalloped M3 Expressive shape in the primary colour, so it can't be
 * mistaken for the community score (a star). Nothing is drawn when there's no score yet.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MyScoreShape(
    score: Int?,
    modifier: Modifier = Modifier,
    size: Dp = MyScorePosterSize,
    style: TextStyle = MaterialTheme.typography.titleSmallEmphasized,
) {
    if (score == null || score <= 0) return
    val description = "${stringResource(R.string.score)} $score"
    // The shape doesn't grow with the font, so a large font may not outgrow it
    val maxFontSize = with(LocalDensity.current) {
        minOf(style.fontSize.toPx(), (size * 0.5f).toPx()).toSp()
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(MaterialShapes.Cookie9Sided.toShape())
            .background(MaterialTheme.colorScheme.primary)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.size(size * TEXT_AREA), contentAlignment = Alignment.Center) {
            Text(
                text = score.toString(),
                // Without the style's line height the number sits in the middle of the shape
                style = style.tabular().copy(lineHeight = TextUnit.Unspecified),
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = minOf(MinAutoSizeFontSize.value, maxFontSize.value).sp,
                    maxFontSize = maxFontSize,
                ),
            )
        }
    }
}
