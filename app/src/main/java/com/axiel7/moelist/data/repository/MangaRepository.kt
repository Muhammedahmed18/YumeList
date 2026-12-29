package com.axiel7.moelist.data.repository

import androidx.annotation.IntRange
import com.axiel7.moelist.data.model.Response
import com.axiel7.moelist.data.model.manga.MangaDetails
import com.axiel7.moelist.data.model.manga.MangaList
import com.axiel7.moelist.data.model.manga.MangaNode
import com.axiel7.moelist.data.model.manga.MangaRanking
import com.axiel7.moelist.data.model.manga.MangaStatisticsData
import com.axiel7.moelist.data.model.manga.MyMangaListStatus
import com.axiel7.moelist.data.model.manga.UserMangaList
import com.axiel7.moelist.data.model.media.ListStatus
import com.axiel7.moelist.data.model.media.MediaSort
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

class MangaRepository(
    private val api: Api,
    private val tenraiApi: TenraiApi,
    private val defaultPreferencesRepository: DefaultPreferencesRepository
) {

    private val _userMangaList = MutableStateFlow<List<UserMangaList>>(emptyList())
    val userMangaList = _userMangaList.asStateFlow()

    /** Entries deleted since the login, so screens can drop the status their data still has. */
    private val _removedIds = MutableStateFlow<Set<Int>>(emptySet())

    /**
     * What the app knows about list entries: the status of each loaded one, and null for each
     * deleted one. A title that's missing isn't necessarily off the list, as only some statuses
     * may be loaded: keep what MAL said about it.
     */
    val knownStatuses: Flow<Map<Int, MyMangaListStatus?>> =
        combine(_userMangaList, _removedIds) { list, removedIds ->
            removedIds.associateWith<Int, MyMangaListStatus?> { null } +
                    list.associate { it.node.id to it.listStatus }
        }
            // Screens collect this on the main thread, and the list can be long
            .flowOn(Dispatchers.Default)

    private val listEntries = ListEntries(_userMangaList, _removedIds) { it.node.id }

    /** Statuses whose every page has loaded, with the NSFW setting they were loaded under. */
    private val completeStatuses = ConcurrentHashMap<ListStatus, Int>()

    /** The whole list, for recommendations and the profile statistics. */
    private val fullList = SharedRequest<Response<List<UserMangaList>>>()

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
    }

    companion object {
        private const val FULL_LIST_PAGE_SIZE = 1000
        // Safety stop: 20,000 entries
        private const val FULL_LIST_MAX_PAGES = 20
        private const val FULL_LIST_FIELDS =
            "alternative_titles{en,ja},media_type,mean,list_status{status,score,updated_at," +
                    "num_chapters_read,num_volumes_read,num_times_reread}"
        private const val LIST_STATUS_FIELDS =
            "start_date,finish_date,num_times_reread,is_rereading,reread_value,priority,tags,comments"
        private const val MANGA_DETAILS_FIELDS =
            "id,title,main_picture,pictures,alternative_titles,start_date,end_date," +
                    "synopsis,mean,rank,popularity,num_list_users,num_scoring_users,media_type,status,genres," +
                    "my_list_status{$LIST_STATUS_FIELDS},num_chapters,num_volumes,source,authors{first_name,last_name}," +
                    "serialization,related_anime{media_type,alternative_titles{en,ja}}," +
                    "related_manga{media_type,alternative_titles{en,ja}}," +
                    "recommendations{${AnimeRepository.RECOMMENDATION_NODE_FIELDS}}," +
                    "background,statistics{status}"
        private const val USER_MANGA_LIST_FIELDS =
            "alternative_titles{en,ja},list_status{$LIST_STATUS_FIELDS},num_chapters,num_volumes,media_type,status," +
                    "start_date"
        private const val SEARCH_FIELDS =
            "id,title,alternative_titles{en,ja},main_picture,mean,media_type,num_chapters,start_date," +
                    "my_list_status{status,score}"
        private const val RANKING_FIELDS =
            "alternative_titles{en,ja},mean,media_type,num_chapters,num_list_users,my_list_status{status,score}"
    }

    fun getStatusForManga(id: Int): Flow<MyMangaListStatus?> {
        return userMangaList.map { list ->
            list.find { it.node.id == id }?.listStatus
        }.distinctUntilChanged()
    }

    suspend fun getMangaDetails(
        mangaId: Int
    ): MangaDetails? {
        return try {
            api.getMangaDetails(mangaId, MANGA_DETAILS_FIELDS)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getMangaStatistics(
        mangaId: Int
    ): MangaStatisticsData? {
        return try {
            tenraiApi.getMangaStatistics(mangaId).data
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
        val previousIds = _userMangaList.value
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

    /** The user's whole list (every status, NSFW included), or the error. */
    suspend fun getFullUserList(forceRefresh: Boolean = false): Response<List<UserMangaList>> =
        fullList.get(
            key = defaultPreferencesRepository.currentSessionId(),
            forceRefresh = forceRefresh,
            isSuccess = { it.data != null },
            request = ::requestFullUserList,
        )

    private suspend fun requestFullUserList(): Response<List<UserMangaList>> {
        return try {
            val entries = mutableListOf<UserMangaList>()
            var result = api.getUserMangaList(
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
                result = api.getUserMangaList(next)
                pages++
            }
            Response(data = entries)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message ?: e.javaClass.simpleName)
        }
    }

    suspend fun getUserMangaList(
        status: ListStatus,
        sort: MediaSort,
        page: String? = null
    ): Response<List<UserMangaList>> {
        val mark = listEntries.mark()
        return try {
            val result = if (page == null) api.getUserMangaList(
                status = status,
                sort = sort,
                limit = 1000,
                nsfw = defaultPreferencesRepository.nsfwInt(),
                fields = USER_MANGA_LIST_FIELDS,
            )
            else api.getUserMangaList(page)

            result.data?.let { listEntries.addPage(mark, it) }
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message)
        }
    }

    suspend fun updateMangaEntry(
        mangaId: Int,
        status: ListStatus? = null,
        @IntRange(0, 10) score: Int? = null,
        chaptersRead: Int? = null,
        volumesRead: Int? = null,
        startDate: String? = null,
        endDate: String? = null,
        isRereading: Boolean? = null,
        numRereads: Int? = null,
        @IntRange(0, 5) rereadValue: Int? = null,
        @IntRange(0, 2) priority: Int? = null,
        tags: String? = null,
        comments: String? = null,
        // Receives the failure (no internet, expired session...) so callers can explain it
        onError: (Throwable) -> Unit = {},
    ): MyMangaListStatus? {
        val sessionId = defaultPreferencesRepository.currentSessionId()
        val now = Instant.now().toString()
        // Optimistic update
        val change = listEntries.start(mangaId) {
            it.copy(
                listStatus = it.listStatus?.copy(
                    status = status ?: it.listStatus.status,
                    score = score ?: it.listStatus.score,
                    progress = chaptersRead ?: it.listStatus.progress,
                    numVolumesRead = volumesRead ?: it.listStatus.numVolumesRead,
                    startDate = startDate.orSaved(it.listStatus.startDate),
                    finishDate = endDate.orSaved(it.listStatus.finishDate),
                    isRepeating = isRereading ?: it.listStatus.isRepeating,
                    repeatCount = numRereads ?: it.listStatus.repeatCount,
                    repeatValue = rereadValue ?: it.listStatus.repeatValue,
                    priority = priority ?: it.listStatus.priority,
                    tags = tags?.split(",") ?: it.listStatus.tags,
                    comments = comments ?: it.listStatus.comments,
                    updatedAt = now
                )
            )
        }

        return try {
            if (!awaitTurn(change, sessionId)) return null
            val result = api.updateUserMangaList(
                mangaId,
                status,
                score,
                chaptersRead,
                volumesRead,
                startDate,
                endDate,
                isRereading,
                numRereads,
                rereadValue,
                priority,
                tags,
                comments
            )
            
            clearSharedRequests()

            // An entry already held only needs the saved status. A new one also needs the
            // title's data, which takes another request
            val fullDetails = if (listEntries.holds(mangaId)) null
            else try {
                api.getMangaDetails(mangaId, USER_MANGA_LIST_FIELDS)
            } catch (e: CancellationException) {
                // MAL has saved the change, so it stays
                change.saved { it?.copy(listStatus = result) }
                markIfMissing(mangaId, result.status)
                throw e
            } catch (_: Exception) {
                null
            }

            change.saved { entry ->
                if (fullDetails == null) entry?.copy(listStatus = result)
                else UserMangaList(
                    node = MangaNode(
                        id = fullDetails.id,
                        title = fullDetails.title.orEmpty(),
                        mainPicture = fullDetails.mainPicture,
                        alternativeTitles = fullDetails.alternativeTitles,
                        numVolumes = fullDetails.numVolumes ?: 0,
                        numChapters = fullDetails.numChapters ?: 0,
                        mediaFormat = fullDetails.mediaFormat,
                        status = fullDetails.status,
                        mean = fullDetails.mean ?: 0f
                    ),
                    listStatus = result
                )
            }
            markIfMissing(mangaId, result.status)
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
        change: ListEntries<UserMangaList>.Change,
        sessionId: String?,
    ): Boolean {
        change.awaitTurn()
        return change.isCurrent && defaultPreferencesRepository.currentSessionId() == sessionId
    }

    /** The saved entry isn't in the loaded list, so [status] has to be asked from MAL again. */
    private fun markIfMissing(mangaId: Int, status: ListStatus) {
        if (listEntries.holds(mangaId)) return
        missedAt[status] = listEntries.mark().revision
        completeStatuses.remove(status)
    }

    suspend fun deleteMangaEntry(
        mangaId: Int,
        // Receives the failure, so callers can explain it
        onError: (Throwable) -> Unit = {},
    ): Boolean {
        val sessionId = defaultPreferencesRepository.currentSessionId()
        // The entry stays on screen until MAL confirms
        val change = listEntries.start(mangaId) { it }
        return try {
            if (!awaitTurn(change, sessionId)) return false
            try {
                api.deleteMangaEntry(mangaId)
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

    suspend fun searchManga(
        query: String,
        limit: Int,
        offset: Int? = null,
        page: String? = null
    ): Response<List<MangaList>> {
        return try {
            if (page == null) api.getMangaList(
                query = query,
                limit = limit,
                offset = offset,
                nsfw = defaultPreferencesRepository.nsfwInt(),
                fields = SEARCH_FIELDS,
            )
            else api.getMangaList(page)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message)
        }
    }

    suspend fun getMangaRanking(
        rankingType: RankingType,
        limit: Int,
        page: String? = null
    ): Response<List<MangaRanking>> {
        return try {
            if (page == null) api.getMangaRanking(
                rankingType = rankingType.serialName,
                limit = limit,
                nsfw = defaultPreferencesRepository.nsfwInt(),
                fields = RANKING_FIELDS,
            )
            else api.getMangaRanking(page)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message)
        }
    }

    suspend fun getMangaIdsOfUserList(
        status: ListStatus,
        prefetchedList: List<UserMangaList> = emptyList(),
        page: String? = null
    ): Response<List<Int>> {
        return try {
            // A fully loaded status is already here
            if (page == null && completeStatuses[status] == defaultPreferencesRepository.nsfwInt()) {
                return Response(
                    data = _userMangaList.value
                        .filter { it.listStatus?.status == status }
                        .map { it.node.id }
                )
            }
            val result = if (page == null) api.getUserMangaList(
                status = status,
                sort = MediaSort.UPDATED,
                limit = 1000,
                nsfw = defaultPreferencesRepository.nsfwInt(),
                fields = "id",
            ) else api.getUserMangaList(page)
            if (result.error != null) {
                return Response(error = result.error, message = result.message)
            }
            if (result.paging?.next != null) {
                getMangaIdsOfUserList(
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
