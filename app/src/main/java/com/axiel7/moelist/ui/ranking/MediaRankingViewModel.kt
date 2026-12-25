package com.axiel7.moelist.ui.ranking

import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.model.anime.AnimeRanking
import com.axiel7.moelist.data.model.manga.MangaRanking
import com.axiel7.moelist.data.model.media.BaseMyListStatus
import com.axiel7.moelist.data.model.media.BaseRanking
import com.axiel7.moelist.data.model.media.BasicMyListStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.media.RankingType
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.data.repository.MangaRepository
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import com.axiel7.moelist.utils.ApiErrorMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MediaRankingViewModel(
    rankingType: RankingType,
    private val mediaType: MediaType,
    defaultPreferencesRepository: DefaultPreferencesRepository,
    private val animeRepository: AnimeRepository,
    private val mangaRepository: MangaRepository,
) : BaseViewModel<MediaRankingUiState>(), MediaRankingEvent {

    override val mutableUiState = MutableStateFlow(MediaRankingUiState(rankingType))

    /** What the app knows about list entries, for the pages still to load. */
    private var knownStatuses: Map<Int, BaseMyListStatus?> = emptyMap()

    private fun BaseRanking.withStatusFrom(statuses: Map<Int, BaseMyListStatus?>): BaseRanking {
        if (node.id !in statuses) return this
        val newStatus = statuses[node.id]?.let { BasicMyListStatus(it.status, it.score) }
        if (node.myListStatus == newStatus) return this
        return when (this) {
            is AnimeRanking -> copy(node = node.copy(myListStatus = newStatus))
            is MangaRanking -> copy(node = node.copy(myListStatus = newStatus))
            else -> this
        }
    }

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
                        // MAL can repeat a title on the next page: the list is keyed by id, and a
                        // repeated key crashes it
                        val knownIds = uiState.mediaList.mapTo(mutableSetOf()) { it.node.id }
                        uiState.mediaList.addAll(
                            result.data
                                .filter { knownIds.add(it.node.id) }
                                .map { it.withStatusFrom(knownStatuses) }
                        )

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

        defaultPreferencesRepository.hideScores
            .onEach { value ->
                mutableUiState.update { it.copy(hideScore = value) }
            }
            .launchIn(viewModelScope)

        // A status changed in the details shows here on coming back
        val statusChanges: Flow<Map<Int, BaseMyListStatus?>> =
            if (mediaType == MediaType.ANIME) animeRepository.knownStatuses
            else mangaRepository.knownStatuses
        statusChanges
            .onEach { statuses ->
                knownStatuses = statuses
                val list = mutableUiState.value.mediaList
                list.forEachIndexed { index, item ->
                    val updated = item.withStatusFrom(statuses)
                    if (updated !== item) list[index] = updated
                }
            }
            .launchIn(viewModelScope)
    }
}
