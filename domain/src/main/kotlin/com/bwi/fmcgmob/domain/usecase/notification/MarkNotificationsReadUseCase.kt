package com.bwi.fmcgmob.domain.usecase.notification

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.repository.NotificationRepository

class MarkNotificationsReadUseCase(private val notificationRepository: NotificationRepository) {
    suspend operator fun invoke(): AppResult<Unit> = notificationRepository.markAllRead()
}
