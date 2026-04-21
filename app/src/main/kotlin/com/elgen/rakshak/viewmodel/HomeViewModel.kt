package com.elgen.rakshak.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.UserPreferences
import com.elgen.rakshak.data.model.BankTransferRequest
import com.elgen.rakshak.data.model.ScanResult
import com.elgen.rakshak.data.model.Transaction
import com.elgen.rakshak.data.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class HomeState(
    val userName: String = "",
    val userPhone: String = "",
    val walletPoints: Int = 0,
    val transactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ScanState(
    val isScanning: Boolean = false,
    val scanResult: ScanResult? = null,
    val isProcessing: Boolean = false,
    val error: String? = null
)

data class ProfileState(
    val userName: String = "",
    val userPhone: String = "",
    val walletPoints: Int = 0,
    val bankAccount: String = "",
    val ifscCode: String = "",
    val accountHolderName: String = "",
    val isTransferring: Boolean = false,
    val transferSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _homeState = MutableStateFlow(HomeState())
    val homeState: StateFlow<HomeState> = _homeState.asStateFlow()

    private val _scanState = MutableStateFlow(ScanState())
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()

    private val _profileState = MutableStateFlow(ProfileState())
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()

    private val _transactions = mutableListOf<Transaction>()

    init {
        loadUserData()
    }

    private fun loadUserData() {
        viewModelScope.launch {
            val name = userPreferences.userName.first()
            val phone = userPreferences.userPhone.first()
            val points = userPreferences.walletPoints.first()
            val bank = userPreferences.bankAccount.first()
            val ifsc = userPreferences.ifscCode.first()
            val holder = userPreferences.accountHolderName.first()

            // Seed demo transactions
            if (_transactions.isEmpty()) {
                _transactions.addAll(getDemoTransactions())
            }

            _homeState.value = HomeState(
                userName = name,
                userPhone = phone,
                walletPoints = points,
                transactions = _transactions.toList()
            )
            _profileState.value = ProfileState(
                userName = name,
                userPhone = phone,
                walletPoints = points,
                bankAccount = bank,
                ifscCode = ifsc,
                accountHolderName = holder
            )
        }
    }

    fun processScan(qrContent: String) {
        viewModelScope.launch {
            _scanState.value = _scanState.value.copy(isProcessing = true, error = null)
            delay(1500)

            // Parse QR: expected format "ELGEN:<brand>:<points>"
            val parts = qrContent.split(":")
            val result = if (parts.size == 3 && parts[0] == "ELGEN") {
                val brand = parts[1]
                val points = parts[2].toIntOrNull() ?: 50
                ScanResult(
                    qrCode = qrContent,
                    plywoodBrand = brand,
                    pointsEarned = points,
                    isValid = true,
                    message = "You earned $points points for scanning $brand plywood!"
                )
            } else {
                ScanResult(
                    qrCode = qrContent,
                    plywoodBrand = "Unknown",
                    pointsEarned = 50,
                    isValid = true,
                    message = "You earned 50 points!"
                )
            }

            if (result.isValid) {
                userPreferences.addPoints(result.pointsEarned)
                val tx = Transaction(
                    id = UUID.randomUUID().toString(),
                    type = TransactionType.SCAN_EARN,
                    points = result.pointsEarned,
                    description = "Scanned ${result.plywoodBrand} plywood",
                    timestamp = System.currentTimeMillis(),
                    plywoodBrand = result.plywoodBrand
                )
                _transactions.add(0, tx)
                val newPoints = userPreferences.walletPoints.first()
                _homeState.value = _homeState.value.copy(
                    walletPoints = newPoints,
                    transactions = _transactions.toList()
                )
                _profileState.value = _profileState.value.copy(walletPoints = newPoints)
            }

            _scanState.value = _scanState.value.copy(isProcessing = false, scanResult = result)
        }
    }

    fun clearScanResult() {
        _scanState.value = ScanState()
    }

    fun saveBankDetails(account: String, ifsc: String, holderName: String) {
        viewModelScope.launch {
            userPreferences.saveBankDetails(account, ifsc, holderName)
            _profileState.value = _profileState.value.copy(
                bankAccount = account,
                ifscCode = ifsc,
                accountHolderName = holderName
            )
        }
    }

    fun transferToBank(request: BankTransferRequest, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val currentPoints = userPreferences.walletPoints.first()
            if (request.points > currentPoints) {
                onResult(false, "Insufficient points. You have $currentPoints points.")
                return@launch
            }
            _profileState.value = _profileState.value.copy(isTransferring = true)
            delay(2000)
            userPreferences.deductPoints(request.points)
            val tx = Transaction(
                id = UUID.randomUUID().toString(),
                type = TransactionType.TRANSFER,
                points = -request.points,
                description = "Transferred ${request.points} pts to bank account",
                timestamp = System.currentTimeMillis()
            )
            _transactions.add(0, tx)
            val newPoints = userPreferences.walletPoints.first()
            _homeState.value = _homeState.value.copy(
                walletPoints = newPoints,
                transactions = _transactions.toList()
            )
            _profileState.value = _profileState.value.copy(
                walletPoints = newPoints,
                isTransferring = false,
                transferSuccess = true
            )
            onResult(true, "₹${request.points / 10} has been transferred to your bank account!")
        }
    }

    fun resetTransferSuccess() {
        _profileState.value = _profileState.value.copy(transferSuccess = false)
    }

    private fun getDemoTransactions(): List<Transaction> = listOf(
        Transaction(
            id = "1", type = TransactionType.SCAN_EARN, points = 100,
            description = "Scanned Century Plywood", timestamp = System.currentTimeMillis() - 86400000,
            plywoodBrand = "Century"
        ),
        Transaction(
            id = "2", type = TransactionType.SCAN_EARN, points = 75,
            description = "Scanned Greenply Plywood", timestamp = System.currentTimeMillis() - 172800000,
            plywoodBrand = "Greenply"
        ),
        Transaction(
            id = "3", type = TransactionType.TRANSFER, points = -500,
            description = "Transferred to bank account", timestamp = System.currentTimeMillis() - 259200000
        )
    )
}
