package com.bwi.fmcgmob.domain.usecase.order

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.OrderDetail
import com.bwi.fmcgmob.domain.repository.OrderRepository

class GetOrderDetailUseCase(private val repository: OrderRepository) {
    suspend operator fun invoke(orderId: Long): AppResult<OrderDetail> = repository.getOrderDetail(orderId)
}
