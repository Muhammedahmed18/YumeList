package com.axiel7.moelist.ui.editmedia

import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.model.manga.MangaNode
import com.axiel7.moelist.data.model.manga.MyMangaListStatus
import com.axiel7.moelist.data.model.media.BaseMediaNode
import com.axiel7.moelist.data.model.media.BaseMyListStatus
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.data.repository.MangaRepository
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import com.axiel7.moelist.utils.ApiErrorMapper
import com.axiel7.moelist.utils.DateUtils
import com.axiel7.moelist.utils.toUiMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class EditMediaViewModel(
    mediaType: MediaType,
    private val animeRepository: AnimeRepository,
    private val mangaRepository: MangaRepository,
) : BaseViewModel<EditMediaUiState>(), EditMediaEvent {

    override val mutableUiState = MutableStateFlow(EditMediaUiState(mediaType = mediaType))

    /** Fetches an entry that [startEditing] wasn't given. */
    private var entryJob: Job? = null

    /** The running save or delete. */
    private var changeJob: Job? = null

    /** Goes up on each [startEditing] reset: results of earlier saves and deletes are dropped. */
    @Volatile
    private var editSession = 0

    /**
     * Starts editing [mediaInfo] from a clean state, then loads [myListStatus] if the entry is
     * already in the list. When MAL's data says it is but [myListStatus] is null (that status
     * hasn't been loaded), the entry is fetched first. Everything else (status, score, dates,
     * pickers, dialogs, result flags) goes back to its default, so nothing carries over from the
     * previously opened entry. Reopening a title whose save or delete is still running keeps its
     * state, so the result still arrives.
     */
    fun startEditing(mediaInfo: BaseMediaNode, myListStatus: BaseMyListStatus?) {
        if (changeJob?.isActive == true && mutableUiState.value.mediaInfo?.id == mediaInfo.id) return
        editSession++
        entryJob?.cancel()
        // Only anime screens (the season chart) can lack the entry of a listed title
        val isEntryMissing = myListStatus == null && mediaInfo.myListStatus != null &&
                mediaInfo.mediaType == MediaType.ANIME
        mutableUiState.value = EditMediaUiState(
            mediaType = mediaInfo.mediaType,
            mediaInfo = mediaInfo,
            isEntryUnknown = isEntryMissing,
            isLoading = isEntryMissing,
        )
        if (myListStatus != null) setEditVariables(myListStatus)
        rememberInitialFields()
        if (isEntryMissing) loadEntry(mediaInfo.id)
    }

    /** From here on, any difference counts as an unsaved change. */
    private fun rememberInitialFields() {
        mutableUiState.update { it.copy(initialFields = it.editableFields) }
    }

    /**
     * Fills in the entry if it was still missing. Any other change to the entry is ignored, so
     * it can't replace what's being edited.
     */
    fun onEntryAvailable(mediaId: Int, myListStatus: BaseMyListStatus) {
        val state = mutableUiState.value
        if (!state.isEntryUnknown || state.mediaInfo?.id != mediaId) return
        entryJob?.cancel()
        setEditVariables(myListStatus)
        rememberInitialFields()
        mutableUiState.update { it.copy(isEntryUnknown = false, isLoading = false, message = null) }
    }

    /** Applies the result of a save or delete, unless the sheet has been reset since [session]. */
    private fun finishChange(session: Int, transform: (EditMediaUiState) -> EditMediaUiState) {
        mutableUiState.update { if (session == editSession) transform(it) else it }
    }

    private fun loadEntry(animeId: Int) {
        entryJob = viewModelScope.launch {
            try {
                val entry = animeRepository.fetchMyListStatus(animeId)
                // Null: it has been removed meanwhile, so it really is a new entry
                if (entry != null) {
                    setEditVariables(entry)
                    rememberInitialFields()
                }
                mutableUiState.update { it.copy(isEntryUnknown = false, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Stays unknown, so it can't be saved over
                mutableUiState.update { it.copy(isLoading = false, message = e.toUiMessage()) }
            }
        }
    }

    override fun setMediaInfo(value: BaseMediaNode) {
        mutableUiState.update { it.copy(mediaInfo = value) }
    }

    override fun setEditVariables(myListStatus: BaseMyListStatus) {
        mutableUiState.update {
            it.copy(
                status = myListStatus.status,
                score = myListStatus.score,
                startDate = DateUtils.getLocalDateFromDateString(myListStatus.startDate),
                finishDate = DateUtils.getLocalDateFromDateString(myListStatus.finishDate),
                progress = myListStatus.progress ?: 0,
                volumeProgress = (myListStatus as? MyMangaListStatus)?.numVolumesRead ?: 0,
                isRepeating = myListStatus.isRepeating,
                repeatCount = myListStatus.repeatCount ?: 0,
                repeatValue = myListStatus.repeatValue ?: 0,
                priority = myListStatus.priority,
                tags = myListStatus.tags?.joinToString(),
                comments = myListStatus.notesEscaped(),
                myListStatus = myListStatus,
            )
        }
    }

    override fun onChangeStatus(value: ListStatus) {
        mutableUiState.update {
            it.copy(
                status = value,
                startDate = if (it.isPlanned && value.isCurrent()) {
                    todayIfEmpty(it.startDate, it.myListStatus?.startDate)
                } else it.startDate,
                finishDate = if (value == ListStatus.COMPLETED) {
                    todayIfEmpty(it.finishDate, it.myListStatus?.finishDate)
                } else it.finishDate,
                progress = if (value == ListStatus.COMPLETED) {
                    it.mediaInfo?.totalDuration()?.takeIf { total -> total > 0 } ?: it.progress
                } else it.progress,
                volumeProgress = if (value == ListStatus.COMPLETED && it.mediaInfo is MangaNode) {
                    it.mediaInfo.numVolumes?.takeIf { vols -> vols > 0 } ?: it.volumeProgress
                } else it.volumeProgress
            )
        }
    }

    override fun onChangeProgress(value: Int?) {
        mutableUiState.update {
            val progressLimit = it.mediaInfo?.totalDuration()
            if (canChangeProgressTo(value, progressLimit)) {
                val isUpdatingFromPlanning = it.status.isPlanning()

                val isUpdatingFromAutoCompleted =
                    value != null && progressLimit != null
                            && it.status == ListStatus.COMPLETED
                            && value < progressLimit

                val isUpdatingToLastProgress =
                    progressLimit != null
                            && value == progressLimit
                            && it.status != ListStatus.COMPLETED

                val newStatus = when {
                    it.isRepeating -> it.status

                    isUpdatingFromPlanning
                            || isUpdatingFromAutoCompleted -> {
                        if (it.mediaType == MediaType.ANIME) ListStatus.WATCHING else ListStatus.READING
                    }

                    isUpdatingToLastProgress -> ListStatus.COMPLETED

                    else -> it.status
                }

                val startDate = if (isUpdatingFromPlanning) {
                    todayIfEmpty(it.startDate, it.myListStatus?.startDate)
                } else it.startDate
                val finishDate = if (isUpdatingToLastProgress) {
                    todayIfEmpty(it.finishDate, it.myListStatus?.finishDate)
                } else it.finishDate

                it.copy(
                    progress = value,
                    status = newStatus,
                    startDate = startDate,
                    finishDate = finishDate,
                )
            } else {
                it
            }
        }
    }

    /**
     * [date], filled with today when the entry has none. A saved date the sheet can't show (only
     * a year or month) isn't replaced.
     */
    private fun todayIfEmpty(date: LocalDate?, saved: String?): LocalDate? {
        if (date != null) return date
        val isHidden = !saved.isNullOrEmpty() && DateUtils.getLocalDateFromDateString(saved) == null
        return if (isHidden) null else LocalDate.now()
    }

    private fun canChangeProgressTo(value: Int?, limit: Int?) = when {
        value == null -> true //allow to set empty
        value < 0 -> false //progress must be positive
        value == 0 -> true //allow set to 0
        limit == null -> true //no limitations
        limit <= 0 -> true //no limitations
        value <= limit -> true //progress must be below total
        else -> false
    }

    override fun onChangeVolumeProgress(value: Int?) {
        mutableUiState.update {
            if (canChangeProgressTo(value, (it.mediaInfo as? MangaNode)?.numVolumes)) {
                it.copy(
                    volumeProgress = value,
                    status = if (it.status == ListStatus.PLAN_TO_READ) ListStatus.READING else it.status
                )
            } else {
                it
            }
        }
    }

    override fun onChangeScore(value: Int) {
        if (value >= 0 && value <= 10) {
            mutableUiState.update { it.copy(score = value) }
        }
    }

    override fun onChangeStartDate(value: LocalDate?) {
        mutableUiState.update { it.copy(startDate = value, openStartDatePicker = false) }
    }

    override fun openStartDatePicker() {
        mutableUiState.update { it.copy(openStartDatePicker = true) }
    }

    override fun onChangeFinishDate(value: LocalDate?) {
        mutableUiState.update { it.copy(finishDate = value, openFinishDatePicker = false) }
    }

    override fun openFinishDatePicker() {
        mutableUiState.update { it.copy(openFinishDatePicker = true) }
    }

    override fun closeDatePickers() {
        mutableUiState.update {
            it.copy(openStartDatePicker = false, openFinishDatePicker = false)
        }
    }

    override fun onChangeTags(value: String) {
        mutableUiState.update { it.copy(tags = value) }
    }

    override fun onChangePriority(value: Int) {
        mutableUiState.update { it.copy(priority = value) }
    }

    override fun onChangeComments(value: String) {
        mutableUiState.update { it.copy(comments = value) }
    }

    override fun onChangeIsRepeating(value: Boolean) {
        mutableUiState.update { it.copy(isRepeating = value) }
    }

    override fun onChangeRepeatCount(value: Int?) {
        mutableUiState.update {
            it.copy(
                repeatCount = if (value != null && value >= 0 || value == null) value
                else it.repeatCount
            )
        }
    }

    override fun onChangeRepeatValue(value: Int) {
        mutableUiState.update { it.copy(repeatValue = value) }
    }

    override fun retryLoadEntry() {
        val state = mutableUiState.value
        if (!state.isEntryUnknown || state.isLoading) return
        val mediaId = state.mediaInfo?.id ?: return
        setLoading(true)
        onMessageDisplayed()
        loadEntry(mediaId)
    }

    override fun updateListItem() {
        val state = mutableUiState.value
        // One save or delete at a time
        if (state.isLoading || state.isEntryUnknown || state.mediaInfo == null) return
        val session = editSession
        setLoading(true)
        onMessageDisplayed() // drop the previous attempt's error
        changeJob = viewModelScope.launch(Dispatchers.IO) {
            state.run {
                if (mediaInfo == null) return@launch
                var error: Throwable? = null

                val statusValue = if (status != myListStatus?.status)
                    status else null
                val scoreValue = if (score != myListStatus?.score)
                    score else null
                val progressValue = if (progress != myListStatus?.progress)
                    progress else null
                val volumeProgressValue =
                    if (volumeProgress != (myListStatus as? MyMangaListStatus)?.numVolumesRead)
                        volumeProgress else null
                val isRepeatingValue = if (isRepeating != myListStatus?.isRepeating)
                    isRepeating else null
                val repeatCountValue = if (repeatCount != myListStatus?.repeatCount)
                    repeatCount else null
                val repeatValueValue = if (repeatValue != myListStatus?.repeatValue)
                    repeatValue else null
                val priorityValue = if (priority != myListStatus?.priority) priority else null
                val tagsValue = if (tags != myListStatus?.tags?.joinToString()) tags else null
                val commentsValue = if (comments != myListStatus?.notesEscaped()) comments else null
                val startDateValue = changedDate(startDate, myListStatus?.startDate)
                val endDateValue = changedDate(finishDate, myListStatus?.finishDate)

                val result = if (mediaType == MediaType.ANIME) {
                    animeRepository.updateAnimeEntry(
                        animeId = mediaInfo.id,
                        status = statusValue,
                        score = scoreValue,
                        watchedEpisodes = progressValue,
                        startDate = startDateValue,
                        endDate = endDateValue,
                        isRewatching = isRepeatingValue,
                        numRewatches = repeatCountValue,
                        rewatchValue = repeatValueValue,
                        priority = priorityValue,
                        tags = tagsValue,
                        comments = commentsValue,
                        onError = { error = it },
                    )
                } else {
                    mangaRepository.updateMangaEntry(
                        mangaId = mediaInfo.id,
                        status = statusValue,
                        score = scoreValue,
                        chaptersRead = progressValue,
                        volumesRead = volumeProgressValue,
                        startDate = startDateValue,
                        endDate = endDateValue,
                        isRereading = isRepeatingValue,
                        numRereads = repeatCountValue,
                        rereadValue = repeatValueValue,
                        priority = priorityValue,
                        tags = tagsValue,
                        comments = commentsValue,
                        onError = { error = it },
                    )
                }

                if (result != null && result.error == null) {
                    finishChange(session) {
                        it.copy(
                            myListStatus = result,
                            updateSuccess = true,
                            isLoading = false
                        )
                    }
                } else {
                    finishChange(session) {
                        it.copy(
                            updateSuccess = false,
                            message = error?.toUiMessage()
                                ?: ApiErrorMapper.mapApiError(result?.message),
                            isLoading = false,
                        )
                    }
                }
            }
        }
    }

    /**
     * What to send for a date: null when unchanged, empty when it was cleared. A saved date the
     * sheet can't show (only a year or month) counts as unchanged while no date is picked.
     */
    private fun changedDate(date: LocalDate?, saved: String?): String? =
        if (date == DateUtils.getLocalDateFromDateString(saved)) null
        else date?.format(DateTimeFormatter.ISO_DATE).orEmpty()

    override fun toggleDeleteDialog(open: Boolean) {
        mutableUiState.update { it.copy(openDeleteDialog = open) }
    }

    override fun deleteEntry() {
        val state = mutableUiState.value
        if (state.isLoading) return
        val mediaId = state.mediaInfo?.id ?: return
        val session = editSession
        setLoading(true)
        onMessageDisplayed()
        changeJob = viewModelScope.launch(Dispatchers.IO) {
            var error: Throwable? = null
            val result = if (state.mediaType == MediaType.ANIME) {
                animeRepository.deleteAnimeEntry(mediaId, onError = { error = it })
            } else {
                mangaRepository.deleteMangaEntry(mediaId, onError = { error = it })
            }

            finishChange(session) {
                it.copy(
                    myListStatus = if (result) null else it.myListStatus,
                    updateSuccess = result,
                    removed = result,
                    isLoading = false,
                    openDeleteDialog = false,
                    message = if (result) null else error?.toUiMessage()
                        ?: ApiErrorMapper.mapApiError(null),
                )
            }
        }
    }

    override fun consumeSuccess(): Boolean {
        val isSuccess = mutableUiState.value.updateSuccess == true
        mutableUiState.update { it.copy(updateSuccess = null) }
        return isSuccess
    }
}
