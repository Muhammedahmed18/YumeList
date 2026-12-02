package com.axiel7.moelist.ui.season

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.axiel7.moelist.data.model.anime.AnimeSeasonal
import com.axiel7.moelist.data.model.anime.StartSeason
import com.axiel7.moelist.data.model.media.MediaFormat
import com.axiel7.moelist.data.model.media.MediaSort
import com.axiel7.moelist.ui.base.state.PagedUiState
import com.axiel7.moelist.utils.SeasonCalendar

@Stable
data class SeasonChartUiState(
    val season: StartSeason = SeasonCalendar.currentStartSeason,
    val sort: MediaSort = MediaSort.ANIME_NUM_USERS,
    val isNew: Boolean = true,
    val selectedFormat: MediaFormat? = null,
    val animes: SnapshotStateList<AnimeSeasonal> = mutableStateListOf(),
    val hideScore: Boolean = false,
    /** Quick-add ("+" on a poster) in progress or just finished, by anime id. */
    val quickAdd: Map<Int, QuickAddState> = emptyMap(),
    /** Result of the last quick-add, shown once as a snackbar (then cleared). */
    val quickAddResult: QuickAddResult? = null,
    override val nextPage: String? = null,
    override val loadMore: Boolean = true,
    override val isLoading: Boolean = true,
    override val message: String? = null
) : PagedUiState() {
    override fun setLoading(value: Boolean) = copy(isLoading = value)
    override fun setMessage(value: String?) = copy(message = value)

    val filteredAnimes: List<AnimeSeasonal>
        get() = if (selectedFormat == null) animes
        else animes.filter { it.node.mediaFormat == selectedFormat }

    val formatCounts: Map<MediaFormat?, Int>
        get() {
            val counts = mutableMapOf<MediaFormat?, Int>()
            counts[null] = animes.size
            animes.forEach {
                val format = it.node.mediaFormat
                counts[format] = (counts[format] ?: 0) + 1
            }
            return counts
        }

    companion object {
        private const val BASE_YEAR = 1917
        val years = ((SeasonCalendar.currentYear + 1) downTo BASE_YEAR).toList()
    }
}

/** State of the "+" button on a poster while adding it to Plan to Watch. */
enum class QuickAddState { ADDING, ADDED }

/** Outcome of a quick-add, for the snackbar. */
data class QuickAddResult(
    val animeId: Int,
    val success: Boolean,
    val errorMessage: String? = null,
)
