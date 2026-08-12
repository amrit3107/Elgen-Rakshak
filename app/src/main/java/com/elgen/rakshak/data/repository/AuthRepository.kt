package com.elgen.rakshak.data.repository

import com.elgen.rakshak.data.api.ApiService
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.models.*
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int? = null) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val sessionManager: SessionManager,
) {
    suspend fun sendOtp(mobile: String): Result<SendOtpResponse> {
        return try {
            val response = apiService.sendOtp(SendOtpRequest(mobile))
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                body.data?.let { Result.Success(it) } ?: Result.Error("Failed to send OTP")
            } else {
                Result.Error(body?.error?.message ?: "Failed to send OTP")
            }
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun verifyOtp(mobile: String, otp: String): Result<VerifyOtpResponse> {
        return try {
            val response = apiService.verifyOtp(VerifyOtpRequest(mobile, otp))
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                val data = body.data ?: return Result.Error("OTP verification failed")
                if (data.registrationRequired) {
                    val otpToken = data.otpToken ?: return Result.Error("No OTP token received")
                    sessionManager.saveTemporaryToken(otpToken)
                } else {
                    val carpenter = data.carpenter ?: return Result.Error("Missing user data")
                    val tokens = data.tokens ?: return Result.Error("Missing tokens")
                    sessionManager.saveSession(
                        accessToken = tokens.accessToken,
                        refreshToken = tokens.refreshToken,
                        userId = carpenter.id,
                        mobile = carpenter.mobile,
                        name = carpenter.fullName,
                        status = carpenter.status?.name ?: "ACTIVE",
                    )
                }
                Result.Success(data)
            } else {
                Result.Error(body?.error?.message ?: "OTP verification failed")
            }
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun registerCarpenter(request: RegisterCarpenterRequest): Result<RegisterResponse> {
        return try {
            val token = sessionManager.authToken.firstOrNull() ?: return Result.Error("Not authenticated")
            val response = apiService.registerCarpenter("Bearer $token", request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                val data = body.data ?: return Result.Error("Registration failed")
                val tokens = data.tokens ?: return Result.Error("Missing tokens")
                val carpenter = data.carpenter ?: return Result.Error("Missing carpenter data")
                sessionManager.saveSession(
                    accessToken = tokens.accessToken,
                    refreshToken = tokens.refreshToken,
                    userId = carpenter.id,
                    mobile = carpenter.mobile,
                    name = carpenter.fullName,
                    status = carpenter.status?.name ?: "PENDING_BANK",
                )
                Result.Success(data)
            } else {
                Result.Error(body?.error?.message ?: "Registration failed")
            }
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun submitBankAccount(request: BankAccountRequest): Result<BankAccount> {
        return try {
            val token = sessionManager.authToken.firstOrNull() ?: return Result.Error("Not authenticated")
            val response = apiService.submitBankAccount("Bearer $token", request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                sessionManager.updateStatus("PENDING_APPROVAL")
                body.data?.let { Result.Success(it) } ?: Result.Error("Failed to submit bank account")
            } else {
                Result.Error(body?.error?.message ?: "Failed to submit bank account")
            }
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun refreshTokens(): Result<Unit> {
        return try {
            val token = sessionManager.refreshToken.firstOrNull() ?: return Result.Error("No refresh token")
            val response = apiService.refreshToken(RefreshTokenRequest(token))
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                val tokens = body.data ?: return Result.Error("Token refresh failed")
                sessionManager.saveTokens(tokens.accessToken, tokens.refreshToken)
                Result.Success(Unit)
            } else {
                Result.Error(body?.error?.message ?: "Token refresh failed")
            }
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }
}