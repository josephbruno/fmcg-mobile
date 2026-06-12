package com.bwi.fmcgmob.presentation.orders

import com.bwi.fmcgmob.domain.model.SalesOrder

data class OrdersListUiState(
    val isLoading: Boolean = false,
    val orders: List<SalesOrder> = emptyList(),
    val currentPage: Int = 1,
    val lastPage: Int = 1,
    val filterDate: String = "",
    val filterOrderStatus: String = "",
    val filterPaymentStatus: String = "",
    val error: String? = null,
)

sealed interface OrdersListIntent {
    data object Load : OrdersListIntent
    data class PageChanged(val page: Int) : OrdersListIntent
    data class DateChanged(val value: String) : OrdersListIntent
    data class OrderStatusChanged(val value: String) : OrdersListIntent
    data class PaymentStatusChanged(val value: String) : OrdersListIntent
}
