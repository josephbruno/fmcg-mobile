package com.bwi.fmcgmob.presentation.attendance

import androidx.compose.runtime.Immutable
import com.bwi.fmcgmob.domain.model.Attendance

@Immutable
data class AttendanceUiState(
    val attendance: Attendance? = null,
    val currentTime: String = "",
    val currentDate: String = "",
    val isProcessing: Boolean = false,
    val isFetchingLocation: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

sealed interface AttendanceIntent {
    data object Tick : AttendanceIntent
    data class CheckIn(val lat: Double? = null, val lng: Double? = null) : AttendanceIntent
    data object CheckOut : AttendanceIntent
    data object LocationFetchStarted : AttendanceIntent
}
