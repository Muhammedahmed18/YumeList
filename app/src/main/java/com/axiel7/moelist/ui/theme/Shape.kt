package com.axiel7.moelist.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.graphics.Shape

// Shape scale — aligned to M3 shape tokens
// None=0, ExtraSmall=4, Small=8, Medium=12, Large=16, ExtraLarge=28, Full=Circle
val ShapeExtraSmall = RoundedCornerShape(4.dp)
val ShapeSmall = RoundedCornerShape(8.dp)
val ShapeMedium = RoundedCornerShape(12.dp)
val ShapeLarge = RoundedCornerShape(16.dp)
val ShapeExtraLarge = RoundedCornerShape(28.dp)
val ShapeFull = CircleShape

// M3 Expressive adds larger steps to the scale (LargeIncreased=20, ExtraLargeIncreased=32,
// ExtraExtraLarge=48). Use these for hero cards, sheets and big containers.
val ShapeLargeIncreased = RoundedCornerShape(20.dp)
val ShapeExtraLargeIncreased = RoundedCornerShape(32.dp)
val ShapeExtraExtraLarge = RoundedCornerShape(48.dp)

// Semantic shape aliases — use these in components instead of raw dp values
val ShapeCard = ShapeLarge          // Root card containers
// Hero / summary cards and dialogs: sheet-level containers that carry a title and actions.
val ShapeCardLarge = ShapeExtraLarge
// Surface tiers for cards (a step above the surface they sit on, so they stay visible):
//   surfaceContainerLow  - cards in lists and details sections on the page background
//   surfaceContainer     - cards inside sheets, and choice/feature cards
//   surfaceContainerHigh - tiles and cards that sit on a surfaceContainer parent, plus dialogs
// Cards are flat (no shadow) so they stay clean on the pure-black theme.
// Every poster (lists, grids, search, Home, details hero) uses this one shape, so the corners
// stay identical during the list -> details shared poster transition (no snap on landing).
val ShapePoster = ShapeLarge        // Media poster images (16dp)
val ShapeChip = ShapeFull           // Badges, chips, pills
val ShapeButton = ShapeFull         // Icon buttons, action buttons
val ShapeProgressBar = ShapeFull    // Progress bar clip

// Connected groups (M3 Expressive connected button group style): segments sit side by side
// with a small gap, large corners on the group's two ends and small ones between segments.
/** Gap between the segments of a connected group. */
val ConnectedGap = 2.dp
/** Corner on the inside edges of connected segments. */
val ConnectedInnerCorner = 4.dp
/** Corner on the outside edges of a connected group of cards or rows. */
val ConnectedOuterCorner = 16.dp
/** The same two corners for large tiles, choice cards and tall buttons. */
val ConnectedLargeOuterCorner = 24.dp
val ConnectedLargeInnerCorner = 8.dp

/**
 * Shape of one segment in a horizontal connected group: [outer] corners where the segment ends
 * the group, [inner] corners where it touches a neighbour. A segment that is both first and last
 * gets [outer] all round. Used by the details stat tiles and pills and the list-item badges.
 */
fun connectedRowShape(
    isFirst: Boolean,
    isLast: Boolean,
    outer: CornerSize,
    inner: CornerSize = CornerSize(ConnectedInnerCorner),
): Shape = RoundedCornerShape(
    topStart = if (isFirst) outer else inner,
    topEnd = if (isLast) outer else inner,
    bottomEnd = if (isLast) outer else inner,
    bottomStart = if (isFirst) outer else inner,
)

/**
 * Shape of the tile at [row], [column] in a connected grid of [rows] by [columns]: large corners
 * on the grid's own four corners, small ones where tiles touch.
 */
fun connectedGridShape(row: Int, column: Int, rows: Int, columns: Int): Shape {
    val outer = ConnectedLargeOuterCorner
    val inner = ConnectedLargeInnerCorner
    val top = row == 0
    val bottom = row == rows - 1
    val start = column == 0
    val end = column == columns - 1
    return RoundedCornerShape(
        topStart = if (top && start) outer else inner,
        topEnd = if (top && end) outer else inner,
        bottomEnd = if (bottom && end) outer else inner,
        bottomStart = if (bottom && start) outer else inner,
    )
}

/**
 * The app's shape scale handed to [MaterialExpressiveTheme], so built-in components
 * (cards, sheets, dialogs, menus, chips...) use exactly the same corners as our custom ones.
 */
val AppShapes = Shapes(
    extraSmall = ShapeExtraSmall,
    small = ShapeSmall,
    medium = ShapeMedium,
    large = ShapeLarge,
    extraLarge = ShapeExtraLarge,
    largeIncreased = ShapeLargeIncreased,
    extraLargeIncreased = ShapeExtraLargeIncreased,
    extraExtraLarge = ShapeExtraExtraLarge,
)
