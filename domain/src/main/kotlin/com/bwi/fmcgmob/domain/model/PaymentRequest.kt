package com.bwi.fmcgmob.domain.model

data class PaymentRequest(
    val orderId: Long,
    val amount: Double,
    val paymentMethod: PaymentMethod,
    val referenceNumber: String?,
    val paymentDate: String,
)

enum class PaymentMethod(val apiValue: String) {
    CASH("cash"),
    UPI("upi"),
    CHEQUE("cheque"),
    BANK_TRANSFER("bank_transfer"),
}
