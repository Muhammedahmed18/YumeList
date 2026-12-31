package com.axiel7.moelist.ui.theme

import androidx.compose.ui.unit.dp

// Large screens (M3 layout guidance)
/** Widest a column of reading content gets (details, settings): centred beyond this. */
val ReadingMaxWidth = 840.dp
/** Widest a two-pane layout gets on very large windows. */
val TwoPaneMaxWidth = 1040.dp
/** Widest a single column of cards or a floating message gets. */
val ContentMaxWidth = 600.dp
/** Smallest width of a media row card in adaptive grids: 2 columns in landscape, more on large screens. */
val MediaGridMinCellWidth = 340.dp
/** Side margin of a card in those grids: half the gap between two columns. */
val MediaGridCellPadding = 4.dp

// Icon sizes
/** Icon sitting inside a badge or pill, next to label-sized text. */
val IconSizeInline = 14.dp
val IconSizeSmall = 16.dp
val IconSizeCompact = 18.dp
val IconSizeMedium = 20.dp
/** Icon inside a tile or a leading icon container. */
val IconSizeEmphasized = 22.dp
val IconSizeDefault = 24.dp

// Component sizes
/** Leading icon container of settings rows, prompts and list entries. */
val IconContainerSize = 40.dp

// Control heights
/** Smallest comfortable touch target; also the height of standard controls. */
val MinTouchTarget = 48.dp
/** Height of prominent actions, such as the main button of a sheet (M3 Expressive "Medium", 56dp). */
val ButtonHeightMedium = 56.dp

// Badges and metadata chips (over posters and in media rows)
// Padding and icon-text gap use Spacing4.
val BadgeIconSize = 12.dp

// Strokes
val BorderThin = 1.dp

// Shadow elevations. Most surfaces separate by surfaceContainer colour instead of shadow.
/** Floating messages above the content, such as the snackbar (M3 level 3). */
val ElevationOverlay = 6.dp
/** A whole page sliding over another during navigation (M3 level 5). */
val ElevationPage = 12.dp
