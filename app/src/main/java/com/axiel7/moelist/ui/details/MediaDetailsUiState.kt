package com.axiel7.moelist.ui.details

import androidx.compose.runtime.Immutable
import com.axiel7.moelist.data.model.anime.AnimeDetails
import com.axiel7.moelist.data.model.anime.RelatedAnime
import com.axiel7.moelist.data.model.manga.MangaDetails
import com.axiel7.moelist.data.model.manga.RelatedManga
import com.axiel7.moelist.data.model.media.BaseMediaDetails
import com.axiel7.moelist.data.model.media.BaseMediaNode
import com.axiel7.moelist.data.model.media.BaseMyListStatus
import com.axiel7.moelist.data.model.media.BaseRecommendation
import com.axiel7.moelist.data.model.media.BaseRelated
import com.axiel7.moelist.data.model.media.Character
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaFormat
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.media.RelationType
import com.axiel7.moelist.data.model.media.Stat
import com.axiel7.moelist.ui.base.state.UiState

@Immutable
data class MediaDetailsUiState(
    val mediaDetails: BaseMediaDetails? = null,
    // Known from the route, so the screen has the right layout before the details load
    val mediaType: MediaType? = null,
    val statusDistribution: List<Stat<ListStatus>>? = null,
    val isLoadingStatusDistribution: Boolean = false,
    val hideScore: Boolean = false,
    val relatedAnime: List<RelatedAnime> = emptyList(),
    val relatedManga: List<RelatedManga> = emptyList(),
    val recommendations: List<BaseRecommendation> = emptyList(),
    val picturesUrls: List<String> = emptyList(),
    val characters: List<Character> = emptyList(),
    val isLoadingCharacters: Boolean = false,
    val hasLoadedCharacters: Boolean = false,
    val notification: String? = null,
    // Quick status change from the split button: the status being saved (shown on the button
    // straight away), whether a save/undo is running, and its one-time result for the snackbar
    val pendingStatus: ListStatus? = null,
    val isUpdatingStatus: Boolean = false,
    val statusResult: StatusChangeResult? = null,
    val startNotification: String? = null,
    override val isLoading: Boolean = true,
    override val message: String? = null,
) : UiState() {
    override fun setLoading(value: Boolean) = copy(isLoading = value)
    override fun setMessage(value: String?) = copy(message = value)

    val mediaInfo: BaseMediaNode?
        get() = (mediaDetails as? AnimeDetails)?.toAnimeNode()
            ?: (mediaDetails as? MangaDetails)?.toMangaNode()

    val myListStatus: BaseMyListStatus?
        get() = mediaDetails?.myListStatus

    val isNewEntry
        get() = mediaDetails?.myListStatus == null

    val isAnime
        get() = if (mediaDetails != null) mediaDetails is AnimeDetails
        else mediaType == MediaType.ANIME

    // Null (shown as "Unknown") when the API sends nothing or an empty list
    val studiosJoined = (mediaDetails as? AnimeDetails)?.studios
        ?.joinToString { it.name }
        ?.takeIf { it.isNotBlank() }

    val authorsJoined = (mediaDetails as? MangaDetails)?.authors
        ?.map { "${it.node.firstName} ${it.node.lastName}".trim() }
        ?.filter { it.isNotEmpty() }
        ?.joinToString()
        ?.takeIf { it.isNotEmpty() }

    val serializationJoined = (mediaDetails as? MangaDetails)?.serialization
        ?.joinToString { it.node.name }
        ?.takeIf { it.isNotBlank() }

    val allRelatedMedia: List<BaseRelated>
        get() = relatedAnime + relatedManga

    /**
     * "If you liked this" picks, most recommended first, without this title and without what
     * the Related section already shows.
     */
    val visibleRecommendations: List<BaseRecommendation>
        get() {
            val shown = allRelatedMedia.map { it.node.mediaType to it.node.id }.toSet() +
                (mediaDetails?.let { it.mediaType to it.id }?.let { setOf(it) } ?: emptySet())
            return recommendations
                .filterNot { (it.node.mediaType to it.node.id) in shown }
                .distinctBy { it.node.id }
                .sortedByDescending { it.numRecommendations }
        }

    val coreRelatedMedia: List<BaseRelated>
        get() = allRelatedMedia.filter {
            it.relationType == RelationType.PREQUEL || it.relationType == RelationType.SEQUEL
        }

    val categorizedRelatedMedia: Map<MediaFormat, List<BaseRelated>>
        get() = allRelatedMedia
            .filter { it.relationType != RelationType.PREQUEL && it.relationType != RelationType.SEQUEL }
            .groupBy { it.node.mediaFormat ?: MediaFormat.UNKNOWN }
            .filter { it.value.isNotEmpty() }
}

/**
 * One-time result of a quick status change, turned into a snackbar by the details screen.
 *
 * @param status the status that was requested
 * @param previous the entry before the change (null if it wasn't in the list), used by Undo
 */
@Immutable
data class StatusChangeResult(
    val kind: Kind,
    val status: ListStatus?,
    val previous: BaseMyListStatus?,
    val errorMessage: String? = null,
    /** True for the result of an Undo (a failed Undo isn't retried as a normal change) */
    val fromUndo: Boolean = false,
) {
    enum class Kind {
        /** New entry added with [status] */
        ADDED,
        /** Existing entry moved to [status] */
        CHANGED,
        /** Undo of a new entry: removed from the list */
        REMOVED,
        /** Undo of a change: back to [previous] */
        RESTORED,
        /** The change (or the undo) failed: [errorMessage] says why */
        FAILED,
    }
}
