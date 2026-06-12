package com.bwi.fmcgmob.domain.usecase.notification

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.NotificationItem
import com.bwi.fmcgmob.domain.repository.NotificationRepository

class GetNotificationsUseCase(private val notificationRepository: NotificationRepository) {
    suspend operator fun invoke(): AppResult<List<NotificationItem>> =
        notificationRepository.getNotifications()
}
