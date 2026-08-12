package com.elgen.rakshak.ui.screens.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.models.WalletCredit
import com.elgen.rakshak.data.models.WalletSummary
import com.elgen.rakshak.data.repository.MainRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WalletUiState(
    val isLoading: Boolean = false,
    val wallet: WalletSummary? = null,
    val credits: List<WalletCredit> = emptyList(),
    val filteredTotal: Int = 0,
    val selectedFilter: String = "This Month",
    val minReimbursementPoints: Int = SessionManager.DEFAULT_MIN_REIMBURSEMENT_POINTS,
    val error: String? = null,
)

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val repository: MainRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WalletUiState())
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    init {
        val (from, to) = getDateRange(_uiState.value.selectedFilter)
        loadWallet(from, to)
        viewModelScope.launch {
            sessionManager.minReimbursementPoints.collect { points ->
                _uiState.update { it.copy(minReimbursementPoints = points) }
            }
        }
    }

    private fun loadWallet(from: String? = null, to: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getWallet(from, to)) {
                is Result.Success -> {
                    val wallet = result.data
                    val credits = wallet.credits ?: emptyList()
                    val filteredTotal = credits.sumOf { it.points }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            wallet = wallet,
                            credits = credits,
                            filteredTotal = filteredTotal,
                        )
                    }
                }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                else -> Unit
            }
        }
    }

    fun onFilterSelected(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
        val (from, to) = getDateRange(filter)
        loadWallet(from, to)
    }

    fun retry() {
        val (from, to) = getDateRange(_uiState.value.selectedFilter)
        loadWallet(from, to)
    }

    private fun getDateRange(filter: String): Pair<String?, String?> {
        val now = java.time.LocalDate.now()
        return when (filter) {
            "This Month" -> now.withDayOfMonth(1).toString() to now.toString()
            "Last 3 Months" -> now.minusMonths(3).toString() to now.toString()
            "This Year" -> now.withDayOfYear(1).toString() to now.toString()
            // "All Time": send an explicit wide range rather than omitting the params —
            // the backend treats a missing fromDate/toDate as "today" instead of "no filter".
            else -> EARLIEST_DATE to now.toString()
        }
    }

    companion object {
        private const val EARLIEST_DATE = "2026-01-01"
    }
}
