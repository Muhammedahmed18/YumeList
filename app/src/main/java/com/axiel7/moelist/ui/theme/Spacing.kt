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

// Half-steps, off the 4dp grid. For dense content (badges, chips, metadata rows) where
// snapping to the grid would visibly change the layout. Prefer the grid for new UI.
val Spacing2 = 2.dp
val Spacing6 = 6.dp
val Spacing10 = 10.dp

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
