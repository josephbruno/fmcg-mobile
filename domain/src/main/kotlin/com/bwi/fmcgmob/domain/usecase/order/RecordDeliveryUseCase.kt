package com.bwi.fmcgmob.domain.usecase.order

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.DeliveryLine
import com.bwi.fmcgmob.domain.model.OrderDetail
import com.bwi.fmcgmob.domain.repository.OrderRepository

class RecordDeliveryUseCase(private val repository: OrderRepository) {
    suspend operator fun invoke(orderId: Long, lines: List<DeliveryLine>): AppResult<OrderDetail> =
        repository.recordDelivery(orderId, lines)
}
