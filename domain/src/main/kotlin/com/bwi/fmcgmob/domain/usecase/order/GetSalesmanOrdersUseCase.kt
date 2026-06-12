package com.bwi.fmcgmob.domain.usecase.order

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.PagedOrders
import com.bwi.fmcgmob.domain.repository.OrderRepository

class GetSalesmanOrdersUseCase(private val repository: OrderRepository) {
    suspend operator fun invoke(
        page: Int = 1,
        date: String? = null,
        orderStatus: String? = null,
        paymentStatus: String? = null,
    ): AppResult<PagedOrders> = repository.getSalesmanOrders(page, date, orderStatus, paymentStatus)
}
