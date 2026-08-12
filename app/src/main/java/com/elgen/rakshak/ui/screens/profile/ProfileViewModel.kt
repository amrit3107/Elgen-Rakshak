package com.elgen.rakshak.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.models.AccountStatus
import com.elgen.rakshak.data.models.CarpenterProfile
import com.elgen.rakshak.data.repository.AuthRepository
import com.elgen.rakshak.data.repository.MainRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = false,
    val profile: CarpenterProfile? = null,
    val walletPoints: Int = 0,
    val supportWhatsappNumber: String = SessionManager.DEFAULT_SUPPORT_WHATSAPP_NUMBER,
    val error: String? = null,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: MainRepository,
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.supportWhatsappNumber.collect { number ->
                _uiState.update { it.copy(supportWhatsappNumber = number) }
            }
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = repository.getProfile()) {
                is Result.Success -> {
                    var profile = result.data
                    // If profile has no bank account but user has submitted one,
                    // fetch it separately via /bank-accounts/me
                    if (profile.bankAccount == null && profile.status != AccountStatus.PENDING_BANK) {
                        val bankResult = repository.getBankAccount()
                        if (bankResult is Result.Success) {
                            profile = profile.copy(bankAccount = bankResult.data)
                        }
                    }
                    // Keep session status in sync with the latest profile status
                    profile.status?.name?.let { sessionManager.updateStatus(it) }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            profile = profile,
                            walletPoints = profile.walletPoints,
                        )
                    }
                }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                else -> Unit
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
