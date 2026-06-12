package com.bwi.fmcgmob.domain.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.Retailer
import com.bwi.fmcgmob.domain.model.VisitStatus

interface BeatRepository {
    suspend fun getTodayRetailers(): AppResult<List<Retailer>>
    suspend fun markVisit(
        retailerId: Long,
        status: VisitStatus,
        notes: String?,
        lat: Double?,
        lng: Double?,
    ): AppResult<Unit>
}
