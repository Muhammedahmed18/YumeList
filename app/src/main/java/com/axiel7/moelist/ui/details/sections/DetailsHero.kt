package com.axiel7.moelist.ui.details.sections

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import com.axiel7.moelist.ui.composables.ShapedIcon
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.automirrored.rounded.MenuBook
import com.axiel7.moelist.ui.icons.rounded.LiveTv
import com.axiel7.moelist.ui.theme.AlphaOverArtwork
import com.axiel7.moelist.ui.theme.ButtonHeightMedium
import com.axiel7.moelist.ui.theme.ConnectedLargeOuterCorner
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.lifecycle.compose.dropUnlessResumed
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.anime.AnimeDetails
import com.axiel7.moelist.data.model.manga.MangaDetails
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaStatus
import com.axiel7.moelist.ui.composables.defaultPlaceholder
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_BIG_HEIGHT
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_BIG_WIDTH
import com.axiel7.moelist.ui.composables.media.MediaPoster
import com.axiel7.moelist.data.model.media.BaseMediaDetails
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.ShapePoster

// Skeleton sizes, close to the elements they stand in for
private val HeroFactsPlaceholderWidth = 120.dp
private val HeroCountPlaceholderWidth = 100.dp
private val HeroCreatorPlaceholderWidth = 80.dp
private val HeroPillPlaceholderHeight = 32.dp
/** The 56dp status button's own round ends, plus the panel's 8dp padding. */
private val EntryPanelShape = RoundedCornerShape(36.dp)

private val AiringIconSize = 44.dp

private val HeroStatusCardPlaceholderHeight = 68.dp

/**
 * Header of the details screen, drawn over [DetailsBackdrop]: the poster (the landing spot of
 * the shared poster transition) and, next to it, quick facts, studios / authors and the airing
 * status. Under them, across the full width, the user's own entry: the list-status split button
 * with their progress and score. The title lives in the top app bar, which collapses into it.
 */
@Composable
fun DetailsHero(
    details: BaseMediaDetails?,
    isAnime: Boolean,
    // Studios (anime) or authors (manga)
    creators: String?,
    isLoading: Boolean,
    isUpdatingStatus: Boolean,
    pendingStatus: ListStatus?,
    initialPosterUrl: String?,
    initialPosterKey: String?,
    onPosterClick: () -> Unit,
    onEditClick: () -> Unit,
    onStatusSelected: (ListStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(
            start = DetailsHorizontalPadding,
            end = DetailsHorizontalPadding,
            top = Spacing4,
            bottom = Spacing16
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing16)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing16)) {
            val posterDescription = stringResource(R.string.poster)
            MediaPoster(
                url = details?.mainPicture?.large ?: initialPosterUrl,
                // The image tapped on the previous screen stays underneath until the large
                // one has loaded (the Home airing row passes the smaller `medium` image)
                lowResUrl = initialPosterUrl,
                shape = ShapePoster,
                sharedKey = initialPosterKey,
                // Back swipe: the hero slides away with the page instead of flying to the list
                flyOnExit = false,
                modifier = Modifier
                    .size(
                        width = MEDIA_POSTER_BIG_WIDTH.dp,
                        height = MEDIA_POSTER_BIG_HEIGHT.dp
                    )
                    // Same shape as the poster (MediaPoster clips itself too); kept here so
                    // the placeholder and the click ripple are rounded as well
                    .clip(ShapePoster)
                    // No skeleton over the poster when we already have it from the previous screen
                    .defaultPlaceholder(visible = isLoading && initialPosterUrl == null)
                    .clickable(
                        onClickLabel = stringResource(R.string.view_poster),
                        role = Role.Button,
                        onClick = dropUnlessResumed { onPosterClick() }
                    )
                    .semantics { contentDescription = posterDescription }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    // At least the poster's height, but free to grow: with a large font or a long
                    // airing schedule the airing status must not be pushed out and clipped
                    .heightIn(min = MEDIA_POSTER_BIG_HEIGHT.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing8)
            ) {
                if (details == null) {
                    HeroPlaceholder(width = HeroFactsPlaceholderWidth, height = HeroPillPlaceholderHeight)
                    HeroPlaceholder(width = HeroCountPlaceholderWidth, height = HeroPillPlaceholderHeight)
                    HeroPlaceholder(width = HeroCreatorPlaceholderWidth, height = Spacing16)
                } else {
                    // Quick facts: [ TV | 2026 ] on top, [ Episodes (12) ] below, then who made it
                    val formatAndYear = listOfNotNull(
                        details.mediaFormat?.localized(),
                        details.startYear?.takeIf { it.isNotBlank() },
                    ).ifEmpty { listOf(stringResource(R.string.unknown)) }
                    DetailsConnectedPills(segments = formatAndYear)

                    // MAL gives 0 (or nothing) while the total isn't known: no pill then
                    val count = when (details) {
                        is AnimeDetails -> details.numEpisodes
                        is MangaDetails -> details.numChapters
                        else -> null
                    }
                    if (count != null && count > 0) {
                        val countLabel = stringResource(
                            if (isAnime) R.string.episodes else R.string.chapters
                        ).replaceFirstChar { it.uppercase() }
                        DetailsConnectedPills(
                            segments = listOf("$countLabel ($count)"),
                            accentFirst = false
                        )
                    }

                    if (creators != null) {
                        val creatorsLabel = stringResource(
                            if (isAnime) R.string.studios else R.string.authors
                        )
                        Text(
                            text = creators,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            // No line limit: this is the only place that lists them
                            modifier = Modifier.semantics {
                                contentDescription = "$creatorsLabel, $creators"
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (details == null) {
                    // Where the airing status will be
                    HeroPlaceholder(height = HeroStatusCardPlaceholderHeight)
                }

                details?.status?.let { status ->
                    AiringStatusCard(
                        status = status,
                        isAnime = isAnime,
                        scheduleText = if (status == MediaStatus.AIRING) {
                            (details as? AnimeDetails)?.broadcast?.localDayAndTimeText()
                        } else null
                    )
                }
            }
        }

        if (details == null) {
            // Where the list button will be
            HeroPlaceholder(height = ButtonHeightMedium)
        } else {
            ListEntry(
                details = details,
                isAnime = isAnime,
                isUpdatingStatus = isUpdatingStatus,
                pendingStatus = pendingStatus,
                onEditClick = onEditClick,
                onStatusSelected = onStatusSelected,
            )
        }
    }
}

/**
 * The user's entry: the status button on a panel with their progress and score, or just the
 * button while the title isn't in their list.
 */
@Composable
private fun ListEntry(
    details: BaseMediaDetails,
    isAnime: Boolean,
    isUpdatingStatus: Boolean,
    pendingStatus: ListStatus?,
    onEditClick: () -> Unit,
    onStatusSelected: (ListStatus) -> Unit,
) {
    val isInList = details.myListStatus != null
    Surface(
        shape = EntryPanelShape,
        color = if (isInList) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(if (isInList) Spacing8 else 0.dp)) {
            DetailsStatusButton(
                currentStatus = details.myListStatus?.status,
                statuses = if (isAnime) ListStatus.listStatusAnimeValues
                else ListStatus.listStatusMangaValues,
                onEditClick = onEditClick,
                onStatusSelected = onStatusSelected,
                modifier = Modifier.fillMaxWidth(),
                isUpdating = isUpdatingStatus,
                pendingStatus = pendingStatus,
                isNotYetAired = isAnime && details.status == MediaStatus.NOT_AIRED,
            )
            DetailsProgress(
                details = details,
                isUpdatingStatus = isUpdatingStatus,
                onClick = onEditClick,
            )
        }
    }
}

/** Skeleton block standing in for a hero element while loading; full width without [width]. */
@Composable
private fun HeroPlaceholder(
    height: Dp,
    width: Dp? = null,
) {
    Spacer(
        modifier = Modifier
            .then(if (width != null) Modifier.width(width) else Modifier.fillMaxWidth())
            .height(height)
            .defaultPlaceholder(visible = true)
    )
}

/** Airing / publishing status with its icon and, while airing, the local schedule. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AiringStatusCard(
    status: MediaStatus,
    isAnime: Boolean,
    scheduleText: String?,
) {
    val (iconContainer, iconContent) = status.statusColors()
    val icon: @Composable () -> Unit = {
        ShapedIcon(
            icon = if (isAnime) Icons.Rounded.LiveTv else Icons.AutoMirrored.Rounded.MenuBook,
            shape = MaterialShapes.Cookie9Sided,
            size = AiringIconSize,
            containerColor = iconContainer,
            contentColor = iconContent,
        )
    }
    val texts: @Composable () -> Unit = {
        Column {
            Text(
                text = status.localized(),
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
            if (!scheduleText.isNullOrEmpty()) {
                Text(
                    text = scheduleText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    Surface(
        shape = RoundedCornerShape(ConnectedLargeOuterCorner),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = AlphaOverArtwork),
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        // With a large font the text needs the whole width beside the poster
        if (LocalDensity.current.fontScale > DETAILS_LARGE_FONT_SCALE) {
            Column(
                modifier = Modifier.padding(Spacing12),
                verticalArrangement = Arrangement.spacedBy(Spacing8),
            ) {
                icon()
                texts()
            }
        } else {
            Row(
                modifier = Modifier.padding(Spacing12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing12),
            ) {
                icon()
                texts()
            }
        }
    }
}
