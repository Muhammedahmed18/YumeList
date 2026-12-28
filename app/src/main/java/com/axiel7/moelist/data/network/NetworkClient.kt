package com.axiel7.moelist.data.network

import android.content.Context
import com.axiel7.moelist.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.Dispatcher
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/*
 * The app's HTTP stack: one OkHttp core shared by everything (one connection pool, one
 * dispatcher, one disk cache), with small per-use variants made with newBuilder():
 *
 * - base:  cache + timeouts.
 * - auth:  base with its own dispatcher, for the OAuth token endpoint (a refresh runs while
 *          the failed MAL call still holds a dispatcher slot, so it must not wait for one).
 * - MAL:   base + MAL headers (client id, bearer) + token refresh on 401 + debug logging.
 * - Tenrai: base + debug logging (no MAL headers, so no token is ever sent to Tenrai).
 * - image: base without the HTTP cache (Coil keeps its own disk cache for pictures).
 */

/** Same leniency as the old Ktor client: MAL and Tenrai change or omit fields now and then. */
val NetworkJson = Json {
    coerceInputValues = true
    isLenient = true
    ignoreUnknownKeys = true
}

private const val HTTP_CACHE_SIZE = 10L * 1024 * 1024 // 10 MB

/*
 * Limits for a whole call, on top of the per-step timeouts, so a slowly trickling answer can't
 * keep a screen loading forever. Not set on the base client: pictures have no such limit.
 */
/** MAL: room for a 1000-entry list page, and for a token refresh and retry on the way. */
private const val MAL_CALL_TIMEOUT_SECONDS = 60L
/** Generous: giving up on a token request MAL is still answering could lose the new tokens. */
private const val AUTH_CALL_TIMEOUT_SECONDS = 45L
/** Tenrai only adds extra data, so it isn't worth a long wait. */
private const val TENRAI_CALL_TIMEOUT_SECONDS = 20L

fun createBaseOkHttpClient(context: Context): OkHttpClient =
    OkHttpClient.Builder()
        .cache(Cache(context.cacheDir.resolve("http_cache"), HTTP_CACHE_SIZE))
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

fun createAuthOkHttpClient(base: OkHttpClient): OkHttpClient =
    base.newBuilder()
        .dispatcher(Dispatcher())
        .callTimeout(AUTH_CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

fun createMalOkHttpClient(
    base: OkHttpClient,
    tokenStore: TokenStore,
    authService: MalAuthService,
): OkHttpClient =
    base.newBuilder()
        .callTimeout(MAL_CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(MalHeaderInterceptor(tokenStore))
        .authenticator(TokenAuthenticator(tokenStore, authService))
        // No headers or bodies: they carry the account's data
        .addDebugLogging(HttpLoggingInterceptor.Level.BASIC)
        .build()

fun createTenraiOkHttpClient(base: OkHttpClient): OkHttpClient =
    base.newBuilder()
        .callTimeout(TENRAI_CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addDebugLogging(HttpLoggingInterceptor.Level.BODY)
        .build()

fun createImageOkHttpClient(base: OkHttpClient): OkHttpClient =
    base.newBuilder()
        .cache(null)
        .build()

/**
 * Request logging in debug builds only. Credentials are hidden, so keep them redacted if [level]
 * is ever raised to include headers.
 */
private fun OkHttpClient.Builder.addDebugLogging(
    level: HttpLoggingInterceptor.Level,
): OkHttpClient.Builder = apply {
    if (BuildConfig.DEBUG) {
        addInterceptor(
            HttpLoggingInterceptor().apply {
                this.level = level
                redactHeader(HEADER_AUTHORIZATION)
                redactHeader(HEADER_CLIENT_ID)
            }
        )
    }
}

fun createRetrofit(client: OkHttpClient, baseUrl: String): Retrofit =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(NetworkJson.asConverterFactory("application/json".toMediaType()))
        .build()
