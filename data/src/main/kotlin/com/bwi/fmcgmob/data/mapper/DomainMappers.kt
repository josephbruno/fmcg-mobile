package com.bwi.fmcgmob.data.mapper

import com.bwi.fmcgmob.data.remote.dto.AttendanceDto
import com.bwi.fmcgmob.data.remote.dto.DailyReportDto
import com.bwi.fmcgmob.data.remote.dto.NotificationDto
import com.bwi.fmcgmob.data.remote.dto.OrderDto
import com.bwi.fmcgmob.data.remote.dto.PaymentLogDto
import com.bwi.fmcgmob.data.remote.dto.ProductDto
import com.bwi.fmcgmob.data.remote.dto.RetailerDto
import com.bwi.fmcgmob.data.remote.dto.TeamRetailerDto
import com.bwi.fmcgmob.data.remote.dto.UserDto
import com.bwi.fmcgmob.data.remote.dto.VisitLogDto
import com.bwi.fmcgmob.domain.model.Attendance
import com.bwi.fmcgmob.domain.model.DailyReport
import com.bwi.fmcgmob.domain.model.NotificationItem
import com.bwi.fmcgmob.domain.model.OrderDetail
import com.bwi.fmcgmob.domain.model.OrderItem
import com.bwi.fmcgmob.domain.model.PaymentRecord
import com.bwi.fmcgmob.domain.model.PlacedOrder
import com.bwi.fmcgmob.domain.model.Product
import com.bwi.fmcgmob.domain.model.Retailer
import com.bwi.fmcgmob.domain.model.SalesOrder
import com.bwi.fmcgmob.domain.model.TeamRetailer
import com.bwi.fmcgmob.domain.model.User
import com.bwi.fmcgmob.domain.model.VisitLogEntry
import com.bwi.fmcgmob.domain.model.VisitStatus

fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    phone = phone,
    role = role.orEmpty(),
)

fun RetailerDto.toDomain(): Retailer = Retailer(
    id = id,
    name = name,
    phone = phone,
    visitStatus = VisitStatus.fromApi(visitStatus),
)

fun ProductDto.toDomain(): Product = Product(
    id = id,
    name = name,
    retailerPrice = retailerPrice ?: 0.0,
    imageUrl = imageUrl,
)

fun OrderDto.toPlacedOrder(): PlacedOrder = PlacedOrder(
    id = id,
    orderNumber = orderNumber,
    totalAmount = totalAmount ?: 0.0,
)

fun OrderDto.toSalesOrder(): SalesOrder = SalesOrder(
    id = id ?: 0L,
    orderNumber = orderNumber,
    orderDate = orderDate,
    orderStatus = orderStatus.orEmpty(),
    paymentStatus = paymentStatus.orEmpty(),
    totalAmount = totalAmount ?: 0.0,
    paidAmount = paidAmount ?: 0.0,
    balanceDue = balanceDue ?: 0.0,
    deliveryStatus = deliveryStatus.orEmpty().ifEmpty { "pending" },
    deliveredQtyTotal = deliveredQtyTotal ?: 0,
    orderedQtyTotal = orderedQtyTotal ?: 0,
    retailerName = retailer?.name.orEmpty(),
    itemCount = items?.size ?: 0,
)

fun OrderDto.toOrderDetail(): OrderDetail = OrderDetail(
    id = id ?: 0L,
    orderNumber = orderNumber,
    orderDate = orderDate,
    orderStatus = orderStatus.orEmpty(),
    paymentStatus = paymentStatus.orEmpty(),
    totalAmount = totalAmount ?: 0.0,
    paidAmount = paidAmount ?: 0.0,
    balanceDue = balanceDue ?: 0.0,
    deliveryStatus = deliveryStatus.orEmpty().ifEmpty { "pending" },
    deliveredQtyTotal = deliveredQtyTotal ?: 0,
    orderedQtyTotal = orderedQtyTotal ?: 0,
    retailerName = retailer?.name.orEmpty(),
    items = items.orEmpty().map {
        OrderItem(
            id = it.id,
            productName = it.product?.name.orEmpty(),
            qty = it.qty,
            deliveredQty = it.deliveredQty ?: 0,
            lineTotal = it.lineTotal ?: 0.0,
        )
    },
    payments = payments.orEmpty().map { it.toDomain() },
)

fun PaymentLogDto.toDomain(): PaymentRecord = PaymentRecord(
    id = id,
    amount = amount,
    paymentMethod = paymentMethod.orEmpty(),
    referenceNumber = referenceNumber,
    paymentDate = paymentDate,
    notes = notes,
    orderNumber = order?.orderNumber,
    retailerName = order?.retailer?.name,
)

fun DailyReportDto.toDomain(): DailyReport = DailyReport(
    visitsCompleted = visitsCompleted ?: 0,
    visitsTotal = visitsTotal ?: 0,
    ordersPlaced = ordersPlaced ?: 0,
    ordersValue = ordersValue?.toDoubleOrNull() ?: 0.0,
    paymentsCollected = paymentsCollected?.toDoubleOrNull() ?: 0.0,
    visitLog = visitLog.orEmpty().map { it.toDomain() },
    paymentLog = paymentLog.orEmpty().map { it.toDomain() },
)

fun TeamRetailerDto.toDomain(): TeamRetailer = TeamRetailer(
    id = id,
    name = name,
    email = email,
    phone = phone,
    address = address,
    isActive = isActive ?: true,
)

fun VisitLogDto.toDomain(): VisitLogEntry = VisitLogEntry(
    id = id,
    retailerName = retailer?.name.orEmpty(),
    status = VisitStatus.fromApi(status),
    visitedAt = visitedAt,
    notes = notes,
)

fun AttendanceDto.toDomain(): Attendance = Attendance(
    checkInTime = checkInTime,
    checkOutTime = checkOutTime,
)

fun NotificationDto.toDomain(): NotificationItem = NotificationItem(
    id = id,
    title = data?.title.orEmpty().ifEmpty { "Notification" },
    body = data?.message ?: data?.body.orEmpty(),
    createdAt = createdAt.orEmpty(),
    isRead = readAt != null,
)
