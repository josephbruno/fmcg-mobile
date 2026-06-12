package com.bwi.fmcgmob.domain.usecase.auth

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.User
import com.bwi.fmcgmob.domain.repository.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): AppResult<User> {
        if (email.isBlank() || password.isBlank()) {
            return AppResult.Error("Email and password are required")
        }
        val result = authRepository.login(email.trim(), password)
        return when (result) {
            is AppResult.Success -> {
                if (result.data.role != SALESMAN_ROLE) {
                    authRepository.logout()
                    AppResult.Error("This app is for salesmen only")
                } else {
                    result
                }
            }
            is AppResult.Error -> result
        }
    }

    companion object {
        const val SALESMAN_ROLE = "salesman"
    }
}
