package com.axiel7.moelist.ui.details.sections

import com.axiel7.moelist.ui.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.axiel7.moelist.ui.composables.ShapedIcon
import com.axiel7.moelist.ui.theme.IconSizeDefault
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.connectedGridShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.AppBottomSheet
import com.axiel7.moelist.ui.composables.preferences.SettingsIcon
import com.axiel7.moelist.ui.composables.rememberAppSheetState
import com.axiel7.moelist.ui.composables.sheetRowColors
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.MusicNote
import com.axiel7.moelist.ui.icons.rounded.PlayArrow
import com.axiel7.moelist.ui.theme.SheetPadding
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.utils.StringExtensions.splitThemeText
import kotlinx.coroutines.launch

/**
 * Openings and endings (anime only) as connected rows, each with the number of songs. With only
 * openings or only endings there's a single row.
 *
 * Tapping one opens the themes sheet, which lives at the screen level so it isn't dismissed
 * when this section scrolls out of the list.
 *
 * @param onOpenThemes called with the sheet title and its songs
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailsThemes(
    openings: List<String>,
    endings: List<String>,
    onOpenThemes: (title: String, songs: List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = listOf(
        Triple(stringResource(R.string.opening), openings, MaterialShapes.Sunny),
        Triple(stringResource(R.string.ending), endings, MaterialShapes.Clover4Leaf),
    ).filter { (_, songs, _) -> songs.isNotEmpty() }

    Column(modifier = modifier) {
        DetailsSectionTitle(text = stringResource(R.string.music_themes))
        Column(
            modifier = Modifier.padding(horizontal = DetailsHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(DetailsTileGap)
        ) {
            rows.forEachIndexed { index, (label, songs, iconShape) ->
                SegmentedListItem(
                    onClick = { onOpenThemes(label, songs) },
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = rows.size)
                        .copy(shape = connectedGridShape(index, column = 0, rows.size, columns = 1)),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    contentPadding = PaddingValues(Spacing16),
                    modifier = Modifier.semantics { role = Role.Button },
                    leadingContent = {
                        ShapedIcon(icon = Icons.Rounded.MusicNote, shape = iconShape)
                    },
                    trailingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing12),
                        ) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ) {
                                Text(text = songs.size.toString())
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                modifier = Modifier.size(IconSizeDefault),
                            )
                        }
                    },
                ) {
                    Text(text = label, style = MaterialTheme.typography.titleMediumEmphasized)
                }
            }
        }
    }
}

/** Bottom sheet listing the songs of one theme type; tapping a song opens the streaming sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemesSheet(
    title: String,
    themes: List<String>,
    onThemeClick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    // Owned here (not hoisted), so every open starts from Hidden
    val sheetState = rememberAppSheetState()
    val scope = rememberCoroutineScope()

    AppBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        title = title,
        scrollable = false,
    ) {
        // Weighted so a long list scrolls under the header instead of overflowing the sheet
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            contentPadding = PaddingValues(start = SheetPadding, end = SheetPadding, bottom = Spacing16),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            // Index in the key: the same song title can be listed twice
            itemsIndexed(themes, key = { index, song -> "$index-$song" }) { index, song ->
                val (name, credits) = remember(song) { song.splitThemeText() }
                SegmentedListItem(
                    // Slide this sheet away before the streaming sheet opens
                    onClick = {
                        scope.launch { sheetState.hide() }
                            .invokeOnCompletion { onThemeClick(song) }
                    },
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = themes.size),
                    colors = sheetRowColors(),
                    verticalAlignment = Alignment.CenterVertically,
                    leadingContent = {
                        SettingsIcon(
                            painter = rememberVectorPainter(Icons.Rounded.MusicNote),
                            shape = CircleShape,
                        )
                    },
                    supportingContent = credits?.let { { Text(text = it) } },
                    trailingContent = {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                ) {
                    Text(text = name, style = MaterialTheme.typography.titleMediumEmphasized)
                }
            }
        }
    }
}
