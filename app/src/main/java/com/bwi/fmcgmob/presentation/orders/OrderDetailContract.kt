package com.bwi.fmcgmob.presentation.orders

import com.bwi.fmcgmob.domain.model.DeliveryLine
import com.bwi.fmcgmob.domain.model.OrderDetail
import com.bwi.fmcgmob.domain.model.PaymentMethod

data class OrderDetailUiState(
    val isLoading: Boolean = true,
    val order: OrderDetail? = null,
    val error: String? = null,
    val showPaymentDialog: Boolean = false,
    val showDeliveryDialog: Boolean = false,
    val paymentAmount: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val paymentReference: String = "",
    val paymentDate: String = "",
    val deliveryLines: List<DeliveryLine> = emptyList(),
    val isSaving: Boolean = false,
    val successMessage: String? = null,
)

sealed interface OrderDetailIntent {
    data object Load : OrderDetailIntent
    data object OpenPayment : OrderDetailIntent
    data object ClosePayment : OrderDetailIntent
    data object OpenDelivery : OrderDetailIntent
    data object CloseDelivery : OrderDetailIntent
    data class PaymentAmountChanged(val value: String) : OrderDetailIntent
    data class PaymentMethodChanged(val method: PaymentMethod) : OrderDetailIntent
    data class PaymentReferenceChanged(val value: String) : OrderDetailIntent
    data class PaymentDateChanged(val value: String) : OrderDetailIntent
    data class DeliveryQtyChanged(val orderItemId: Long, val qty: Int) : OrderDetailIntent
    data object SubmitPayment : OrderDetailIntent
    data object SubmitDelivery : OrderDetailIntent
    data object DismissSuccess : OrderDetailIntent
}
