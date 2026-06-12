package com.bwi.fmcgmob.domain.usecase.attendance

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.Attendance
import com.bwi.fmcgmob.domain.repository.AttendanceRepository

class CheckInUseCase(private val attendanceRepository: AttendanceRepository) {
    suspend operator fun invoke(lat: Double?, lng: Double?): AppResult<Attendance> =
        attendanceRepository.checkIn(lat, lng)
}
