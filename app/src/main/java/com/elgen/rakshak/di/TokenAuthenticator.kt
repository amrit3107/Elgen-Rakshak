package com.elgen.rakshak.di

import com.elgen.rakshak.data.api.ApiService
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.models.RefreshTokenRequest
import com.elgen.rakshak.data.models.TokenResponse
import dagger.Lazy
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val sessionManager: SessionManager,
    private val apiService: Lazy<ApiService>,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalResponse = chain.proceed(chain.request())

        if (originalResponse.code != 401) return originalResponse

        // auth/refresh runs on this same OkHttpClient, so a 401 from the refresh call itself
        // would otherwise re-enter this interceptor recursively. Its retries are already owned
        // by the loop below (MAX_REFRESH_ATTEMPTS) — don't let it loop back into itself.
        if (chain.request().url.encodedPath.endsWith("auth/refresh")) return originalResponse

        val requestToken = chain.request().header("Authorization")?.removePrefix("Bearer ")

        val newToken = synchronized(this) {
            runBlocking {
                val currentToken = sessionManager.authToken.firstOrNull()
                if (currentToken != null && currentToken != requestToken) {
                    // Another thread already refreshed — reuse the new token.
                    currentToken
                } else {
                    val refreshToken = sessionManager.refreshToken.firstOrNull()
                        ?: return@runBlocking null

                    var tokens: TokenResponse? = null
                    for (attempt in 1..MAX_REFRESH_ATTEMPTS) {
                        tokens = try {
                            val refreshResponse =
                                apiService.get().refreshToken(RefreshTokenRequest(refreshToken))
                            if (refreshResponse.isSuccessful && refreshResponse.body()?.success == true) {
                                refreshResponse.body()?.data
                            } else null
                        } catch (e: Exception) {
                            null
                        }
                        if (tokens != null) break
                        if (attempt < MAX_REFRESH_ATTEMPTS) delay(RETRY_BACKOFF_MS)
                    }

                    if (tokens != null) {
                        sessionManager.saveTokens(tokens.accessToken, tokens.refreshToken)
                        tokens.accessToken
                    } else {
                        sessionManager.clearSession()
                        sessionManager.triggerLogout()
                        null
                    }
                }
            }
        }

        if (newToken == null) return originalResponse

        originalResponse.close()

        return chain.proceed(
            chain.request().newBuilder()
                .header("Authorization", "Bearer $newToken")
                .build()
        )
    }

    companion object {
        private const val MAX_REFRESH_ATTEMPTS = 3
        private const val RETRY_BACKOFF_MS = 1000L
    }
}
