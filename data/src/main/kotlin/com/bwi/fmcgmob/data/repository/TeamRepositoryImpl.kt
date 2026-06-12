package com.bwi.fmcgmob.data.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.data.mapper.toDomain
import com.bwi.fmcgmob.data.remote.FmcgApiService
import com.bwi.fmcgmob.data.remote.dto.CreateRetailerRequestDto
import com.bwi.fmcgmob.data.remote.safeApiCall
import com.bwi.fmcgmob.domain.model.TeamRetailer
import com.bwi.fmcgmob.domain.repository.TeamRepository

class TeamRepositoryImpl(
    private val api: FmcgApiService,
) : TeamRepository {

    override suspend fun getMyRetailers(): AppResult<List<TeamRetailer>> =
        when (val result = safeApiCall { api.myRetailers() }) {
            is AppResult.Success -> AppResult.Success(result.data.map { it.toDomain() })
            is AppResult.Error -> result
        }

    override suspend fun createRetailer(
        name: String,
        email: String,
        phone: String?,
        address: String?,
        password: String?,
    ): AppResult<TeamRetailer> =
        when (
            val result = safeApiCall {
                api.createRetailer(
                    CreateRetailerRequestDto(
                        name = name,
                        email = email,
                        phone = phone,
                        address = address,
                        password = password,
                    ),
                )
            }
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toDomain())
            is AppResult.Error -> result
        }
}
