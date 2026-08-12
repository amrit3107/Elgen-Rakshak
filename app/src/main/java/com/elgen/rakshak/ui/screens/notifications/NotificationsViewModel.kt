package com.elgen.rakshak.ui.screens.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elgen.rakshak.data.models.Notification
import com.elgen.rakshak.data.repository.MainRepository
import com.elgen.rakshak.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationsUiState(
    val isLoading: Boolean = false,
    val notifications: List<Notification> = emptyList(),
    val error: String? = null,
)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val repository: MainRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getNotifications()) {
                is Result.Success -> _uiState.update {
                    it.copy(isLoading = false, notifications = result.data.items)
                }
                is Result.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
                else -> Unit
            }
        }
    }

    fun markRead(id: String) {
        viewModelScope.launch {
            val result = repository.markNotificationRead(id)
            if (result is Result.Success) {
                _uiState.update { state ->
                    state.copy(
                        notifications = state.notifications.map { n ->
                            if (n.id == id) n.copy(isReadRaw = "true") else n
                        },
                    )
                }
            }
        }
    }
}
