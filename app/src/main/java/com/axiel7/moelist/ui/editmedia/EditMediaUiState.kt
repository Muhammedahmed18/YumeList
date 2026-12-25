package com.axiel7.moelist.ui.editmedia

import com.axiel7.moelist.data.model.media.BaseMediaNode
import com.axiel7.moelist.data.model.media.BaseMyListStatus
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.ui.base.state.UiState
import java.time.LocalDate

data class EditMediaUiState(
    val mediaType: MediaType,
    val status: ListStatus = if (mediaType == MediaType.ANIME) ListStatus.PLAN_TO_WATCH else ListStatus.PLAN_TO_READ,
    val progress: Int? = null,
    val volumeProgress: Int? = null,
    val score: Int = 0,
    val startDate: LocalDate? = null,
    val finishDate: LocalDate? = null,
    val isRepeating: Boolean = false,
    val repeatCount: Int? = null,
    val repeatValue: Int = 0,
    val priority: Int = 0,
    val tags: String? = null,
    val comments: String? = null,
    val openStartDatePicker: Boolean = false,
    val openFinishDatePicker: Boolean = false,
    val openDeleteDialog: Boolean = false,
    val updateSuccess: Boolean? = null,
    val removed: Boolean = false,
    val mediaInfo: BaseMediaNode? = null,
    val myListStatus: BaseMyListStatus? = null,
    /** The title is on the list, but its entry isn't here (yet): saving would overwrite it. */
    val isEntryUnknown: Boolean = false,
    /** The entry as the sheet opened with it, to tell whether anything was changed. */
    val initialFields: EditableFields? = null,
    override val isLoading: Boolean = false,
    override val message: String? = null
) : UiState() {
    override fun setLoading(value: Boolean) = copy(isLoading = value)
    override fun setMessage(value: String?) = copy(message = value)

    val isNewEntry
        get() = myListStatus == null

    val isPlanned
        get() = isNewEntry || status.isPlanning()

    /** An anime with no episodes out yet: its progress is locked and it can't be completed. */
    val isNotYetAired
        get() = mediaType == MediaType.ANIME && mediaInfo?.status == MediaStatus.NOT_AIRED

    /** A save or delete is running. */
    val isSaving
        get() = isLoading && !isEntryUnknown

    /** The controls take input: the entry is here and nothing is being saved. */
    val isEditable
        get() = !isLoading && !isEntryUnknown

    // An empty value and a missing one look the same in the sheet, so they compare as equal
    val editableFields
        get() = EditableFields(
            status = status,
            progress = progress ?: 0,
            volumeProgress = volumeProgress ?: 0,
            score = score,
            startDate = startDate,
            finishDate = finishDate,
            isRepeating = isRepeating,
            repeatCount = repeatCount ?: 0,
            repeatValue = repeatValue,
            priority = priority,
            tags = tags.orEmpty(),
            comments = comments.orEmpty(),
        )

    val hasUnsavedChanges
        get() = initialFields != null && editableFields != initialFields
}

/** Every value the sheet can change. */
data class EditableFields(
    val status: ListStatus,
    val progress: Int,
    val volumeProgress: Int,
    val score: Int,
    val startDate: LocalDate?,
    val finishDate: LocalDate?,
    val isRepeating: Boolean,
    val repeatCount: Int,
    val repeatValue: Int,
    val priority: Int,
    val tags: String,
    val comments: String,
)
