package com.axiel7.moelist.ui.composables

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.runtime.Composable
import com.axiel7.moelist.ui.theme.connectedGridShape

/**
 * Shapes of row [index] of [count] in a connected group of large rows: 24dp corners at the two
 * ends of the group, 8dp ones in between, and the M3 Expressive morph while pressed.
 *
 * Bottom sheets keep the smaller corners of [ListItemDefaults.segmentedShapes].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun largeSegmentedShapes(index: Int, count: Int): ListItemShapes =
    ListItemDefaults.segmentedShapes(index = index, count = count)
        .copy(shape = connectedGridShape(row = index, column = 0, rows = count, columns = 1))
