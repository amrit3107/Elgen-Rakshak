package com.elgen.rakshak.data.model

data class User(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val dob: String = "",
    val aadhar: String = "",
    val pan: String = "",
    val address: String = "",
    val walletPoints: Int = 0,
    val bankAccount: String = "",
    val ifscCode: String = "",
    val accountHolderName: String = ""
)

data class Transaction(
    val id: String,
    val type: TransactionType,
    val points: Int,
    val description: String,
    val timestamp: Long,
    val plywoodBrand: String = ""
)

enum class TransactionType {
    SCAN_EARN,
    REDEEM,
    TRANSFER
}

data class ScanResult(
    val qrCode: String,
    val plywoodBrand: String,
    val pointsEarned: Int,
    val isValid: Boolean,
    val message: String
)

data class BankTransferRequest(
    val points: Int,
    val accountNumber: String,
    val ifscCode: String,
    val accountHolderName: String
)
