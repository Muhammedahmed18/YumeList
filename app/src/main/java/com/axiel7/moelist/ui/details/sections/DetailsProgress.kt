package com.axiel7.moelist.ui.details.sections

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.anime.AnimeDetails
import com.axiel7.moelist.data.model.manga.MangaDetails
import com.axiel7.moelist.data.model.manga.MyMangaListStatus
import com.axiel7.moelist.ui.composables.score.MyScoreShape
import com.axiel7.moelist.data.model.media.BaseMediaDetails
import com.axiel7.moelist.ui.theme.ShapeExtraLarge
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.userlist.composables.ListProgressBar

/**
 * The user's progress as a count over a bar, with their score beside both. Shown only for titles on
 * their list. Anime counts episodes; manga counts chapters (or volumes, when that is what the
 * user tracks), with the volumes on a second line. Tapping it opens the edit sheet.
 */
@Composable
fun DetailsProgress(
    details: BaseMediaDetails?,
    isUpdatingStatus: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (details == null) return
    val entry = details.myListStatus ?: return

    val mangaEntry = entry as? MyMangaListStatus
    val isVolumeProgress = mangaEntry?.isUsingVolumeProgress() == true
    val progress = if (isVolumeProgress) mangaEntry.numVolumesRead else entry.progress ?: 0
    val total = when {
        details is AnimeDetails -> details.numEpisodes
        isVolumeProgress -> (details as? MangaDetails)?.numVolumes
        else -> (details as? MangaDetails)?.numChapters
    } ?: 0

    val progressText = progressCountText(
        progress = progress,
        total = total,
        descriptionRes = when {
            details is AnimeDetails -> R.string.progress_episodes_description
            isVolumeProgress -> R.string.progress_volumes_description
            else -> R.string.progress_chapters_description
        },
        pluralRes = when {
            details is AnimeDetails -> R.plurals.num_episodes
            isVolumeProgress -> R.plurals.num_volumes
            else -> R.plurals.num_chapters
        },
    )

    // Manga read by chapter: show the volumes too once any are logged
    val volumesText = mangaEntry
        ?.takeIf { !isVolumeProgress && it.numVolumesRead > 0 }
        ?.let {
            progressCountText(
                progress = it.numVolumesRead,
                total = (details as? MangaDetails)?.numVolumes ?: 0,
                descriptionRes = R.string.progress_volumes_description,
                pluralRes = R.plurals.num_volumes,
            )
        }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ShapeExtraLarge)
            .clickable(
                onClickLabel = stringResource(R.string.edit),
                role = Role.Button,
                onClick = { if (!isUpdatingStatus) onClick() }
            )
            .padding(horizontal = Spacing12, vertical = Spacing12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing16)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spacing8)
        ) {
            Column {
                Text(
                    text = progressText,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
                if (volumesText != null) {
                    Text(
                        text = volumesText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            // No bar without a known total: there is nothing to measure against
            if (total > 0) {
                ListProgressBar(progress = progress.toFloat() / total)
            }
        }
        MyScoreShape(
            score = entry.score,
            size = EntryScoreSize,
            style = MaterialTheme.typography.titleLargeEmphasized,
        )
    }
}

private val EntryScoreSize = 52.dp

/** "5 of 12 episodes", or "5 episodes, total unknown". */
@Composable
private fun progressCountText(
    progress: Int,
    total: Int,
    descriptionRes: Int,
    pluralRes: Int,
): String =
    if (total > 0) stringResource(descriptionRes, progress, total)
    else stringResource(
        R.string.progress_unknown_total_description,
        pluralStringResource(pluralRes, progress, progress)
    )
