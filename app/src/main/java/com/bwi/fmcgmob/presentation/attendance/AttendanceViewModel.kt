package com.bwi.fmcgmob.presentation.attendance

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.usecase.attendance.CheckInUseCase
import com.bwi.fmcgmob.domain.usecase.attendance.CheckOutUseCase
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class AttendanceViewModel(
    private val checkInUseCase: CheckInUseCase,
    private val checkOutUseCase: CheckOutUseCase,
) : ViewModel() {

    var state by mutableStateOf(AttendanceUiState())
        private set

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    private val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)

    fun onIntent(intent: AttendanceIntent) {
        when (intent) {
            AttendanceIntent.Tick -> {
                val now = java.time.LocalDateTime.now()
                state = state.copy(
                    currentTime = now.toLocalTime().format(timeFormatter),
                    currentDate = now.toLocalDate().format(dateFormatter),
                )
            }
            is AttendanceIntent.CheckIn -> checkIn(intent.lat, intent.lng)
            AttendanceIntent.CheckOut -> checkOut()
            AttendanceIntent.LocationFetchStarted -> {
                state = state.copy(isFetchingLocation = true, error = null)
            }
        }
    }

    private fun checkIn(lat: Double?, lng: Double?) {
        viewModelScope.launch {
            state = state.copy(
                isProcessing = true,
                isFetchingLocation = false,
                error = null,
                message = null,
            )
            when (val result = checkInUseCase(lat = lat, lng = lng)) {
                is AppResult.Success -> state = state.copy(
                    isProcessing = false,
                    attendance = result.data,
                    message = "Checked in at ${formatTime(result.data.checkInTime)}",
                )
                is AppResult.Error -> state = state.copy(isProcessing = false, error = result.message)
            }
        }
    }

    private fun checkOut() {
        viewModelScope.launch {
            state = state.copy(isProcessing = true, error = null, message = null)
            when (val result = checkOutUseCase()) {
                is AppResult.Success -> state = state.copy(
                    isProcessing = false,
                    attendance = result.data,
                    message = "Checked out at ${formatTime(result.data.checkOutTime)}",
                )
                is AppResult.Error -> state = state.copy(isProcessing = false, error = result.message)
            }
        }
    }

    private fun formatTime(ts: String?): String {
        if (ts.isNullOrBlank()) return "—"
        return ts.takeLast(8).ifEmpty { ts }
    }
}
