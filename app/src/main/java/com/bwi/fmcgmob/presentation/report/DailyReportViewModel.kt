package com.bwi.fmcgmob.presentation.report

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.usecase.report.GetDailyReportUseCase
import kotlinx.coroutines.launch

class DailyReportViewModel(
    private val getDailyReportUseCase: GetDailyReportUseCase,
) : ViewModel() {

    var state by mutableStateOf(DailyReportUiState())
        private set

    init {
        onIntent(DailyReportIntent.Load)
    }

    fun onIntent(intent: DailyReportIntent) {
        if (intent is DailyReportIntent.Load) load()
    }

    private fun load() {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)
            when (val result = getDailyReportUseCase()) {
                is AppResult.Success -> state = state.copy(isLoading = false, report = result.data)
                is AppResult.Error -> state = state.copy(isLoading = false, error = result.message)
            }
        }
    }
}
