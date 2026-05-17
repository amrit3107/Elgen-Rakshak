package com.elgen.rakshak.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.local.AdminSessionManager
import com.elgen.rakshak.data.models.AdminDashboard
import com.elgen.rakshak.data.repository.AdminRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminDashboardUiState(
    val isLoading: Boolean = false,
    val adminName: String = "",
    val adminRoles: List<String> = emptyList(),
    val dashboard: AdminDashboard? = null,
    val error: String? = null,
    val loggedOut: Boolean = false,
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val repository: AdminRepository,
    private val sessionManager: AdminSessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val name = sessionManager.adminName.firstOrNull() ?: ""
            val roles = sessionManager.adminRoles.firstOrNull() ?: emptyList()
            _uiState.update { it.copy(adminName = name, adminRoles = roles) }
            when (val result = repository.getDashboard()) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, dashboard = result.data) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                is Result.Loading -> Unit
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _uiState.update { it.copy(loggedOut = true) }
        }
    }
}
