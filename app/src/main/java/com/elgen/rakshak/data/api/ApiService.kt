package com.elgen.rakshak.data.api

import com.elgen.rakshak.data.models.*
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

    // ── Home Stats ────────────────────────────────────────────────────────────

    @GET("carpenters/me/stats")
    suspend fun getHomeStats(
        @Header("Authorization") token: String,
    ): Response<ApiResponse<HomeStats>>

    // ── Admin Auth ────────────────────────────────────────────────────────────

    @POST("admin/auth/login")
    suspend fun adminLogin(
        @Body request: AdminLoginRequest,
    ): Response<ApiResponse<AdminLoginResponse>>

    // ── Admin Dashboard ───────────────────────────────────────────────────────

    @GET("admin/dashboard")
    suspend fun getAdminDashboard(
        @Header("Authorization") token: String,
    ): Response<ApiResponse<AdminDashboard>>

    @GET("admin/profile")
    suspend fun getAdminProfile(
        @Header("Authorization") token: String,
    ): Response<ApiResponse<AdminProfile>>

    // ── Admin Change Requests ─────────────────────────────────────────────────

    @GET("admin/change-requests")
    suspend fun getChangeRequests(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("status") status: String? = null,
        @Query("type") type: String? = null,
    ): Response<ApiResponse<PaginatedResponse<AdminChangeRequest>>>

    @PATCH("admin/change-requests/{id}")
    suspend fun actionChangeRequest(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body request: ChangeRequestActionRequest,
    ): Response<ApiResponse<AdminChangeRequest>>

    // ── Admin Reimbursements ──────────────────────────────────────────────────

    @GET("admin/reimbursements")
    suspend fun getAdminReimbursements(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("status") status: String? = null,
        @Query("fromDate") fromDate: String? = null,
        @Query("toDate") toDate: String? = null,
        @Query("search") search: String? = null,
    ): Response<ApiResponse<PaginatedResponse<AdminReimbursementItem>>>

    @PATCH("admin/reimbursements/{id}")
    suspend fun actionAdminReimbursement(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body request: AdminReimbursementActionRequest,
    ): Response<ApiResponse<AdminReimbursementItem>>
}