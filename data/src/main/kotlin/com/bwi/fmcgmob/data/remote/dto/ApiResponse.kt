package com.bwi.fmcgmob.data.remote.dto

import com.squareup.moshi.Json

data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String?,
)

data class LoginDataDto(
    val token: String,
    val user: UserDto,
)

data class UserDto(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val role: String?,
    val address: String? = null,
)

data class RetailerDto(
    val id: Long,
    val name: String,
    val phone: String?,
    @Json(name = "visit_status") val visitStatus: String? = null,
)

data class PaginatedDto<T>(
    val data: List<T>,
)

data class ProductDto(
    val id: Long,
    val name: String,
    @Json(name = "retailer_price") val retailerPrice: Double?,
    @Json(name = "image_url") val imageUrl: String? = null,
)

data class OrderDto(
    val id: Long? = null,
    @Json(name = "order_number") val orderNumber: String,
    @Json(name = "order_date") val orderDate: String? = null,
    @Json(name = "order_status") val orderStatus: String? = null,
    @Json(name = "payment_status") val paymentStatus: String? = null,
    @Json(name = "total_amount") val totalAmount: Double? = null,
    @Json(name = "paid_amount") val paidAmount: Double? = null,
    @Json(name = "balance_due") val balanceDue: Double? = null,
    @Json(name = "delivery_status") val deliveryStatus: String? = null,
    @Json(name = "delivered_qty_total") val deliveredQtyTotal: Int? = null,
    @Json(name = "ordered_qty_total") val orderedQtyTotal: Int? = null,
    val retailer: RetailerRefDto? = null,
    val items: List<OrderItemDto>? = null,
    val payments: List<PaymentLogDto>? = null,
    val notes: String? = null,
    val subtotal: Double? = null,
    @Json(name = "tax_amount") val taxAmount: Double? = null,
    @Json(name = "scheme_discount") val schemeDiscount: Double? = null,
)

data class OrderItemDto(
    val id: Long,
    val qty: Int,
    @Json(name = "delivered_qty") val deliveredQty: Int? = null,
    @Json(name = "line_total") val lineTotal: Double? = null,
    @Json(name = "unit_price") val unitPrice: Double? = null,
    val product: ProductRefDto? = null,
)

data class ProductRefDto(
    val id: Long? = null,
    val name: String?,
)

data class PaymentLogDto(
    val id: Long,
    val amount: Double,
    @Json(name = "payment_method") val paymentMethod: String?,
    @Json(name = "reference_number") val referenceNumber: String?,
    @Json(name = "payment_date") val paymentDate: String?,
    val notes: String? = null,
    val order: OrderRefDto? = null,
)

data class OrderRefDto(
    @Json(name = "order_number") val orderNumber: String?,
    val retailer: RetailerRefDto? = null,
)

data class LaravelPageDto<T>(
    val data: List<T>,
    @Json(name = "current_page") val currentPage: Int? = null,
    @Json(name = "last_page") val lastPage: Int? = null,
)

data class TeamRetailerDto(
    val id: Long,
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val address: String? = null,
    @Json(name = "is_active") val isActive: Boolean? = null,
)

data class CreateRetailerRequestDto(
    val name: String,
    val email: String,
    val phone: String? = null,
    val address: String? = null,
    val password: String? = null,
)

data class DeliveryItemRequestDto(
    @Json(name = "order_item_id") val orderItemId: Long,
    @Json(name = "delivered_qty") val deliveredQty: Int,
)

data class RecordDeliveryRequestDto(
    val items: List<DeliveryItemRequestDto>,
)

data class DailyReportDto(
    @Json(name = "visits_completed") val visitsCompleted: Int?,
    @Json(name = "visits_total") val visitsTotal: Int?,
    @Json(name = "orders_placed") val ordersPlaced: Int?,
    @Json(name = "orders_value") val ordersValue: String?,
    @Json(name = "payments_collected") val paymentsCollected: String?,
    @Json(name = "visit_log") val visitLog: List<VisitLogDto>?,
    @Json(name = "payment_log") val paymentLog: List<PaymentLogDto>? = null,
)

data class VisitLogDto(
    val id: Long,
    val status: String?,
    val notes: String?,
    @Json(name = "visited_at") val visitedAt: String?,
    val retailer: RetailerRefDto?,
)

data class RetailerRefDto(
    val name: String?,
)

data class AttendanceDto(
    @Json(name = "check_in_time") val checkInTime: String?,
    @Json(name = "check_out_time") val checkOutTime: String?,
)

data class UnreadCountDto(
    val count: Int,
)

data class NotificationDto(
    val id: String,
    val data: NotificationDataDto?,
    @Json(name = "read_at") val readAt: String?,
    @Json(name = "created_at") val createdAt: String?,
)

data class NotificationDataDto(
    val title: String?,
    val message: String?,
    val body: String?,
)

data class VisitRequestDto(
    @Json(name = "retailer_id") val retailerId: Long,
    val status: String,
    val notes: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
)

data class LoginRequestDto(
    val email: String,
    val password: String,
)

data class OrderItemRequestDto(
    @Json(name = "product_id") val productId: Long,
    val qty: Int,
)

data class PlaceOrderRequestDto(
    @Json(name = "retailer_id") val retailerId: Long,
    val items: List<OrderItemRequestDto>,
)

data class PaymentRequestDto(
    @Json(name = "order_id") val orderId: Long,
    val amount: Double,
    @Json(name = "payment_method") val paymentMethod: String,
    @Json(name = "reference_number") val referenceNumber: String?,
    @Json(name = "payment_date") val paymentDate: String,
)

data class CheckInRequestDto(
    val lat: Double? = null,
    val lng: Double? = null,
)
