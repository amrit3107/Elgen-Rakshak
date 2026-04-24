package com.elgen.rakshak.data.api

import com.elgen.rakshak.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth
    @POST("auth/otp/send")
    suspend fun sendOtp(@Body request: SendOtpRequest): Response<ApiResponse<SendOtpResponse>>

    @POST("auth/otp/verify")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<ApiResponse<VerifyOtpResponse>>

    // Registration
    @POST("carpenters/register")
    suspend fun registerCarpenter(
        @Header("Authorization") token: String,
        @Body request: RegisterCarpenterRequest,
    ): Response<ApiResponse<CarpenterProfile>>

    @GET("carpenters/me")
    suspend fun getProfile(
        @Header("Authorization") token: String,
    ): Response<ApiResponse<CarpenterProfile>>

    @PATCH("carpenters/me")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: RegisterCarpenterRequest,
    ): Response<ApiResponse<CarpenterProfile>>

    // Bank Account
    @POST("bank-accounts")
    suspend fun submitBankAccount(
        @Header("Authorization") token: String,
        @Body request: BankAccountRequest,
    ): Response<ApiResponse<BankAccount>>

    // QR Scan
    @POST("qr/scan")
    suspend fun scanQr(
        @Header("Authorization") token: String,
        @Body request: QrScanRequest,
    ): Response<ApiResponse<QrScanResponse>>

    @GET("scans")
    suspend fun getScanHistory(
        @Header("Authorization") token: String,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("page") page: Int = 1,
    ): Response<ApiResponse<PaginatedResponse<ScanRecord>>>

    // Wallet
    @GET("wallet")
    suspend fun getWallet(
        @Header("Authorization") token: String,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
    ): Response<ApiResponse<WalletSummary>>

    // Reimbursement
    @POST("reimbursements")
    suspend fun raiseReimbursement(
        @Header("Authorization") token: String,
        @Body request: ReimbursementRequest,
    ): Response<ApiResponse<Reimbursement>>

    @GET("reimbursements")
    suspend fun getReimbursements(
        @Header("Authorization") token: String,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
    ): Response<ApiResponse<List<Reimbursement>>>

    // CMS
    @GET("banners")
    suspend fun getBanners(
        @Header("Authorization") token: String,
    ): Response<ApiResponse<List<Banner>>>

    // Home Stats
    @GET("carpenters/me/stats")
    suspend fun getHomeStats(
        @Header("Authorization") token: String,
    ): Response<ApiResponse<HomeStats>>
}
