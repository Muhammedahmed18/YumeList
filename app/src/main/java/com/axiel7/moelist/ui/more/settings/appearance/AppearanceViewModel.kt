package com.axiel7.moelist.ui.more.settings.appearance

import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.model.media.TitleLanguage
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.ui.base.ColorPalette
import com.axiel7.moelist.ui.base.ThemeStyle
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppearanceViewModel(
    private val defaultPreferencesRepository: DefaultPreferencesRepository
) : BaseViewModel<AppearanceUiState>(), AppearanceEvent {

    override val mutableUiState = MutableStateFlow(AppearanceUiState(isLoading = true))

    override fun setTheme(value: ThemeStyle) {
        viewModelScope.launch {
            defaultPreferencesRepository.setTheme(value)
        }
    }

    override fun setPureBlack(value: Boolean) {
        viewModelScope.launch {
            defaultPreferencesRepository.setPureBlack(value)
        }
    }

    override fun setColorPalette(value: ColorPalette) {
        viewModelScope.launch {
            defaultPreferencesRepository.setColorPalette(value)
        }
    }

    override fun setTitleLanguage(value: TitleLanguage) {
        viewModelScope.launch {
            defaultPreferencesRepository.setTitleLang(value)
        }
    }

    init {
        combine(
            defaultPreferencesRepository.theme,
            defaultPreferencesRepository.pureBlack,
            defaultPreferencesRepository.colorPalette,
            defaultPreferencesRepository.titleLang,
        ) { theme, pureBlack, colorPalette, titleLanguage ->
            mutableUiState.update {
                it.copy(
                    theme = theme,
                    pureBlack = pureBlack,
                    colorPalette = colorPalette,
                    titleLanguage = titleLanguage,
                    isLoading = false,
                )
            }
        }.launchIn(viewModelScope)
    }
}
