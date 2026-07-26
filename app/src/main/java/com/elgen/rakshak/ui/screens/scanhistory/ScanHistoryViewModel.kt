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
    val error: String? = null,
)

@HiltViewModel
class ScanHistoryViewModel @Inject constructor(
    private val repository: MainRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanHistoryUiState())
    val uiState: StateFlow<ScanHistoryUiState> = _uiState.asStateFlow()

    init {
        loadScans()
        viewModelScope.launch {
            when (val r = repository.getWallet()) {
                is Result.Success -> _uiState.update { it.copy(walletPoints = r.data.totalPoints) }
                else -> Unit
            }
        }
    }

    fun loadScans(from: String? = null, to: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getScanHistory(fromDate = from, toDate = to)) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, scans = result.data.items) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                else -> Unit
            }
        }
    }

    fun refresh() = loadScans()
}
