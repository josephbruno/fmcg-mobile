package com.bwi.fmcgmob.presentation.notifications

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.usecase.notification.GetNotificationsUseCase
import com.bwi.fmcgmob.domain.usecase.notification.MarkNotificationsReadUseCase
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val markNotificationsReadUseCase: MarkNotificationsReadUseCase,
) : ViewModel() {

    var state by mutableStateOf(NotificationsUiState())
        private set

    init {
        onIntent(NotificationsIntent.Load)
    }

    fun onIntent(intent: NotificationsIntent) {
        when (intent) {
            NotificationsIntent.Load -> load()
            NotificationsIntent.MarkAllRead -> markRead()
        }
    }

    private fun load() {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)
            when (val result = getNotificationsUseCase()) {
                is AppResult.Success -> state = state.copy(isLoading = false, items = result.data)
                is AppResult.Error -> state = state.copy(isLoading = false, error = result.message)
            }
        }
    }

    private fun markRead() {
        viewModelScope.launch {
            markNotificationsReadUseCase()
            load()
        }
    }
}
