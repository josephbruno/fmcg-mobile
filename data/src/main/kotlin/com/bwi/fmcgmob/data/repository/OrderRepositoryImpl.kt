package com.bwi.fmcgmob.data.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.data.mapper.toDomain
import com.bwi.fmcgmob.data.mapper.toOrderDetail
import com.bwi.fmcgmob.data.mapper.toPlacedOrder
import com.bwi.fmcgmob.data.mapper.toSalesOrder
import com.bwi.fmcgmob.data.remote.FmcgApiService
import com.bwi.fmcgmob.data.remote.dto.DeliveryItemRequestDto
import com.bwi.fmcgmob.data.remote.dto.OrderItemRequestDto
import com.bwi.fmcgmob.data.remote.dto.PlaceOrderRequestDto
import com.bwi.fmcgmob.data.remote.dto.RecordDeliveryRequestDto
import com.bwi.fmcgmob.data.remote.safeApiCall
import com.bwi.fmcgmob.domain.model.CartLine
import com.bwi.fmcgmob.domain.model.DeliveryLine
import com.bwi.fmcgmob.domain.model.OrderDetail
import com.bwi.fmcgmob.domain.model.PagedOrders
import com.bwi.fmcgmob.domain.model.PlacedOrder
import com.bwi.fmcgmob.domain.model.Product
import com.bwi.fmcgmob.domain.repository.OrderRepository

class OrderRepositoryImpl(
    private val api: FmcgApiService,
) : OrderRepository {

    override suspend fun getProducts(search: String?): AppResult<List<Product>> =
        when (val result = safeApiCall { api.retailerProducts(search = search) }) {
            is AppResult.Success -> AppResult.Success(result.data.data.map { it.toDomain() })
            is AppResult.Error -> result
        }

    override suspend fun placeOrder(retailerId: Long, items: List<CartLine>): AppResult<PlacedOrder> =
        when (
            val result = safeApiCall {
                api.placeOrder(
                    PlaceOrderRequestDto(
                        retailerId = retailerId,
                        items = items.map {
                            OrderItemRequestDto(productId = it.productId, qty = it.qty)
                        },
                    ),
                )
            }
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toPlacedOrder())
            is AppResult.Error -> result
        }

    override suspend fun getSalesmanOrders(
        page: Int,
        date: String?,
        orderStatus: String?,
        paymentStatus: String?,
    ): AppResult<PagedOrders> =
        when (
            val result = safeApiCall {
                api.salesmanOrders(
                    page = page,
                    date = date,
                    orderStatus = orderStatus,
                    paymentStatus = paymentStatus,
                )
            }
        ) {
            is AppResult.Success -> AppResult.Success(
                PagedOrders(
                    orders = result.data.data.map { it.toSalesOrder() },
                    currentPage = result.data.currentPage ?: 1,
                    lastPage = result.data.lastPage ?: 1,
                ),
            )
            is AppResult.Error -> result
        }

    override suspend fun getOrderDetail(orderId: Long): AppResult<OrderDetail> =
        when (val result = safeApiCall { api.salesmanOrderDetail(orderId) }) {
            is AppResult.Success -> AppResult.Success(result.data.toOrderDetail())
            is AppResult.Error -> result
        }

    override suspend fun recordDelivery(orderId: Long, lines: List<DeliveryLine>): AppResult<OrderDetail> {
        val items = lines
            .filter { it.deliverNow > 0 }
            .map {
                DeliveryItemRequestDto(
                    orderItemId = it.orderItemId,
                    deliveredQty = it.currentDelivered + it.deliverNow,
                )
            }
        return when (
            val result = safeApiCall {
                api.recordDelivery(orderId, RecordDeliveryRequestDto(items))
            }
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toOrderDetail())
            is AppResult.Error -> result
        }
    }
}
