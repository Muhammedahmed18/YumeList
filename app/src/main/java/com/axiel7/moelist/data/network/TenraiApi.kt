package com.axiel7.moelist.data.network

import com.axiel7.moelist.data.model.anime.TenraiCharactersResponse
import com.axiel7.moelist.data.model.manga.TenraiMangaStatisticsResponse

/** Tenrai (unofficial MAL API). Calls go through a client without any MAL credentials. */
class TenraiApi(private val service: TenraiService) {

    suspend fun getAnimeCharacters(animeId: Int): TenraiCharactersResponse =
        service.getAnimeCharacters(animeId).bodyOrThrow()

    suspend fun getMangaStatistics(mangaId: Int): TenraiMangaStatisticsResponse =
        service.getMangaStatistics(mangaId).bodyOrThrow()
}
