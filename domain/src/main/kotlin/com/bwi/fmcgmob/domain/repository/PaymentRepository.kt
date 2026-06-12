package com.bwi.fmcgmob.domain.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.PaymentRequest
import com.bwi.fmcgmob.domain.model.SalesOrder

interface PaymentRepository {
    suspend fun recordPayment(request: PaymentRequest): AppResult<Unit>
    suspend fun getPendingOrders(retailerId: Long): AppResult<List<SalesOrder>>
}
