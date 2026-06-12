package com.bwi.fmcgmob.domain.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): AppResult<User>
    suspend fun logout(): AppResult<Unit>
    suspend fun getCurrentUser(): AppResult<User>
    suspend fun getStoredUser(): User?
    suspend fun isLoggedIn(): Boolean
}
