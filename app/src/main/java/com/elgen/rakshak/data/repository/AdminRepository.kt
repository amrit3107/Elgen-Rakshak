package com.elgen.rakshak.data.repository

import com.elgen.rakshak.data.api.ApiService
import com.elgen.rakshak.data.local.AdminSessionManager
import com.elgen.rakshak.data.models.*
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminRepository @Inject constructor(
    private val apiService: ApiService,
    private val sessionManager: AdminSessionManager,
) {
    private suspend fun token() = sessionManager.authToken.firstOrNull()?.let { "Bearer $it" }

    suspend fun login(email: String, password: String): Result<AdminLoginResponse> {
        return try {
            val response = apiService.adminLogin(AdminLoginRequest(email, password))
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data!!
                sessionManager.saveSession(
                    accessToken = data.tokens.accessToken,
                    refreshToken = data.tokens.refreshToken,
                    adminId = data.admin.id,
                    name = data.admin.name,
                    email = data.admin.email,
                    roles = data.admin.roles,
                )
                Result.Success(data)
            } else {
                Result.Error(response.body()?.error?.message ?: "Login failed")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun getDashboard(): Result<AdminDashboard> = safeAdminCall {
        apiService.getAdminDashboard(token()!!)
    }

    suspend fun getProfile(): Result<AdminProfile> = safeAdminCall {
        apiService.getAdminProfile(token()!!)
    }

    suspend fun getChangeRequests(
        status: String? = null,
        type: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): Result<PaginatedResponse<AdminChangeRequest>> = safeAdminCall {
        apiService.getChangeRequests(token()!!, page, limit, status, type)
    }

    suspend fun actionChangeRequest(
        id: String,
        action: String,
        note: String? = null,
    ): Result<AdminChangeRequest> = safeAdminCall {
        apiService.actionChangeRequest(token()!!, id, ChangeRequestActionRequest(action, note))
    }

    suspend fun getReimbursements(
        status: String? = null,
        fromDate: String? = null,
        toDate: String? = null,
        search: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): Result<PaginatedResponse<AdminReimbursementItem>> = safeAdminCall {
        apiService.getAdminReimbursements(token()!!, page, limit, status, fromDate, toDate, search)
    }

    suspend fun actionReimbursement(
        id: String,
        action: String,
        transactionId: String? = null,
        rejectionNote: String? = null,
    ): Result<AdminReimbursementItem> = safeAdminCall {
        apiService.actionAdminReimbursement(
            token()!!,
            id,
            AdminReimbursementActionRequest(action, transactionId, rejectionNote),
        )
    }
}

private suspend fun <T> safeAdminCall(block: suspend () -> retrofit2.Response<ApiResponse<T>>): Result<T> {
    return try {
        val response = block()
        if (response.isSuccessful && response.body()?.success == true) {
            Result.Success(response.body()!!.data!!)
        } else {
            Result.Error(response.body()?.error?.message ?: "Something went wrong", response.code())
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error")
    }
}
