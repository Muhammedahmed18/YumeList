package com.axiel7.moelist.ui.theme

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.math.min

/**
 * Smallest size auto-sizing text may shrink to. M3's smallest role is 11sp (labelSmall); with
 * the user's font scale applied on top, going below 12sp hurts legibility. Text that doesn't
 * fit at this size should wrap or truncate instead of shrinking further.
 */
val MinAutoSizeFontSize = 12.sp

/**
 * For a word or date that can't wrap in a small space. A large font may shrink back towards the
 * normal size, but never under what [style] is without font scaling (12sp at most).
 */
@Composable
@ReadOnlyComposable
fun labelAutoSize(style: TextStyle): TextAutoSize {
    val unscaled = style.fontSize.value / LocalDensity.current.fontScale.coerceAtLeast(1f)
    return TextAutoSize.StepBased(
        minFontSize = min(unscaled, MinAutoSizeFontSize.value).sp,
        maxFontSize = style.fontSize,
    )
}

/**
 * Tabular (fixed-width) figures: every digit takes the same width, so scores, progress, ranks
 * and counts don't change width as their values change or shift when stacked in a column.
 * Use on any text that is mostly numeric.
 */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

/**
 * App typography.
 *
 * Starts from the library's M3 type scale (sizes, line heights, letter spacing, and in
 * Material 3 Expressive also the matching *Emphasized styles), and only overrides what
 * YumeList does differently: a bolder titleMedium (SemiBold). titleLarge is left at the M3
 * default (Regular) on purpose: titleLargeEmphasized is Medium, so a SemiBold titleLarge would
 * be heavier than its own Emphasized variant.
 *
 * Choosing a weight:
 * - Use a MaterialTheme.typography role as it is by default.
 * - For key text that should stand out, prefer the role's *Emphasized style.
 * - Override fontWeight only where no style fits: SemiBold for headings, Bold for selected
 *   states, action labels and large standalone numbers. Don't go heavier than Bold.
 * - Keep each screen to at most 4 font sizes. Several roles share a size (titleSmall,
 *   labelLarge and bodyMedium are all 14sp), so count sizes, not roles.
 */
val SystemTypography = Typography().run {
    copy(
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
}
