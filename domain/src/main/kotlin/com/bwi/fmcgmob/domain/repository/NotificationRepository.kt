package com.bwi.fmcgmob.domain.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.NotificationItem

interface NotificationRepository {
    suspend fun getNotifications(): AppResult<List<NotificationItem>>
    suspend fun getUnreadCount(): AppResult<Int>
    suspend fun markAllRead(): AppResult<Unit>
}
