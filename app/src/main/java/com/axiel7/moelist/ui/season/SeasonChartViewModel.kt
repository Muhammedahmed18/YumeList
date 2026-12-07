package com.axiel7.moelist.ui.season

import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.model.anime.AnimeSeasonal
import com.axiel7.moelist.data.model.anime.MyAnimeListStatus
import com.axiel7.moelist.data.model.anime.Season
import com.axiel7.moelist.data.model.anime.StartSeason
import com.axiel7.moelist.data.model.media.BasicMyListStatus
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaFormat
import com.axiel7.moelist.data.model.media.MediaSort
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import com.axiel7.moelist.utils.toUiMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SeasonChartViewModel(
    private val animeRepository: AnimeRepository,
    private val defaultPreferencesRepository: DefaultPreferencesRepository
) : BaseViewModel<SeasonChartUiState>(), SeasonChartEvent {

    override val mutableUiState = MutableStateFlow(SeasonChartUiState())
    private var fetchJob: Job? = null

    /** The whole fetched season: [SeasonChartUiState.animes] is its new or continuing part. */
    private var seasonAnimes: List<AnimeSeasonal> = emptyList()

    /** Season and sort that [seasonAnimes] holds or is loading. Null after a failed load. */
    private var fetched: Pair<StartSeason, MediaSort>? = null

    override fun loadMore() {} // No longer used as we fetch all at once

    override fun setSeason(season: Season?, year: Int?) {
        mutableUiState.update { uiState ->
            val startSeason = when {
                season != null && year != null -> StartSeason(year, season)
                season != null -> uiState.season.copy(season = season)
                year != null -> uiState.season.copy(year = year)
                else -> uiState.season
            }
            uiState.copy(season = startSeason)
        }
    }

    override fun onChangeSort(value: MediaSort) {
        mutableUiState.update { it.copy(sort = value) }
    }

    override fun onChangeIsNew(value: Boolean) {
        mutableUiState.update { it.copy(isNew = value) }
    }

    override fun onChangeFormat(value: MediaFormat?) {
        mutableUiState.update { it.copy(selectedFormat = value) }
    }

    override fun onApplyFilters() {
        val state = mutableUiState.value
        // Only new / continuing changed: that part is already here
        if (fetched == state.season to state.sort) showSeasonPart(state.season)
        else fetchFullSeason()
    }

    override fun onQuickAddPlanToWatch(animeId: Int) {
        // Ignore taps while this anime is already being added (or was just added)
        if (mutableUiState.value.quickAdd.containsKey(animeId)) return
        setQuickAdd(animeId, QuickAddState.ADDING)

        viewModelScope.launch(Dispatchers.IO) {
            var error: Throwable? = null
            val result = animeRepository.updateAnimeEntry(
                animeId = animeId,
                status = ListStatus.PLAN_TO_WATCH,
                onError = { error = it },
            )
            if (result != null) {
                withContext(Dispatchers.Main) {
                    // Show the new status before dropping the loading indicator, so it turns
                    // straight into the status badge without the "+" flashing in between
                    applyStatuses(mapOf(animeId to result))
                    setQuickAdd(animeId, null)
                }
                mutableUiState.update {
                    it.copy(quickAddResult = QuickAddResult(animeId, success = true))
                }
            } else {
                setQuickAdd(animeId, null)
                mutableUiState.update {
                    it.copy(
                        quickAddResult = QuickAddResult(
                            animeId = animeId,
                            success = false,
                            errorMessage = error?.toUiMessage(),
                        )
                    )
                }
            }
        }
    }

    override fun onUndoQuickAdd(animeId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            // The repository drops it from the user list, which brings the "+" back on the poster
            animeRepository.deleteAnimeEntry(
                animeId = animeId,
                onError = { error ->
                    mutableUiState.update { it.copy(message = error.toUiMessage()) }
                },
            )
        }
    }

    override fun onQuickAddResultShown() {
        mutableUiState.update { it.copy(quickAddResult = null) }
    }

    private fun setQuickAdd(animeId: Int, state: QuickAddState?) {
        mutableUiState.update {
            val map = it.quickAdd.toMutableMap()
            if (state == null) map.remove(animeId) else map[animeId] = state
            it.copy(quickAdd = map)
        }
    }

    override fun getMyListStatusOf(animeId: Int): MyAnimeListStatus? {
        return animeRepository.userAnimeList.value
            .find { it.node.id == animeId }
            ?.listStatus
    }

    // Runs on the main thread, so the season lists are only ever changed from there
    private fun fetchFullSeason() {
        fetchJob?.cancel()
        val state = mutableUiState.value
        val season = state.season
        val sort = state.sort
        fetched = season to sort

        // Clear current list for new fetch
        seasonAnimes = emptyList()
        state.animes.clear()
        mutableUiState.update { it.copy(isLoading = true, loadMore = false) }

        fetchJob = viewModelScope.launch {
            var nextPage: String? = null
            do {
                val result = animeRepository.getSeasonalAnimes(
                    sort = sort,
                    startSeason = season,
                    limit = 500, // Fetch as many as possible in one go
                    fields = AnimeRepository.SEASONAL_FIELDS,
                    page = nextPage,
                )
                val data = result.data
                if (data != null) {
                    seasonAnimes = seasonAnimes + data
                    mutableUiState.value.animes.addAll(data.partToShow(season))
                    nextPage = result.paging?.next
                } else {
                    // Incomplete: applying the filters again must ask MAL
                    fetched = null
                    if (result.message != null) {
                        showMessage(result.message)
                    }
                    break
                }
            } while (nextPage != null)

            mutableUiState.update {
                it.copy(
                    nextPage = null,
                    loadMore = false,
                    isLoading = false
                )
            }
        }
    }

    private fun showSeasonPart(season: StartSeason) {
        val visible = mutableUiState.value.animes
        visible.clear()
        visible.addAll(seasonAnimes.partToShow(season))
    }

    /** The new or the continuing titles of [season], as chosen in the filters. */
    private fun List<AnimeSeasonal>.partToShow(season: StartSeason): List<AnimeSeasonal> {
        val isNew = mutableUiState.value.isNew
        return filter { (it.node.startSeason == season) == isNew }
    }

    private fun AnimeSeasonal.withStatusFrom(statuses: Map<Int, MyAnimeListStatus?>): AnimeSeasonal {
        if (node.id !in statuses) return this
        val newStatus = statuses[node.id]?.let {
            BasicMyListStatus(it.status, it.score)
        }
        return if (node.myListStatus == newStatus) this
        else copy(node = node.copy(myListStatus = newStatus))
    }

    init {
        fetchFullSeason()

        defaultPreferencesRepository.hideScores
            .onEach { value ->
                mutableUiState.update { it.copy(hideScore = value) }
            }
            .launchIn(viewModelScope)

        // Another account (or none): the statuses shown aren't theirs
        defaultPreferencesRepository.loginChanges
            .drop(1)
            .onEach { fetchFullSeason() }
            .launchIn(viewModelScope)

        animeRepository.knownStatuses
            .onEach { statuses -> applyStatuses(statuses) }
            .launchIn(viewModelScope)
    }

    /** Puts the given list statuses on the season titles. Call on the main thread. */
    private fun applyStatuses(statuses: Map<Int, MyAnimeListStatus?>) {
        // The hidden part too, so it's up to date when the filter brings it back
        seasonAnimes = seasonAnimes.map { it.withStatusFrom(statuses) }
        val visible = mutableUiState.value.animes
        visible.forEachIndexed { index, anime ->
            val updated = anime.withStatusFrom(statuses)
            if (updated !== anime) visible[index] = updated
        }
    }
}
