package com.axiel7.moelist.ui.userlist

import androidx.compose.runtime.Stable
import com.axiel7.moelist.data.model.anime.AnimeNode
import com.axiel7.moelist.data.model.manga.MangaNode
import com.axiel7.moelist.data.model.media.BaseMediaNode
import com.axiel7.moelist.data.model.media.BaseMyListStatus
import com.axiel7.moelist.data.model.media.BaseUserMediaList
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaFormat
import com.axiel7.moelist.data.model.media.MediaSort
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.base.state.PagedUiState
import java.time.LocalDate

/** What a saved change (+1 or its Undo) did to an entry, shown once as a snackbar. */
@Stable
data class ListUpdateResult(
    val title: String,
    /** The status the entry moved to; null if it stayed where it was. */
    val movedTo: ListStatus? = null,
    /** The entry before the move, for Undo; null if there's nothing to undo. */
    val previous: BaseUserMediaList<out BaseMediaNode>? = null,
)

@Stable
data class UserMediaListUiState(
    val mediaType: MediaType,
    val listStatus: ListStatus?,
    val listSort: MediaSort? = null,
    val mediaList: List<BaseUserMediaList<out BaseMediaNode>> = emptyList(),
    val filteredMediaList: List<BaseUserMediaList<out BaseMediaNode>> = emptyList(),
    val selectedFormat: MediaFormat? = null,
    val formatCounts: Map<MediaFormat?, Int> = emptyMap(),
    val isSearchOpen: Boolean = false,
    /** Narrows [filteredMediaList] by title; empty while search is closed. */
    val searchQuery: String = "",
    val isLoadingMore: Boolean = false,
    /** Rows to show while the list loads; null until the last known list size is read. */
    val placeholderCount: Int? = null,
    val loadedStatuses: Set<ListStatus> = emptySet(),
    val openSortDialog: Boolean = false,
    val openFormatSheet: Boolean = false,
    val openSetScoreDialog: Boolean = false,
    val setScoreDialogFinishDate: LocalDate? = null,
    val openActionSheet: Boolean = false,
    val selectedItem: BaseUserMediaList<*>? = null,
    val showRandomButton: Boolean = false,
    val randomId: Int? = null,
    val isLoadingRandom: Boolean = false,
    val scrollToTopTrigger: Int = 0,
    val isError: Boolean = false,
    override val nextPage: String? = null,
    override val loadMore: Boolean = true,
    override val isLoading: Boolean = true,
    override val message: String? = null,
    val updateResult: ListUpdateResult? = null,
) : PagedUiState() {
    override fun setLoading(value: Boolean) = copy(isLoading = value)
    // Clearing the message also clears the one-shot update result
    override fun setMessage(value: String?) =
        copy(message = value, updateResult = if (value == null) null else updateResult)

    val mediaInfo: BaseMediaNode?
        get() = (selectedItem?.node as? AnimeNode) ?: (selectedItem?.node as? MangaNode)

    val myListStatus: BaseMyListStatus?
        get() = selectedItem?.listStatus
        
    fun isStatusLoaded(status: ListStatus?) = status != null && loadedStatuses.contains(status)
}
