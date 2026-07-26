package com.elgen.rakshak.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.local.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
            // Single atomic read — both token and status come from the same DataStore snapshot,
            // preventing the intermediate NOT_LOGGED_IN flash that combine() can produce.
            sessionManager.sessionAuthState.collect { (token, status) ->
                _authState.value = when {
                    token.isNullOrBlank() -> SplashAuthState.NOT_LOGGED_IN
                    status == "PENDING_BANK" -> SplashAuthState.PENDING_BANK
                    status == "ACTIVE" || status == "PENDING_APPROVAL" || status == "SUSPENDED" -> SplashAuthState.ACTIVE
                    else -> SplashAuthState.NOT_LOGGED_IN
                }
            }
        }
    }
}
