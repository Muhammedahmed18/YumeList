package com.axiel7.moelist.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

/**
 * App typography.
 *
 * Starts from the library's M3 type scale (sizes, line heights, letter spacing, and in
 * Material 3 Expressive also the matching *Emphasized styles), and only overrides what
 * YumeList does differently: bolder titles.
 *
 * Choosing a weight:
 * - Use a MaterialTheme.typography role as it is by default.
 * - For key text that should stand out, prefer the role's *Emphasized style.
 * - Override fontWeight only where no style fits: SemiBold for headings, Bold for selected
 *   states and action labels, ExtraBold or Black for large standalone numbers.
 */
val SystemTypography = Typography().run {
    copy(
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
}
