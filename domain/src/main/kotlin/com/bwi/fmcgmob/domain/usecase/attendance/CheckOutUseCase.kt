package com.bwi.fmcgmob.domain.usecase.attendance

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.Attendance
import com.bwi.fmcgmob.domain.repository.AttendanceRepository

class CheckOutUseCase(private val attendanceRepository: AttendanceRepository) {
    suspend operator fun invoke(): AppResult<Attendance> = attendanceRepository.checkOut()
}
