package com.bwi.fmcgmob.presentation.orders

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.DeliveryLine
import com.bwi.fmcgmob.domain.model.PaymentRequest
import com.bwi.fmcgmob.domain.usecase.order.GetOrderDetailUseCase
import com.bwi.fmcgmob.domain.usecase.order.RecordDeliveryUseCase
import com.bwi.fmcgmob.domain.usecase.payment.RecordPaymentUseCase
import kotlinx.coroutines.launch
import java.time.LocalDate

class OrderDetailViewModel(
    private val orderId: Long,
    private val getOrderDetailUseCase: GetOrderDetailUseCase,
    private val recordPaymentUseCase: RecordPaymentUseCase,
    private val recordDeliveryUseCase: RecordDeliveryUseCase,
) : ViewModel() {

    var state by mutableStateOf(
        OrderDetailUiState(paymentDate = LocalDate.now().toString()),
    )
        private set

    init {
        onIntent(OrderDetailIntent.Load)
    }

    fun onIntent(intent: OrderDetailIntent) {
        when (intent) {
            OrderDetailIntent.Load -> load()
            OrderDetailIntent.OpenPayment -> {
                val order = state.order ?: return
                state = state.copy(
                    showPaymentDialog = true,
                    paymentAmount = order.balanceDue.toString(),
                    error = null,
                )
            }
            OrderDetailIntent.ClosePayment -> state = state.copy(showPaymentDialog = false)
            OrderDetailIntent.OpenDelivery -> {
                val order = state.order ?: return
                state = state.copy(
                    showDeliveryDialog = true,
                    deliveryLines = order.items.map {
                        DeliveryLine(
                            orderItemId = it.id,
                            productName = it.productName,
                            qty = it.qty,
                            currentDelivered = it.deliveredQty,
                            deliverNow = 0,
                        )
                    },
                    error = null,
                )
            }
            OrderDetailIntent.CloseDelivery -> state = state.copy(showDeliveryDialog = false)
            is OrderDetailIntent.PaymentAmountChanged -> state = state.copy(paymentAmount = intent.value)
            is OrderDetailIntent.PaymentMethodChanged -> state = state.copy(paymentMethod = intent.method)
            is OrderDetailIntent.PaymentReferenceChanged -> state = state.copy(paymentReference = intent.value)
            is OrderDetailIntent.PaymentDateChanged -> state = state.copy(paymentDate = intent.value)
            is OrderDetailIntent.DeliveryQtyChanged -> state = state.copy(
                deliveryLines = state.deliveryLines.map {
                    if (it.orderItemId == intent.orderItemId) it.copy(deliverNow = intent.qty) else it
                },
            )
            OrderDetailIntent.SubmitPayment -> submitPayment()
            OrderDetailIntent.SubmitDelivery -> submitDelivery()
            OrderDetailIntent.DismissSuccess -> state = state.copy(successMessage = null)
        }
    }

    private fun load() {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)
            when (val result = getOrderDetailUseCase(orderId)) {
                is AppResult.Success -> state = state.copy(isLoading = false, order = result.data)
                is AppResult.Error -> state = state.copy(isLoading = false, error = result.message)
            }
        }
    }

    private fun submitPayment() {
        val amount = state.paymentAmount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            state = state.copy(error = "Enter a valid amount")
            return
        }
        viewModelScope.launch {
            state = state.copy(isSaving = true, error = null)
            when (
                val result = recordPaymentUseCase(
                    PaymentRequest(
                        orderId = orderId,
                        amount = amount,
                        paymentMethod = state.paymentMethod,
                        referenceNumber = state.paymentReference.takeIf { it.isNotBlank() },
                        paymentDate = state.paymentDate,
                    ),
                )
            ) {
                is AppResult.Success -> {
                    state = state.copy(isSaving = false, showPaymentDialog = false, successMessage = "Payment recorded")
                    load()
                }
                is AppResult.Error -> state = state.copy(isSaving = false, error = result.message)
            }
        }
    }

    private fun submitDelivery() {
        if (state.deliveryLines.none { it.deliverNow > 0 }) {
            state = state.copy(error = "Enter quantity for at least one item")
            return
        }
        viewModelScope.launch {
            state = state.copy(isSaving = true, error = null)
            when (val result = recordDeliveryUseCase(orderId, state.deliveryLines)) {
                is AppResult.Success -> {
                    state = state.copy(
                        isSaving = false,
                        showDeliveryDialog = false,
                        order = result.data,
                        successMessage = "Delivery updated",
                    )
                }
                is AppResult.Error -> state = state.copy(isSaving = false, error = result.message)
            }
        }
    }
}
