package com.elgen.rakshak.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.models.Banner
import com.elgen.rakshak.data.models.HomeStats
import com.elgen.rakshak.data.repository.MainRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val userName: String = "",
    val walletPoints: Int = 0,
    val banners: List<Banner> = emptyList(),
    val stats: HomeStats? = null,
    val error: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MainRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val name = sessionManager.userName.firstOrNull() ?: ""
            _uiState.update { it.copy(userName = name) }

            launch {
                when (val result = repository.getBanners()) {
                    is Result.Success -> _uiState.update { it.copy(banners = result.data) }
                    else -> _uiState.update { it.copy(banners = mockBanners()) }
                }
            }

            launch {
                when (val result = repository.getHomeStats()) {
                    is Result.Success -> _uiState.update {
                        it.copy(
                            stats = result.data,
                            walletPoints = result.data.walletPoints,
                            isLoading = false,
                        )
                    }
                    else -> _uiState.update {
                        it.copy(
                            stats = HomeStats(0, 0, 0),
                            isLoading = false,
                        )
                    }
                }
            }
        }
    }

    private fun mockBanners() = listOf(
        Banner("1", "", "Welcome to Elgen Rakshak", null),
        Banner("2", "", "Scan QR codes to earn points", null),
        Banner("3", "", "Redeem points for cash rewards", null),
    )
}
