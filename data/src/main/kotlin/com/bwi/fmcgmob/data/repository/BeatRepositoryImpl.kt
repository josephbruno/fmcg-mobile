package com.bwi.fmcgmob.data.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.data.mapper.toDomain
import com.bwi.fmcgmob.data.remote.FmcgApiService
import com.bwi.fmcgmob.data.remote.dto.VisitRequestDto
import com.bwi.fmcgmob.data.remote.safeApiCall
import com.bwi.fmcgmob.domain.model.Retailer
import com.bwi.fmcgmob.domain.model.VisitStatus
import com.bwi.fmcgmob.domain.repository.BeatRepository

class BeatRepositoryImpl(
    private val api: FmcgApiService,
) : BeatRepository {

    override suspend fun getTodayRetailers(): AppResult<List<Retailer>> =
        when (val result = safeApiCall { api.todayBeat() }) {
            is AppResult.Success -> AppResult.Success(result.data.map { it.toDomain() })
            is AppResult.Error -> result
        }

    override suspend fun markVisit(
        retailerId: Long,
        status: VisitStatus,
        notes: String?,
        lat: Double?,
        lng: Double?,
    ): AppResult<Unit> {
        val response = safeApiCall {
            api.markVisit(
                VisitRequestDto(
                    retailerId = retailerId,
                    status = status.apiValue,
                    notes = notes,
                    lat = lat,
                    lng = lng,
                ),
            )
        }
        return when (response) {
            is AppResult.Success -> AppResult.Success(Unit)
            is AppResult.Error -> response
        }
    }
}
