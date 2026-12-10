package com.elgen.rakshak.data.api

import com.elgen.rakshak.data.models.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Auth ──────────────────────────────────────────────────────────────────

    @POST("auth/otp/send")
    suspend fun sendOtp(@Body request: SendOtpRequest): Response<ApiResponse<SendOtpResponse>>

    @POST("auth/otp/verify")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<ApiResponse<VerifyOtpResponse>>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<ApiResponse<TokenResponse>>

    // ── Carpenters ────────────────────────────────────────────────────────────

    @POST("carpenters/register")
    suspend fun registerCarpenter(
        @Header("Authorization") token: String,
        @Body request: RegisterCarpenterRequest,
    ): Response<ApiResponse<RegisterResponse>>


    @GET("carpenters/me")
    suspend fun getProfile(
        @Header("Authorization") token: String,
    ): Response<ApiResponse<CarpenterProfile>>

    @PATCH("carpenters/me")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: RegisterCarpenterRequest,
    ): Response<ApiResponse<CarpenterProfile>>

    @Multipart
    @POST("carpenters/me/documents")
    suspend fun uploadIdDocuments(
        @Header("Authorization") token: String,
        @Part aadharFront: MultipartBody.Part?,
        @Part aadharBack: MultipartBody.Part?,
    ): Response<ApiResponse<CarpenterProfile>>

    // ── Bank Account ──────────────────────────────────────────────────────────

    @POST("bank-accounts")
    suspend fun submitBankAccount(
        @Header("Authorization") token: String,
        @Body request: BankAccountRequest,
    ): Response<ApiResponse<BankAccount>>

    @GET("bank-accounts/me")
    suspend fun getBankAccount(
        @Header("Authorization") token: String,
    ): Response<ApiResponse<BankAccount>>

    // ── QR Scan ───────────────────────────────────────────────────────────────

    @POST("qr/scan")
    suspend fun scanQr(
        @Header("Authorization") token: String,
        @Body request: QrScanRequest,
    ): Response<ApiResponse<QrScanResponse>>

    @GET("scans")
    suspend fun getScanHistory(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("fromDate") fromDate: String? = null,
        @Query("toDate") toDate: String? = null,
    ): Response<ApiResponse<PaginatedResponse<ScanRecord>>>

    // ── Wallet ────────────────────────────────────────────────────────────────

    @GET("wallet")
    suspend fun getWallet(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("fromDate") fromDate: String? = null,
        @Query("toDate") toDate: String? = null,
    ): Response<ApiResponse<WalletSummary>>

    // ── Reimbursement ─────────────────────────────────────────────────────────

    @POST("reimbursements")
    suspend fun raiseReimbursement(
        @Header("Authorization") token: String,
        @Body request: ReimbursementRequest,
    ): Response<ApiResponse<Reimbursement>>

    @GET("reimbursements")
    suspend fun getReimbursements(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("status") status: String? = null,
        @Query("fromDate") fromDate: String? = null,
        @Query("toDate") toDate: String? = null,
    ): Response<ApiResponse<PaginatedResponse<Reimbursement>>>

    // ── Notifications ─────────────────────────────────────────────────────────

    @GET("notifications")
    suspend fun getNotifications(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("unreadOnly") unreadOnly: Boolean? = null,
    ): Response<ApiResponse<PaginatedResponse<Notification>>>

    @PATCH("notifications/{id}/read")
    suspend fun markNotificationRead(
        @Header("Authorization") token: String,
        @Path("id") id: String,
    ): Response<ApiResponse<Notification>>

    // ── CMS ───────────────────────────────────────────────────────────────────

    @GET("banners")
    suspend fun getBanners(): Response<ApiResponse<List<Banner>>>

    // ── Version Config ────────────────────────────────────────────────────────

    @GET("version-config")
    suspend fun getVersionConfig(): Response<ApiResponse<VersionConfigResponse>>

    // ── Home Stats ────────────────────────────────────────────────────────────

    @GET("carpenters/me/stats")
    suspend fun getHomeStats(
        @Header("Authorization") token: String,
    ): Response<ApiResponse<HomeStats>>

    // ── Device Token ──────────────────────────────────────────────────────────

    @POST("notifications/firebase-token")
    suspend fun registerDeviceToken(
        @Header("Authorization") token: String,
        @Body request: DeviceTokenRequest,
    ): Response<ApiResponse<Unit>>

    // ── Change Requests (Carpenter) ───────────────────────────────────────────

    @POST("change-requests")
    suspend fun submitChangeRequest(
        @Header("Authorization") token: String,
        @Body request: CarpenterChangeRequestBody,
    ): Response<ApiResponse<ChangeRequest>>
}