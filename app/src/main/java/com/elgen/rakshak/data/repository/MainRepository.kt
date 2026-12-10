package com.elgen.rakshak.data.repository

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.elgen.rakshak.BuildConfig
import com.elgen.rakshak.data.api.ApiService
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.models.*
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.firstOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MainRepository @Inject constructor(
    private val apiService: ApiService,
    private val sessionManager: SessionManager,
    @ApplicationContext private val context: Context,
) {
    private suspend fun token() = sessionManager.authToken.firstOrNull()?.let { "Bearer $it" }
        ?: error("Not authenticated")

    suspend fun getProfile(): Result<CarpenterProfile> = safeCall {
        apiService.getProfile(token()!!)
    }

    suspend fun updateProfile(request: RegisterCarpenterRequest): Result<CarpenterProfile> = safeCall {
        apiService.updateProfile(token()!!, request)
    }

    suspend fun uploadIdDocuments(
        aadharFrontUri: Uri? = null,
        aadharBackUri: Uri? = null,
    ): Result<CarpenterProfile> = safeCall {
        apiService.uploadIdDocuments(
            token()!!,
            aadharFrontUri?.toDocumentPart("aadharFront"),
            aadharBackUri?.toDocumentPart("aadharBack"),
        )
    }

    private fun Uri.toDocumentPart(partName: String): MultipartBody.Part {
        val bytes = context.contentResolver.openInputStream(this)!!.use { it.readBytes() }
        val body = bytes.toRequestBody("image/jpeg".toMediaType())
        return MultipartBody.Part.createFormData(partName, "$partName.jpg", body)
    }

    suspend fun getBankAccount(): Result<BankAccount> = safeCall {
        apiService.getBankAccount(token()!!)
    }

    suspend fun getHomeStats(): Result<HomeStats> = safeCall {
        apiService.getHomeStats(token()!!)
    }

    suspend fun getBanners(): Result<List<Banner>> = safeCall {
        apiService.getBanners()
    }

    suspend fun getVersionConfig(): Result<VersionConfigResponse> = safeCall {
        apiService.getVersionConfig()
    }

    suspend fun scanQr(qrCode: String, lat: Double?, lng: Double?, city: String? = null): Result<QrScanResponse> = safeCall {
        apiService.scanQr(token()!!, QrScanRequest(qrCode, lat, lng, city))
    }

    suspend fun getScanHistory(
        fromDate: String? = null,
        toDate: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): Result<PaginatedResponse<ScanRecord>> = safeCall {
        apiService.getScanHistory(token()!!, page, limit, fromDate, toDate)
    }

    suspend fun getWallet(
        fromDate: String? = null,
        toDate: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): Result<WalletSummary> = safeCall {
        apiService.getWallet(token()!!, page, limit, fromDate, toDate)
    }

    suspend fun raiseReimbursement(points: Int? = null): Result<Reimbursement> = safeCall {
        apiService.raiseReimbursement(token()!!, ReimbursementRequest(points))
    }

    suspend fun getReimbursements(
        fromDate: String? = null,
        toDate: String? = null,
        status: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): Result<PaginatedResponse<Reimbursement>> = safeCall {
        apiService.getReimbursements(token()!!, page, limit, status, fromDate, toDate)
    }

    suspend fun submitChangeRequest(request: CarpenterChangeRequestBody): Result<ChangeRequest> = safeCall {
        apiService.submitChangeRequest(token()!!, request)
    }

    suspend fun getNotifications(
        page: Int = 1,
        limit: Int = 20,
        unreadOnly: Boolean = false,
    ): Result<PaginatedResponse<Notification>> = safeCall {
        apiService.getNotifications(token()!!, page, limit, if (unreadOnly) true else null)
    }

    suspend fun markNotificationRead(id: String): Result<Notification> = safeCall {
        apiService.markNotificationRead(token()!!, id)
    }

    suspend fun registerDeviceToken(fcmToken: String): Result<Unit> = safeCall {
        val deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        apiService.registerDeviceToken(
            token()!!,
            DeviceTokenRequest(
                firebaseToken = fcmToken,
                deviceId = deviceId,
                deviceName = Build.MODEL,
                appVersion = BuildConfig.VERSION_NAME,
            ),
        )
    }
}

private suspend fun <T> safeCall(block: suspend () -> retrofit2.Response<ApiResponse<T>>): Result<T> {
    return try {
        val response = block()
        val body = response.body()
        if (response.isSuccessful && body?.success == true) {
            body.data?.let { Result.Success(it) } ?: Result.Error("Empty response data")
        } else {
            // body() is null for non-2xx — fall back to errorBody()
            val message = body?.error?.message
                ?: runCatching {
                    response.errorBody()?.string()
                        ?.let { org.json.JSONObject(it).optJSONObject("error")?.optString("message") }
                        ?.takeIf { it.isNotBlank() }
                }.getOrNull()
                ?: "Something went wrong"
            Result.Error(message, response.code())
        }
    } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        Result.Error(e.message ?: "Network error")
    }
}