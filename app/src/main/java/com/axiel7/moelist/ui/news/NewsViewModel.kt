package com.axiel7.moelist.ui.news

import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.repository.NewsRepository
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NewsViewModel(
    private val newsRepository: NewsRepository,
) : BaseViewModel<NewsUiState>(), NewsEvent {

    override val mutableUiState = MutableStateFlow(NewsUiState(isLoading = true))
    private var loadJob: Job? = null

    override fun refresh() {
        if (loadJob?.isActive == true) return
        setLoading(true)
        loadJob = viewModelScope.launch { load() }
    }

    private suspend fun load() {
        val result = newsRepository.getNews()
        if (result.data != null) {
            mutableUiState.update { it.copy(stories = result.data) }
        } else {
            showMessage(result.message)
        }
        setLoading(false)
    }

    init {
        loadJob = viewModelScope.launch {
            // The last list right away, while the new one loads
            val saved = newsRepository.getSavedNews()
            mutableUiState.update { it.copy(stories = saved) }
            load()
        }
    }
}
