package com.axiel7.moelist.ui.details.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.anime.RelatedAnime
import com.axiel7.moelist.data.model.manga.RelatedManga
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.media.RelationType
import com.axiel7.moelist.ui.base.navigation.NavActionManager
import com.axiel7.moelist.ui.composables.PosterSection
import com.axiel7.moelist.ui.composables.media.MediaItemVertical
import com.axiel7.moelist.ui.composables.media.RelationTag
import com.axiel7.moelist.ui.composables.posterSharedKey
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing8

/**
 * Normalized UI model so the RelatedAnime and RelatedManga types (which do not share a
 * common supertype here) can be displayed and filtered through one code path.
 */
@Immutable
private data class RelatedRow(
    val id: Int,
    val imageUrl: String?,
    val title: String,
    val relation: String,
    val relationType: RelationType,
    val mediaType: MediaType,
)

/**
 * Franchise timeline (sequels / prequels) and the other related entries, filterable by relation
 * with rounded filter pills. Each group sits in a rounded section card. Each poster is a shared
 * element scoped to this details screen (see [PosterSection.details]).
 *
 * @param showTimeline / showOthers which of the two parts to show, so the details screen can
 * put other sections (Characters) between them
 */
@Composable
fun DetailsRelated(
    mediaId: Int?,
    relatedAnime: List<RelatedAnime>,
    relatedManga: List<RelatedManga>,
    navActionManager: NavActionManager,
    modifier: Modifier = Modifier,
    showTimeline: Boolean = true,
    showOthers: Boolean = true,
) {
    // Keys are scoped to this details screen, so a related poster never shares a key with the
    // hero of the details screen it came from (related lists are often two-way)
    val relatedSection = PosterSection.details(mediaId)
    val all = relatedAnime.map {
        RelatedRow(
            id = it.node.id,
            imageUrl = it.node.mainPicture?.large,
            title = it.node.userPreferredTitle(),
            relation = it.relationType.localized(),
            relationType = it.relationType,
            mediaType = MediaType.ANIME,
        )
    } + relatedManga.map {
        RelatedRow(
            id = it.node.id,
            imageUrl = it.node.mainPicture?.large,
            title = it.node.userPreferredTitle(),
            relation = it.relationType.localized(),
            relationType = it.relationType,
            mediaType = MediaType.MANGA,
        )
    }
    if (all.isEmpty()) return

    Column(modifier = modifier) {

        // Timeline focus: Sequels and Prequels
        val timeline = all.filter { it.relationType == RelationType.SEQUEL || it.relationType == RelationType.PREQUEL }
        val others = all.filter { it.relationType != RelationType.SEQUEL && it.relationType != RelationType.PREQUEL }

        if (showTimeline && timeline.isNotEmpty()) {
            DetailsSectionTitle(text = stringResource(R.string.franchise_timeline))
            DetailsSectionCard(contentPadding = PaddingValues(vertical = Spacing12)) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = Spacing12),
                    horizontalArrangement = Arrangement.spacedBy(Spacing12)
                ) {
                    items(
                        items = timeline,
                        key = { "${it.mediaType}-${it.id}" }
                    ) { row ->
                        MediaItemVertical(
                            imageUrl = row.imageUrl,
                            posterKey = posterSharedKey(relatedSection, row.mediaType, row.id),
                            title = row.title,
                            subtitle = { RelationTag(text = row.relation) },
                            minLines = 2,
                            onClick = dropUnlessResumed {
                                navActionManager.toMediaDetails(
                                    row.mediaType,
                                    row.id,
                                    posterUrl = row.imageUrl,
                                    posterKey = posterSharedKey(relatedSection, row.mediaType, row.id),
                                )
                            }
                        )
                    }
                }
            }
        }

        if (showOthers && others.isNotEmpty()) {
            // Named after what is actually listed: adaptations can mix anime and manga
            val types = others.map { it.mediaType }.distinct()
            DetailsSectionTitle(
                text = stringResource(
                    when (types.singleOrNull()) {
                        MediaType.ANIME -> R.string.related_anime
                        MediaType.MANGA -> R.string.related_manga
                        null -> R.string.related_anime_manga
                    }
                )
            )

            val categories = listOf<String?>(null) + others.map { it.relation }.distinct()
            var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
            val filtered = if (selectedCategory == null) others
            else others.filter { it.relation == selectedCategory }

            // Reset by the filter pills, not by an effect: an effect would also run (and
            // collapse the list) every time the section scrolls back into view
            var showAll by rememberSaveable { mutableStateOf(false) }
            val displayItems = if (showAll || filtered.size <= 5) filtered else filtered.take(5)

            DetailsSectionCard(contentPadding = PaddingValues(vertical = Spacing12)) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = Spacing12),
                    horizontalArrangement = Arrangement.spacedBy(Spacing8),
                ) {
                    items(categories) { category ->
                        DetailsFilterPill(
                            text = category ?: stringResource(R.string.all),
                            selected = selectedCategory == category,
                            onClick = {
                                if (selectedCategory != category) {
                                    selectedCategory = category
                                    showAll = false
                                }
                            },
                            selectedIcon = Icons.Rounded.Check,
                        )
                    }
                }

                LazyRow(
                    modifier = Modifier.padding(top = Spacing12),
                    contentPadding = PaddingValues(horizontal = Spacing12),
                    horizontalArrangement = Arrangement.spacedBy(Spacing12)
                ) {
                    items(
                        items = displayItems,
                        key = { "${it.mediaType}-${it.id}" }
                    ) { row ->
                        MediaItemVertical(
                            imageUrl = row.imageUrl,
                            posterKey = posterSharedKey(relatedSection, row.mediaType, row.id),
                            title = row.title,
                            subtitle = { RelationTag(text = row.relation) },
                            minLines = 2,
                            onClick = dropUnlessResumed {
                                navActionManager.toMediaDetails(
                                    row.mediaType,
                                    row.id,
                                    posterUrl = row.imageUrl,
                                    posterKey = posterSharedKey(relatedSection, row.mediaType, row.id),
                                )
                            }
                        )
                    }
                }

                if (filtered.size > 5) {
                    DetailsExpandButton(
                        expanded = showAll,
                        onClick = { showAll = !showAll },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = Spacing8)
                    )
                }
            }
        }
    }
}
