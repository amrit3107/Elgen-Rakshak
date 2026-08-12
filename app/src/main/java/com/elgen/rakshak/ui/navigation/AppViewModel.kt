package com.elgen.rakshak.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.BuildConfig
import com.elgen.rakshak.data.local.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class UpdateSeverity { NONE, FLEXIBLE, FORCE }

data class AppUpdateState(
    val severity: UpdateSeverity = UpdateSeverity.NONE,
    val latestVersionCode: Int? = null,
)

@HiltViewModel
class AppViewModel @Inject constructor(
    private val sessionManager: SessionManager,
) : ViewModel() {
    val carpenterLogoutEvent: SharedFlow<Unit> = sessionManager.logoutEvent

    private val _deepLinkRoute = MutableStateFlow<String?>(null)
    val deepLinkRoute: StateFlow<String?> = _deepLinkRoute.asStateFlow()

    private val _updateState = MutableStateFlow(AppUpdateState())
    val updateState: StateFlow<AppUpdateState> = _updateState.asStateFlow()

    // In-memory only — a flexible update stays dismissed for this app session, but is
    // shown again on the next cold start until the user actually updates.
    private var flexibleUpdateDismissed = false

    init {
        viewModelScope.launch {
            combine(
                sessionManager.latestVersionCode,
                sessionManager.minimumSupportedVersionCode,
                sessionManager.forceUpdate,
            ) { latest, minimumSupported, forceUpdate ->
                resolveUpdateSeverity(BuildConfig.VERSION_CODE, latest, minimumSupported, forceUpdate) to latest
            }.collect { (severity, latest) ->
                val effectiveSeverity = if (severity == UpdateSeverity.FLEXIBLE && flexibleUpdateDismissed) {
                    UpdateSeverity.NONE
                } else {
                    severity
                }
                _updateState.update { it.copy(severity = effectiveSeverity, latestVersionCode = latest) }
            }
        }
    }

    fun dismissFlexibleUpdate() {
        flexibleUpdateDismissed = true
        _updateState.update {
            if (it.severity == UpdateSeverity.FLEXIBLE) it.copy(severity = UpdateSeverity.NONE) else it
        }
    }

    fun onNotificationDeepLink(eventType: String) {
        _deepLinkRoute.value = when (eventType) {
            "QR_SCAN_POINTS_CREDITED" -> "wallet"
            "REIMBURSEMENT_UPDATED" -> "reimbursement"
            "CHANGE_REQUEST_UPDATED", "CARPENTER_STATUS_UPDATED" -> "profile"
            else -> return
        }
    }

    fun clearDeepLink() {
        _deepLinkRoute.value = null
    }
}

// minimumSupportedVersionCode drives a hard block (the installed build can no longer talk to
// the backend correctly); forceUpdate is a server-side override to force even a merely-outdated
// (but still supported) install to update immediately.
private fun resolveUpdateSeverity(
    currentVersionCode: Int,
    latestVersionCode: Int?,
    minimumSupportedVersionCode: Int?,
    forceUpdate: Boolean,
): UpdateSeverity {
    if (minimumSupportedVersionCode != null && currentVersionCode < minimumSupportedVersionCode) {
        return UpdateSeverity.FORCE
    }
    if (latestVersionCode != null && currentVersionCode < latestVersionCode) {
        return if (forceUpdate) UpdateSeverity.FORCE else UpdateSeverity.FLEXIBLE
    }
    return UpdateSeverity.NONE
}
