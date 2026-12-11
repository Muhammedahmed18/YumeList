package com.axiel7.moelist.ui.details.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.anime.AnimeDetails
import com.axiel7.moelist.data.model.manga.MangaDetails
import com.axiel7.moelist.data.model.manga.MyMangaListStatus
import com.axiel7.moelist.ui.composables.score.MyScoreBadge
import com.axiel7.moelist.ui.details.MediaDetailsUiState
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.userlist.composables.ListProgressBar

/**
 * The user's own progress and score, shown only for titles on their list. Anime counts
 * episodes; manga counts chapters (or volumes, when that is what the user tracks), with the
 * volumes on a second line. Tapping it opens the edit sheet.
 */
@Composable
fun DetailsProgress(
    uiState: MediaDetailsUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val details = uiState.mediaDetails ?: return
    val entry = uiState.myListStatus ?: return

    val mangaEntry = entry as? MyMangaListStatus
    val isVolumeProgress = mangaEntry?.isUsingVolumeProgress() == true
    val progress = if (isVolumeProgress) mangaEntry?.numVolumesRead ?: 0 else entry.progress ?: 0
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

    val editLabel = stringResource(R.string.edit)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DetailsCardCorner),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DetailsHorizontalPadding)
            // Names the tap for screen readers ("double tap to edit")
            .semantics {
                role = Role.Button
                onClick(label = editLabel, action = null)
            }
    ) {
        Column(
            modifier = Modifier.padding(DetailsCardPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing8)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing16)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = progressText,
                        style = MaterialTheme.typography.titleSmallEmphasized,
                    )
                    if (volumesText != null) {
                        Text(
                            text = volumesText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                MyScoreBadge(score = entry.score)
            }
            // No bar without a known total: there is nothing to measure against
            if (total > 0) {
                ListProgressBar(progress = progress.toFloat() / total)
            }
        }
    }
}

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
