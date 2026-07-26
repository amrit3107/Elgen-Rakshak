package com.elgen.rakshak.ui.screens.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    val error: String? = null,
)

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val repository: MainRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WalletUiState())
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    init { loadWallet() }

    private fun loadWallet(from: String? = null, to: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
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

    private fun getDateRange(filter: String): Pair<String?, String?> {
        val now = java.time.LocalDate.now()
        return when (filter) {
            "This Month" -> now.withDayOfMonth(1).toString() to now.toString()
            "Last 3 Months" -> now.minusMonths(3).toString() to now.toString()
            "This Year" -> now.withDayOfYear(1).toString() to now.toString()
            else -> null to null
        }
    }
}
