package com.elgen.rakshak.di

import com.elgen.rakshak.data.api.ApiService
import com.elgen.rakshak.data.local.AdminSessionManager
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.models.RefreshTokenRequest
import dagger.Lazy
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val sessionManager: SessionManager,
    private val adminSessionManager: AdminSessionManager,
    private val apiService: Lazy<ApiService>,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalResponse = chain.proceed(chain.request())

        if (originalResponse.code != 401) return originalResponse

        val newToken = synchronized(this) {
            runBlocking {
                val currentCarpenterToken = sessionManager.authToken.firstOrNull()
                val currentAdminToken = adminSessionManager.authToken.firstOrNull()
                val requestToken = chain.request().header("Authorization")?.removePrefix("Bearer ")

                val isAdminRequest = requestToken != null &&
                    currentAdminToken != null &&
                    requestToken == currentAdminToken

                if (isAdminRequest) {
                    if (currentAdminToken != requestToken) {
                        currentAdminToken
                    } else {
                        val refreshToken = adminSessionManager.refreshToken.firstOrNull()
                            ?: return@runBlocking null
                        try {
                            val refreshResponse =
                                apiService.get().refreshToken(RefreshTokenRequest(refreshToken))
                            if (refreshResponse.isSuccessful && refreshResponse.body()?.success == true) {
                                val tokens = refreshResponse.body()!!.data!!.tokens
                                adminSessionManager.saveTokens(tokens.accessToken, tokens.refreshToken)
                                tokens.accessToken
                            } else {
                                adminSessionManager.clearSession()
                                null
                            }
                        } catch (e: Exception) {
                            null
                        }
                    }
                } else {
                    if (currentCarpenterToken != null && currentCarpenterToken != requestToken) {
                        currentCarpenterToken
                    } else {
                        val refreshToken = sessionManager.refreshToken.firstOrNull()
                            ?: return@runBlocking null
                        try {
                            val refreshResponse =
                                apiService.get().refreshToken(RefreshTokenRequest(refreshToken))
                            if (refreshResponse.isSuccessful && refreshResponse.body()?.success == true) {
                                val tokens = refreshResponse.body()!!.data!!.tokens
                                sessionManager.saveTokens(tokens.accessToken, tokens.refreshToken)
                                tokens.accessToken
                            } else {
                                sessionManager.clearSession()
                                null
                            }
                        } catch (e: Exception) {
                            null
                        }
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
}
