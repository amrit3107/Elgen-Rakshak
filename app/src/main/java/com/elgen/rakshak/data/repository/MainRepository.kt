package com.elgen.rakshak.data.repository

import com.elgen.rakshak.data.api.ApiService
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.models.*
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MainRepository @Inject constructor(
    private val apiService: ApiService,
    private val sessionManager: SessionManager,
) {
    private suspend fun token() = sessionManager.authToken.firstOrNull()?.let { "Bearer $it" }

    suspend fun getProfile(): Result<CarpenterProfile> = safeCall {
        apiService.getProfile(token()!!)
    }

    suspend fun updateProfile(request: RegisterCarpenterRequest): Result<CarpenterProfile> = safeCall {
        apiService.updateProfile(token()!!, request)
    }

    suspend fun getHomeStats(): Result<HomeStats> = safeCall {
        apiService.getHomeStats(token()!!)
    }

    suspend fun getBanners(): Result<List<Banner>> = safeCall {
        apiService.getBanners(token()!!)
    }

    suspend fun scanQr(qrCode: String, lat: Double?, lng: Double?): Result<QrScanResponse> = safeCall {
        apiService.scanQr(token()!!, QrScanRequest(qrCode, lat, lng))
    }

    suspend fun getScanHistory(from: String? = null, to: String? = null): Result<PaginatedResponse<ScanRecord>> = safeCall {
        apiService.getScanHistory(token()!!, from, to)
    }

    suspend fun getWallet(from: String? = null, to: String? = null): Result<WalletSummary> = safeCall {
        apiService.getWallet(token()!!, from, to)
    }

    suspend fun raiseReimbursement(points: Int): Result<Reimbursement> = safeCall {
        apiService.raiseReimbursement(token()!!, ReimbursementRequest(points))
    }

    suspend fun getReimbursements(from: String? = null, to: String? = null): Result<List<Reimbursement>> = safeCall {
        apiService.getReimbursements(token()!!, from, to)
    }
}

private suspend fun <T> safeCall(block: suspend () -> retrofit2.Response<ApiResponse<T>>): Result<T> {
    return try {
        val response = block()
        if (response.isSuccessful && response.body()?.success == true) {
            Result.Success(response.body()!!.data!!)
        } else {
            Result.Error(response.body()?.error ?: "Something went wrong", response.code())
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Network error")
    }
}
