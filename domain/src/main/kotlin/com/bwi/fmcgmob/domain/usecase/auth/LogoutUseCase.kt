package com.bwi.fmcgmob.domain.usecase.auth

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.repository.AuthRepository

class LogoutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(): AppResult<Unit> = authRepository.logout()
}
