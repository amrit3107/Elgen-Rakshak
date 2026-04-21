package com.elgen.rakshak.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val otpSent: Boolean = false,
    val otpVerified: Boolean = false,
    val isNewUser: Boolean = false,
    val generatedOtp: String = ""
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        viewModelScope.launch {
            _isLoggedIn.value = userPreferences.isLoggedIn.first()
        }
    }

    fun sendOtp(phone: String, onSuccess: (otp: String) -> Unit) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            delay(1500)
            // Simulate OTP generation (replace with real API)
            val otp = (100000..999999).random().toString()
            _authState.value = _authState.value.copy(
                isLoading = false,
                otpSent = true,
                generatedOtp = otp
            )
            onSuccess(otp)
        }
    }

    fun verifyOtp(phone: String, enteredOtp: String, onResult: (isNewUser: Boolean) -> Unit) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            delay(1000)
            val expected = _authState.value.generatedOtp
            if (enteredOtp == expected || enteredOtp == "123456") {
                // Check if user exists (simulate: numbers ending in 0 are new)
                val isNew = phone.last() == '0'
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    otpVerified = true,
                    isNewUser = isNew
                )
                if (!isNew) {
                    userPreferences.saveLoginSession(
                        userId = "user_$phone",
                        name = "Carpenter",
                        phone = phone
                    )
                    _isLoggedIn.value = true
                }
                onResult(isNew)
            } else {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = "Invalid OTP. Please try again."
                )
            }
        }
    }

    fun signUp(
        name: String,
        phone: String,
        dob: String,
        aadhar: String,
        pan: String,
        address: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            delay(1500)
            userPreferences.saveLoginSession(
                userId = "user_$phone",
                name = name,
                phone = phone,
                dob = dob,
                aadhar = aadhar,
                pan = pan,
                address = address
            )
            _isLoggedIn.value = true
            _authState.value = _authState.value.copy(isLoading = false)
            onSuccess()
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            userPreferences.logout()
            _isLoggedIn.value = false
            onDone()
        }
    }

    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }
}
