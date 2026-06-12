package com.bwi.fmcgmob.domain.usecase.auth

import com.bwi.fmcgmob.domain.repository.AuthRepository

class GetSessionUseCase(private val authRepository: AuthRepository) {
    suspend fun isLoggedIn(): Boolean = authRepository.isLoggedIn()
    suspend fun getCachedUser() = authRepository.getStoredUser()
}
