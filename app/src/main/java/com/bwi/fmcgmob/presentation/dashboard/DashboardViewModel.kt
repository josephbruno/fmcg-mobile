package com.bwi.fmcgmob.presentation.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.usecase.beat.GetTodayBeatUseCase
import com.bwi.fmcgmob.domain.usecase.report.GetDailyReportUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val getDailyReportUseCase: GetDailyReportUseCase,
    private val getTodayBeatUseCase: GetTodayBeatUseCase,
) : ViewModel() {

    var state by mutableStateOf(DashboardUiState())
        private set

    init {
        onIntent(DashboardIntent.Load)
    }

    fun onIntent(intent: DashboardIntent) {
        when (intent) {
            DashboardIntent.Load, DashboardIntent.Refresh -> load()
            is DashboardIntent.PermissionChanged -> {
                state = state.copy(
                    locationPermissionGranted = intent.granted,
                    locationError = if (intent.granted) null else "Location permission required",
                )
            }
            DashboardIntent.LocationFetchStarted -> {
                state = state.copy(isFetchingLocation = true, locationError = null)
            }
            is DashboardIntent.LocationUpdated -> {
                state = state.copy(
                    isFetchingLocation = false,
                    latitude = intent.latitude,
                    longitude = intent.longitude,
                    locationAccuracyMeters = intent.accuracyMeters,
                    locationUpdatedAt = System.currentTimeMillis(),
                    locationError = intent.error,
                )
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)
            try {
                coroutineScope {
                    val reportDeferred = async { getDailyReportUseCase() }
                    val beatDeferred = async { getTodayBeatUseCase() }
                    val reportResult = reportDeferred.await()
                    val beatResult = beatDeferred.await()
                    when {
                        reportResult is AppResult.Error -> state = state.copy(
                            isLoading = false,
                            error = reportResult.message,
                        )
                        beatResult is AppResult.Error -> state = state.copy(
                            isLoading = false,
                            error = beatResult.message,
                        )
                        else -> state = state.copy(
                            isLoading = false,
                            report = (reportResult as AppResult.Success).data,
                            todayRetailers = (beatResult as AppResult.Success).data,
                        )
                    }
                }
            } catch (e: Exception) {
                state = state.copy(isLoading = false, error = e.message)
            }
        }
    }
}
