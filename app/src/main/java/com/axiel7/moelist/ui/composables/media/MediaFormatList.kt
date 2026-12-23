package com.axiel7.moelist.ui.composables.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.MediaFormat
import com.axiel7.moelist.ui.composables.SheetHeader
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.MenuBook
import com.axiel7.moelist.ui.icons.rounded.Apps
import com.axiel7.moelist.ui.icons.rounded.AutoAwesome
import com.axiel7.moelist.ui.icons.rounded.AutoStories
import com.axiel7.moelist.ui.icons.rounded.Book
import com.axiel7.moelist.ui.icons.rounded.Bookmark
import com.axiel7.moelist.ui.icons.rounded.Brush
import com.axiel7.moelist.ui.icons.rounded.Draw
import com.axiel7.moelist.ui.icons.rounded.Language
import com.axiel7.moelist.ui.icons.rounded.LiveTv
import com.axiel7.moelist.ui.icons.rounded.Movie
import com.axiel7.moelist.ui.icons.rounded.Tv
import com.axiel7.moelist.ui.icons.rounded.VideoLibrary
import com.axiel7.moelist.ui.icons.rounded.ViewDay
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4

/*
 * Format picker shared by the season chart and the anime / manga lists, so both sheets look
 * and behave the same.
 */

/** Formats offered for anime, in display order (null = All). */
val AnimeFormatOptions: List<MediaFormat?> = listOf(
    null,
    MediaFormat.TV,
    MediaFormat.MOVIE,
    MediaFormat.ONA,
    MediaFormat.OVA,
    MediaFormat.SPECIAL,
    MediaFormat.TV_SPECIAL,
)

/** Formats offered for manga, in display order (null = All). */
val MangaFormatOptions: List<MediaFormat?> = listOf(
    null,
    MediaFormat.MANGA,
    MediaFormat.ONE_SHOT,
    MediaFormat.MANHWA,
    MediaFormat.MANHUA,
    MediaFormat.NOVEL,
    MediaFormat.LIGHT_NOVEL,
)

/** Icon of a format in the picker (null = All). */
val MediaFormat?.pickerIcon: ImageVector
    get() = when (this) {
        null -> Icons.Rounded.Apps
        MediaFormat.TV -> Icons.Rounded.Tv
        MediaFormat.MOVIE -> Icons.Rounded.Movie
        MediaFormat.ONA -> Icons.Rounded.Language
        MediaFormat.OVA -> Icons.Rounded.VideoLibrary
        MediaFormat.SPECIAL -> Icons.Rounded.AutoAwesome
        MediaFormat.TV_SPECIAL -> Icons.Rounded.LiveTv
        MediaFormat.MANGA -> Icons.AutoMirrored.Rounded.MenuBook
        MediaFormat.ONE_SHOT -> Icons.Rounded.Bookmark
        MediaFormat.MANHWA -> Icons.Rounded.ViewDay
        MediaFormat.MANHUA -> Icons.Rounded.Brush
        MediaFormat.NOVEL -> Icons.Rounded.Book
        MediaFormat.LIGHT_NOVEL -> Icons.Rounded.AutoStories
        MediaFormat.DOUJINSHI -> Icons.Rounded.Draw
        else -> Icons.Rounded.Apps
    }

/**
 * Whole content of a format bottom sheet: header, "All" on its own, then the formats.
 *
 * - One [PickerOptionRow] per format with its icon and count (badge on the right, so numbers
 *   line up).
 * - Formats with no entries are greyed out and can't be picked; "All" and the current
 *   choice always stay enabled, so you can never get stuck on an empty list.
 *
 * @param context optional list status the counts are for, shown under the title
 * @param onSelect called with the tapped format (even when it's already selected)
 */
@Composable
fun MediaFormatSheetContent(
    options: List<MediaFormat?>,
    selected: MediaFormat?,
    counts: Map<MediaFormat?, Int>,
    onSelect: (MediaFormat?) -> Unit,
    modifier: Modifier = Modifier,
    context: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing16)
            .padding(bottom = Spacing16),
    ) {
        SheetHeader(
            title = stringResource(R.string.format),
            subtitle = context?.let { stringResource(R.string.format_counts_for, it) },
        )

        Column(
            modifier = Modifier
                .padding(top = Spacing8)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(Spacing12),
        ) {
            // "All" means no filter, so it sits apart from the formats
            options.partition { it == null }.toList().forEach { group ->
                Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    group.forEachIndexed { index, format ->
                        val count = counts[format] ?: 0
                        val isSelected = selected == format
                        PickerOptionRow(
                            label = format?.localized() ?: stringResource(R.string.all),
                            icon = rememberVectorPainter(format.pickerIcon),
                            selected = isSelected,
                            enabled = isSelected || format == null || count > 0,
                            index = index,
                            count = group.size,
                            onClick = { onSelect(format) },
                            trailingContent = { CountBadge(count = count, selected = isSelected) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountBadge(
    count: Int,
    selected: Boolean,
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surfaceContainerHighest,
        contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant,
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMediumEmphasized,
            modifier = Modifier.padding(horizontal = Spacing12, vertical = Spacing4),
        )
    }
}
