package com.elgen.rakshak.ui.screens.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.models.RegisterCarpenterRequest
import com.elgen.rakshak.data.repository.MainRepository
import com.elgen.rakshak.data.repository.PincodeRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditProfileUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val mobile: String = "",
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
    // Holds either a remote URL (String, already uploaded) or a freshly picked local Uri
    // (optimistic preview while the upload is in flight).
    val aadharFrontImage: Any? = null,
    val aadharBackImage: Any? = null,
    val isUploadingAadharFront: Boolean = false,
    val isUploadingAadharBack: Boolean = false,
    val fullNameError: String? = null,
    val addressError: String? = null,
    val cityError: String? = null,
    val pinCodeError: String? = null,
    val error: String? = null,
)

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val repository: MainRepository,
    private val pincodeRepository: PincodeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    private var pinCodeLookupJob: Job? = null

    init { loadProfile() }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getProfile()) {
                is Result.Success -> {
                    val profile = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            mobile = profile.mobile,
                            fullName = profile.fullName,
                            email = profile.email ?: "",
                            addressLine1 = profile.addressLine1 ?: "",
                            addressLine2 = profile.addressLine2 ?: "",
                            city = profile.city ?: "",
                            state = profile.state ?: "",
                            pinCode = profile.pinCode ?: "",
                            aadharFrontImage = profile.aadharFrontUrl,
                            aadharBackImage = profile.aadharBackUrl,
                        )
                    }
                }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                else -> Unit
            }
        }
    }

    fun onFullNameChanged(value: String) = _uiState.update { it.copy(fullName = value, fullNameError = null) }
    fun onEmailChanged(value: String) = _uiState.update { it.copy(email = value) }
    fun onAddressLine1Changed(value: String) = _uiState.update { it.copy(addressLine1 = value, addressError = null) }
    fun onAddressLine2Changed(value: String) = _uiState.update { it.copy(addressLine2 = value) }
    // City is always a dropdown — its options come from the PIN lookup
    // (locality names for that pincode) when auto-filled, or from the curated
    // per-state list once State/District fall back to manual entry.
    fun onCityChanged(value: String) = _uiState.update { it.copy(city = value, cityError = null) }
    // State/District are only manually editable once a PIN lookup has failed
    // (isAddressAutoFilled == false); State is picked first, District and City
    // are then scoped to that State, so changing State clears any stale picks.
    fun onStateChanged(value: String) =
        _uiState.update { it.copy(state = value, district = "", city = "", cityError = null) }
    fun onDistrictChanged(value: String) = _uiState.update { it.copy(district = value) }

    fun onPinCodeChanged(value: String) {
        if (value.length > 6 || !value.all { it.isDigit() }) return
        _uiState.update { it.copy(pinCode = value, pinCodeError = null) }
        pinCodeLookupJob?.cancel()
        if (value.length == 6) {
            lookupPinCode(value)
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

    // Document uploads are independent of saveProfile() — the endpoint is multipart, not
    // part of the RegisterCarpenterRequest JSON body — so each pick uploads immediately.
    fun onAadharFrontPicked(uri: Uri) {
        _uiState.update { it.copy(aadharFrontImage = uri, isUploadingAadharFront = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.uploadIdDocuments(aadharFrontUri = uri)) {
                is Result.Success -> _uiState.update {
                    it.copy(isUploadingAadharFront = false, aadharFrontImage = result.data.aadharFrontUrl)
                }
                is Result.Error -> _uiState.update { it.copy(isUploadingAadharFront = false, error = result.message) }
                else -> Unit
            }
        }
    }

    fun onAadharBackPicked(uri: Uri) {
        _uiState.update { it.copy(aadharBackImage = uri, isUploadingAadharBack = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.uploadIdDocuments(aadharBackUri = uri)) {
                is Result.Success -> _uiState.update {
                    it.copy(isUploadingAadharBack = false, aadharBackImage = result.data.aadharBackUrl)
                }
                is Result.Error -> _uiState.update { it.copy(isUploadingAadharBack = false, error = result.message) }
                else -> Unit
            }
        }
    }

    fun saveProfile() {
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
        if (hasError) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            val request = RegisterCarpenterRequest(
                fullName = state.fullName.trim(),
                mobile = state.mobile,
                email = state.email.trim().ifBlank { null },
                addressLine1 = state.addressLine1.trim(),
                addressLine2 = state.addressLine2.trim().ifBlank { null },
                city = state.city.trim(),
                state = state.state,
                pinCode = state.pinCode,
            )
            when (val result = repository.updateProfile(request)) {
                is Result.Success -> _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
                is Result.Error -> _uiState.update { it.copy(isSaving = false, error = result.message) }
                else -> Unit
            }
        }
    }
}
