package com.axiel7.moelist.ui.theme

import androidx.compose.ui.unit.dp

// Spacing scale — 4dp grid
val Spacing4 = 4.dp
val Spacing8 = 8.dp
val Spacing12 = 12.dp
val Spacing16 = 16.dp
val Spacing20 = 20.dp
val Spacing24 = 24.dp
val Spacing32 = 32.dp
val Spacing48 = 48.dp

// The only step below the 4dp grid: hairline gaps between parts of one connected group
// (like ConnectedGap) and optical nudges. Use the grid above for all other spacing.
val Spacing2 = 2.dp

// Semantic aliases — use these when the value has this purpose
/** Horizontal margin between screen content and the window edge. */
val ScreenPadding = Spacing16
/** Inner padding of a content card. */
val CardPadding = Spacing16
/** Inner padding of bottom sheet content. */
val SheetPadding = Spacing20
/** Gap above a section title, separating it from the previous section. */
val SectionSpacing = Spacing20
/** Gap between an icon and the text it labels. */
val IconTextSpacing = Spacing8
