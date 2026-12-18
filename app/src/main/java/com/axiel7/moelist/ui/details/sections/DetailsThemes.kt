package com.axiel7.moelist.ui.details.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.SheetHeader
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.MusicNote
import com.axiel7.moelist.ui.icons.rounded.PlayArrow
import com.axiel7.moelist.ui.icons.rounded.PlayCircle
import com.axiel7.moelist.ui.icons.rounded.StopCircle
import com.axiel7.moelist.ui.theme.IconContainerSize
import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.theme.IconSizeMedium
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import kotlinx.coroutines.launch

/** Height of the opening / ending buttons (same as the status split button). */
private val ThemeButtonHeight: Dp = MinTouchTarget

/**
 * Opening / ending buttons (anime only), as an M3 Expressive **connected button pair**: two
 * matching tonal buttons, 2dp apart, round outside corners and small inner corners, each
 * squishing while pressed. Labels stay on one line (ellipsis if needed) and the song count is a
 * small badge, so both buttons always have the same height. With only openings or only endings,
 * that one button takes the full width.
 *
 * Tapping one opens the themes sheet, which lives at the screen level so it isn't dismissed
 * when this section scrolls out of the list.
 *
 * @param onOpenThemes called with the sheet title and its songs
 */
@Composable
fun DetailsThemes(
    openings: List<String>,
    endings: List<String>,
    onOpenThemes: (title: String, songs: List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val openingLabel = stringResource(R.string.opening)
    val endingLabel = stringResource(R.string.ending)
    val hasBoth = openings.isNotEmpty() && endings.isNotEmpty()

    Column(modifier = modifier) {
        DetailsSectionTitle(text = stringResource(R.string.music_themes))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DetailsHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
        ) {
            if (openings.isNotEmpty()) {
                ThemeButton(
                    label = openingLabel,
                    count = openings.size,
                    icon = Icons.Rounded.PlayCircle,
                    shapes = if (hasBoth) {
                        ButtonShapes(
                            shape = ButtonGroupDefaults.connectedLeadingButtonShape,
                            pressedShape = ButtonGroupDefaults.connectedLeadingButtonPressShape,
                        )
                    } else ButtonDefaults.shapes(),
                    onClick = { onOpenThemes(openingLabel, openings) },
                    modifier = Modifier.weight(1f),
                )
            }
            if (endings.isNotEmpty()) {
                ThemeButton(
                    label = endingLabel,
                    count = endings.size,
                    icon = Icons.Rounded.StopCircle,
                    shapes = if (hasBoth) {
                        ButtonShapes(
                            shape = ButtonGroupDefaults.connectedTrailingButtonShape,
                            pressedShape = ButtonGroupDefaults.connectedTrailingButtonPressShape,
                        )
                    } else ButtonDefaults.shapes(),
                    onClick = { onOpenThemes(endingLabel, endings) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ThemeButton(
    label: String,
    count: Int,
    icon: ImageVector,
    shapes: ButtonShapes,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = onClick,
        shapes = shapes,
        // A minimum, so large fonts aren't clipped
        modifier = modifier.heightIn(min = ThemeButtonHeight),
        contentPadding = PaddingValues(horizontal = Spacing16),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.IconSize)
        )
        Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            // Shrinks before the badge does, so the count is always visible
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(modifier = Modifier.size(Spacing8))
        Badge(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
        ) {
            Text(text = count.toString())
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
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = remember { setOf(SheetValue.Hidden, SheetValue.Expanded) },
    )
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier.padding(bottom = Spacing16)
        ) {
            SheetHeader(
                title = title,
                contentPadding = PaddingValues(start = Spacing16, end = Spacing16, bottom = Spacing12),
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
            // Weighted so a long list scrolls under the header instead of overflowing the sheet
            LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                // Index in the key: the same song title can be listed twice
                itemsIndexed(themes, key = { index, song -> "$index-$song" }) { _, song ->
                    ListItem(
                        // Slide this sheet away before the streaming sheet opens
                        onClick = {
                            scope.launch { sheetState.hide() }
                                .invokeOnCompletion { onThemeClick(song) }
                        },
                        leadingContent = {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(IconContainerSize)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(IconSizeMedium)
                                    )
                                }
                            }
                        },
                        trailingContent = {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    ) {
                        Text(text = song, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
