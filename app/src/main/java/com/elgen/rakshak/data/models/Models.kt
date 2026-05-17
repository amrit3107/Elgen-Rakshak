package com.elgen.rakshak.data.models

import com.google.gson.annotations.SerializedName

// ── Auth ──────────────────────────────────────────────────────────────────────

data class SendOtpRequest(
    @SerializedName("mobile") val mobile: String,
)

data class SendOtpResponse(
    @SerializedName("message") val message: String,
    @SerializedName("devOtp") val devOtp: String?,
)

data class VerifyOtpRequest(
    @SerializedName("mobile") val mobile: String,
    @SerializedName("otp") val otp: String,
)

data class VerifyOtpResponse(
    @SerializedName("registrationRequired") val registrationRequired: Boolean,
    // Present when registrationRequired = false (existing user)
    @SerializedName("tokens") val tokens: TokenData?,
    @SerializedName("carpenter") val carpenter: CarpenterProfile?,
    // Present when registrationRequired = true (new user)
    @SerializedName("otpToken") val otpToken: String?,
)

data class TokenData(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
)

data class RefreshTokenRequest(
    @SerializedName("refreshToken") val refreshToken: String,
)

data class TokenResponse(
    @SerializedName("tokens") val tokens: TokenData,
)

// ── Carpenter ─────────────────────────────────────────────────────────────────

data class RegisterCarpenterRequest(
    @SerializedName("name") val fullName: String,
    @SerializedName("mobile") val mobile: String,
    @SerializedName("email") val email: String?,
    @SerializedName("addressLine1") val addressLine1: String,
    @SerializedName("addressLine2") val addressLine2: String?,
    @SerializedName("city") val city: String,
    @SerializedName("state") val state: String,
    @SerializedName("pinCode") val pinCode: String,
)

data class RegisterResponse(
    @SerializedName("tokens") val tokens: TokenData,
    @SerializedName("carpenter") val carpenter: CarpenterProfile,
)

data class CarpenterProfile(
    @SerializedName("id") val id: String,
    @SerializedName("name") val fullName: String,
    @SerializedName("mobile") val mobile: String,
    @SerializedName("email") val email: String?,
    @SerializedName("addressLine1") val addressLine1: String?,
    @SerializedName("addressLine2") val addressLine2: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("state") val state: String?,
    @SerializedName("pinCode") val pinCode: String?,
    @SerializedName("status") val status: AccountStatus,
    @SerializedName("bankAccount") val bankAccount: BankAccount?,
    @SerializedName("walletPoints") val walletPoints: Int,
)

enum class AccountStatus {
    @SerializedName("PENDING_BANK") PENDING_BANK,
    @SerializedName("PENDING_APPROVAL") PENDING_APPROVAL,
    @SerializedName("ACTIVE") ACTIVE,
    @SerializedName("SUSPENDED") SUSPENDED,
}

// ── Bank Account ──────────────────────────────────────────────────────────────

data class BankAccountRequest(
    @SerializedName("accountNumber") val accountNumber: String,
    @SerializedName("ifsc") val ifscCode: String,
    @SerializedName("holderName") val accountHolderName: String,
)

data class BankAccount(
    @SerializedName("id") val id: String,
    @SerializedName("accountNumberMasked") val accountNumberMasked: String,
    @SerializedName("ifscCode") val ifscCode: String,
    @SerializedName("holderName") val accountHolderName: String,
    @SerializedName("status") val status: BankAccountStatus,
)

enum class BankAccountStatus {
    @SerializedName("PENDING") PENDING,
    @SerializedName("VERIFIED") VERIFIED,
    @SerializedName("REJECTED") REJECTED,
}

// ── QR Scan ───────────────────────────────────────────────────────────────────

data class QrScanRequest(
    @SerializedName("code") val qrCode: String,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("city") val city: String?,
)

data class QrScanResponse(
    @SerializedName("message") val message: String,
    @SerializedName("pointsAwarded") val pointsAwarded: Int,
    @SerializedName("totalPoints") val totalPoints: Int,
    @SerializedName("product") val product: Product,
    @SerializedName("scanId") val scanId: String,
)

data class ScanRecord(
    @SerializedName("id") val id: String,
    @SerializedName("productName") val productName: String,
    @SerializedName("productSku") val productSku: String,
    @SerializedName("scannedAt") val scannedAt: String,
    @SerializedName("city") val city: String,
    @SerializedName("pointsEarned") val pointsEarned: Int,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("product") val product: Product?,
)

data class Product(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("sku") val sku: String,
    @SerializedName("description") val description: String?,
    @SerializedName("category") val category: String?,
    @SerializedName("imageUrl") val imageUrl: String?,
    @SerializedName("pointsValue") val pointsValue: Int,
)

// ── Wallet ────────────────────────────────────────────────────────────────────

data class WalletSummary(
    @SerializedName("totalPoints") val totalPoints: Int,
    @SerializedName("inrEquivalent") val inrEquivalent: Double,
    @SerializedName("credits") val credits: List<WalletCredit>,
)

data class WalletCredit(
    @SerializedName("id") val id: String,
    @SerializedName("date") val date: String,
    @SerializedName("productName") val productName: String,
    @SerializedName("points") val points: Int,
    @SerializedName("scanId") val scanId: String,
)

// ── Reimbursement ─────────────────────────────────────────────────────────────

data class ReimbursementRequest(
    @SerializedName("pointsRequested") val pointsRequested: Int?,
)

data class Reimbursement(
    @SerializedName("id") val id: String,
    @SerializedName("pointsRequested") val pointsRequested: Int,
    @SerializedName("inrValue") val inrValue: Double,
    @SerializedName("status") val status: ReimbursementStatus,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("adminNote") val adminNote: String?,
    @SerializedName("transactionId") val transactionId: String?,
)

enum class ReimbursementStatus {
    @SerializedName("PENDING") PENDING,
    @SerializedName("APPROVED") APPROVED,
    @SerializedName("REJECTED") REJECTED,
}

// ── Notifications ─────────────────────────────────────────────────────────────

data class Notification(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String,
    @SerializedName("isRead") val isRead: Boolean,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("type") val type: String?,
)

// ── Generic Wrappers ─────────────────────────────────────────────────────────

data class ApiError(
    @SerializedName("code") val code: String?,
    @SerializedName("message") val message: String?,
)

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: T?,
    @SerializedName("message") val message: String?,
    @SerializedName("error") val error: ApiError?,
)

data class PaginatedResponse<T>(
    @SerializedName("items") val items: List<T>,
    @SerializedName("total") val total: Int,
    @SerializedName("page") val page: Int,
    @SerializedName("perPage") val perPage: Int,
)

// ── CMS Banner ────────────────────────────────────────────────────────────────

data class Banner(
    @SerializedName("id") val id: String,
    @SerializedName("imageUrl") val imageUrl: String,
    @SerializedName("title") val title: String?,
    @SerializedName("targetUrl") val linkUrl: String?,
)

// ── Home Stats ────────────────────────────────────────────────────────────────

data class HomeStats(
    @SerializedName("totalScans") val totalScans: Int,
    @SerializedName("totalPoints") val totalPoints: Int,
    @SerializedName("walletPoints") val walletPoints: Int,
)

// ── Admin Auth ────────────────────────────────────────────────────────────────

data class AdminLoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
)

data class AdminProfile(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("mobile") val mobile: String?,
    @SerializedName("roles") val roles: List<String>,
    @SerializedName("isActive") val isActive: Boolean,
)

data class AdminLoginResponse(
    @SerializedName("tokens") val tokens: TokenData,
    @SerializedName("admin") val admin: AdminProfile,
)

// ── Admin Dashboard ───────────────────────────────────────────────────────────

data class AdminDashboard(
    @SerializedName("kpis") val kpis: AdminKpis,
    @SerializedName("recentScans") val recentScans: List<ScanRecord>,
    @SerializedName("recentReimbursements") val recentReimbursements: List<AdminReimbursementItem>,
)

data class AdminKpis(
    @SerializedName("totalCarpenters") val totalCarpenters: Int,
    @SerializedName("activeCarpenters") val activeCarpenters: Int,
    @SerializedName("pendingApprovals") val pendingApprovals: Int,
    @SerializedName("pendingReimbursements") val pendingReimbursements: Int,
    @SerializedName("totalScansToday") val totalScansToday: Int,
    @SerializedName("totalPointsIssued") val totalPointsIssued: Int,
)

// ── Admin Change Requests ─────────────────────────────────────────────────────

enum class ChangeRequestStatus {
    @SerializedName("PENDING") PENDING,
    @SerializedName("APPROVED") APPROVED,
    @SerializedName("REJECTED") REJECTED,
}

data class AdminChangeRequest(
    @SerializedName("id") val id: String,
    @SerializedName("type") val type: String,
    @SerializedName("status") val status: ChangeRequestStatus,
    @SerializedName("carpenterId") val carpenterId: String,
    @SerializedName("carpenterName") val carpenterName: String,
    @SerializedName("carpenterMobile") val carpenterMobile: String,
    @SerializedName("requestedData") val requestedData: Map<String, String>,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("note") val note: String?,
    @SerializedName("reviewedAt") val reviewedAt: String?,
)

data class ChangeRequestActionRequest(
    @SerializedName("action") val action: String,
    @SerializedName("note") val note: String?,
)

// ── Admin Reimbursement ───────────────────────────────────────────────────────

data class AdminReimbursementItem(
    @SerializedName("id") val id: String,
    @SerializedName("carpenterId") val carpenterId: String,
    @SerializedName("carpenterName") val carpenterName: String,
    @SerializedName("carpenterMobile") val carpenterMobile: String,
    @SerializedName("pointsRequested") val pointsRequested: Int,
    @SerializedName("inrValue") val inrValue: Double,
    @SerializedName("status") val status: ReimbursementStatus,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("adminNote") val adminNote: String?,
    @SerializedName("transactionId") val transactionId: String?,
)

data class AdminReimbursementActionRequest(
    @SerializedName("action") val action: String,
    @SerializedName("transactionId") val transactionId: String?,
    @SerializedName("rejectionNote") val rejectionNote: String?,
)