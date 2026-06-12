package com.bwi.fmcgmob.data.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.data.local.TokenStore
import com.bwi.fmcgmob.data.mapper.toDomain
import com.bwi.fmcgmob.data.remote.FmcgApiService
import com.bwi.fmcgmob.data.remote.dto.LoginRequestDto
import com.bwi.fmcgmob.data.remote.safeApiCall
import com.bwi.fmcgmob.domain.model.User
import com.bwi.fmcgmob.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val api: FmcgApiService,
    private val tokenStore: TokenStore,
) : AuthRepository {

    override suspend fun login(email: String, password: String): AppResult<User> {
        return when (val result = safeApiCall { api.login(LoginRequestDto(email, password)) }) {
            is AppResult.Success -> {
                val user = result.data.user.toDomain()
                tokenStore.saveSession(result.data.token, user)
                AppResult.Success(user)
            }
            is AppResult.Error -> result
        }
    }

    override suspend fun logout(): AppResult<Unit> {
        safeApiCall { api.logout() }
        tokenStore.clear()
        return AppResult.Success(Unit)
    }

    override suspend fun getCurrentUser(): AppResult<User> {
        return when (val result = safeApiCall { api.me() }) {
            is AppResult.Success -> {
                val user = result.data.toDomain()
                val token = tokenStore.getToken()
                if (token != null) tokenStore.saveSession(token, user)
                AppResult.Success(user)
            }
            is AppResult.Error -> result
        }
    }

    override suspend fun getStoredUser(): User? = tokenStore.getUser()

    override suspend fun isLoggedIn(): Boolean = tokenStore.isLoggedIn()
}
