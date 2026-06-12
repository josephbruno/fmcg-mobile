package com.bwi.fmcgmob.data.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.data.mapper.toDomain
import com.bwi.fmcgmob.data.remote.FmcgApiService
import com.bwi.fmcgmob.data.remote.safeApiCall
import com.bwi.fmcgmob.domain.model.NotificationItem
import com.bwi.fmcgmob.domain.repository.NotificationRepository

class NotificationRepositoryImpl(
    private val api: FmcgApiService,
) : NotificationRepository {

    override suspend fun getNotifications(): AppResult<List<NotificationItem>> =
        when (val result = safeApiCall { api.notifications() }) {
            is AppResult.Success -> AppResult.Success(result.data.data.map { it.toDomain() })
            is AppResult.Error -> result
        }

    override suspend fun getUnreadCount(): AppResult<Int> =
        when (val result = safeApiCall { api.unreadCount() }) {
            is AppResult.Success -> AppResult.Success(result.data.count)
            is AppResult.Error -> result
        }

    override suspend fun markAllRead(): AppResult<Unit> {
        val response = safeApiCall { api.markRead() }
        return when (response) {
            is AppResult.Success -> AppResult.Success(Unit)
            is AppResult.Error -> response
        }
    }
}
