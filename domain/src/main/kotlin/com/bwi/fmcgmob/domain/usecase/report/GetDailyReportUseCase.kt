package com.bwi.fmcgmob.domain.usecase.report

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.DailyReport
import com.bwi.fmcgmob.domain.repository.ReportRepository

class GetDailyReportUseCase(private val reportRepository: ReportRepository) {
    suspend operator fun invoke(): AppResult<DailyReport> = reportRepository.getDailyReport()
}
