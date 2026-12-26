package com.axiel7.moelist.ui.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.repository.UpdateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class UpdateCheckStatus { CHECKING, DONE, FAILED }

class UpdateViewModel(
    private val updateRepository: UpdateRepository,
) : ViewModel() {

    /** Shown at once if an earlier check found it, while [status] is still checking. */
    val availableUpdate = updateRepository.availableUpdate
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _status = MutableStateFlow(UpdateCheckStatus.CHECKING)
    val status = _status.asStateFlow()

    init {
        check()
        // Seen here, so the dialog doesn't have to announce it any more
        viewModelScope.launch {
            updateRepository.availableUpdate.filterNotNull().collect {
                updateRepository.setAnnounced(it.version)
            }
        }
    }

    fun check() {
        _status.value = UpdateCheckStatus.CHECKING
        viewModelScope.launch {
            val reached = updateRepository.checkForUpdate(force = true)
            _status.value = if (reached) UpdateCheckStatus.DONE else UpdateCheckStatus.FAILED
        }
    }
}
