package com.elgen.rakshak.data.repository

import com.elgen.rakshak.data.api.ApiService
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.models.*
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
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data!!
                sessionManager.saveOtpSessionId(data.sessionId)
                Result.Success(data)
            } else {
                Result.Error(response.body()?.error ?: "Failed to send OTP")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun verifyOtp(mobile: String, otp: String): Result<VerifyOtpResponse> {
        return try {
            val sessionId = sessionManager.getOtpSessionId() ?: ""
            val response = apiService.verifyOtp(VerifyOtpRequest(mobile, otp, sessionId))
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data!!
                val carpenter = data.carpenter
                if (carpenter != null) {
                    sessionManager.saveSession(
                        token = data.token,
                        userId = carpenter.id,
                        mobile = carpenter.mobile,
                        name = carpenter.fullName,
                        status = carpenter.status.name,
                    )
                }
                Result.Success(data)
            } else {
                Result.Error(response.body()?.error ?: "OTP verification failed")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun registerCarpenter(request: RegisterCarpenterRequest): Result<CarpenterProfile> {
        return try {
            val token = sessionManager.authToken.firstOrNull() ?: return Result.Error("Not authenticated")
            val response = apiService.registerCarpenter("Bearer $token", request)
            if (response.isSuccessful && response.body()?.success == true) {
                val profile = response.body()!!.data!!
                sessionManager.saveSession(
                    token = token,
                    userId = profile.id,
                    mobile = profile.mobile,
                    name = profile.fullName,
                    status = profile.status.name,
                )
                Result.Success(profile)
            } else {
                Result.Error(response.body()?.error ?: "Registration failed")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun submitBankAccount(request: BankAccountRequest): Result<BankAccount> {
        return try {
            val token = sessionManager.authToken.firstOrNull() ?: return Result.Error("Not authenticated")
            val response = apiService.submitBankAccount("Bearer $token", request)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.error ?: "Failed to submit bank account")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }
}
