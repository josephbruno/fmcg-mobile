package com.bwi.fmcgmob.presentation.report

import androidx.compose.runtime.Immutable
import com.bwi.fmcgmob.domain.model.DailyReport

@Immutable
data class DailyReportUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val report: DailyReport? = null,
)

sealed interface DailyReportIntent {
    data object Load : DailyReportIntent
}
