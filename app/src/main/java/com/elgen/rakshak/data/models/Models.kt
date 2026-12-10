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

// auth/refresh returns accessToken/refreshToken flat on `data`, unlike otp/verify which nests
// them under a "tokens" key — do not wrap these in a nested TokenData/"tokens" field.
data class TokenResponse(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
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
    @SerializedName("status") val status: AccountStatus?,
    @SerializedName("wallet") val wallet: WalletStats?,
    @SerializedName("bankAccount") val bankAccount: BankAccount?,
    @SerializedName(value = "aadharFrontUrl", alternate = ["aadhar_front_url"]) val aadharFrontUrl: String?,
    @SerializedName(value = "aadharBackUrl", alternate = ["aadhar_back_url"]) val aadharBackUrl: String?,
) {
    // Server sends wallet.accumulatedPoints, not a flat walletPoints field
    val walletPoints: Int get() = wallet?.accumulatedPoints ?: 0
}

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
    @SerializedName("id") val id: String?,
    @SerializedName("maskedAccountNumber") val accountNumberMasked: String,
    @SerializedName("ifsc") val ifscCode: String,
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
    @SerializedName("scanId") val scanId: String,
    @SerializedName(value = "productSku", alternate = ["product_sku"]) val productSku: String,
    @SerializedName(value = "productName", alternate = ["product_name"]) val productName: String,
    @SerializedName(value = "pointsAwarded", alternate = ["points_awarded"]) val pointsAwarded: Int,
    @SerializedName("wallet") val wallet: QrScanWallet?,
)

data class QrScanWallet(
    @SerializedName("accumulated_points") val accumulatedPoints: Int,
    @SerializedName("total_earned_points") val totalEarnedPoints: Int,
)

data class ScanRecord(
    @SerializedName("id") val id: String,
    @SerializedName(value = "productName", alternate = ["product_name"]) val productName: String?,
    @SerializedName(value = "productSku", alternate = ["product_sku"]) val productSku: String?,
    @SerializedName(value = "scannedAt", alternate = ["scanned_at"]) val scannedAt: String?,
    @SerializedName("city") val city: String?,
    @SerializedName(value = "pointsEarned", alternate = ["points_earned", "points_awarded"]) val pointsEarned: Int,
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

data class WalletStats(
    @SerializedName("accumulatedPoints") val accumulatedPoints: Int,
    @SerializedName("totalEarnedPoints") val totalEarnedPoints: Int,
    @SerializedName("filteredEarnedPoints") val filteredEarnedPoints: Int,
)

data class WalletSummary(
    @SerializedName("summary") val stats: WalletStats?,
    @SerializedName("creditHistory") val credits: List<WalletCredit>?,
) {
    val totalPoints: Int get() = stats?.accumulatedPoints ?: 0
    val inrEquivalent: Double get() = totalPoints.toDouble()
}

data class WalletCredit(
    @SerializedName("id") val id: String,
    @SerializedName(value = "date", alternate = ["scanned_at"]) val date: String?,
    @SerializedName(value = "productName", alternate = ["product_name"]) val productName: String?,
    @SerializedName(value = "productSku", alternate = ["product_sku"]) val productSku: String?,
    @SerializedName(value = "points", alternate = ["points_awarded"]) val points: Int,
    @SerializedName(value = "scanId", alternate = ["scan_id"]) val scanId: String?,
)

// ── Reimbursement ─────────────────────────────────────────────────────────────

data class ReimbursementRequest(
    @SerializedName("pointsRequested") val pointsRequested: Int?,
)

data class Reimbursement(
    @SerializedName("id") val id: String,
    @SerializedName(value = "pointsRequested", alternate = ["points_requested"]) val pointsRequested: Int,
    @SerializedName(value = "inrValue", alternate = ["inr_amount"]) val inrValue: Double,
    @SerializedName("status") val status: ReimbursementStatus?,
    @SerializedName(value = "createdAt", alternate = ["created_at"]) val createdAt: String?,
    @SerializedName(value = "adminNote", alternate = ["rejection_note", "admin_note"]) val adminNote: String?,
    @SerializedName(value = "transactionId", alternate = ["transaction_id"]) val transactionId: String?,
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
    // Server sends "body" not "message"
    @SerializedName(value = "message", alternate = ["body"]) val message: String?,
    // Server sends "is_read" as 0/1 integer; AnyToStringAdapterFactory converts it to "0"/"1"
    @SerializedName(value = "isRead", alternate = ["is_read"]) val isReadRaw: String?,
    // Server sends "created_at" (snake_case)
    @SerializedName(value = "createdAt", alternate = ["created_at"]) val createdAt: String?,
    @SerializedName(value = "type", alternate = ["entity_type"]) val type: String?,
) {
    val isRead: Boolean get() = isReadRaw == "true" || isReadRaw == "1"
}

// ── Device Token ──────────────────────────────────────────────────────────────

data class DeviceTokenRequest(
    @SerializedName("firebaseToken") val firebaseToken: String,
    @SerializedName("deviceId") val deviceId: String,
    @SerializedName("deviceType") val deviceType: String = "ANDROID",
    @SerializedName("deviceName") val deviceName: String,
    @SerializedName("appVersion") val appVersion: String,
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

// Server sends pagination info inside a nested "pagination" object.
// Flat total/page/perPage fields kept as fallback for APIs that use the old shape.
data class PaginationInfo(
    @SerializedName("page") val page: Int,
    @SerializedName("limit") val limit: Int,
    @SerializedName("total") val total: Int,
)

data class PaginatedResponse<T>(
    @SerializedName(value = "items", alternate = ["rows"]) val items: List<T>,
    @SerializedName("pagination") val pagination: PaginationInfo?,
    @SerializedName("total") private val totalFlat: Int = 0,
    @SerializedName("page") private val pageFlat: Int = 1,
    @SerializedName("perPage") private val perPageFlat: Int = 20,
) {
    val total: Int get() = pagination?.total ?: totalFlat
    val page: Int get() = pagination?.page ?: pageFlat
    val perPage: Int get() = pagination?.limit ?: perPageFlat
}

// ── Version Config ────────────────────────────────────────────────────────────

// Fetched once at app startup (see SplashViewModel) and cached in SessionManager;
// values are read from there rather than this response object directly.
data class VersionConfigResponse(
    @SerializedName("supportWhatsappNumber") val supportWhatsappNumber: String?,
    @SerializedName("minReimbursementPoints") val minReimbursementPoints: Int?,
    @SerializedName("latestVersionCode") val latestVersionCode: Int?,
    @SerializedName("minimumSupportedVersionCode") val minimumSupportedVersionCode: Int?,
    @SerializedName("forceUpdate") val forceUpdate: Boolean?,
    // Occasion key (e.g. "DIWALI", "HOLI", "CHRISTMAS", "NEW_YEAR") driving the seasonal
    // app-icon alias — see AppIconTheme.fromKey(). Null/unrecognized/absent means DEFAULT.
    @SerializedName(value = "iconTheme", alternate = ["icon_theme"]) val iconTheme: String?,
)

// ── CMS Banner ────────────────────────────────────────────────────────────────

data class Banner(
    @SerializedName("id") val id: String,
    @SerializedName(value = "imageUrl", alternate = ["image_url"]) val imageUrl: String?,
    @SerializedName(value = "videoUrl", alternate = ["video_url"]) val videoUrl: String? = null,
    @SerializedName("title") val title: String?,
    @SerializedName(value = "targetUrl", alternate = ["target_url"]) val linkUrl: String?,
)

// ── Home Stats ────────────────────────────────────────────────────────────────

data class HomeStats(
    @SerializedName("totalScans") val totalScans: Int,
    @SerializedName("totalPoints") val totalPoints: Int,
    @SerializedName("walletPoints") val walletPoints: Int,
)

// ── Change Requests (Carpenter) ───────────────────────────────────────────────

enum class ChangeRequestStatus {
    @SerializedName("PENDING") PENDING,
    @SerializedName("APPROVED") APPROVED,
    @SerializedName("REJECTED") REJECTED,
}

data class ChangeRequest(
    @SerializedName("id") val id: String,
    @SerializedName("type") val type: String,
    @SerializedName("status") val status: ChangeRequestStatus?,
    @SerializedName("requestedData") val requestedData: Map<String, String>,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("note") val note: String?,
)

data class CarpenterChangeRequestBody(
    @SerializedName("type") val type: String,
    @SerializedName("requestedData") val requestedData: Map<String, String>,
)

// ── Pincode Lookup (India Post API) ──────────────────────────────────────────

data class PincodeLookupResult(
    @SerializedName("Status") val status: String?,
    @SerializedName("PostOffice") val postOffices: List<PostOffice>?,
)

data class PostOffice(
    @SerializedName("Name") val name: String?,
    @SerializedName("District") val district: String?,
    @SerializedName("State") val state: String?,
)

data class PincodeLookup(
    val state: String,
    val district: String,
    // Post-office locality names for this pincode — the same pincode can cover
    // several localities, so the user picks the right one from a dropdown
    // instead of it being auto-filled/locked like State and District.
    val cityOptions: List<String>,
)