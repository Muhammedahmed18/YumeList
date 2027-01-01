package com.axiel7.moelist.data.repository

import com.axiel7.moelist.data.model.Response
import com.axiel7.moelist.data.model.news.NewsStory
import com.axiel7.moelist.data.network.NetworkJson
import com.axiel7.moelist.data.network.NewsFeedParser
import com.axiel7.moelist.data.network.NewsService
import com.axiel7.moelist.data.network.bodyOrThrow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * MAL's latest news.
 *
 * @param cacheFile keeps the last list, for opening the screen at once and without a connection
 */
class NewsRepository(
    private val newsService: NewsService,
    private val cacheFile: File,
) {
    /** The last list that loaded, empty if there's none. */
    suspend fun getSavedNews(): List<NewsStory> = withContext(Dispatchers.IO) {
        runCatching {
            NetworkJson.decodeFromString<List<NewsStory>>(cacheFile.readText())
        }.getOrDefault(emptyList())
    }

    suspend fun getNews(): Response<List<NewsStory>> = withContext(Dispatchers.IO) {
        try {
            val stories = newsService.getNews().bodyOrThrow().use {
                NewsFeedParser.parse(it.byteStream())
            }
            // Never the real answer: keep the saved list
            if (stories.isEmpty()) throw IOException("Empty news feed")
            save(stories)
            Response(data = stories)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response(message = e.message)
        }
    }

    private fun save(stories: List<NewsStory>) {
        try {
            cacheFile.writeText(NetworkJson.encodeToString(stories))
        } catch (_: IOException) {
            // Only costs the saved copy
        }
    }
}
