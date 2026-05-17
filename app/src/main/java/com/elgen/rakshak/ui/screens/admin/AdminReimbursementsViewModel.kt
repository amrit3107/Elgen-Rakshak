package com.elgen.rakshak.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.models.AdminReimbursementItem
import com.elgen.rakshak.data.repository.AdminRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminReimbursementsUiState(
    val isLoading: Boolean = false,
    val items: List<AdminReimbursementItem> = emptyList(),
    val filterStatus: String? = "PENDING",
    val actioningId: String? = null,
    val error: String? = null,
    val successMessage: String? = null,
)

@HiltViewModel
class AdminReimbursementsViewModel @Inject constructor(
    private val repository: AdminRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminReimbursementsUiState())
    val uiState: StateFlow<AdminReimbursementsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val state = _uiState.value
            when (val result = repository.getReimbursements(status = state.filterStatus)) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, items = result.data.items) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                is Result.Loading -> Unit
            }
        }
    }

    fun setFilterStatus(status: String?) {
        _uiState.update { it.copy(filterStatus = status) }
        load()
    }

    fun approve(id: String, transactionId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(actioningId = id, error = null) }
            when (val result = repository.actionReimbursement(id, "APPROVE", transactionId = transactionId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(actioningId = null, successMessage = "Reimbursement approved") }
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
            when (val result = repository.actionReimbursement(id, "REJECT", rejectionNote = note)) {
                is Result.Success -> {
                    _uiState.update { it.copy(actioningId = null, successMessage = "Reimbursement rejected") }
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
