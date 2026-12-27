package com.axiel7.moelist.ui.userlist

import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.model.anime.UserAnimeList
import com.axiel7.moelist.data.model.manga.UserMangaList
import com.axiel7.moelist.data.model.media.BaseMediaNode
import com.axiel7.moelist.data.model.media.BaseMyListStatus
import com.axiel7.moelist.data.model.media.BaseUserMediaList
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.ListType
import com.axiel7.moelist.data.model.media.MediaFormat
import com.axiel7.moelist.data.model.media.MediaSort
import com.axiel7.moelist.data.model.media.MediaType
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.data.repository.MangaRepository
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import com.axiel7.moelist.utils.ApiErrorMapper
import com.axiel7.moelist.utils.DateUtils
import com.axiel7.moelist.utils.NumExtensions.isGreaterThanZero
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Most placeholder rows shown while the list loads, and how many if its size isn't known yet. */
private const val MAX_LOADING_PLACEHOLDERS = 8

@OptIn(ExperimentalCoroutinesApi::class)
class UserMediaListViewModel(
    private val mediaType: MediaType,
    initialListStatus: ListStatus? = null,
    private val animeRepository: AnimeRepository,
    private val mangaRepository: MangaRepository,
    private val defaultPreferencesRepository: DefaultPreferencesRepository,
) : BaseViewModel<UserMediaListUiState>(), UserMediaListEvent {

    private val defaultListStatus = when (mediaType) {
        MediaType.ANIME -> ListStatus.WATCHING
        MediaType.MANGA -> ListStatus.READING
    }

    private val defaultSort = when (mediaType) {
        MediaType.ANIME -> MediaSort.ANIME_TITLE
        MediaType.MANGA -> MediaSort.MANGA_TITLE
    }

    // listSort stays null until the saved one is read, so the first request already uses it
    override val mutableUiState = MutableStateFlow(
        UserMediaListUiState(
            mediaType = mediaType,
            listStatus = initialListStatus,
        )
    )

    /** The repository list the shown entries were last built from. */
    private val appliedList = MutableStateFlow<List<BaseUserMediaList<out BaseMediaNode>>?>(null)

    override fun onChangeStatus(value: ListStatus) {
        if (mutableUiState.value.listStatus == value) return
        viewModelScope.launch {
            when (mutableUiState.value.mediaType) {
                MediaType.ANIME -> defaultPreferencesRepository.setAnimeListStatus(value)
                MediaType.MANGA -> defaultPreferencesRepository.setMangaListStatus(value)
            }
            mutableUiState.update { state ->
                state.copy(
                    listStatus = value,
                    nextPage = null,
                    loadMore = true,
                    isLoading = true,
                    isError = false,
                    message = null,
                    scrollToTopTrigger = state.scrollToTopTrigger + 1
                )
            }
        }
    }

    override fun onChangeSort(value: MediaSort) {
        if (mutableUiState.value.listSort == value) return
        viewModelScope.launch {
            val listStatus = mutableUiState.value.listStatus
            if (listStatus != null) {
                ListType(listStatus, mutableUiState.value.mediaType)
                    .setSortPreference(defaultPreferencesRepository, value)
            } else {
                when (mutableUiState.value.mediaType) {
                    MediaType.ANIME -> defaultPreferencesRepository.setAnimeListSort(value)
                    MediaType.MANGA -> defaultPreferencesRepository.setMangaListSort(value)
                }
            }
            mutableUiState.update { state ->
                state.copy(
                    listSort = value,
                    nextPage = null,
                    loadMore = true,
                    isLoading = true,
                    isError = false,
                    message = null,
                    // Clear the status from loaded set to force a full re-render and trigger scroll to top
                    loadedStatuses = state.loadedStatuses - (state.listStatus ?: return@update state),
                    scrollToTopTrigger = state.scrollToTopTrigger + 1
                )
            }
        }
    }

    override fun onChangeFormat(value: MediaFormat?) {
        if (mutableUiState.value.selectedFormat == value) return
        mutableUiState.update { state ->
            state.copy(
                selectedFormat = value,
                filteredMediaList = state.mediaList.filterBy(value, state.searchQuery),
                scrollToTopTrigger = state.scrollToTopTrigger + 1
            )
        }
    }

    override fun toggleSearch(open: Boolean) {
        mutableUiState.update { state -> state.copy(isSearchOpen = open) }
        if (!open) onSearchQueryChange("")
    }

    override fun onSearchQueryChange(value: String) {
        if (mutableUiState.value.searchQuery == value) return
        mutableUiState.update { state ->
            state.copy(
                searchQuery = value,
                filteredMediaList = state.mediaList.filterBy(state.selectedFormat, value),
                scrollToTopTrigger = state.scrollToTopTrigger + 1
            )
        }
    }

    override fun onChangeItemMyListStatus(value: BaseMyListStatus?, removed: Boolean) {
        // Handled reactively via Repository flows
    }

    override fun refreshList() {
        mutableUiState.update { state -> 
            state.copy(
                nextPage = null, 
                loadMore = true, 
                isError = false,
                message = null,
                // Force fresh fetch and scroll reset
                loadedStatuses = state.loadedStatuses - (state.listStatus ?: return@update state),
                scrollToTopTrigger = state.scrollToTopTrigger + 1
            ) 
        }
    }

    override fun loadMore() {
        // Removed as we are loading everything at once now
    }

    override fun onUpdateProgress(item: BaseUserMediaList<out BaseMediaNode>) {
        val newProgress = (item.userProgress() ?: 0) + 1
        onUpdateProgress(item, newProgress)
    }

    override fun onUpdateProgress(item: BaseUserMediaList<out BaseMediaNode>, progress: Int) {
        mutableUiState.update { state -> state.copy(selectedItem = item) }
        viewModelScope.launch(Dispatchers.IO) {
            val nowDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
            var newStatus: ListStatus? = null
            var success = false

            when (item) {
                is UserAnimeList -> {
                    val maxProgress = item.node.numEpisodes.takeIf { it != 0 }
                    val isCompleted = maxProgress != null && progress >= maxProgress
                    val isPlanning = item.listStatus?.status == ListStatus.PLAN_TO_WATCH
                    newStatus = when {
                        isCompleted -> ListStatus.COMPLETED
                        isPlanning -> ListStatus.WATCHING
                        else -> null
                    }
                    val result = animeRepository.updateAnimeEntry(
                        animeId = item.node.id,
                        watchedEpisodes = progress,
                        status = newStatus,
                        // Dates already on the entry are kept
                        startDate = nowDate.takeIf {
                            item.listStatus?.startDate.isNullOrEmpty() &&
                                    (isPlanning || !item.listStatus?.progress.isGreaterThanZero())
                        },
                        endDate = nowDate.takeIf {
                            isCompleted && item.listStatus?.finishDate.isNullOrEmpty()
                        },
                        onError = { showMessage(it.message) },
                    )
                    if (result != null) {
                        success = true
                        if (newStatus == ListStatus.COMPLETED && result.score == 0) {
                            val dismissedIds =
                                defaultPreferencesRepository.dismissedScoreReminderIds(mediaType).first()
                            if (item.node.id.toString() !in dismissedIds) {
                                mutableUiState.update { state ->
                                    state.copy(
                                        setScoreDialogFinishDate =
                                            DateUtils.getLocalDateFromDateString(result.finishDate)
                                    )
                                }
                                // Open before the result below is set: its snackbar waits for
                                // the dialog to close
                                toggleSetScoreDialog(true)
                            }
                        }
                    }
                }

                is UserMangaList -> {
                    val isVolumeProgress = item.listStatus?.isUsingVolumeProgress() == true
                    val maxProgress =
                        (if (isVolumeProgress) item.node.numVolumes else item.node.numChapters)
                            .takeIf { it != 0 }
                    val isCompleted = maxProgress != null && progress >= maxProgress
                    val isPlanning = item.listStatus?.status == ListStatus.PLAN_TO_READ
                    newStatus = when {
                        isCompleted -> ListStatus.COMPLETED
                        isPlanning -> ListStatus.READING
                        else -> null
                    }
                    val result = mangaRepository.updateMangaEntry(
                        mangaId = item.node.id,
                        chaptersRead = progress.takeIf { !isVolumeProgress },
                        volumesRead = progress.takeIf { isVolumeProgress },
                        status = newStatus,
                        startDate = nowDate.takeIf {
                            item.listStatus?.startDate.isNullOrEmpty() &&
                                    (isPlanning || !item.listStatus?.progress.isGreaterThanZero())
                        },
                        endDate = nowDate.takeIf {
                            isCompleted && item.listStatus?.finishDate.isNullOrEmpty()
                        },
                        onError = { showMessage(it.message) },
                    )
                    if (result != null) success = true
                }
            }
            if (success) {
                // Shown as a success snackbar ("Updated · title"), not through the error message
                val result = ListUpdateResult(
                    title = item.node.userPreferredTitle(),
                    movedTo = newStatus,
                    previous = item.takeIf { newStatus != null },
                )
                mutableUiState.update { state -> state.copy(updateResult = result) }
            }
        }
    }

    override fun undoMove(previous: BaseUserMediaList<out BaseMediaNode>) {
        val status = previous.listStatus ?: return
        viewModelScope.launch(Dispatchers.IO) {
            // A date the move added is cleared again: empty, as null would leave it
            val startDate = status.startDate.orEmpty()
            val finishDate = status.finishDate.orEmpty()
            val result: BaseMyListStatus? = when (previous) {
                is UserAnimeList -> animeRepository.updateAnimeEntry(
                    animeId = previous.node.id,
                    status = status.status,
                    watchedEpisodes = status.progress ?: 0,
                    startDate = startDate,
                    endDate = finishDate,
                    onError = { showMessage(it.message) },
                )

                is UserMangaList -> mangaRepository.updateMangaEntry(
                    mangaId = previous.node.id,
                    status = status.status,
                    chaptersRead = status.progress ?: 0,
                    volumesRead = previous.listStatus?.numVolumesRead,
                    startDate = startDate,
                    endDate = finishDate,
                    onError = { showMessage(it.message) },
                )

                else -> null
            }
            if (result != null) {
                mutableUiState.update { state ->
                    state.copy(
                        updateResult = ListUpdateResult(
                            title = previous.node.userPreferredTitle(),
                            movedTo = status.status,
                        )
                    )
                }
            }
        }
    }

    override fun onUpdateStatus(item: BaseUserMediaList<out BaseMediaNode>, status: ListStatus) {
        mutableUiState.update { state -> state.copy(selectedItem = item) }
        viewModelScope.launch(Dispatchers.IO) {
            // Silent update to prevent UI flickering or scroll jumps
            if (mediaType == MediaType.ANIME) {
                animeRepository.updateAnimeEntry(
                    animeId = item.node.id,
                    status = status,
                    onError = { showMessage(it.message) },
                )
            } else {
                mangaRepository.updateMangaEntry(
                    mangaId = item.node.id,
                    status = status,
                    onError = { showMessage(it.message) },
                )
            }
        }
    }

    override fun onItemSelected(item: BaseUserMediaList<*>) {
        mutableUiState.update { state -> state.copy(selectedItem = item) }
    }

    override fun setScore(score: Int) {
        mutableUiState.value.selectedItem?.let {
            setScore(it, score)
        }
    }

    override fun setScore(item: BaseUserMediaList<*>, score: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            // Silent update
            if (mediaType == MediaType.ANIME) {
                animeRepository.updateAnimeEntry(
                    animeId = item.node.id,
                    score = score,
                    onError = { showMessage(it.message) },
                )
            } else {
                mangaRepository.updateMangaEntry(
                    mangaId = item.node.id,
                    score = score,
                    onError = { showMessage(it.message) },
                )
            }
            mutableUiState.update { state ->
                state.copy(openSetScoreDialog = false, setScoreDialogFinishDate = null)
            }
        }
    }

    override fun toggleSortDialog(open: Boolean) {
        mutableUiState.update { state -> state.copy(openSortDialog = open) }
    }

    override fun toggleFormatSheet(open: Boolean) {
        mutableUiState.update { state -> state.copy(openFormatSheet = open) }
    }

    override fun toggleSetScoreDialog(open: Boolean) {
        mutableUiState.update { state -> state.copy(openSetScoreDialog = open) }
    }

    override fun skipSetScoreDialog() {
        val item = mutableUiState.value.selectedItem
        mutableUiState.update { state ->
            state.copy(openSetScoreDialog = false, setScoreDialogFinishDate = null)
        }
        if (item != null) {
            viewModelScope.launch(Dispatchers.IO) {
                defaultPreferencesRepository.addDismissedScoreReminderId(mediaType, item.node.id)
            }
        }
    }

    override fun toggleActionSheet(open: Boolean) {
        mutableUiState.update { state -> state.copy(openActionSheet = open) }
    }

    override fun getRandomIdOfList() {
        viewModelScope.launch(Dispatchers.IO) {
            mutableUiState.update { state ->
                state.copy(isLoadingRandom = true)
            }
            val result = if (mutableUiState.value.mediaType == MediaType.ANIME) {
                animeRepository.getAnimeIdsOfUserList(
                    status = mutableUiState.value.listStatus ?: defaultListStatus
                )
            } else {
                mangaRepository.getMangaIdsOfUserList(
                    status = mutableUiState.value.listStatus ?: defaultListStatus
                )
            }
            if (!result.data.isNullOrEmpty()) {
                mutableUiState.update { state ->
                    state.copy(
                        randomId = result.data.random(),
                        isLoadingRandom = false,
                    )
                }
            } else {
                mutableUiState.update { state ->
                    state.copy(isLoadingRandom = false)
                }
            }
        }
    }

    override fun onRandomIdOpen() {
        mutableUiState.update { state -> state.copy(randomId = null) }
    }

    override fun showMessage(message: String?) {
        mutableUiState.update { state ->
            state.copy(message = ApiErrorMapper.mapApiError(message))
        }
    }

    override fun onMessageDisplayed() {
        mutableUiState.update { state -> state.copy(message = null, updateResult = null) }
    }

    private fun sortMediaList(list: List<BaseUserMediaList<out BaseMediaNode>>, sort: MediaSort): List<BaseUserMediaList<out BaseMediaNode>> {
        return when (sort) {
            MediaSort.ANIME_TITLE, MediaSort.MANGA_TITLE -> list.sortedWith(
                compareBy(String.CASE_INSENSITIVE_ORDER) { it.node.userPreferredTitle() }
            )
            MediaSort.SCORE -> list.sortedByDescending { it.listStatus?.score ?: 0 }
            MediaSort.UPDATED -> list.sortedByDescending { it.listStatus?.updatedAt ?: "" }
            MediaSort.ANIME_START_DATE, MediaSort.MANGA_START_DATE -> list.sortedByDescending { it.node.startDate }
            MediaSort.ANIME_NUM_USERS -> list.sortedByDescending { it.node.numListUsers }
            else -> list
        }
    }

    private fun List<BaseUserMediaList<out BaseMediaNode>>.filterBy(
        format: MediaFormat?,
        query: String,
    ): List<BaseUserMediaList<out BaseMediaNode>> {
        val text = query.trim()
        if (format == null && text.isEmpty()) return this
        return filter {
            (format == null || it.node.mediaFormat == format) &&
                    (text.isEmpty() || it.node.matchesTitle(text))
        }
    }

    /** Every title is checked, whichever language is shown. */
    private fun BaseMediaNode.matchesTitle(query: String) =
        title.contains(query, ignoreCase = true) ||
                alternativeTitles?.en?.contains(query, ignoreCase = true) == true ||
                alternativeTitles?.ja?.contains(query, ignoreCase = true) == true

    /** The entries of one status, sorted, with how many there are of each format. */
    private class ProcessedList(
        val source: List<BaseUserMediaList<out BaseMediaNode>>,
        val status: ListStatus?,
        val sort: MediaSort?,
        val entries: List<BaseUserMediaList<out BaseMediaNode>>,
        val formatCounts: Map<MediaFormat?, Int>,
    )

    private fun processList(
        source: List<BaseUserMediaList<out BaseMediaNode>>,
        status: ListStatus?,
        sort: MediaSort?,
    ): ProcessedList {
        val ofStatus = source.filter { it.listStatus?.status == status }
        val counts: MutableMap<MediaFormat?, Int> = ofStatus
            .groupingBy<BaseUserMediaList<out BaseMediaNode>, MediaFormat?> { it.node.mediaFormat }
            .eachCount()
            .toMutableMap()
        counts[null] = ofStatus.size // All count
        return ProcessedList(
            source = source,
            status = status,
            sort = sort,
            entries = sortMediaList(ofStatus, sort ?: defaultSort),
            formatCounts = counts,
        )
    }

    private fun applyList(list: ProcessedList) {
        var isOutdated = false
        mutableUiState.update { state ->
            // Status or sort changed while this was processed: a newer result follows
            isOutdated = state.listStatus != list.status || state.listSort != list.sort
            if (isOutdated || list.status == null) state
            else state.copy(
                mediaList = list.entries,
                // Format and query are read here, so a change made while processing isn't undone
                filteredMediaList = list.entries.filterBy(state.selectedFormat, state.searchQuery),
                formatCounts = list.formatCounts,
                // Update selected item for dialogs
                selectedItem = state.selectedItem?.let { selected ->
                    list.source.find { it.node.id == selected.node.id } ?: selected
                },
            )
        }
        if (!isOutdated) appliedList.value = list.source
    }

    init {
        if (initialListStatus == null) {
            val listStatusFlow = when (mediaType) {
                MediaType.ANIME -> defaultPreferencesRepository.animeListStatus
                MediaType.MANGA -> defaultPreferencesRepository.mangaListStatus
            }
            viewModelScope.launch {
                val status = listStatusFlow.first()
                mutableUiState.update { state ->
                    state.copy(listStatus = status)
                }
            }
        }

        val listSortFlow = if (initialListStatus != null) {
            ListType(initialListStatus, mediaType).sortPreference(defaultPreferencesRepository)
        } else {
            when (mediaType) {
                MediaType.ANIME -> defaultPreferencesRepository.animeListSort
                MediaType.MANGA -> defaultPreferencesRepository.mangaListSort
            }
        }
        viewModelScope.launch {
            val sort = listSortFlow.first()
            mutableUiState.update { state ->
                state.copy(listSort = sort)
            }
        }

        // The loading screen shows as many rows as the list had last time. An empty list still
        // gets one, so the screen isn't blank while it loads
        mutableUiState
            .map { it.listStatus }
            .distinctUntilChanged()
            .filterNotNull()
            .flatMapLatest { defaultPreferencesRepository.listCount(mediaType, it) }
            .onEach { count ->
                val rows = (count ?: MAX_LOADING_PLACEHOLDERS)
                    .coerceIn(1, MAX_LOADING_PLACEHOLDERS)
                mutableUiState.update { state -> state.copy(placeholderCount = rows) }
            }
            .launchIn(viewModelScope)

        // Only a fully loaded list has a size worth saving; later changes to it are saved too
        mutableUiState
            .map { state ->
                state.listStatus
                    ?.takeIf { !state.isLoading && state.isStatusLoaded(it) }
                    ?.let { it to state.mediaList.size }
            }
            .distinctUntilChanged()
            .filterNotNull()
            .onEach { (status, count) ->
                defaultPreferencesRepository.setListCount(
                    sessionId = defaultPreferencesRepository.currentSessionId(),
                    mediaType = mediaType,
                    status = status,
                    count = count,
                )
            }
            .launchIn(viewModelScope)

        defaultPreferencesRepository.randomListEntryEnabled
            .onEach { value ->
                mutableUiState.update { state -> state.copy(showRandomButton = value) }
            }
            .launchIn(viewModelScope)

        // Tabs outlive a logout, and the list was cleared then: load it again after a new login
        defaultPreferencesRepository.loginChanges
            .drop(1)
            .filter { it.isLoggedIn }
            .onEach {
                mutableUiState.update { state -> state.copy(loadedStatuses = emptySet()) }
                refreshList()
            }
            .launchIn(viewModelScope)

        // Observe repository flow for reactive updates
        val userListFlow = if (mediaType == MediaType.ANIME) {
            animeRepository.userAnimeList
        } else {
            mangaRepository.userMangaList
        }

        // Combine with titleLang so that changing the title-language preference
        // re-runs the local sort step (sortMediaList reads App.titleLanguage via
        // userPreferredTitle()). titleLang itself isn't used in the body — it only
        // acts as a re-emit trigger.
        // Status and sort re-run it too: the entries already loaded show right away, even when
        // the request that follows fails or changes nothing
        val statusAndSort = mutableUiState
            .map { it.listStatus to it.listSort }
            .distinctUntilChanged()
        combine(
            userListFlow,
            defaultPreferencesRepository.titleLang,
            statusAndSort,
        ) { fullList, _, (status, sort) ->
            processList(fullList, status, sort)
        }
            // Filtering and sorting large lists stays off the main thread
            .flowOn(Dispatchers.Default)
            .onEach { applyList(it) }
            .launchIn(viewModelScope)

        viewModelScope.launch(Dispatchers.IO) {
            mutableUiState
                .distinctUntilChanged { old, new ->
                    old.loadMore == new.loadMore
                            && old.listStatus == new.listStatus
                            && old.listSort == new.listSort
                }
                .filter { it.listStatus != null && it.listSort != null && it.loadMore }
                .collectLatest { uiState ->
                    mutableUiState.update { state ->
                        state.copy(
                            // Placeholders only once a further page is on its way
                            isLoadingMore = false,
                            isLoading = uiState.nextPage == null,
                            isError = false
                        )
                    }
                    
                    val finishRefresh = if (uiState.mediaType == MediaType.ANIME) {
                        animeRepository.startListRefresh(uiState.listStatus!!)
                    } else {
                        mangaRepository.startListRefresh(uiState.listStatus!!)
                    }
                    val loadedIds = mutableSetOf<Int>()
                    var isComplete = false
                    var nextPage: String? = null
                    do {
                        val result = if (uiState.mediaType == MediaType.ANIME) {
                            animeRepository.getUserAnimeList(
                                status = uiState.listStatus,
                                sort = uiState.listSort!!,
                                page = nextPage
                            )
                        } else {
                            mangaRepository.getUserMangaList(
                                status = uiState.listStatus,
                                sort = uiState.listSort!!,
                                page = nextPage
                            )
                        }

                        val data = result.data
                        if (data != null) {
                            data.forEach { loadedIds += it.node.id }
                            nextPage = result.paging?.next
                            isComplete = nextPage == null
                            if (!isComplete) {
                                mutableUiState.update { it.copy(isLoadingMore = true) }
                            }
                        } else {
                            // The status isn't marked as loaded: what's there may be incomplete.
                            // The screen shows the error only when it has no entries to show
                            appliedList.first { it == userListFlow.value }
                            withContext(Dispatchers.Main) {
                                mutableUiState.update { state ->
                                    state.copy(
                                        loadMore = false,
                                        isLoadingMore = false,
                                        isLoading = false,
                                        isError = true,
                                        message = ApiErrorMapper.mapApiError(
                                            result.message ?: result.error
                                        )
                                    )
                                }
                            }
                            break
                        }
                    } while (nextPage != null)

                    // After a failed page the missing entries may still be on the list
                    if (isComplete) {
                        finishRefresh(loadedIds)
                        // Entries must be on screen before the status counts as loaded, or the
                        // empty state flashes while they are still being processed
                        appliedList.first { it == userListFlow.value }
                        withContext(Dispatchers.Main) {
                            mutableUiState.update { state ->
                                state.copy(
                                    loadMore = false,
                                    nextPage = null,
                                    isLoadingMore = false,
                                    isLoading = false,
                                    isError = false,
                                    loadedStatuses = state.loadedStatuses + uiState.listStatus
                                )
                            }
                        }
                    }
                }
        }
    }
}
