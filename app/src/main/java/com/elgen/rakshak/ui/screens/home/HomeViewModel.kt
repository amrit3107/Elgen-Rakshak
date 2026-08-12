package com.elgen.rakshak.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.BuildConfig
import com.elgen.rakshak.data.local.SessionManager
import com.elgen.rakshak.data.models.Banner
import com.elgen.rakshak.data.models.HomeStats
import com.elgen.rakshak.data.repository.MainRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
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
    val unreadNotificationCount: Int = 0,
    val banners: List<Banner> = emptyList(),
    val stats: HomeStats? = null,
    val selectedFilter: String = "This Month",
    val error: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MainRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadData() = loadStats(_uiState.value.selectedFilter)

    fun onFilterSelected(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
        loadStats(filter)
    }

    private fun loadStats(filter: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val name = sessionManager.userName.firstOrNull() ?: ""
            _uiState.update { it.copy(userName = name) }

            launch {
                when (val result = repository.getBanners()) {
                    // Empty data (no banners configured yet on the backend) falls back to the
                    // default set too, same as a failed call.
                    is Result.Success -> _uiState.update { it.copy(banners = result.data.ifEmpty { defaultBanners() }) }
                    else -> _uiState.update { it.copy(banners = defaultBanners()) }
                }
            }

            val (from, to) = getDateRange(filter)

            // /carpenters/me/stats does not exist — source stats from wallet + scan history.
            val walletDeferred = async { repository.getWallet() }
            val scansDeferred = async { repository.getScanHistory(fromDate = from, toDate = to, page = 1, limit = 100) }
            val notifDeferred = async { repository.getNotifications(unreadOnly = true) }

            val walletResult = (walletDeferred.await() as? Result.Success)?.data
            val walletPts = walletResult?.totalPoints ?: 0
            val scansResult = (scansDeferred.await() as? Result.Success)?.data
            val scanCount = scansResult?.total ?: 0
            val periodPoints = scansResult?.items?.sumOf { it.pointsEarned } ?: 0
            // "All" has an exact lifetime total from the wallet endpoint; month-scoped filters sum the fetched page.
            val totalEarned = if (filter == "All") (walletResult?.stats?.totalEarnedPoints ?: periodPoints) else periodPoints
            val unreadCount = (notifDeferred.await() as? Result.Success)?.data?.total ?: 0

            _uiState.update {
                it.copy(
                    stats = HomeStats(totalScans = scanCount, totalPoints = totalEarned, walletPoints = walletPts),
                    walletPoints = walletPts,
                    unreadNotificationCount = unreadCount,
                    isLoading = false,
                )
            }
        }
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

    // Fallback shown until the backend `banners` endpoint returns real content. These are the
    // actual Elgen marketing creatives, bundled locally (res/drawable-xxxhdpi) and referenced
    // via an android.resource:// URI so they flow through the same Coil AsyncImage path as a
    // real network banner — HomeScreen's rendering code doesn't need to know the difference.
    private fun defaultBanners() = listOf(
        Banner(
            id = "default-1",
            imageUrl = "android.resource://${BuildConfig.APPLICATION_ID}/drawable/banner_guru_purnima_1",
            title = "A True Guru Builds. We Provide The Foundation.",
            linkUrl = null,
        ),
        Banner(
            id = "default-2",
            imageUrl = "android.resource://${BuildConfig.APPLICATION_ID}/drawable/banner_guru_purnima_2",
            title = "Crafted With Excellence, Built For Generations.",
            linkUrl = null,
        ),
        // TEST-ONLY: exercises the video-banner render path until a real video creative exists.
        Banner(
            id = "default-3",
            imageUrl = "",
            videoUrl = "https://dafit.beatxp.com/mainHomeScreen/Temp/640%20x%20380-2.mp4",
            title = null,
            linkUrl = null,
        ),
    )

    companion object {
        private const val EARLIEST_DATE = "2026-01-01"
    }
}
