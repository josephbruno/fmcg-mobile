package com.bwi.fmcgmob.domain.usecase.payment

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.PaymentRequest
import com.bwi.fmcgmob.domain.repository.PaymentRepository

class RecordPaymentUseCase(private val paymentRepository: PaymentRepository) {
    suspend operator fun invoke(request: PaymentRequest): AppResult<Unit> {
        if (request.orderId <= 0) return AppResult.Error("Order ID is required")
        if (request.amount <= 0) return AppResult.Error("Amount must be greater than zero")
        return paymentRepository.recordPayment(request)
    }
}
