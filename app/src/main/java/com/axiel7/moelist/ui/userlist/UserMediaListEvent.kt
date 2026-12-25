package com.axiel7.moelist.ui.userlist

import com.axiel7.moelist.data.model.media.BaseMediaNode
import com.axiel7.moelist.data.model.media.BaseMyListStatus
import com.axiel7.moelist.data.model.media.BaseUserMediaList
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaFormat
import com.axiel7.moelist.data.model.media.MediaSort
import com.axiel7.moelist.ui.base.event.PagedUiEvent

interface UserMediaListEvent : PagedUiEvent {
    fun onChangeStatus(value: ListStatus)
    fun onChangeSort(value: MediaSort)
    fun onChangeFormat(value: MediaFormat?)
    /** Closing the search also clears the query. */
    fun toggleSearch(open: Boolean)
    fun onSearchQueryChange(value: String)
    fun onUpdateProgress(item: BaseUserMediaList<out BaseMediaNode>)
    fun onUpdateProgress(item: BaseUserMediaList<out BaseMediaNode>, progress: Int)
    /** Puts back the status, progress and dates [previous] had before +1 moved it. */
    fun undoMove(previous: BaseUserMediaList<out BaseMediaNode>)
    fun onUpdateStatus(item: BaseUserMediaList<out BaseMediaNode>, status: ListStatus)
    fun onItemSelected(item: BaseUserMediaList<*>)
    fun onChangeItemMyListStatus(value: BaseMyListStatus?, removed: Boolean = false)
    fun setScore(score: Int)
    fun setScore(item: BaseUserMediaList<*>, score: Int)
    fun refreshList()
    fun toggleSortDialog(open: Boolean)
    fun toggleFormatSheet(open: Boolean)
    fun toggleSetScoreDialog(open: Boolean)
    fun skipSetScoreDialog()
    fun toggleActionSheet(open: Boolean)
    fun getRandomIdOfList()
    fun onRandomIdOpen()
}
