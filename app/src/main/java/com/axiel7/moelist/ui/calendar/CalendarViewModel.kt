package com.axiel7.moelist.ui.calendar

import androidx.lifecycle.viewModelScope
import com.axiel7.moelist.data.model.anime.AnimeRanking
import com.axiel7.moelist.data.model.anime.MyAnimeListStatus
import com.axiel7.moelist.data.model.media.BasicMyListStatus
import com.axiel7.moelist.data.repository.AnimeRepository
import com.axiel7.moelist.ui.base.viewmodel.BaseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CalendarViewModel(
    private val animeRepository: AnimeRepository
) : BaseViewModel<CalendarUiState>(), CalendarEvent {

    override val mutableUiState = MutableStateFlow(CalendarUiState(isLoading = true))
    private var loadJob: Job? = null

    override fun refresh() = load(forceRefresh = true)

    private fun load(forceRefresh: Boolean) {
        if (loadJob?.isActive == true) return
        setLoading(true)
        loadJob = viewModelScope.launch(Dispatchers.IO) {
            val result = animeRepository.getWeeklyAnime(forceRefresh)

            if (result.data != null) {
                val statuses = animeRepository.knownStatuses.first()
                val week = result.data.map { day -> day.withStatusesFrom(statuses) }
                mutableUiState.update {
                    it.copy(
                        mondayAnime = week[0],
                        tuesdayAnime = week[1],
                        wednesdayAnime = week[2],
                        thursdayAnime = week[3],
                        fridayAnime = week[4],
                        saturdayAnime = week[5],
                        sundayAnime = week[6]
                    )
                }
            } else {
                showMessage(result.message ?: result.error)
            }
            setLoading(false)
        }
    }

    /** The titles with what the app knows about their list status; unknown ones are kept as is. */
    private fun List<AnimeRanking>.withStatusesFrom(
        statuses: Map<Int, MyAnimeListStatus?>,
    ): List<AnimeRanking> = map { anime ->
        if (anime.node.id !in statuses) return@map anime
        val newStatus = statuses[anime.node.id]?.let { BasicMyListStatus(it.status, it.score) }
        if (anime.node.myListStatus == newStatus) anime
        else anime.copy(node = anime.node.copy(myListStatus = newStatus))
    }

    init {
        load(forceRefresh = false)

        // A status changed in the details shows here on coming back
        animeRepository.knownStatuses
            .onEach { statuses ->
                mutableUiState.update {
                    it.copy(
                        mondayAnime = it.mondayAnime.withStatusesFrom(statuses),
                        tuesdayAnime = it.tuesdayAnime.withStatusesFrom(statuses),
                        wednesdayAnime = it.wednesdayAnime.withStatusesFrom(statuses),
                        thursdayAnime = it.thursdayAnime.withStatusesFrom(statuses),
                        fridayAnime = it.fridayAnime.withStatusesFrom(statuses),
                        saturdayAnime = it.saturdayAnime.withStatusesFrom(statuses),
                        sundayAnime = it.sundayAnime.withStatusesFrom(statuses),
                    )
                }
            }
            .launchIn(viewModelScope)
    }
}
