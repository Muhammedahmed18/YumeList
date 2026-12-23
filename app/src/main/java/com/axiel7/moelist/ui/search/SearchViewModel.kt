package com.axiel7.moelist.ui.search

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.model.SearchHistory
import com.axiel7.moelist.data.model.anime.AnimeList
import com.axiel7.moelist.data.model.manga.MangaList
import com.axiel7.moelist.data.model.media.BaseMyListStatus
import com.axiel7.moelist.data.model.media.BasicMyListStatus
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.data.repository.MangaRepository
import com.axiel7.moelist.data.repository.SearchHistoryRepository
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import com.axiel7.moelist.utils.ApiErrorMapper
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val animeRepository: AnimeRepository,
    private val mangaRepository: MangaRepository,
    private val searchHistoryRepository: SearchHistoryRepository,
    defaultPreferencesRepository: DefaultPreferencesRepository,
) : BaseViewModel<SearchUiState>(), SearchEvent {

    override val mutableUiState = MutableStateFlow(SearchUiState(mediaType = MediaType.ANIME))

    override fun loadMore() {
        if (mutableUiState.value.canLoadMore) {
            mutableUiState.update { it.copy(loadMore = true) }
        }
    }

    override fun search(query: String) {
        mutableUiState.update { it.copy(query = query).restarted() }
    }

    override fun onChangeMediaType(value: MediaType) {
        if (value == mutableUiState.value.mediaType) return
        mutableUiState.update { it.copy(mediaType = value).restarted() }
    }

    /**
     * The state at the start of a new search: nothing left over from the previous one, and loading
     * from now on (not only once the debounce has passed). The result list is a new instance, which
     * is also how a response to an earlier search is recognised and dropped.
     */
    private fun SearchUiState.restarted() = copy(
        mediaList = mutableStateListOf(),
        performSearch = query.isNotBlank(),
        isLoading = query.isNotBlank(),
        loadMore = false,
        nextPage = null,
        noResults = false,
        message = null
    )

    override fun onSaveSearchHistory(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            searchHistoryRepository.addItem(query)
        }
    }

    override fun onRemoveSearchHistory(item: SearchHistory) {
        viewModelScope.launch {
            searchHistoryRepository.deleteItem(item)
        }
    }

    init {
        // Main dispatcher: the list is Compose state, and the repository calls are suspend
        viewModelScope.launch {
            mutableUiState
                .debounce { uiState ->
                    if (uiState.loadMore) 0L else 500L
                }
                .distinctUntilChanged { old, new ->
                    old.performSearch == new.performSearch
                            && old.loadMore == new.loadMore
                            && old.mediaType == new.mediaType
                            && old.query == new.query
                            && old.mediaList === new.mediaList
                }
                .filter { it.query.isNotBlank() && (it.performSearch || it.loadMore) }
                .collectLatest { uiState ->
                    setLoading(uiState.nextPage == null)

                    val result = if (uiState.mediaType == MediaType.ANIME) {
                        animeRepository.searchAnime(
                            query = uiState.query,
                            limit = 25,
                            page = uiState.nextPage
                        )
                    } else {
                        mangaRepository.searchManga(
                            query = uiState.query,
                            limit = 25,
                            page = uiState.nextPage
                        )
                    }

                    // A newer search started while this one was in flight
                    if (mutableUiState.value.mediaList !== uiState.mediaList) return@collectLatest

                    if (result.data != null) {
                        // Pages can overlap, and the list is keyed by ID
                        val knownIds = uiState.mediaList.mapTo(HashSet()) { it.node.id }
                        uiState.mediaList.addAll(result.data.filter { knownIds.add(it.node.id) })

                        mutableUiState.update {
                            it.copy(
                                performSearch = false,
                                noResults = uiState.mediaList.isEmpty(),
                                loadMore = false,
                                nextPage = result.paging?.next,
                                isLoading = false
                            )
                        }
                    } else {
                        mutableUiState.update {
                            it.copy(
                                performSearch = false,
                                loadMore = false,
                                // Kept after a failed page, so it can be asked for again
                                nextPage = uiState.nextPage,
                                isLoading = false,
                                message = ApiErrorMapper.mapApiError(
                                    result.message ?: result.error
                                )
                            )
                        }
                    }
                }
        }

        viewModelScope.launch {
            searchHistoryRepository.getItems().collect { searchHistoryList ->
                mutableUiState.update {
                    it.copy(searchHistoryList = searchHistoryList)
                }
            }
        }

        defaultPreferencesRepository.hideScores
            .onEach { value ->
                mutableUiState.update { it.copy(hideScore = value) }
            }
            .launchIn(viewModelScope)

        // Another account (or none): the statuses shown aren't theirs, so search again
        defaultPreferencesRepository.loginChanges
            .drop(1)
            .onEach {
                mutableUiState.update { it.restarted() }
            }
            .launchIn(viewModelScope)

        // Sync search results with local list status
        combine(
            animeRepository.knownStatuses,
            mangaRepository.knownStatuses,
            mutableUiState.map { it.mediaType }.distinctUntilChanged()
        ) { animeStatuses, mangaStatuses, currentMediaType: MediaType ->
            val currentList = mutableUiState.value.mediaList
            currentList.forEachIndexed { index, item ->
                val id = item.node.id
                val statuses: Map<Int, BaseMyListStatus?> =
                    if (currentMediaType == MediaType.ANIME) animeStatuses else mangaStatuses
                if (id !in statuses) return@forEachIndexed
                val localMyListStatus = statuses[id]

                val currentMyListStatus = item.node.myListStatus
                if (localMyListStatus?.status != currentMyListStatus?.status || localMyListStatus?.score != currentMyListStatus?.score) {
                    val newItem = when (item) {
                        is AnimeList -> {
                            val newNode = item.node.copy(
                                myListStatus = localMyListStatus?.let { BasicMyListStatus(it.status, it.score) }
                            )
                            item.copy(node = newNode)
                        }
                        is MangaList -> {
                            val newNode = item.node.copy(
                                myListStatus = localMyListStatus?.let { BasicMyListStatus(it.status, it.score) }
                            )
                            item.copy(node = newNode)
                        }
                        else -> item
                    }
                    currentList[index] = newItem
                }
            }
        }.launchIn(viewModelScope)
    }
}
