package com.bwi.fmcgmob.domain.model

data class PlacedOrder(
    val id: Long?,
    val orderNumber: String,
    val totalAmount: Double,
)

data class SalesOrder(
    val id: Long,
    val orderNumber: String,
    val orderDate: String?,
    val orderStatus: String,
    val paymentStatus: String,
    val totalAmount: Double,
    val paidAmount: Double,
    val balanceDue: Double,
    val deliveryStatus: String,
    val deliveredQtyTotal: Int,
    val orderedQtyTotal: Int,
    val retailerName: String,
    val itemCount: Int = 0,
)

data class OrderItem(
    val id: Long,
    val productName: String,
    val qty: Int,
    val deliveredQty: Int,
    val lineTotal: Double,
)

data class PaymentRecord(
    val id: Long,
    val amount: Double,
    val paymentMethod: String,
    val referenceNumber: String?,
    val paymentDate: String?,
    val notes: String?,
    val orderNumber: String? = null,
    val retailerName: String? = null,
)

data class OrderDetail(
    val id: Long,
    val orderNumber: String,
    val orderDate: String?,
    val orderStatus: String,
    val paymentStatus: String,
    val totalAmount: Double,
    val paidAmount: Double,
    val balanceDue: Double,
    val deliveryStatus: String,
    val deliveredQtyTotal: Int,
    val orderedQtyTotal: Int,
    val retailerName: String,
    val items: List<OrderItem>,
    val payments: List<PaymentRecord>,
)

data class PagedOrders(
    val orders: List<SalesOrder>,
    val currentPage: Int,
    val lastPage: Int,
)

data class TeamRetailer(
    val id: Long,
    val name: String,
    val email: String?,
    val phone: String?,
    val address: String?,
    val isActive: Boolean,
)

data class DeliveryLine(
    val orderItemId: Long,
    val productName: String,
    val qty: Int,
    val currentDelivered: Int,
    val deliverNow: Int,
)
