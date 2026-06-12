package com.bwi.fmcgmob.domain.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.CartLine
import com.bwi.fmcgmob.domain.model.DeliveryLine
import com.bwi.fmcgmob.domain.model.OrderDetail
import com.bwi.fmcgmob.domain.model.PagedOrders
import com.bwi.fmcgmob.domain.model.PlacedOrder
import com.bwi.fmcgmob.domain.model.Product
import com.bwi.fmcgmob.domain.model.SalesOrder

interface OrderRepository {
    suspend fun getProducts(search: String?): AppResult<List<Product>>
    suspend fun placeOrder(retailerId: Long, items: List<CartLine>): AppResult<PlacedOrder>
    suspend fun getSalesmanOrders(
        page: Int,
        date: String?,
        orderStatus: String?,
        paymentStatus: String?,
    ): AppResult<PagedOrders>
    suspend fun getOrderDetail(orderId: Long): AppResult<OrderDetail>
    suspend fun recordDelivery(orderId: Long, lines: List<DeliveryLine>): AppResult<OrderDetail>
}
