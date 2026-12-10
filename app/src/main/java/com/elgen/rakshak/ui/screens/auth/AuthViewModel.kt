package com.elgen.rakshak.ui.screens.auth

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.models.*
import com.elgen.rakshak.data.repository.AuthRepository
import com.elgen.rakshak.data.repository.MainRepository
import com.elgen.rakshak.data.repository.PincodeRepository
import com.elgen.rakshak.data.repository.Result
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.ktx.messaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val mobile: String = "",

    // OTP
    val otpSent: Boolean = false,
    val otpVerified: Boolean = false,
    val registrationRequired: Boolean = false,
    val accountStatus: AccountStatus? = null,

    // Registration form
    val fullName: String = "",
    val email: String = "",
    val addressLine1: String = "",
    val addressLine2: String = "",
    val city: String = "",
    val cityOptions: List<String> = emptyList(),
    val state: String = "",
    val district: String = "",
    val pinCode: String = "",
    val isPinCodeLookupLoading: Boolean = false,
    val isAddressAutoFilled: Boolean = false,
    val registrationSuccess: Boolean = false,

    // ID documents (collected at registration, uploaded once the account exists)
    val aadharFrontUri: Uri? = null,
    val aadharBackUri: Uri? = null,
    val aadharError: String? = null,

    // Bank form
    val accountNumber: String = "",
    val confirmAccountNumber: String = "",
    val ifscCode: String = "",
    val accountHolderName: String = "",
    val bankSubmitSuccess: Boolean = false,

    // Validation
    val mobileError: String? = null,
    val fullNameError: String? = null,
    val addressError: String? = null,
    val cityError: String? = null,
    val pinCodeError: String? = null,
    val bankAccountError: String? = null,
    val bankIfscError: String? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
    private val mainRepository: MainRepository,
    private val pincodeRepository: PincodeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var pinCodeLookupJob: Job? = null

    fun onMobileChanged(value: String) {
        if (value.length <= 10) {
            _uiState.update { it.copy(mobile = value, mobileError = null, error = null) }
        }
    }

    fun sendOtp() {
        val mobile = _uiState.value.mobile
        if (!isValidMobile(mobile)) {
            _uiState.update { it.copy(mobileError = "Enter a valid 10-digit mobile number") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = authRepository.sendOtp(mobile)) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, otpSent = true) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                else -> Unit
            }
        }
    }

    fun verifyOtp(otp: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = authRepository.verifyOtp(_uiState.value.mobile, otp)) {
                is Result.Success -> {
                    val data = result.data
                    val carpenter = data.carpenter
                    if (!data.registrationRequired) {
                        // Existing user just logged in — register device token now
                        registerFcmToken()
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            otpVerified = true,
                            registrationRequired = data.registrationRequired,
                            accountStatus = carpenter?.status,
                            fullName = carpenter?.fullName ?: "",
                            email = carpenter?.email ?: "",
                        )
                    }
                }
                is Result.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
                else -> Unit
            }
        }
    }

    // Registration form fields
    fun onFullNameChanged(v: String) = _uiState.update { it.copy(fullName = v, fullNameError = null) }
    fun onEmailChanged(v: String) = _uiState.update { it.copy(email = v) }
    fun onAddressLine1Changed(v: String) = _uiState.update { it.copy(addressLine1 = v, addressError = null) }
    fun onAddressLine2Changed(v: String) = _uiState.update { it.copy(addressLine2 = v) }
    // City is always a dropdown — its options come from the PIN lookup
    // (locality names for that pincode) when auto-filled, or from the curated
    // per-state list once State/District fall back to manual entry.
    fun onCityChanged(v: String) = _uiState.update { it.copy(city = v, cityError = null) }
    // State/District are only manually editable once a PIN lookup has failed
    // (isAddressAutoFilled == false); State is picked first, District and City
    // are then scoped to that State, so changing State clears any stale picks.
    fun onStateChanged(v: String) =
        _uiState.update { it.copy(state = v, district = "", city = "", cityError = null) }
    fun onDistrictChanged(v: String) = _uiState.update { it.copy(district = v) }

    fun onPinCodeChanged(v: String) {
        if (v.length > 6) return
        _uiState.update { it.copy(pinCode = v, pinCodeError = null) }
        pinCodeLookupJob?.cancel()
        if (v.length == 6) {
            lookupPinCode(v)
        } else {
            _uiState.update {
                it.copy(isPinCodeLookupLoading = false, isAddressAutoFilled = false, cityOptions = emptyList())
            }
        }
    }

    private fun lookupPinCode(pinCode: String) {
        pinCodeLookupJob = viewModelScope.launch {
            _uiState.update { it.copy(isPinCodeLookupLoading = true) }
            val result = pincodeRepository.lookup(pinCode)
            _uiState.update {
                if (result != null) {
                    it.copy(
                        isPinCodeLookupLoading = false,
                        isAddressAutoFilled = true,
                        state = result.state,
                        district = result.district,
                        cityOptions = result.cityOptions,
                        city = result.cityOptions.first(),
                        cityError = null,
                    )
                } else {
                    it.copy(
                        isPinCodeLookupLoading = false,
                        isAddressAutoFilled = false,
                        state = "",
                        district = "",
                        city = "",
                        cityOptions = emptyList(),
                    )
                }
            }
        }
    }

    fun onAadharFrontPicked(uri: Uri) = _uiState.update { it.copy(aadharFrontUri = uri, aadharError = null) }
    fun onAadharBackPicked(uri: Uri) = _uiState.update { it.copy(aadharBackUri = uri, aadharError = null) }

    fun submitRegistration() {
        val state = _uiState.value
        var hasError = false
        if (state.fullName.isBlank()) {
            _uiState.update { it.copy(fullNameError = "Full name is required") }
            hasError = true
        }
        if (state.addressLine1.isBlank()) {
            _uiState.update { it.copy(addressError = "Address is required") }
            hasError = true
        }
        if (state.city.isBlank()) {
            _uiState.update { it.copy(cityError = "City is required") }
            hasError = true
        }
        if (state.pinCode.length != 6) {
            _uiState.update { it.copy(pinCodeError = "Enter a valid 6-digit PIN code") }
            hasError = true
        }
        if (state.aadharFrontUri == null || state.aadharBackUri == null) {
            _uiState.update { it.copy(aadharError = "Please upload Aadhar card front and back photos") }
            hasError = true
        }
        if (hasError) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val request = RegisterCarpenterRequest(
                fullName = state.fullName,
                mobile = state.mobile,
                email = state.email.ifBlank { null },
                addressLine1 = state.addressLine1,
                addressLine2 = state.addressLine2.ifBlank { null },
                city = state.city,
                state = state.state,
                pinCode = state.pinCode,
            )
            when (val result = authRepository.registerCarpenter(request)) {
                is Result.Success -> {
                    // New carpenter just registered — register device token now
                    registerFcmToken()
                    // Upload the Aadhar photos collected above; a failure here shouldn't block
                    // onboarding since the carpenter can retry from Profile later.
                    mainRepository.uploadIdDocuments(state.aadharFrontUri, state.aadharBackUri)
                    _uiState.update { it.copy(isLoading = false, registrationSuccess = true) }
                }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                else -> Unit
            }
        }
    }

    // Bank form fields
    fun onAccountNumberChanged(v: String) = _uiState.update { it.copy(accountNumber = v, bankAccountError = null) }
    fun onConfirmAccountNumberChanged(v: String) = _uiState.update { it.copy(confirmAccountNumber = v) }
    fun onIfscCodeChanged(v: String) = _uiState.update { it.copy(ifscCode = v.uppercase(), bankIfscError = null) }
    fun onAccountHolderNameChanged(v: String) = _uiState.update { it.copy(accountHolderName = v) }

    fun submitBankAccount() {
        val state = _uiState.value
        var hasError = false
        if (state.accountNumber.isBlank()) {
            _uiState.update { it.copy(bankAccountError = "Account number is required") }
            hasError = true
        }
        if (state.accountNumber != state.confirmAccountNumber) {
            _uiState.update { it.copy(bankAccountError = "Account numbers do not match") }
            hasError = true
        }
        if (!state.ifscCode.matches(Regex("[A-Z]{4}0[A-Z0-9]{6}"))) {
            _uiState.update { it.copy(bankIfscError = "Enter a valid IFSC code (e.g. SBIN0001234)") }
            hasError = true
        }
        if (hasError) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val request = BankAccountRequest(
                accountNumber = state.accountNumber,
                ifscCode = state.ifscCode,
                accountHolderName = state.accountHolderName,
            )
            when (val result = authRepository.submitBankAccount(request)) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, bankSubmitSuccess = true) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                else -> Unit
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }

    private fun registerFcmToken() {
        Firebase.messaging.token.addOnSuccessListener { fcmToken ->
            viewModelScope.launch { mainRepository.registerDeviceToken(fcmToken) }
        }
    }

    private fun isValidMobile(mobile: String) = mobile.matches(Regex("[6-9]\\d{9}"))
}