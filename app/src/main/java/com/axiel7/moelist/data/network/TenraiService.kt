package com.axiel7.moelist.data.network

import com.axiel7.moelist.data.model.anime.TenraiCharactersResponse
import com.axiel7.moelist.data.model.manga.TenraiMangaStatisticsResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.Response as HttpResponse

/**
 * https://api.tenrai.org/v1/ (unofficial, public, in the format of Jikan v4). Uses a client without the MAL client id or
 * token, so nothing of the user's leaks to a third party.
 */
interface TenraiService {

    @GET("anime/{id}/characters")
    suspend fun getAnimeCharacters(@Path("id") animeId: Int): HttpResponse<TenraiCharactersResponse>

    @GET("manga/{id}/statistics")
    suspend fun getMangaStatistics(@Path("id") mangaId: Int): HttpResponse<TenraiMangaStatisticsResponse>
}
