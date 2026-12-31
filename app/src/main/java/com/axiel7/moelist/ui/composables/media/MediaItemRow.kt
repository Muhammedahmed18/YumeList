package com.axiel7.moelist.ui.composables.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.ui.composables.SkeletonBox
import com.axiel7.moelist.ui.composables.TextIconHorizontal
import com.axiel7.moelist.ui.composables.score.MeanScore
import com.axiel7.moelist.ui.composables.score.MyScoreShape
import com.axiel7.moelist.ui.theme.IconSizeCompact
import com.axiel7.moelist.ui.theme.ScreenPadding
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ShapeChip
import com.axiel7.moelist.ui.theme.ShapeExtraSmall
import com.axiel7.moelist.ui.theme.ShapePoster
import com.axiel7.moelist.ui.theme.tabular
import com.axiel7.moelist.ui.userlist.composables.ListSegment

private val PosterWidth = MEDIA_POSTER_SMALL_WIDTH.dp
private val PosterHeight = MEDIA_POSTER_SMALL_HEIGHT.dp

/**
 * The one horizontal media row, used by Search and Ranking, in the same connected group as the
 * anime and manga lists.
 *
 * Poster: optional [topBadge] at the top-start (the rank) and the user's own score at the
 * bottom-start, like My List. Text side: title and metadata at the top; the list status, the
 * community mean score and an optional member count at the bottom.
 *
 * @param index position in the list, for the connected corners (index 0 / count 1 = a card on
 * its own, as in the tablet grid)
 */
@Composable
fun MediaItemRow(
    title: String,
    imageUrl: String?,
    tags: List<String>,
    meanScore: String?,
    personalScore: Int,
    status: ListStatus?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int = 0,
    count: Int = 1,
    // Shared-transition key of the poster (see posterSharedKey); null = no shared transition
    posterKey: String? = null,
    members: String? = null,
    horizontalPadding: Dp = ScreenPadding,
    topBadge: (@Composable () -> Unit)? = null,
) {
    ListSegment(
        index = index,
        count = count,
        modifier = modifier,
        horizontalPadding = horizontalPadding,
        onClick = onClick,
        leadingContent = {
            Box {
                // MediaPoster clips itself (ShapePoster), so the corners stay rounded in the transition
                MediaPoster(
                    url = imageUrl,
                    sharedKey = posterKey,
                    modifier = Modifier.size(width = PosterWidth, height = PosterHeight)
                )
                if (topBadge != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(Spacing4)
                    ) { topBadge() }
                }
                MyScoreShape(
                    score = personalScore,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(Spacing4)
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // At least as tall as the poster, so the score sits at its bottom
                .heightIn(min = PosterHeight),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )
            if (tags.isNotEmpty()) {
                Text(
                    text = tags.joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                    modifier = Modifier.padding(top = Spacing4),
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (status != null) {
                MediaStatusIndicator(
                    status = status,
                    modifier = Modifier.padding(top = Spacing8),
                )
            }
            if (meanScore != null || members != null) {
                FlowRow(
                    modifier = Modifier.padding(top = Spacing8),
                    horizontalArrangement = Arrangement.spacedBy(Spacing12),
                    verticalArrangement = Arrangement.spacedBy(Spacing4),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    if (meanScore != null) {
                        MeanScore(score = meanScore)
                    }
                    if (members != null) {
                        TextIconHorizontal(
                            text = members,
                            icon = R.drawable.ic_round_group_24,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                            iconSize = IconSizeCompact
                        )
                    }
                }
            }
        }
    }
}

/** Loading skeleton with the same layout as [MediaItemRow]. */
@Composable
fun MediaItemRowPlaceholder(
    index: Int = 0,
    count: Int = 1,
) {
    ListSegment(
        index = index,
        count = count,
        horizontalPadding = ScreenPadding,
        leadingContent = {
            SkeletonBox(
                modifier = Modifier.size(width = PosterWidth, height = PosterHeight),
                shape = ShapePoster,
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = PosterHeight),
            verticalArrangement = Arrangement.spacedBy(Spacing8),
        ) {
            Bar(width = 180, height = 20)
            Bar(width = 120, height = 16)
            Spacer(modifier = Modifier.weight(1f))
            Bar(width = 72, height = 28, chip = true)
        }
    }
}

@Composable
private fun Bar(width: Int, height: Int, chip: Boolean = false) {
    SkeletonBox(
        modifier = Modifier.size(width = width.dp, height = height.dp),
        shape = if (chip) ShapeChip else ShapeExtraSmall,
    )
}

@Preview
@Composable
private fun MediaItemRowPreview() {
    MoeListTheme {
        Column {
            MediaItemRow(
                title = "Frieren: Beyond Journey's End and a very long title to preview wrapping",
                imageUrl = null,
                tags = listOf("TV", "28 Episodes", "Fall 2023"),
                meanScore = "9.31",
                members = "1,024,512",
                personalScore = 8,
                status = ListStatus.WATCHING,
                onClick = {}
            )
            MediaItemRowPlaceholder()
        }
    }
}
