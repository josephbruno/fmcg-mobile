package com.bwi.fmcgmob.data.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.data.mapper.toSalesOrder
import com.bwi.fmcgmob.data.remote.FmcgApiService
import com.bwi.fmcgmob.data.remote.dto.PaymentRequestDto
import com.bwi.fmcgmob.data.remote.safeApiCall
import com.bwi.fmcgmob.domain.model.PaymentRequest
import com.bwi.fmcgmob.domain.model.SalesOrder
import com.bwi.fmcgmob.domain.repository.PaymentRepository

class PaymentRepositoryImpl(
    private val api: FmcgApiService,
) : PaymentRepository {

    override suspend fun recordPayment(request: PaymentRequest): AppResult<Unit> {
        val response = safeApiCall {
            api.recordPayment(
                PaymentRequestDto(
                    orderId = request.orderId,
                    amount = request.amount,
                    paymentMethod = request.paymentMethod.apiValue,
                    referenceNumber = request.referenceNumber,
                    paymentDate = request.paymentDate,
                ),
            )
        }
        return when (response) {
            is AppResult.Success -> AppResult.Success(Unit)
            is AppResult.Error -> response
        }
    }

    override suspend fun getPendingOrders(retailerId: Long): AppResult<List<SalesOrder>> =
        when (val result = safeApiCall { api.pendingOrders(retailerId) }) {
            is AppResult.Success -> AppResult.Success(result.data.map { it.toSalesOrder() })
            is AppResult.Error -> result
        }
}
