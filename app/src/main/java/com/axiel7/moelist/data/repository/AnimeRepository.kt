package com.axiel7.moelist.data.repository

import androidx.annotation.IntRange
import com.axiel7.moelist.data.model.Response
import com.axiel7.moelist.data.model.anime.AnimeDetails
import com.axiel7.moelist.data.model.anime.AnimeList
import com.axiel7.moelist.data.model.anime.AnimeNode
import com.axiel7.moelist.data.model.anime.AnimeRanking
import com.axiel7.moelist.data.model.anime.AnimeSeasonal
import com.axiel7.moelist.data.model.anime.MyAnimeListStatus
import com.axiel7.moelist.data.model.anime.StartSeason
import com.axiel7.moelist.data.model.anime.UserAnimeList
import com.axiel7.moelist.data.model.media.Character
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaSort
import com.axiel7.moelist.data.model.media.MediaStatus
import com.axiel7.moelist.data.model.media.RankingType
import com.axiel7.moelist.data.network.Api
import com.axiel7.moelist.data.network.ApiException
import com.axiel7.moelist.data.network.TenraiApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

class AnimeRepository(
    private val api: Api,
    private val tenraiApi: TenraiApi,
    private val defaultPreferencesRepository: DefaultPreferencesRepository
) {

    private val _userAnimeList = MutableStateFlow<List<UserAnimeList>>(emptyList())
    val userAnimeList = _userAnimeList.asStateFlow()

    /** Entries deleted since the login, so screens can drop the status their data still has. */
    private val _removedIds = MutableStateFlow<Set<Int>>(emptySet())

    /**
     * What the app knows about list entries: the status of each loaded one, and null for each
     * deleted one. A title that's missing isn't necessarily off the list, as only some statuses
     * may be loaded: keep what MAL said about it.
     */
    val knownStatuses: Flow<Map<Int, MyAnimeListStatus?>> =
        combine(_userAnimeList, _removedIds) { list, removedIds ->
            removedIds.associateWith<Int, MyAnimeListStatus?> { null } +
                    list.associate { it.node.id to it.listStatus }
        }
            // Screens collect this on the main thread, and the list can be long
            .flowOn(Dispatchers.Default)

    private val listEntries = ListEntries(_userAnimeList, _removedIds) { it.node.id }

    /** Statuses whose every page has loaded, with the NSFW setting they were loaded under. */
    private val completeStatuses = ConcurrentHashMap<ListStatus, Int>()

    /** The whole list, for recommendations. */
    private val fullList = SharedRequest<Response<List<UserAnimeList>>>()

    /** The airing ranking, for Home and the calendar. */
    private val airingRanking = SharedRequest<Response<List<AnimeRanking>>>()

    /** When a saved entry of each status last couldn't be added to the loaded list. */
    private val missedAt = ConcurrentHashMap<ListStatus, Long>()

    /** Forgets the account's list (on logout). */
    fun clearUserList() {
        listEntries.clear()
        completeStatuses.clear()
        missedAt.clear()
        clearSharedRequests()
    }

    /** What was downloaded before a change to the list no longer matches it. */
    private fun clearSharedRequests() {
        fullList.clear()
        airingRanking.clear()
    }

    companion object {
        private const val FULL_LIST_PAGE_SIZE = 1000
        // Safety stop: 20,000 entries
        private const val FULL_LIST_MAX_PAGES = 20
        private const val FULL_LIST_FIELDS =
            "alternative_titles{en,ja},media_type,mean,list_status{status,score,updated_at}"
        private const val AIRING_LIMIT = 300
        private const val AIRING_FIELDS =
            "alternative_titles{en,ja},broadcast,mean,start_season,status,media_type,num_episodes," +
                    "my_list_status{status}"
        const val SEASONAL_FIELDS =
            "alternative_titles{en,ja},start_season,status,broadcast,num_episodes,media_type,mean,num_list_users" +
                    ",my_list_status{status}"
        private const val LIST_STATUS_FIELDS =
            "start_date,finish_date,num_times_rewatched,is_rewatching,rewatch_value,priority,tags,comments"
        /** Fields of each title inside a details response's `recommendations`. */
        const val RECOMMENDATION_NODE_FIELDS = "alternative_titles{en,ja},media_type,mean,nsfw"
        private const val ANIME_DETAILS_FIELDS =
            "id,title,main_picture,pictures,alternative_titles,start_date,end_date," +
                    "synopsis,mean,rank,popularity,num_list_users,num_scoring_users,media_type,status,genres," +
                    "my_list_status{$LIST_STATUS_FIELDS},num_episodes,start_season,broadcast,source," +
                    "average_episode_duration,studios,opening_themes,ending_themes," +
                    "related_anime{media_type,alternative_titles{en,ja}}," +
                    "related_manga{media_type,alternative_titles{en,ja}}," +
                    "recommendations{$RECOMMENDATION_NODE_FIELDS}," +
                    "background,statistics"
        private const val USER_ANIME_LIST_FIELDS =
            "alternative_titles{en,ja},list_status{$LIST_STATUS_FIELDS},num_episodes,media_type,status,broadcast,mean," +
                    "start_date"
        private const val SEARCH_FIELDS =
            "id,title,alternative_titles{en,ja},main_picture,mean,media_type,num_episodes,start_season," +
                    "my_list_status{status,score}"
        const val RANKING_FIELDS =
            "alternative_titles{en,ja},mean,media_type,num_episodes,num_list_users,my_list_status{status,score}"

        // https://myanimelist.net/forum/?topicid=2111811
        private const val CHARACTERS_FIELDS =
            "id,first_name,last_name,alternative_name,main_picture,role,voice_actors{first_name,last_name,main_picture}"
    }

    fun getStatusForAnime(id: Int): Flow<MyAnimeListStatus?> {
        return userAnimeList.map { list ->
            list.find { it.node.id == id }?.listStatus
        }.distinctUntilChanged()
    }

    suspend fun getSeasonalAnimes(
        sort: MediaSort,
        startSeason: StartSeason,
        limit: Int,
        fields: String?,
        page: String? = null,
    ): Response<List<AnimeSeasonal>> {
        return try {
            if (page == null) api.getSeasonalAnime(
                sort = sort,
                year = startSeason.year,
                season = startSeason.season.value,
                limit = limit,
                nsfw = defaultPreferencesRepository.nsfwInt(),
                fields = fields,
            )
            else api.getSeasonalAnime(page)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message)
        }
    }


    suspend fun getAnimeDetails(
        animeId: Int
    ): AnimeDetails? {
        return try {
            api.getAnimeDetails(animeId, ANIME_DETAILS_FIELDS)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Call before requesting the first page of [status]. The entries already held stay in the
     * list while the pages come in.
     *
     * @return run it with the ids of every page once they all loaded, to drop the entries that
     * are no longer in [status] on MAL
     */
    suspend fun startListRefresh(status: ListStatus): (loadedIds: Set<Int>) -> Unit {
        val mark = listEntries.mark()
        val nsfw = defaultPreferencesRepository.nsfwInt()
        // Only what was there before the request: entries added while it runs must stay
        val previousIds = _userAnimeList.value
            .filter { it.listStatus?.status == status }
            .map { it.node.id }
            .toSet()
        return { loadedIds ->
            val removedIds = previousIds - loadedIds
            listEntries.removeMissing(mark, removedIds) { it.listStatus?.status == status }
            // Not complete if an entry saved during the refresh couldn't be added
            if (listEntries.isCurrent(mark) && (missedAt[status] ?: 0L) <= mark.revision) {
                completeStatuses[status] = nsfw
            }
        }
    }

    /**
     * The user's entry for [animeId] with every field, or null when it isn't on their list.
     * Throws when MAL can't be asked, which must not be taken for "not on the list".
     */
    suspend fun fetchMyListStatus(animeId: Int): MyAnimeListStatus? =
        api.getAnimeDetails(animeId, "my_list_status{$LIST_STATUS_FIELDS}").myListStatus

    /** The user's whole list (every status, NSFW included), or the error. */
    suspend fun getFullUserList(forceRefresh: Boolean = false): Response<List<UserAnimeList>> =
        fullList.get(
            key = defaultPreferencesRepository.currentSessionId(),
            forceRefresh = forceRefresh,
            isSuccess = { it.data != null },
            request = ::requestFullUserList,
        )

    private suspend fun requestFullUserList(): Response<List<UserAnimeList>> {
        return try {
            val entries = mutableListOf<UserAnimeList>()
            var result = api.getUserAnimeList(
                status = null,
                sort = null,
                limit = FULL_LIST_PAGE_SIZE,
                nsfw = 1,
                fields = FULL_LIST_FIELDS,
            )
            var pages = 1
            while (true) {
                val data = result.data
                if (result.error != null || data == null) {
                    return Response(error = result.error, message = result.message)
                }
                entries += data
                val next = result.paging?.next
                if (next == null || pages >= FULL_LIST_MAX_PAGES) break
                result = api.getUserAnimeList(next)
                pages++
            }
            Response(data = entries)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message ?: e.javaClass.simpleName)
        }
    }

    suspend fun getUserAnimeList(
        status: ListStatus,
        sort: MediaSort,
        page: String? = null,
    ): Response<List<UserAnimeList>> {
        val mark = listEntries.mark()
        return try {
            val result = if (page == null) api.getUserAnimeList(
                status = status,
                sort = sort,
                limit = 1000,
                nsfw = defaultPreferencesRepository.nsfwInt(),
                fields = USER_ANIME_LIST_FIELDS
            )
            else api.getUserAnimeList(page)
            
            result.data?.let { listEntries.addPage(mark, it) }
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message)
        }
    }

    suspend fun updateAnimeEntry(
        animeId: Int,
        status: ListStatus? = null,
        @IntRange(0, 10) score: Int? = null,
        watchedEpisodes: Int? = null,
        startDate: String? = null,
        endDate: String? = null,
        isRewatching: Boolean? = null,
        numRewatches: Int? = null,
        @IntRange(0, 5) rewatchValue: Int? = null,
        @IntRange(0, 2) priority: Int? = null,
        tags: String? = null,
        comments: String? = null,
        // Receives the failure (no internet, expired session...) so callers can explain it
        onError: (Throwable) -> Unit = {},
    ): MyAnimeListStatus? {
        val sessionId = defaultPreferencesRepository.currentSessionId()
        val now = Instant.now().toString()
        // Optimistic update
        val change = listEntries.start(animeId) {
            it.copy(
                listStatus = it.listStatus?.copy(
                    status = status ?: it.listStatus.status,
                    score = score ?: it.listStatus.score,
                    progress = watchedEpisodes ?: it.listStatus.progress,
                    startDate = startDate.orSaved(it.listStatus.startDate),
                    finishDate = endDate.orSaved(it.listStatus.finishDate),
                    isRepeating = isRewatching ?: it.listStatus.isRepeating,
                    repeatCount = numRewatches ?: it.listStatus.repeatCount,
                    repeatValue = rewatchValue ?: it.listStatus.repeatValue,
                    priority = priority ?: it.listStatus.priority,
                    tags = tags?.split(",") ?: it.listStatus.tags,
                    comments = comments ?: it.listStatus.comments,
                    updatedAt = now
                )
            )
        }

        return try {
            if (!awaitTurn(change, sessionId)) return null
            val result = api.updateUserAnimeList(
                animeId,
                status,
                score,
                watchedEpisodes,
                startDate,
                endDate,
                isRewatching,
                numRewatches,
                rewatchValue,
                priority,
                tags,
                comments
            )
            
            clearSharedRequests()

            // An entry already held only needs the saved status. A new one also needs the
            // title's data, which takes another request
            val fullDetails = if (listEntries.holds(animeId)) null
            else try {
                api.getAnimeDetails(animeId, USER_ANIME_LIST_FIELDS)
            } catch (e: CancellationException) {
                // MAL has saved the change, so it stays
                change.saved { it?.copy(listStatus = result) }
                markIfMissing(animeId, result.status)
                throw e
            } catch (_: Exception) {
                null
            }

            change.saved { entry ->
                if (fullDetails == null) entry?.copy(listStatus = result)
                else UserAnimeList(
                    node = AnimeNode(
                        id = fullDetails.id,
                        title = fullDetails.title.orEmpty(),
                        mainPicture = fullDetails.mainPicture,
                        alternativeTitles = fullDetails.alternativeTitles,
                        numEpisodes = fullDetails.numEpisodes ?: 0,
                        mediaFormat = fullDetails.mediaFormat,
                        status = fullDetails.status,
                        broadcast = fullDetails.broadcast,
                        mean = fullDetails.mean ?: 0f
                    ),
                    listStatus = result
                )
            }
            markIfMissing(animeId, result.status)
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            change.close() // undone before the failure is reported
            onError(e)
            null
        } finally {
            // Undoes a change that wasn't confirmed, for example a cancelled one
            change.close()
        }
    }

    /** Waits until [change] can be sent. False if the account it was made on is gone by then. */
    private suspend fun awaitTurn(
        change: ListEntries<UserAnimeList>.Change,
        sessionId: String?,
    ): Boolean {
        change.awaitTurn()
        return change.isCurrent && defaultPreferencesRepository.currentSessionId() == sessionId
    }

    /** The saved entry isn't in the loaded list, so [status] has to be asked from MAL again. */
    private fun markIfMissing(animeId: Int, status: ListStatus) {
        if (listEntries.holds(animeId)) return
        missedAt[status] = listEntries.mark().revision
        completeStatuses.remove(status)
    }

    suspend fun deleteAnimeEntry(
        animeId: Int,
        // Receives the failure, so callers can explain it
        onError: (Throwable) -> Unit = {},
    ): Boolean {
        val sessionId = defaultPreferencesRepository.currentSessionId()
        // The entry stays on screen until MAL confirms
        val change = listEntries.start(animeId) { it }
        return try {
            if (!awaitTurn(change, sessionId)) return false
            try {
                api.deleteAnimeEntry(animeId)
            } catch (e: ApiException) {
                // MAL answers 404 when the entry isn't on the list: already removed
                if (e.code != 404) throw e
            }
            clearSharedRequests()
            change.deleted()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            onError(e)
            false
        } finally {
            change.close()
        }
    }

    suspend fun searchAnime(
        query: String,
        limit: Int,
        offset: Int? = null,
        page: String? = null,
    ): Response<List<AnimeList>> {
        return try {
            if (page == null) api.getAnimeList(
                query = query,
                limit = limit,
                offset = offset,
                nsfw = defaultPreferencesRepository.nsfwInt(),
                fields = SEARCH_FIELDS,
            )
            else api.getAnimeList(page)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message)
        }
    }


    suspend fun getAnimeRanking(
        rankingType: RankingType,
        limit: Int,
        fields: String?,
        page: String? = null
    ): Response<List<AnimeRanking>> {
        return try {
            if (page == null) api.getAnimeRanking(
                rankingType = rankingType.serialName,
                limit = limit,
                nsfw = defaultPreferencesRepository.nsfwInt(),
                fields = fields,
            )
            else api.getAnimeRanking(page)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message)
        }
    }

    /** The airing ranking with the user's status of each title. */
    suspend fun getAiringRanking(forceRefresh: Boolean = false): Response<List<AnimeRanking>> =
        airingRanking.get(
            key = defaultPreferencesRepository.currentSessionId() to
                    defaultPreferencesRepository.nsfwInt(),
            forceRefresh = forceRefresh,
            isSuccess = { it.data != null },
            request = {
                getAnimeRanking(
                    rankingType = RankingType.AIRING,
                    limit = AIRING_LIMIT,
                    fields = AIRING_FIELDS,
                )
            },
        )

    suspend fun getWeeklyAnime(
        forceRefresh: Boolean = false,
    ): Response<Array<MutableList<AnimeRanking>>> {
        val rankResponse = getAiringRanking(forceRefresh)
        return if (rankResponse.isSuccess) {
            val tempWeekArray = arrayOf<MutableList<AnimeRanking>>(
                mutableListOf(),//0: MONDAY
                mutableListOf(),//1: TUESDAY
                mutableListOf(),//2: WEDNESDAY
                mutableListOf(),//3: THURSDAY
                mutableListOf(),//4: FRIDAY
                mutableListOf(),//5: SATURDAY
                mutableListOf(),//6: SUNDAY
            )
            // Each show goes under the day it airs in the user's time zone. Sorting by the actual
            // airing moment also orders every day by local time.
            rankResponse.data
                ?.sortedBy { it.node.broadcast?.secondsUntilNextBroadcast() }
                ?.forEach { anime ->
                anime.node.broadcast?.localDayOfTheWeek()?.let { day ->
                    tempWeekArray[day.ordinal].add(anime)
                }
            }

            Response(data = tempWeekArray)
        } else {
            Response(
                message = rankResponse.message,
                error = rankResponse.error,
            )
        }
    }

    suspend fun getAnimeAiringStatus(
        animeId: Int
    ): AnimeDetails? {
        return try {
            api.getAnimeDetails(animeId, fields = "id,status,broadcast,start_date")
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getAnimeCharacters(
        animeId: Int,
        limit: Int?,
        offset: Int?,
        page: String? = null
    ): Response<List<Character>> {
        return try {
            if (page == null) api.getAnimeCharacters(
                animeId = animeId,
                limit = limit,
                offset = offset,
                fields = CHARACTERS_FIELDS,
            )
            else api.getAnimeCharacters(page)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message)
        }
    }

    /**
     * Voice actors by character id, which MAL's own API doesn't send. Empty when they can't be
     * loaded: the characters are still worth showing without them.
     */
    suspend fun getVoiceActors(animeId: Int): Map<Int, List<Character.VoiceActor>> {
        return try {
            tenraiApi.getAnimeCharacters(animeId).data.associate { item ->
                item.character.malId to item.voiceActors.map { it.toVoiceActor() }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyMap()
        }
    }

    // widget
    suspend fun getAiringAnimeOnList(): List<AnimeNode>? {
        return try {
            val result: Response<List<UserAnimeList>> = api.getUserAnimeList(
                status = ListStatus.WATCHING,
                sort = MediaSort.ANIME_START_DATE,
                limit = null,
                nsfw = defaultPreferencesRepository.nsfwInt(),
                fields = "status,broadcast,alternative_titles{en,ja}"
            )

            result.data?.map { it.node }
                ?.filter { it.broadcast != null && it.status == MediaStatus.AIRING }
                ?.sortedBy { it.broadcast!!.secondsUntilNextBroadcast() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getAnimeIdsOfUserList(
        status: ListStatus,
        prefetchedList: List<UserAnimeList> = emptyList(),
        page: String? = null
    ): Response<List<Int>> {
        return try {
            // A fully loaded status is already here
            if (page == null && completeStatuses[status] == defaultPreferencesRepository.nsfwInt()) {
                return Response(
                    data = _userAnimeList.value
                        .filter { it.listStatus?.status == status }
                        .map { it.node.id }
                )
            }
            val result = if (page == null) api.getUserAnimeList(
                status = status,
                sort = MediaSort.UPDATED,
                limit = 1000,
                nsfw = defaultPreferencesRepository.nsfwInt(),
                fields = "id",
            ) else api.getUserAnimeList(page)
            if (result.error != null) {
                return Response(error = result.error, message = result.message)
            }
            if (result.paging?.next != null) {
                getAnimeIdsOfUserList(
                    status = status,
                    prefetchedList = prefetchedList.plus(result.data.orEmpty()),
                    page = result.paging.next
                )
            } else return Response(
                data = prefetchedList.plus(result.data.orEmpty()).map { it.node.id }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message)
        }
    }
}
