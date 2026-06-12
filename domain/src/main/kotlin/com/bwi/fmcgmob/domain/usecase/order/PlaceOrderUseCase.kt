package com.bwi.fmcgmob.domain.usecase.order

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.CartLine
import com.bwi.fmcgmob.domain.model.PlacedOrder
import com.bwi.fmcgmob.domain.repository.OrderRepository

class PlaceOrderUseCase(private val orderRepository: OrderRepository) {
    suspend operator fun invoke(retailerId: Long, items: List<CartLine>): AppResult<PlacedOrder> {
        if (retailerId <= 0) return AppResult.Error("Select a retailer")
        if (items.isEmpty()) return AppResult.Error("Add at least one item")
        return orderRepository.placeOrder(retailerId, items)
    }
}
