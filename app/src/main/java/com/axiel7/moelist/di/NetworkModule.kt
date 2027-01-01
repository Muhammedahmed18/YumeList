package com.axiel7.moelist.di

import com.axiel7.moelist.data.network.Api
import com.axiel7.moelist.data.network.GitHubService
import com.axiel7.moelist.data.network.TenraiApi
import com.axiel7.moelist.data.network.TenraiService
import com.axiel7.moelist.data.network.MalAuthService
import com.axiel7.moelist.data.network.MalService
import com.axiel7.moelist.data.network.NewsService
import com.axiel7.moelist.data.network.TokenStore
import com.axiel7.moelist.data.network.createAuthOkHttpClient
import com.axiel7.moelist.data.network.createBaseOkHttpClient
import com.axiel7.moelist.data.network.createImageOkHttpClient
import com.axiel7.moelist.data.network.createTenraiOkHttpClient
import com.axiel7.moelist.data.network.createMalOkHttpClient
import com.axiel7.moelist.data.network.createRetrofit
import com.axiel7.moelist.utils.GITHUB_API_URL
import com.axiel7.moelist.utils.TENRAI_API_URL
import com.axiel7.moelist.utils.MAL_API_URL
import com.axiel7.moelist.utils.MAL_OAUTH2_URL
import com.axiel7.moelist.utils.MAL_SITE_URL
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

internal const val BASE_CLIENT = "base_client"
private const val AUTH_CLIENT = "auth_client"
private const val MAL_CLIENT = "mal_client"
private const val TENRAI_CLIENT = "tenrai_client"

/** Qualifier of the OkHttp client Coil loads images with (see App.newImageLoader). */
const val IMAGE_CLIENT = "image_client"

val networkModule = module {
    // OkHttp: one shared core, variants per use (see NetworkClient.kt)
    single(named(BASE_CLIENT)) { createBaseOkHttpClient(androidContext()) }
    single(named(AUTH_CLIENT)) { createAuthOkHttpClient(get(named(BASE_CLIENT))) }
    single(named(TENRAI_CLIENT)) { createTenraiOkHttpClient(get(named(BASE_CLIENT))) }
    single<OkHttpClient>(named(IMAGE_CLIENT)) { createImageOkHttpClient(get(named(BASE_CLIENT))) }
    single(named(MAL_CLIENT)) {
        createMalOkHttpClient(
            base = get(named(BASE_CLIENT)),
            tokenStore = get(),
            authService = get(),
        )
    }

    singleOf(::TokenStore)

    // Retrofit services
    single<MalAuthService> {
        createRetrofit(get(named(AUTH_CLIENT)), MAL_OAUTH2_URL).create(MalAuthService::class.java)
    }
    single<MalService> {
        createRetrofit(get(named(MAL_CLIENT)), MAL_API_URL).create(MalService::class.java)
    }
    single<TenraiService> {
        createRetrofit(get(named(TENRAI_CLIENT)), TENRAI_API_URL).create(TenraiService::class.java)
    }
    single<GitHubService> {
        // Tenrai's client suits it too: no MAL headers, and a short limit for a call that can wait
        createRetrofit(get(named(TENRAI_CLIENT)), GITHUB_API_URL).create(GitHubService::class.java)
    }
    single<NewsService> {
        // As above: a public feed, so no MAL headers
        createRetrofit(get(named(TENRAI_CLIENT)), MAL_SITE_URL).create(NewsService::class.java)
    }

    singleOf(::Api)
    singleOf(::TenraiApi)
}
