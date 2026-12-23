package com.axiel7.moelist.ui.ranking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.media.RankingType
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.data.repository.MangaRepository
import com.axiel7.moelist.ui.base.navigation.Route
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import com.axiel7.moelist.utils.ApiErrorMapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.reflect.typeOf

class MediaRankingViewModel(
    rankingType: RankingType,
    savedStateHandle: SavedStateHandle,
    defaultPreferencesRepository: DefaultPreferencesRepository,
    private val animeRepository: AnimeRepository,
    private val mangaRepository: MangaRepository,
) : BaseViewModel<MediaRankingUiState>(), MediaRankingEvent {

    private val args = savedStateHandle.toRoute<Route.MediaRanking>(
        typeMap = mapOf(typeOf<MediaType>() to MediaType.navType)
    )
    private val mediaType = args.mediaType

    override val mutableUiState = MutableStateFlow(MediaRankingUiState(rankingType))

    override fun loadMore() {
        if (mutableUiState.value.canLoadMore) {
            mutableUiState.update { it.copy(loadMore = true) }
        }
    }

    override fun retry() {
        // Asks again for the page that failed. loadMore() can't: after a failed first load
        // there's no next page
        mutableUiState.update { it.copy(loadMore = true, message = null) }
    }

    init {
        // Main dispatcher: the list is Compose state, and the repository calls are suspend
        viewModelScope.launch {
            mutableUiState
                .distinctUntilChanged { old, new ->
                    old.loadMore == new.loadMore
                            && old.rankingType == new.rankingType
                }
                .filter { it.loadMore }
                .collectLatest { uiState ->
                    setLoading(uiState.nextPage == null) // show indicator on first load

                    val result = if (mediaType == MediaType.ANIME) {
                        animeRepository.getAnimeRanking(
                            rankingType = uiState.rankingType,
                            limit = 25,
                            fields = AnimeRepository.RANKING_FIELDS,
                            page = uiState.nextPage,
                        )
                    } else {
                        mangaRepository.getMangaRanking(
                            rankingType = uiState.rankingType,
                            limit = 25,
                            page = uiState.nextPage,
                        )
                    }

                    if (result.data != null) {
                        if (uiState.nextPage == null) uiState.mediaList.clear()
                        uiState.mediaList.addAll(result.data)

                        mutableUiState.update {
                            it.copy(
                                nextPage = result.paging?.next,
                                loadMore = false,
                                isLoading = false,
                            )
                        }
                    } else {
                        mutableUiState.update {
                            it.copy(
                                // Kept after a failed page, so it can be asked for again
                                nextPage = uiState.nextPage,
                                loadMore = false,
                                isLoading = false,
                                message = ApiErrorMapper.mapApiError(
                                    result.message ?: result.error
                                ),
                            )
                        }
                    }
                }
        }

        if (rankingType != RankingType.SCORE) {
            defaultPreferencesRepository.hideScores
                .onEach { value ->
                    mutableUiState.update { it.copy(hideScore = value) }
                }
                .launchIn(viewModelScope)
        }
    }
}
