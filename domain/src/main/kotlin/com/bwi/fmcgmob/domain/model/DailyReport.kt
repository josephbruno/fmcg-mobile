package com.bwi.fmcgmob.domain.model

data class DailyReport(
    val visitsCompleted: Int,
    val visitsTotal: Int,
    val ordersPlaced: Int,
    val ordersValue: Double,
    val paymentsCollected: Double,
    val visitLog: List<VisitLogEntry>,
    val paymentLog: List<PaymentRecord> = emptyList(),
)

data class VisitLogEntry(
    val id: Long,
    val retailerName: String,
    val status: VisitStatus,
    val visitedAt: String?,
    val notes: String?,
)
