package com.bwi.fmcgmob.domain.usecase.payment

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.SalesOrder
import com.bwi.fmcgmob.domain.repository.PaymentRepository

class GetPendingOrdersUseCase(private val repository: PaymentRepository) {
    suspend operator fun invoke(retailerId: Long): AppResult<List<SalesOrder>> =
        repository.getPendingOrders(retailerId)
}
