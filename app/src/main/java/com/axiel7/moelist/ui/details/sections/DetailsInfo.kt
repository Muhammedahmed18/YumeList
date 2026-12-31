package com.axiel7.moelist.ui.details.sections

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.ui.platform.LocalDensity
import androidx.graphics.shapes.RoundedPolygon
import com.axiel7.moelist.ui.composables.ShapedIcon
import com.axiel7.moelist.ui.theme.connectedGridShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.anime.AnimeDetails
import com.axiel7.moelist.data.model.manga.MangaDetails
import com.axiel7.moelist.data.model.media.MediaFormat
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import com.axiel7.moelist.data.model.media.BaseMediaDetails
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.MenuBook
import com.axiel7.moelist.ui.icons.rounded.Bookmark
import com.axiel7.moelist.ui.icons.rounded.CalendarToday
import com.axiel7.moelist.ui.icons.rounded.Event
import com.axiel7.moelist.ui.icons.rounded.History
import com.axiel7.moelist.ui.icons.rounded.LiveTv
import com.axiel7.moelist.ui.icons.rounded.RssFeed
import com.axiel7.moelist.ui.icons.rounded.Schedule
import com.axiel7.moelist.utils.DateUtils.parseDateAndLocalize
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing2

/** One fact in the "More info" grid. */
private data class InfoEntry(
    val title: String,
    val value: String?,
    val icon: ImageVector,
    // Shape behind the icon
    val shape: RoundedPolygon,
)

/**
 * "More info": source / season / dates / broadcast / episode length (anime) or serialization /
 * volumes / dates (manga), as a 2-column grid of **connected tiles** (same style as the stat tiles: 2dp apart,
 * large outer corners, small inner corners). A last tile on its own takes the full width, e.g. the
 * length of an anime with no broadcast slot.
 * The studios / authors and the status aren't repeated here: the header has them.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailsInfo(
    details: BaseMediaDetails?,
    isAnime: Boolean,
    serialization: String?,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val entries = if (isAnime) {
        val anime = details as? AnimeDetails
        val broadcast = anime?.broadcast
        // Movies, OVAs, specials... have no weekly slot: no tile then, rather than "Unknown".
        // Kept while loading, so the grid doesn't grow for most titles
        val hasBroadcast = details == null ||
                broadcast?.dayOfTheWeek != null || broadcast?.startTime != null
        listOfNotNull(
            InfoEntry(stringResource(R.string.source), anime?.source?.localized(), Icons.Rounded.History, MaterialShapes.Cookie9Sided),
            InfoEntry(stringResource(R.string.season), anime?.startSeason?.seasonYearText(), Icons.Rounded.RssFeed, MaterialShapes.Clover4Leaf),
            InfoEntry(stringResource(R.string.start_date), details?.startDate?.parseDateAndLocalize(), Icons.Rounded.CalendarToday, MaterialShapes.Cookie4Sided),
            InfoEntry(stringResource(R.string.end_date), details?.endDate?.parseDateAndLocalize(), Icons.Rounded.Event, MaterialShapes.Cookie4Sided),
            if (hasBroadcast) InfoEntry(
                stringResource(R.string.broadcast),
                broadcast?.timeText(isAiring = false),
                Icons.Rounded.LiveTv, MaterialShapes.Sunny
            ) else null,
            InfoEntry(
                stringResource(
                    if (details?.mediaFormat == MediaFormat.MOVIE) R.string.movie_length
                    else R.string.episode_length
                ),
                anime?.episodeDurationLocalized(),
                Icons.Rounded.Schedule, MaterialShapes.Cookie9Sided
            ),
        )
    } else {
        val manga = details as? MangaDetails
        listOf(
            InfoEntry(stringResource(R.string.serialization), serialization, Icons.Rounded.Bookmark, MaterialShapes.Cookie9Sided),
            InfoEntry(
                stringResource(R.string.volumes),
                manga?.numVolumes?.takeIf { it > 0 }?.toString(),
                Icons.AutoMirrored.Rounded.MenuBook, MaterialShapes.Clover4Leaf
            ),
            InfoEntry(stringResource(R.string.start_date), details?.startDate?.parseDateAndLocalize(), Icons.Rounded.CalendarToday, MaterialShapes.Cookie4Sided),
            InfoEntry(stringResource(R.string.end_date), details?.endDate?.parseDateAndLocalize(), Icons.Rounded.Event, MaterialShapes.Cookie4Sided),
        )
    }
    // One column with a large font, where two would break the longer words
    val columns = if (LocalDensity.current.fontScale > DETAILS_LARGE_FONT_SCALE) 1 else INFO_COLUMNS
    val rows = entries.chunked(columns)

    Column(modifier = modifier) {
        DetailsSectionTitle(text = stringResource(R.string.more_info))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DetailsHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(DetailsTileGap)
        ) {
            rows.forEachIndexed { rowIndex, rowEntries ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        // Both tiles in a row get the height of the taller one
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(DetailsTileGap)
                ) {
                    rowEntries.forEachIndexed { columnIndex, entry ->
                        InfoTile(
                            entry = entry,
                            isLoading = isLoading,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(
                                    connectedGridShape(
                                        row = rowIndex,
                                        column = columnIndex,
                                        rows = rows.size,
                                        columns = rowEntries.size
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}

private const val INFO_COLUMNS = 2

@Composable
private fun InfoTile(
    entry: InfoEntry,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val value = entry.value ?: stringResource(R.string.unknown)
    Row(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .defaultPlaceholder(visible = isLoading)
            // Read as one item by TalkBack: "Source, Manga" (nothing while loading)
            .clearAndSetSemantics {
                if (!isLoading) contentDescription = "${entry.title}, $value"
            }
            .padding(Spacing12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing12)
    ) {
        ShapedIcon(icon = entry.icon, shape = entry.shape)
        Column(verticalArrangement = Arrangement.spacedBy(Spacing2)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmallEmphasized,
                // No line limit: long values must be readable in full
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
