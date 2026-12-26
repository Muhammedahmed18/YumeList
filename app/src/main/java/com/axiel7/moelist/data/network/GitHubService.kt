package com.axiel7.moelist.data.network

import com.axiel7.moelist.data.model.GitHubRelease
import retrofit2.http.GET
import retrofit2.Response as HttpResponse

/**
 * https://api.github.com/ (public, no token). Without a token GitHub allows 60 calls an hour per
 * network, so don't call it on every launch (see UpdateRepository).
 */
interface GitHubService {

    /** The newest release that is neither a draft nor a pre-release. */
    @GET("repos/Muhammedahmed18/YumeList/releases/latest")
    suspend fun getLatestRelease(): HttpResponse<GitHubRelease>
}
