package com.bwi.fmcgmob.domain.model

data class Attendance(
    val checkInTime: String?,
    val checkOutTime: String?,
) {
    val isCheckedIn: Boolean get() = checkInTime != null
    val isCheckedOut: Boolean get() = checkOutTime != null
}
