package com.axiel7.moelist.ui.more.settings.content

import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContentSettingsViewModel(
    private val defaultPreferencesRepository: DefaultPreferencesRepository
) : BaseViewModel<ContentUiState>(), ContentEvent {

    override val mutableUiState = MutableStateFlow(ContentUiState(isLoading = true))

    override fun setShowNsfw(value: Boolean) {
        viewModelScope.launch {
            defaultPreferencesRepository.setNsfw(value)
        }
    }

    override fun setHideScores(value: Boolean) {
        viewModelScope.launch {
            defaultPreferencesRepository.setHideScores(value)
        }
    }

    override fun setLoadCharacters(value: Boolean) {
        viewModelScope.launch {
            defaultPreferencesRepository.setLoadCharacters(value)
        }
    }

    override fun setShowForYou(value: Boolean) {
        viewModelScope.launch {
            defaultPreferencesRepository.setShowForYou(value)
        }
    }

    init {
        combine(
            defaultPreferencesRepository.nsfw,
            defaultPreferencesRepository.hideScores,
            defaultPreferencesRepository.loadCharacters,
            defaultPreferencesRepository.showForYou,
        ) { showNsfw, hideScores, loadCharacters, showForYou ->
            mutableUiState.update {
                it.copy(
                    showNsfw = showNsfw,
                    hideScores = hideScores,
                    loadCharacters = loadCharacters,
                    showForYou = showForYou,
                    isLoading = false,
                )
            }
        }.launchIn(viewModelScope)
    }
}
