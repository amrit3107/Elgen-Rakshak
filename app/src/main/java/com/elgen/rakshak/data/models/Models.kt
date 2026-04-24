package com.elgen.rakshak.data.models

import com.google.gson.annotations.SerializedName

// ── Auth ──────────────────────────────────────────────────────────────────────

data class SendOtpRequest(
    @SerializedName("mobile") val mobile: String,
)

data class SendOtpResponse(
    @SerializedName("message") val message: String,
    @SerializedName("session_id") val sessionId: String,
)

data class VerifyOtpRequest(
    @SerializedName("mobile") val mobile: String,
    @SerializedName("otp") val otp: String,
    @SerializedName("session_id") val sessionId: String,
)

data class VerifyOtpResponse(
    @SerializedName("token") val token: String,
    @SerializedName("is_new_user") val isNewUser: Boolean,
    @SerializedName("carpenter") val carpenter: CarpenterProfile?,
)

// ── Carpenter ─────────────────────────────────────────────────────────────────

data class RegisterCarpenterRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("mobile") val mobile: String,
    @SerializedName("email") val email: String?,
    @SerializedName("address_line1") val addressLine1: String,
    @SerializedName("address_line2") val addressLine2: String?,
    @SerializedName("city") val city: String,
    @SerializedName("state") val state: String,
    @SerializedName("pin_code") val pinCode: String,
)

data class CarpenterProfile(
    @SerializedName("id") val id: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("mobile") val mobile: String,
    @SerializedName("email") val email: String?,
    @SerializedName("address_line1") val addressLine1: String,
    @SerializedName("address_line2") val addressLine2: String?,
    @SerializedName("city") val city: String,
    @SerializedName("state") val state: String,
    @SerializedName("pin_code") val pinCode: String,
    @SerializedName("status") val status: AccountStatus,
    @SerializedName("bank_account") val bankAccount: BankAccount?,
    @SerializedName("wallet_points") val walletPoints: Int,
)

enum class AccountStatus {
    @SerializedName("PENDING_BANK") PENDING_BANK,
    @SerializedName("PENDING_APPROVAL") PENDING_APPROVAL,
    @SerializedName("ACTIVE") ACTIVE,
    @SerializedName("SUSPENDED") SUSPENDED,
}

// ── Bank Account ──────────────────────────────────────────────────────────────

data class BankAccountRequest(
    @SerializedName("account_number") val accountNumber: String,
    @SerializedName("ifsc_code") val ifscCode: String,
    @SerializedName("account_holder_name") val accountHolderName: String,
)

data class BankAccount(
    @SerializedName("id") val id: String,
    @SerializedName("account_number_masked") val accountNumberMasked: String,
    @SerializedName("ifsc_code") val ifscCode: String,
    @SerializedName("account_holder_name") val accountHolderName: String,
    @SerializedName("status") val status: BankAccountStatus,
)

enum class BankAccountStatus {
    @SerializedName("PENDING") PENDING,
    @SerializedName("VERIFIED") VERIFIED,
    @SerializedName("REJECTED") REJECTED,
}

// ── QR Scan ───────────────────────────────────────────────────────────────────

data class QrScanRequest(
    @SerializedName("qr_code") val qrCode: String,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
)

data class QrScanResponse(
    @SerializedName("message") val message: String,
    @SerializedName("points_awarded") val pointsAwarded: Int,
    @SerializedName("total_points") val totalPoints: Int,
    @SerializedName("product") val product: Product,
    @SerializedName("scan_id") val scanId: String,
)

data class ScanRecord(
    @SerializedName("id") val id: String,
    @SerializedName("product_name") val productName: String,
    @SerializedName("product_sku") val productSku: String,
    @SerializedName("scanned_at") val scannedAt: String,
    @SerializedName("city") val city: String,
    @SerializedName("points_earned") val pointsEarned: Int,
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
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("points_value") val pointsValue: Int,
)

// ── Wallet ────────────────────────────────────────────────────────────────────

data class WalletSummary(
    @SerializedName("total_points") val totalPoints: Int,
    @SerializedName("inr_equivalent") val inrEquivalent: Double,
    @SerializedName("credits") val credits: List<WalletCredit>,
)

data class WalletCredit(
    @SerializedName("id") val id: String,
    @SerializedName("date") val date: String,
    @SerializedName("product_name") val productName: String,
    @SerializedName("points") val points: Int,
    @SerializedName("scan_id") val scanId: String,
)

// ── Reimbursement ─────────────────────────────────────────────────────────────

data class ReimbursementRequest(
    @SerializedName("points") val points: Int,
)

data class Reimbursement(
    @SerializedName("id") val id: String,
    @SerializedName("points_requested") val pointsRequested: Int,
    @SerializedName("inr_value") val inrValue: Double,
    @SerializedName("status") val status: ReimbursementStatus,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("admin_note") val adminNote: String?,
    @SerializedName("transaction_id") val transactionId: String?,
)

enum class ReimbursementStatus {
    @SerializedName("PENDING") PENDING,
    @SerializedName("APPROVED") APPROVED,
    @SerializedName("REJECTED") REJECTED,
}

// ── Generic Wrappers ─────────────────────────────────────────────────────────

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: T?,
    @SerializedName("message") val message: String?,
    @SerializedName("error") val error: String?,
)

data class PaginatedResponse<T>(
    @SerializedName("items") val items: List<T>,
    @SerializedName("total") val total: Int,
    @SerializedName("page") val page: Int,
    @SerializedName("per_page") val perPage: Int,
)

// ── CMS Banner ────────────────────────────────────────────────────────────────

data class Banner(
    @SerializedName("id") val id: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("title") val title: String?,
    @SerializedName("link_url") val linkUrl: String?,
)

// ── Home Stats ────────────────────────────────────────────────────────────────

data class HomeStats(
    @SerializedName("total_scans") val totalScans: Int,
    @SerializedName("total_points") val totalPoints: Int,
    @SerializedName("wallet_points") val walletPoints: Int,
)
