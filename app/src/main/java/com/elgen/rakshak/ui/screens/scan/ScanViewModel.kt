package com.elgen.rakshak.ui.screens.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.repository.MainRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScanResultData(
    val productName: String,
    val productSku: String,
    val pointsAwarded: Int,
    val totalPoints: Int,
    val scanId: String,
)

data class ScanUiState(
    val isScanning: Boolean = false,
    val scanResult: ScanResultData? = null,
    val error: String? = null,
)

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val repository: MainRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun processScan(qrCode: String) {
        if (_uiState.value.isScanning) return
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true, error = null) }
            when (val result = repository.scanQr(qrCode, null, null)) {
                is Result.Success -> {
                    val data = result.data
                    _uiState.update {
                        it.copy(
                            isScanning = false,
                            scanResult = ScanResultData(
                                productName = data.productName,
                                productSku = data.productSku,
                                pointsAwarded = data.pointsAwarded,
                                totalPoints = data.wallet?.accumulatedPoints ?: 0,
                                scanId = data.scanId,
                            ),
                        )
                    }
                }
                is Result.Error -> _uiState.update {
                    it.copy(isScanning = false, error = result.message)
                }
                else -> Unit
            }
        }
    }

    fun dismissResult() = _uiState.update { it.copy(scanResult = null) }
    fun dismissError() = _uiState.update { it.copy(error = null) }
}
