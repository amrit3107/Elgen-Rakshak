package com.elgen.rakshak.ui.screens.splash

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.repository.MainRepository
import com.elgen.rakshak.data.repository.Result
import com.elgen.rakshak.util.AppIconManager
import com.elgen.rakshak.util.AppIconTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SplashAuthState { LOADING, NOT_LOGGED_IN, PENDING_BANK, ACTIVE }

@HiltViewModel
class SplashViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sessionManager: SessionManager,
    private val repository: MainRepository,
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
        fetchVersionConfig()
    }

    // Fetched once per app start, independent of login state, and cached in SessionManager —
    // doesn't block auth routing above; screens keep using the last-cached (or default) values
    // if this fails.
    private fun fetchVersionConfig() {
        viewModelScope.launch {
            val result = repository.getVersionConfig()
            if (result is Result.Success) {
                sessionManager.saveVersionConfig(
                    supportWhatsappNumber = result.data.supportWhatsappNumber,
                    minReimbursementPoints = result.data.minReimbursementPoints,
                    latestVersionCode = result.data.latestVersionCode,
                    minimumSupportedVersionCode = result.data.minimumSupportedVersionCode,
                    forceUpdate = result.data.forceUpdate,
                )
                applyIconThemeIfChanged(AppIconTheme.fromKey(result.data.iconTheme))
            }
        }
    }

    private suspend fun applyIconThemeIfChanged(theme: AppIconTheme) {
        if (sessionManager.appliedIconTheme.first() == theme.name) return
        AppIconManager.applyTheme(context, theme)
        sessionManager.saveAppliedIconTheme(theme.name)
    }
}
