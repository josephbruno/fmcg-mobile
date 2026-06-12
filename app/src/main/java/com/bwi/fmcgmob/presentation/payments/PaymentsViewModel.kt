package com.bwi.fmcgmob.presentation.payments

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.PaymentRequest
import com.bwi.fmcgmob.domain.usecase.beat.GetTodayBeatUseCase
import com.bwi.fmcgmob.domain.usecase.payment.GetPendingOrdersUseCase
import com.bwi.fmcgmob.domain.usecase.payment.RecordPaymentUseCase
import kotlinx.coroutines.launch
import java.time.LocalDate

class PaymentsViewModel(
    private val getTodayBeatUseCase: GetTodayBeatUseCase,
    private val getPendingOrdersUseCase: GetPendingOrdersUseCase,
    private val recordPaymentUseCase: RecordPaymentUseCase,
) : ViewModel() {

    var state by mutableStateOf(
        PaymentsUiState(paymentDate = LocalDate.now().toString()),
    )
        private set

    init {
        onIntent(PaymentsIntent.LoadBeat)
    }

    fun onIntent(intent: PaymentsIntent) {
        when (intent) {
            PaymentsIntent.LoadBeat -> loadBeat()
            is PaymentsIntent.RetailerSelected -> {
                state = state.copy(selectedRetailerId = intent.id, pendingOrders = emptyList(), selectedOrderId = null)
                if (intent.id != null) loadPendingOrders(intent.id)
            }
            is PaymentsIntent.OrderSelected -> state = state.copy(selectedOrderId = intent.id)
            PaymentsIntent.OpenDialog -> {
                val order = state.pendingOrders.find { it.id == state.selectedOrderId }
                if (order == null) {
                    state = state.copy(error = "Select a pending order first")
                    return
                }
                state = state.copy(
                    showDialog = true,
                    amount = order.balanceDue.toString(),
                    error = null,
                )
            }
            PaymentsIntent.CloseDialog -> state = state.copy(showDialog = false)
            is PaymentsIntent.AmountChanged -> state = state.copy(amount = intent.value)
            is PaymentsIntent.MethodChanged -> state = state.copy(paymentMethod = intent.method)
            is PaymentsIntent.ReferenceChanged -> state = state.copy(referenceNumber = intent.value)
            is PaymentsIntent.DateChanged -> state = state.copy(paymentDate = intent.value)
            PaymentsIntent.Submit -> submit()
            PaymentsIntent.DismissSuccess -> state = state.copy(success = false)
        }
    }

    private fun loadBeat() {
        viewModelScope.launch {
            state = state.copy(isLoadingBeat = true)
            when (val result = getTodayBeatUseCase()) {
                is AppResult.Success -> state = state.copy(isLoadingBeat = false, retailers = result.data)
                is AppResult.Error -> state = state.copy(isLoadingBeat = false, error = result.message)
            }
        }
    }

    private fun loadPendingOrders(retailerId: Long) {
        viewModelScope.launch {
            state = state.copy(isLoadingOrders = true, error = null)
            when (val result = getPendingOrdersUseCase(retailerId)) {
                is AppResult.Success -> state = state.copy(isLoadingOrders = false, pendingOrders = result.data)
                is AppResult.Error -> state = state.copy(isLoadingOrders = false, error = result.message)
            }
        }
    }

    private fun submit() {
        val orderId = state.selectedOrderId
        val amount = state.amount.toDoubleOrNull()
        if (orderId == null || amount == null || amount <= 0) {
            state = state.copy(error = "Select order and enter valid amount")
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
                        referenceNumber = state.referenceNumber.takeIf { it.isNotBlank() },
                        paymentDate = state.paymentDate,
                    ),
                )
            ) {
                is AppResult.Success -> {
                    state = state.copy(
                        isSaving = false,
                        showDialog = false,
                        success = true,
                        amount = "",
                        referenceNumber = "",
                    )
                    state.selectedRetailerId?.let { loadPendingOrders(it) }
                }
                is AppResult.Error -> state = state.copy(isSaving = false, error = result.message)
            }
        }
    }
}
