package com.elgen.rakshak.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.local.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SplashAuthState { LOADING, NOT_LOGGED_IN, PENDING_BANK, ACTIVE }

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _authState = MutableStateFlow(SplashAuthState.LOADING)
    val authState: StateFlow<SplashAuthState> = _authState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.authToken,
                sessionManager.accountStatus,
            ) { token, status ->
                when {
                    token.isNullOrBlank() -> SplashAuthState.NOT_LOGGED_IN
                    status == "ACTIVE" -> SplashAuthState.ACTIVE
                    status == "PENDING_BANK" || status == "PENDING_APPROVAL" -> SplashAuthState.PENDING_BANK
                    else -> SplashAuthState.NOT_LOGGED_IN
                }
            }.collect { _authState.value = it }
        }
    }
}
