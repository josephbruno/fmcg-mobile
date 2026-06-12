package com.bwi.fmcgmob.presentation.notifications

import androidx.compose.runtime.Immutable
import com.bwi.fmcgmob.domain.model.NotificationItem

@Immutable
data class NotificationsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val items: List<NotificationItem> = emptyList(),
)

sealed interface NotificationsIntent {
    data object Load : NotificationsIntent
    data object MarkAllRead : NotificationsIntent
}
