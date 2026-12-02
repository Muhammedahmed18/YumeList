package com.axiel7.moelist.data.network

import com.axiel7.moelist.BuildConfig
import com.axiel7.moelist.data.model.AccessToken
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import com.axiel7.moelist.data.repository.MalSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

internal const val HEADER_AUTHORIZATION = "Authorization"
internal const val HEADER_CLIENT_ID = "X-MAL-CLIENT-ID"

/**
 * Reads and saves the MAL tokens.
 *
 * The tokens live in DataStore, the single source of truth (login, logout and the refresh all
 * write there), so they're read fresh on every call: DataStore keeps the current values in
 * memory, so this is cheap. Interceptors and authenticators run on OkHttp's background threads,
 * which is why blocking here is fine.
 */
class TokenStore(private val preferences: DefaultPreferencesRepository) {

    val session: MalSession
        get() = runBlocking { preferences.session.first() }

    /** Saves a refresh result, unless [usedRefreshToken] is no longer the stored one. */
    fun saveRefreshed(usedRefreshToken: String, token: AccessToken): Boolean =
        runBlocking { preferences.saveRefreshedTokens(usedRefreshToken, token) }

    /** Ends the session, unless [rejectedRefreshToken] has already been replaced. */
    fun expireSession(rejectedRefreshToken: String) {
        runBlocking { preferences.expireSession(rejectedRefreshToken) }
    }
}

/** Marks a request with the login ([MalSession.id]) whose token it carries. */
private class SessionTag(val sessionId: String?)

/** Adds the client id to every MAL call, and the bearer token when the user is logged in. */
class MalHeaderInterceptor(private val tokenStore: TokenStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
            .header(HEADER_CLIENT_ID, BuildConfig.CLIENT_ID)
        if (chain.request().header(HEADER_AUTHORIZATION) == null) {
            val session = tokenStore.session
            session.accessToken?.let {
                builder.header(HEADER_AUTHORIZATION, "Bearer $it")
                builder.tag(SessionTag::class.java, SessionTag(session.id))
            }
        }
        return chain.proceed(builder.build())
    }
}

/**
 * On a 401 from MAL, refreshes the access token once and retries the request with the new one.
 *
 * - Several calls can fail at the same time; the lock makes the first one refresh and the others
 *   just retry with the token it saved.
 * - If MAL rejects the refresh token itself, the session is over: the user is signed out and
 *   asked to sign in again.
 * - Any other refresh failure (no connection, server error, unexpected answer) keeps the tokens:
 *   a network blip shouldn't log anyone out. Either way the 401 goes through untouched.
 * - A request is only retried within the login that sent it. After a logout or a new login it
 *   fails instead, and a refresh result that arrives too late is thrown away.
 *
 * This replaces the Ktor refresh, which used a client without JSON support and so never
 * actually refreshed.
 */
class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val authService: MalAuthService,
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Only retry once, and only requests that were sent with a token
        if (response.priorResponse != null) return null
        val failedToken = response.request.header(HEADER_AUTHORIZATION)
            ?.removePrefix("Bearer ")
            ?: return null
        val sentIn = response.request.tag(SessionTag::class.java) ?: return null

        synchronized(lock) {
            val session = tokenStore.session
            // Logged out or logged in again since: another account's token must not be used
            if (session.id != sentIn.sessionId) return null

            val current = session.accessToken
            if (current != null && current != failedToken) {
                // Another call already refreshed while this one waited
                return response.request.withToken(current)
            }

            val refreshToken = session.refreshToken ?: return null
            val refreshResponse = runBlocking {
                runCatching {
                    authService.refreshAccessToken(
                        clientId = BuildConfig.CLIENT_ID,
                        refreshToken = refreshToken,
                        grantType = "refresh_token",
                    )
                }.getOrNull()
            } ?: return null

            if (!refreshResponse.isSuccessful) {
                if (refreshResponse.toApiException().isRefreshTokenRejected()) {
                    tokenStore.expireSession(refreshToken)
                }
                return null
            }
            val newToken = refreshResponse.body() ?: return null
            val newAccessToken = newToken.accessToken ?: return null

            if (!tokenStore.saveRefreshed(refreshToken, newToken)) return null
            return response.request.withToken(newAccessToken)
        }
    }

    /**
     * Only answers that are clearly about the refresh token: `invalid_grant` (the OAuth standard),
     * or `invalid_request` naming the refresh token (used by some OAuth servers). Others, like a
     * bad client id, must not sign the user out.
     */
    private fun ApiException.isRefreshTokenRejected() =
        (code == 400 || code == 401) &&
            (error == "invalid_grant" ||
                (error == "invalid_request" && message.contains("refresh token", ignoreCase = true)))

    private fun Request.withToken(token: String) =
        newBuilder().header(HEADER_AUTHORIZATION, "Bearer $token").build()
}
