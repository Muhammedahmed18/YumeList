package com.axiel7.moelist.data.repository

import com.axiel7.moelist.BuildConfig
import com.axiel7.moelist.data.network.Api
import com.axiel7.moelist.utils.MAL_OAUTH2_URL
import com.axiel7.moelist.utils.MOELIST_PAGELINK
import com.axiel7.moelist.utils.PkceGenerator
import kotlinx.coroutines.CancellationException
import java.io.IOException

enum class LoginResult {
    SUCCESS,
    /** The user didn't allow access. */
    CANCELLED,
    NETWORK_ERROR,
    FAILED,
    /** No login was waiting for this callback, e.g. it was already handled. */
    IGNORED,
}

/** A login waiting for MAL's redirect: its PKCE verifier and the `state` it was opened with. */
class LoginAttempt(
    val codeVerifier: String,
    val state: String,
)

class LoginRepository(
    private val api: Api,
    private val defaultPreferencesRepository: DefaultPreferencesRepository
) {

    companion object {
        private const val GRANT_TYPE = "authorization_code"
        private const val ERROR_ACCESS_DENIED = "access_denied"
        private const val CODE_VERIFIER_LENGTH = 128
        private const val STATE_LENGTH = 32
    }

    suspend fun generateLoginUrl(): String {
        val attempt = LoginAttempt(
            codeVerifier = PkceGenerator.generateVerifier(CODE_VERIFIER_LENGTH),
            state = PkceGenerator.generateVerifier(STATE_LENGTH),
        )
        defaultPreferencesRepository.saveLoginAttempt(attempt)
        return "${MAL_OAUTH2_URL}authorize?response_type=code&client_id=${BuildConfig.CLIENT_ID}&code_challenge=${attempt.codeVerifier}&code_challenge_method=plain&state=${attempt.state}&redirect_uri=${MOELIST_PAGELINK}"
    }

    /**
     * Finishes the login MAL redirected back from. A login attempt is used up by the first answer
     * carrying its `state`, so a callback delivered again does nothing.
     *
     * @param code the authorization code, when the user allowed access
     * @param state the `state` sent back with the redirect
     * @param error the OAuth error code, when there's no [code]
     */
    suspend fun completeLogin(code: String?, state: String?, error: String?): LoginResult {
        val attempt = defaultPreferencesRepository.getLoginAttempt()
            ?: return LoginResult.IGNORED

        // Any app can open the callback link, so only our own state may use up the attempt. An
        // error without a state is still reported, but the attempt keeps waiting
        if (state != attempt.state) {
            return if (state == null && error == ERROR_ACCESS_DENIED) LoginResult.CANCELLED
            else LoginResult.FAILED
        }

        if (!defaultPreferencesRepository.consumeLoginAttempt(attempt)) {
            return LoginResult.IGNORED
        }
        if (error == ERROR_ACCESS_DENIED) return LoginResult.CANCELLED
        if (error != null || code == null) return LoginResult.FAILED

        return try {
            val token = api.getAccessToken(
                clientId = BuildConfig.CLIENT_ID,
                code = code,
                codeVerifier = attempt.codeVerifier,
                grantType = GRANT_TYPE,
                redirectUri = MOELIST_PAGELINK
            )
            if (token.accessToken == null) LoginResult.FAILED
            else {
                defaultPreferencesRepository.saveTokens(token)
                LoginResult.SUCCESS
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            LoginResult.NETWORK_ERROR
        } catch (_: Exception) {
            LoginResult.FAILED
        }
    }

    suspend fun logOut() {
        defaultPreferencesRepository.clearUserData()
    }
}