package com.bwi.fmcgmob.domain.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.Attendance

interface AttendanceRepository {
    suspend fun checkIn(lat: Double?, lng: Double?): AppResult<Attendance>
    suspend fun checkOut(): AppResult<Attendance>
}
