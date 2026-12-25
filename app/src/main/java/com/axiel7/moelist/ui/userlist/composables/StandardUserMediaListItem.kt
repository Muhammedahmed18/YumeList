package com.axiel7.moelist.ui.userlist.composables

import com.axiel7.moelist.ui.theme.MinTouchTarget
import com.axiel7.moelist.ui.composables.score.MyScoreBadge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.anime.AnimeNode
import com.axiel7.moelist.data.model.anime.exampleUserAnimeList
import com.axiel7.moelist.data.model.manga.UserMangaList
import com.axiel7.moelist.data.model.media.BaseMediaNode
import com.axiel7.moelist.data.model.media.BaseUserMediaList
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaFormat
import com.axiel7.moelist.data.model.media.MediaStatus
import com.axiel7.moelist.ui.composables.RollingNumberText
import com.axiel7.moelist.ui.composables.SkeletonBox
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_MEDIUM_HEIGHT
import com.axiel7.moelist.ui.composables.media.MEDIA_POSTER_MEDIUM_WIDTH
import com.axiel7.moelist.ui.composables.media.MediaPoster
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ShapeFull
import com.axiel7.moelist.ui.theme.ShapePoster
import com.axiel7.moelist.ui.theme.tabular
import com.axiel7.moelist.utils.NumExtensions.toStringPositiveValueOrUnknown

/** Gap between the poster and the info column; the placeholder row mirrors it. */
private val InfoColumnStartPadding = Spacing16

/** The app's shared medium poster size (2:3). */
private val PosterWidth = MEDIA_POSTER_MEDIUM_WIDTH.dp
private val PosterHeight = MEDIA_POSTER_MEDIUM_HEIGHT.dp

/** Episode/chapter progress bar thickness in a list row (the detail and edit bars stay 12dp). */
private val ListItemProgressBarHeight = 8.dp

private const val STACKED_QUICK_ADD_FONT_SCALE = 1.3f

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun StandardUserMediaListItem(
    item: BaseUserMediaList<out BaseMediaNode>,
    listStatus: ListStatus?,
    // Shared-transition key of the poster (see posterSharedKey); null = no shared transition
    posterKey: String? = null,
    // Position in the list, for the segmented shape (index 0 / count 1 = standalone card)
    index: Int = 0,
    count: Int = 1,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onClickPlus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalProgress = item.totalProgress()
    val userProgress = item.userProgress()
    val score = item.listStatus?.score?.takeIf { it > 0 }
    val broadcast = (item.node as? AnimeNode)?.broadcast
    val isAiring = item.isAiring
    val isNotYetAired = (item.node as? AnimeNode)?.status == MediaStatus.NOT_AIRED
    // Nothing left to add once a known total is reached
    val isAtTotal = (totalProgress ?: 0) > 0 && (userProgress ?: 0) >= (totalProgress ?: 0)
    val showQuickAdd = !isAtTotal && !isNotYetAired && (listStatus?.isCurrent() == true ||
        (listStatus?.isPlanning() == true && item.hasStarted))

    // Manga can be tracked in chapters or volumes, so the unit is shown
    val isManga = item is UserMangaList
    val isVolumeProgress = (item as? UserMangaList)?.listStatus?.isUsingVolumeProgress() == true
    val progressUnit = when {
        !isManga -> null
        isVolumeProgress -> stringResource(R.string.volumes_short)
        else -> stringResource(R.string.chapters_short)
    }
    // One sentence for screen readers instead of the separate rolling digits
    val progressDescription = if ((totalProgress ?: 0) > 0) {
        stringResource(
            when {
                !isManga -> R.string.progress_episodes_description
                isVolumeProgress -> R.string.progress_volumes_description
                else -> R.string.progress_chapters_description
            },
            userProgress ?: 0,
            totalProgress ?: 0,
        )
    } else {
        stringResource(
            R.string.progress_unknown_total_description,
            pluralStringResource(
                when {
                    !isManga -> R.plurals.num_episodes
                    isVolumeProgress -> R.plurals.num_volumes
                    else -> R.plurals.num_chapters
                },
                userProgress ?: 0,
                userProgress ?: 0,
            ),
        )
    }
    val haptic = LocalHapticFeedback.current
    val title = item.node.userPreferredTitle()

    // With large fonts +1 goes below the count, which needs the full width by then
    val stackQuickAdd = LocalDensity.current.fontScale > STACKED_QUICK_ADD_FONT_SCALE
    val quickAddButton = @Composable {
        PlusOneButton(
            description = stringResource(
                when {
                    !isManga -> R.string.plus_one_episode_description
                    isVolumeProgress -> R.string.plus_one_volume_description
                    else -> R.string.plus_one_chapter_description
                },
                title,
            ),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                onClickPlus()
            }
        )
    }

    // Format is quiet text; the airing or publishing state is a tonal chip, as it's the part
    // that changes. Finished titles, the usual case, have no chip.
    val formatText = item.node.mediaFormat?.localized()
    val mangaStatus = item.node.status.takeIf { isManga }
    val isOngoing = isAiring || mangaStatus == MediaStatus.PUBLISHING
    val statusText = when {
        isAiring ->
            // The countdown is blank when the broadcast day or time is unknown
            broadcast?.airingInString()?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.airing)
        isNotYetAired -> stringResource(R.string.not_yet_aired)
        mangaStatus != null && mangaStatus != MediaStatus.FINISHED -> mangaStatus.localized()
        else -> null
    }

    // Segmented row: grouped corners, pressed-shape morph and a ripple clipped to the shape.
    // Inner clickables (the +1 button) still receive their own taps first.
    ListSegment(
        index = index,
        count = count,
        modifier = modifier,
        onClick = onClick,
        onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongClick()
        },
        onLongClickLabel = stringResource(R.string.edit),
    ) {
        Row(
            modifier = Modifier.padding(Spacing12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // --- Poster Column ---
            Box {
                // MediaPoster clips itself (ShapePoster), so the corners stay rounded in the transition
                MediaPoster(
                    url = item.node.mainPicture?.large,
                    sharedKey = posterKey,
                    showShadow = true,
                    modifier = Modifier.size(width = PosterWidth, height = PosterHeight)
                )

                // Score badge — bottom-left overlay (only when a score is given)
                MyScoreBadge(
                    score = score,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(Spacing4)
                )
            }

            // --- Info Column ---
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = InfoColumnStartPadding)
                    // At least as tall as the poster, so the progress sits at its bottom
                    .heightIn(min = PosterHeight),
            ) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2
                )

                if (formatText != null || statusText != null) {
                    Spacer(modifier = Modifier.height(Spacing8))
                    // Wraps rather than cutting off the countdown with large fonts
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(Spacing8),
                        verticalArrangement = Arrangement.spacedBy(Spacing4),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        formatText?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        statusText?.let {
                            Surface(
                                shape = ShapeFull,
                                color = if (isOngoing) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (isOngoing) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                            ) {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(
                                        horizontal = Spacing8,
                                        vertical = Spacing4
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Count with +1 beside it, over a full-width bar, at the foot of the column
                Column(
                    modifier = Modifier.padding(top = Spacing8),
                    verticalArrangement = Arrangement.spacedBy(Spacing4)
                ) {
                    // The minimum height keeps every card's rhythm the same when there's no +1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = MinTouchTarget),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing8)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clearAndSetSemantics { contentDescription = progressDescription },
                        ) {
                            RollingNumberText(
                                targetValue = userProgress ?: 0,
                                modifier = Modifier.alignByBaseline(),
                                style = MaterialTheme.typography.titleLargeEmphasized,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                // Only the unit may wrap to a second line, when a long count
                                // leaves no room for it (the other spaces are non-breaking)
                                text = buildString {
                                    append("\u00A0/\u00A0${totalProgress.toStringPositiveValueOrUnknown()}")
                                    if (progressUnit != null) append(" $progressUnit")
                                },
                                modifier = Modifier.alignByBaseline(),
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (showQuickAdd && !stackQuickAdd) quickAddButton()
                    }
                    if (showQuickAdd && stackQuickAdd) quickAddButton()

                    // Only when the total is known, so unknown-progress entries don't keep
                    // an empty gap. Always the primary colour (not the status colour), so a
                    // dropped item isn't drawn in the error colour.
                    if ((totalProgress ?: 0) > 0) {
                        ListProgressBar(
                            progress = item.calculateProgressBarValue(),
                            height = ListItemProgressBarHeight,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StandardUserMediaListItemPlaceholder(
    index: Int = 0,
    count: Int = 1,
) {
    // Same segmented container as the real row, so loading -> loaded doesn't jump
    ListSegment(index = index, count = count) {
        Row(
            modifier = Modifier.padding(Spacing12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Poster placeholder
            SkeletonBox(
                modifier = Modifier.size(width = PosterWidth, height = PosterHeight),
                shape = ShapePoster,
            )

            // Info column placeholder — mirrors real item structure
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = InfoColumnStartPadding)
                    .heightIn(min = PosterHeight)
            ) {
                // Title line
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                )

                Spacer(modifier = Modifier.height(Spacing4))

                // Second title line (short)
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(20.dp)
                )

                Spacer(modifier = Modifier.height(Spacing8))

                // Metadata line placeholder
                SkeletonBox(
                    modifier = Modifier
                        .width(120.dp)
                        .height(16.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                // Count, +1 and bar placeholders
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = MinTouchTarget),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SkeletonBox(
                        modifier = Modifier
                            .width(64.dp)
                            .height(20.dp)
                    )
                    SkeletonBox(
                        modifier = Modifier
                            .width(PlusOneButtonMinWidth)
                            .height(PlusOneButtonHeight),
                        shape = ShapeFull,
                    )
                }
                Spacer(modifier = Modifier.height(Spacing4))
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ListItemProgressBarHeight),
                    shape = ShapeFull,
                )
            }
        }
    }
}

// Large font scale: the info column must not clip next to the fixed-height poster
@Preview(name = "Font 1.0")
@Preview(name = "Font 2.0", fontScale = 2f)
@Composable
fun StandardUserMediaListItemPreview() {
    MoeListTheme {
        StandardUserMediaListItem(
            item = exampleUserAnimeList,
            listStatus = ListStatus.WATCHING,
            onClick = {},
            onLongClick = {},
            onClickPlus = {}
        )
    }
}
