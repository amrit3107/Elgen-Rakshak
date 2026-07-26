package com.elgen.rakshak.ui.screens.reimbursement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.models.Reimbursement
import com.elgen.rakshak.data.models.ReimbursementStatus
import com.elgen.rakshak.data.repository.MainRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReimbursementUiState(
    val isLoading: Boolean = false,
    val isRaising: Boolean = false,
    val reimbursements: List<Reimbursement> = emptyList(),
    val availablePoints: Int = 0,
    val totalApproved: Double = 0.0,
    val approvedCount: Int = 0,
    val selectedFilter: String = "This Month",
    val error: String? = null,
    val successMessage: String? = null,
)

@HiltViewModel
class ReimbursementViewModel @Inject constructor(
    private val repository: MainRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReimbursementUiState())
    val uiState: StateFlow<ReimbursementUiState> = _uiState.asStateFlow()

    init {
        loadReimbursements()
        viewModelScope.launch {
            when (val r = repository.getProfile()) {
                is Result.Success -> _uiState.update { it.copy(availablePoints = r.data.walletPoints) }
                else -> Unit
            }
        }
    }

    private fun loadReimbursements(from: String? = null, to: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = repository.getReimbursements(fromDate = from, toDate = to)) {
                is Result.Success -> {
                    val list = result.data.items
                    val approved = list.filter { it.status == ReimbursementStatus.APPROVED }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            reimbursements = list,
                            totalApproved = approved.sumOf { r -> r.inrValue },
                            approvedCount = approved.size,
                        )
                    }
                }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                else -> Unit
            }
        }
    }

    fun raiseReimbursement(points: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRaising = true) }
            when (val result = repository.raiseReimbursement(points)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isRaising = false, successMessage = "Reimbursement request raised successfully!") }
                    loadReimbursements()
                }
                is Result.Error -> _uiState.update { it.copy(isRaising = false, error = result.message) }
                else -> Unit
            }
        }
    }

    fun consumeSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }

    fun onFilterSelected(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
        val (from, to) = getDateRange(filter)
        loadReimbursements(from = from, to = to)
    }

    private fun getDateRange(filter: String): Pair<String?, String?> {
        val now = java.time.LocalDate.now()
        return when (filter) {
            "This Month" -> now.withDayOfMonth(1).toString() to now.toString()
            "Last 3 Months" -> now.minusMonths(3).toString() to now.toString()
            else -> null to null
        }
    }
}
