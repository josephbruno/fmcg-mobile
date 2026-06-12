package com.bwi.fmcgmob.data.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.data.mapper.toDomain
import com.bwi.fmcgmob.data.remote.FmcgApiService
import com.bwi.fmcgmob.data.remote.dto.CheckInRequestDto
import com.bwi.fmcgmob.data.remote.safeApiCall
import com.bwi.fmcgmob.domain.model.Attendance
import com.bwi.fmcgmob.domain.repository.AttendanceRepository

class AttendanceRepositoryImpl(
    private val api: FmcgApiService,
) : AttendanceRepository {

    override suspend fun checkIn(lat: Double?, lng: Double?): AppResult<Attendance> =
        when (val result = safeApiCall { api.checkIn(CheckInRequestDto(lat, lng)) }) {
            is AppResult.Success -> AppResult.Success(result.data.toDomain())
            is AppResult.Error -> result
        }

    override suspend fun checkOut(): AppResult<Attendance> =
        when (val result = safeApiCall { api.checkOut() }) {
            is AppResult.Success -> AppResult.Success(result.data.toDomain())
            is AppResult.Error -> result
        }
}
