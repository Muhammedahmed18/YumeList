package com.axiel7.moelist.data.network

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.Response as HttpResponse

/**
 * MAL's public news feed (RSS): the latest 20 stories. It isn't part of MAL's API, so it uses a
 * client without the client id or token.
 */
interface NewsService {

    @GET("rss/news.xml")
    suspend fun getNews(): HttpResponse<ResponseBody>
}
