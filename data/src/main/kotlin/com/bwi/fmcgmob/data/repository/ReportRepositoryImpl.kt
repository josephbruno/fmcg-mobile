package com.bwi.fmcgmob.data.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.data.mapper.toDomain
import com.bwi.fmcgmob.data.remote.FmcgApiService
import com.bwi.fmcgmob.data.remote.safeApiCall
import com.bwi.fmcgmob.domain.model.DailyReport
import com.bwi.fmcgmob.domain.repository.ReportRepository

class ReportRepositoryImpl(
    private val api: FmcgApiService,
) : ReportRepository {

    override suspend fun getDailyReport(): AppResult<DailyReport> =
        when (val result = safeApiCall { api.dailyReport() }) {
            is AppResult.Success -> AppResult.Success(result.data.toDomain())
            is AppResult.Error -> result
        }
}
