package com.axiel7.moelist.ui.news

import androidx.compose.runtime.Immutable
import com.axiel7.moelist.data.model.news.NewsStory
import com.axiel7.moelist.ui.base.state.UiState

@Immutable
data class NewsUiState(
    val stories: List<NewsStory> = emptyList(),
    override val isLoading: Boolean = false,
    override val message: String? = null,
) : UiState() {
    override fun setLoading(value: Boolean) = copy(isLoading = value)
    override fun setMessage(value: String?) = copy(message = value)
}
