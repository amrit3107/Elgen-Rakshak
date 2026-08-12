package com.elgen.rakshak.ui.screens.scanhistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.models.ScanRecord
import com.elgen.rakshak.data.repository.MainRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScanHistoryUiState(
    val isLoading: Boolean = false,
    val scans: List<ScanRecord> = emptyList(),
    val walletPoints: Int = 0,
    val selectedFilter: String = "This Month",
    val error: String? = null,
)

@HiltViewModel
class ScanHistoryViewModel @Inject constructor(
    private val repository: MainRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanHistoryUiState())
    val uiState: StateFlow<ScanHistoryUiState> = _uiState.asStateFlow()

    init {
        val (from, to) = getDateRange(_uiState.value.selectedFilter)
        loadScans(from = from, to = to)
        viewModelScope.launch {
            when (val r = repository.getWallet()) {
                is Result.Success -> _uiState.update { it.copy(walletPoints = r.data.totalPoints) }
                else -> Unit
            }
        }
    }

    private fun loadScans(from: String? = null, to: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getScanHistory(fromDate = from, toDate = to)) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, scans = result.data.items) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                else -> Unit
            }
        }
    }

    fun onFilterSelected(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
        val (from, to) = getDateRange(filter)
        loadScans(from = from, to = to)
    }

    fun refresh() {
        val (from, to) = getDateRange(_uiState.value.selectedFilter)
        loadScans(from = from, to = to)
    }

    private fun getDateRange(filter: String): Pair<String?, String?> {
        val now = java.time.LocalDate.now()
        return when (filter) {
            "This Month" -> now.withDayOfMonth(1).toString() to now.toString()
            "Last 3 Months" -> now.minusMonths(3).toString() to now.toString()
            // "All": send an explicit wide range rather than omitting the params —
            // the backend treats a missing fromDate/toDate as "today" instead of "no filter".
            else -> EARLIEST_DATE to now.toString()
        }
    }

    companion object {
        private const val EARLIEST_DATE = "2026-01-01"
    }
}
