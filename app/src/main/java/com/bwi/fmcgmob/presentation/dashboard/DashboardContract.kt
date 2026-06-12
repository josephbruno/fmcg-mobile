package com.bwi.fmcgmob.presentation.dashboard

import androidx.compose.runtime.Immutable
import com.bwi.fmcgmob.domain.model.DailyReport
import com.bwi.fmcgmob.domain.model.Retailer

@Immutable
data class DashboardUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val report: DailyReport? = null,
    val todayRetailers: List<Retailer> = emptyList(),
    val locationPermissionGranted: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationAccuracyMeters: Float? = null,
    val locationUpdatedAt: Long? = null,
    val locationError: String? = null,
    val isFetchingLocation: Boolean = false,
)

sealed interface DashboardIntent {
    data object Load : DashboardIntent
    data object Refresh : DashboardIntent
    data class PermissionChanged(val granted: Boolean) : DashboardIntent
    data class LocationUpdated(
        val latitude: Double?,
        val longitude: Double?,
        val accuracyMeters: Float?,
        val error: String? = null,
    ) : DashboardIntent
    data object LocationFetchStarted : DashboardIntent
}
