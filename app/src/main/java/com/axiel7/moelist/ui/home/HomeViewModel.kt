package com.axiel7.moelist.ui.home

import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.model.anime.AnimeRanking
import com.axiel7.moelist.data.model.anime.AnimeSeasonal
import com.axiel7.moelist.data.model.anime.MyAnimeListStatus
import com.axiel7.moelist.data.model.media.BasicMyListStatus
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaSort
import com.axiel7.moelist.data.model.media.MediaStatus
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.data.repository.RecommendationRepository
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.model.recommendation.RecommendedMedia
import com.axiel7.moelist.ui.recommendations.composables.RecommendationActionResult
import com.axiel7.moelist.utils.ApiErrorMapper
import com.axiel7.moelist.utils.toUiMessage
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import com.axiel7.moelist.utils.SeasonCalendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class HomeViewModel(
    private val animeRepository: AnimeRepository,
    private val recommendationRepository: RecommendationRepository,
    private val defaultPreferencesRepository: DefaultPreferencesRepository,
) : BaseViewModel<HomeUiState>(), HomeEvent {

    override val mutableUiState = MutableStateFlow(HomeUiState())

    /** The current (or last) load of both sections. */
    private var loadJob: Job? = null

    /** Login state the sections were last loaded for (null = never loaded). */
    private var loadedForLoggedIn: Boolean? = null

    /** Waits for the loads of a pull to refresh, to put its indicator away. */
    private var refreshJob: Job? = null

    /** The current (or last) reload of the Today row on its own. */
    private var todayJob: Job? = null

    /** The airing ranking Today is built from: it also has the shows that aren't in Today. */
    @Volatile
    private var airingRanking: List<AnimeRanking>? = null

    /** The latest list statuses the app knows, newer than what [airingRanking] came with. */
    @Volatile
    private var knownStatuses: Map<Int, MyAnimeListStatus?> = emptyMap()

    /** The current (or last) load of the For You section. */
    private var forYouJob: Job? = null

    /** Retry: asks MAL again. */
    override fun initRequestChain(isLoggedIn: Boolean) = load(isLoggedIn, forceRefresh = true)

    override fun refresh(isLoggedIn: Boolean) {
        refreshJob?.cancel()
        mutableUiState.update { it.copy(isRefreshing = true) }
        load(isLoggedIn, forceRefresh = true, forceForYou = true)
        val loads = listOfNotNull(loadJob, forYouJob)
        refreshJob = viewModelScope.launch {
            loads.joinAll()
            mutableUiState.update { it.copy(isRefreshing = false) }
        }
    }

    private fun load(isLoggedIn: Boolean, forceRefresh: Boolean, forceForYou: Boolean = false) {
        loadJob?.cancel()
        todayJob?.cancel()
        val loginChanged = loadedForLoggedIn != isLoggedIn
        // Another account (or none) now: the remembered recommendations aren't theirs
        if (loginChanged && loadedForLoggedIn != null) recommendationRepository.clearMemory()
        loadedForLoggedIn = isLoggedIn
        if (loginChanged) {
            airingRanking = null
            mutableUiState.update {
                it.copy(forYou = null, forYouLoaded = false, forYouError = null)
            }
        }
        loadForYou(isLoggedIn, forceRefresh = forceForYou)
        mutableUiState.update {
            it.copy(
                isLoadingToday = true,
                isLoadingSeason = true,
                todayError = null,
                seasonError = null,
                // A different login state means different data: drop it and show the
                // skeleton again instead of the old lists
                todayAnimes = if (loginChanged) emptyList() else it.todayAnimes,
                seasonalAnimes = if (loginChanged) emptyList() else it.seasonalAnimes,
                todayLoaded = it.todayLoaded && !loginChanged,
                seasonLoaded = it.seasonLoaded && !loginChanged,
            )
        }
        // Both sections load at the same time, each finishing on its own
        loadJob = viewModelScope.launch(Dispatchers.IO) {
            launch { getTodayAiringAnimes(forceRefresh) }
            launch { getSeasonalAnimes() }
        }
    }

    override fun loadIfNeeded(isLoggedIn: Boolean) {
        val state = mutableUiState.value
        val upToDate = loadedForLoggedIn == isLoggedIn &&
            (loadJob?.isActive == true || (state.todayLoaded && state.seasonLoaded))
        if (!upToDate) {
            load(isLoggedIn, forceRefresh = false)
            return
        }
        // The repository answers from memory unless the list changed or the answer is old, so
        // shows added elsewhere in the app turn up in Today
        if (state.todayLoaded && loadJob?.isActive != true) reloadToday(reportError = false)
        if (!state.forYouLoaded && forYouJob?.isActive != true) {
            loadForYou(isLoggedIn, forceRefresh = false)
        }
    }

    // ── For You ──────────────────────────────────────────────────────────────

    override fun retryForYou(isLoggedIn: Boolean) {
        loadForYou(isLoggedIn, forceRefresh = true)
    }

    private fun loadForYou(isLoggedIn: Boolean, forceRefresh: Boolean) {
        forYouJob?.cancel()
        forYouJob = viewModelScope.launch(Dispatchers.IO) {
            if (!defaultPreferencesRepository.showForYou.first()) {
                mutableUiState.update { it.copy(isLoadingForYou = false) }
                return@launch
            }
            // The saved picks show straight away; the request below brings them up to date
            if (mutableUiState.value.forYou == null) {
                recommendationRepository.peekForYou(MediaType.ANIME, isLoggedIn)?.let { cached ->
                    mutableUiState.update { it.copy(forYou = cached) }
                }
            }
            mutableUiState.update { it.copy(isLoadingForYou = true, forYouError = null) }
            val response = recommendationRepository.getForYou(
                mediaType = MediaType.ANIME,
                isLoggedIn = isLoggedIn,
                forceRefresh = forceRefresh,
            )
            val data = response.data
            mutableUiState.update {
                if (data != null) {
                    it.copy(forYou = data, isLoadingForYou = false, forYouLoaded = true)
                } else {
                    it.copy(
                        isLoadingForYou = false,
                        forYouError = ApiErrorMapper.mapApiError(response.message ?: response.error),
                    )
                }
            }
        }
    }

    override fun addRecommendationToPlan(item: RecommendedMedia) {
        viewModelScope.launch(Dispatchers.IO) {
            val error = recommendationRepository.addToPlan(item)
            mutableUiState.update {
                it.copy(
                    recommendationAction = if (error == null) {
                        RecommendationActionResult(RecommendationActionResult.Kind.ADDED_TO_PLAN, item)
                    } else {
                        RecommendationActionResult(
                            kind = RecommendationActionResult.Kind.FAILED,
                            item = item,
                            errorMessage = error.toUiMessage(),
                        )
                    }
                )
            }
        }
    }

    override fun undoAddRecommendationToPlan(item: RecommendedMedia) {
        viewModelScope.launch(Dispatchers.IO) {
            val error = recommendationRepository.undoAddToPlan(item) ?: return@launch
            mutableUiState.update {
                it.copy(
                    recommendationAction = RecommendationActionResult(
                        kind = RecommendationActionResult.Kind.FAILED,
                        item = item,
                        errorMessage = error.toUiMessage(),
                    )
                )
            }
        }
    }

    override fun hideRecommendation(item: RecommendedMedia) {
        mutableUiState.update {
            it.copy(
                forYou = it.forYou?.without(setOf(item.id)),
                recommendationAction = RecommendationActionResult(
                    RecommendationActionResult.Kind.HIDDEN, item
                ),
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            recommendationRepository.hide(item.mediaType, item.id)
        }
    }

    override fun undoHideRecommendation(item: RecommendedMedia) {
        viewModelScope.launch(Dispatchers.IO) {
            recommendationRepository.unhide(item.mediaType, item.id)
            val isLoggedIn = loadedForLoggedIn ?: return@launch
            // The saved picks still have it: reading them again puts it back in place
            recommendationRepository.peekForYou(MediaType.ANIME, isLoggedIn)?.let { restored ->
                mutableUiState.update { it.copy(forYou = restored) }
            }
        }
    }

    override fun onRecommendationActionShown() {
        mutableUiState.update { it.copy(recommendationAction = null) }
    }

    /** The local date the Today row was built for, to rebuild it after midnight. */
    private var todayLoadedFor: LocalDate? = null

    /** Rebuilds the Today row when the user comes back on a new day (e.g. app left open). */
    fun refreshTodayIfDayChanged() {
        val loadedFor = todayLoadedFor ?: return
        if (loadedFor != LocalDate.now()) {
            // todayLoaded stays true, so what's on screen stays until the new day's list is in
            mutableUiState.update { it.copy(isLoadingToday = true) }
            reloadToday(reportError = true)
        }
    }

    private fun reloadToday(reportError: Boolean) {
        if (todayJob?.isActive == true) return
        todayJob = viewModelScope.launch(Dispatchers.IO) {
            getTodayAiringAnimes(reportError = reportError)
        }
    }

    private suspend fun getTodayAiringAnimes(
        forceRefresh: Boolean = false,
        reportError: Boolean = true,
    ) {
        val result = animeRepository.getAiringRanking(forceRefresh)
        // A newer load (or another account) has taken over: this answer no longer counts
        currentCoroutineContext().ensureActive()
        val data = result.data
        if (data != null) {
            airingRanking = data
            val today = LocalDate.now()
            todayLoadedFor = today
            mutableUiState.update {
                it.copy(
                    todayAnimes = buildToday(today),
                    isLoadingToday = false,
                    todayLoaded = true,
                    todayError = null,
                )
            }
        } else {
            val error = ApiErrorMapper.mapApiError(result.message ?: result.error)
            mutableUiState.update {
                when {
                    !it.todayLoaded -> it.copy(isLoadingToday = false, todayError = error)
                    reportError -> it.copy(isLoadingToday = false, message = error)
                    else -> it.copy(isLoadingToday = false)
                }
            }
        }
    }

    /** The airing shows the user is watching or plans to watch that air on [today]. */
    private fun buildToday(today: LocalDate): List<AnimeRanking> {
        // "Today" is the user's day in their own time zone, not Japan's: a Thursday 01:30
        // JST episode airs on Wednesday evening in Pakistan, Wednesday morning in New York.
        val zone = ZoneId.systemDefault()
        val statuses = knownStatuses
        return airingRanking.orEmpty()
            .map { it.withKnownStatus(statuses) }
            .filter { anime ->
                val status = anime.node.myListStatus?.status
                val isInList = status == ListStatus.WATCHING || status == ListStatus.PLAN_TO_WATCH
                anime.node.status == MediaStatus.AIRING
                    && isInList
                    && anime.node.broadcast?.airsOn(today, zone) == true
            }
            .distinctBy { it.node.id }
            // Earliest local air time first; day-only broadcasts (no time) go last
            .sortedWith(
                compareBy(nullsLast<Long>()) { anime: AnimeRanking ->
                    anime.node.broadcast?.localAiringOn(today, zone)?.toEpochSecond()
                }
            )
    }

    private fun AnimeRanking.withKnownStatus(
        statuses: Map<Int, MyAnimeListStatus?>,
    ): AnimeRanking {
        if (node.id !in statuses) return this
        val status = statuses[node.id]?.status
        return if (status == node.myListStatus?.status) this
        else copy(node = node.copy(myListStatus = status?.let { BasicMyListStatus(it) }))
    }

    private fun AnimeSeasonal.withKnownStatus(
        statuses: Map<Int, MyAnimeListStatus?>,
    ): AnimeSeasonal {
        if (node.id !in statuses) return this
        val status = statuses[node.id]?.status
        return if (status == node.myListStatus?.status) this
        else copy(node = node.copy(myListStatus = status?.let { BasicMyListStatus(it) }))
    }

    private suspend fun getSeasonalAnimes() {
        val result = animeRepository.getSeasonalAnimes(
            sort = MediaSort.ANIME_NUM_USERS,
            startSeason = SeasonCalendar.currentStartSeason,
            limit = 20,
            fields = AnimeRepository.SEASONAL_FIELDS
        )
        val data = result.data
        if (data != null) {
            mutableUiState.update { state ->
                state.copy(
                    seasonalAnimes = data.map { it.withKnownStatus(knownStatuses) },
                    isLoadingSeason = false,
                    seasonLoaded = true,
                    seasonError = null,
                )
            }
        } else {
            val error = ApiErrorMapper.mapApiError(result.message ?: result.error)
            mutableUiState.update {
                if (it.seasonLoaded) it.copy(isLoadingSeason = false, message = error)
                else it.copy(isLoadingSeason = false, seasonError = error)
            }
        }
    }

    init {
        defaultPreferencesRepository.hideScores
            .onEach { value ->
                mutableUiState.update { it.copy(hideScore = value) }
            }
            .launchIn(viewModelScope)

        defaultPreferencesRepository.showForYou
            .onEach { value ->
                val wasShown = mutableUiState.value.showForYou
                mutableUiState.update { it.copy(showForYou = value) }
                // Turned on in settings while Home was already loaded
                val isLoggedIn = loadedForLoggedIn
                if (value && !wasShown && isLoggedIn != null && !mutableUiState.value.forYouLoaded) {
                    loadForYou(isLoggedIn, forceRefresh = false)
                }
            }
            .launchIn(viewModelScope)

        recommendationRepository.listStatuses(MediaType.ANIME)
            .onEach { statuses -> mutableUiState.update { it.copy(forYouStatuses = statuses) } }
            .launchIn(viewModelScope)

        // Sync home lists with local list status; Today also gains and loses shows with it
        animeRepository.knownStatuses
            .onEach { statuses ->
                knownStatuses = statuses
                mutableUiState.update { state ->
                    state.copy(
                        todayAnimes = if (airingRanking == null) state.todayAnimes
                        else buildToday(todayLoadedFor ?: LocalDate.now()),
                        seasonalAnimes = state.seasonalAnimes.map { it.withKnownStatus(statuses) },
                    )
                }
            }
            .launchIn(viewModelScope)
    }
}
