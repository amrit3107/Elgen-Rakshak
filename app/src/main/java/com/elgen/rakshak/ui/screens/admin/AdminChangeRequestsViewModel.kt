package com.elgen.rakshak.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.models.AdminChangeRequest
import com.elgen.rakshak.data.repository.AdminRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminChangeRequestsUiState(
    val isLoading: Boolean = false,
    val items: List<AdminChangeRequest> = emptyList(),
    val filterType: String? = null,
    val filterStatus: String? = "PENDING",
    val actioningId: String? = null,
    val error: String? = null,
    val successMessage: String? = null,
)

@HiltViewModel
class AdminChangeRequestsViewModel @Inject constructor(
    private val repository: AdminRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminChangeRequestsUiState())
    val uiState: StateFlow<AdminChangeRequestsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val state = _uiState.value
            when (val result = repository.getChangeRequests(status = state.filterStatus, type = state.filterType)) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, items = result.data.items) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                is Result.Loading -> Unit
            }
        }
    }

    fun setFilterType(type: String?) {
        _uiState.update { it.copy(filterType = type) }
        load()
    }

    fun setFilterStatus(status: String?) {
        _uiState.update { it.copy(filterStatus = status) }
        load()
    }

    fun approve(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(actioningId = id, error = null) }
            when (val result = repository.actionChangeRequest(id, "APPROVE")) {
                is Result.Success -> {
                    _uiState.update { it.copy(actioningId = null, successMessage = "Request approved") }
                    load()
                }
                is Result.Error -> _uiState.update { it.copy(actioningId = null, error = result.message) }
                is Result.Loading -> Unit
            }
        }
    }

    fun reject(id: String, note: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(actioningId = id, error = null) }
            when (val result = repository.actionChangeRequest(id, "REJECT", note)) {
                is Result.Success -> {
                    _uiState.update { it.copy(actioningId = null, successMessage = "Request rejected") }
                    load()
                }
                is Result.Error -> _uiState.update { it.copy(actioningId = null, error = result.message) }
                is Result.Loading -> Unit
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}
