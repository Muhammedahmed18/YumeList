package com.axiel7.moelist.ui.more.settings.navigation

import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.ui.base.StartTab
import com.axiel7.moelist.ui.base.TabletMode
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NavigationSettingsViewModel(
    private val defaultPreferencesRepository: DefaultPreferencesRepository
) : BaseViewModel<NavigationSettingsUiState>(), NavigationSettingsEvent {

    override val mutableUiState = MutableStateFlow(NavigationSettingsUiState(isLoading = true))

    override fun setStartTab(value: StartTab) {
        viewModelScope.launch {
            defaultPreferencesRepository.setStartTab(value)
        }
    }

    override fun setPinnedNavBar(value: Boolean) {
        viewModelScope.launch {
            defaultPreferencesRepository.setPinnedNavBar(value)
        }
    }

    override fun setTabletMode(value: TabletMode) {
        viewModelScope.launch {
            defaultPreferencesRepository.setTabletMode(value)
        }
    }

    override fun setUseListTabs(value: Boolean) {
        viewModelScope.launch {
            defaultPreferencesRepository.setUseListTabs(value)
        }
    }

    override fun setRandomListEntryEnabled(value: Boolean) {
        viewModelScope.launch {
            defaultPreferencesRepository.setRandomListEntryEnabled(value)
        }
    }

    init {
        combine(
            defaultPreferencesRepository.startTab,
            defaultPreferencesRepository.pinnedNavBar,
            defaultPreferencesRepository.tabletMode,
            defaultPreferencesRepository.useListTabs,
            defaultPreferencesRepository.randomListEntryEnabled,
        ) { startTab, pinnedNavBar, tabletMode, useListTabs, randomListEntryEnabled ->
            mutableUiState.update {
                it.copy(
                    // An unknown saved value reads as the default
                    startTab = startTab ?: StartTab.LAST_USED,
                    pinnedNavBar = pinnedNavBar,
                    tabletMode = tabletMode,
                    useListTabs = useListTabs,
                    randomListEntryEnabled = randomListEntryEnabled,
                    isLoading = false,
                )
            }
        }.launchIn(viewModelScope)
    }
}
