package com.bwi.fmcgmob.domain.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.DailyReport

interface ReportRepository {
    suspend fun getDailyReport(): AppResult<DailyReport>
}
