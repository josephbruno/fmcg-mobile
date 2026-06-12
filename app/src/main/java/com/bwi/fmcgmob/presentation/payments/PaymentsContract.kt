package com.bwi.fmcgmob.presentation.payments

import androidx.compose.runtime.Immutable
import com.bwi.fmcgmob.domain.model.PaymentMethod
import com.bwi.fmcgmob.domain.model.Retailer
import com.bwi.fmcgmob.domain.model.SalesOrder

@Immutable
data class PaymentsUiState(
    val isLoadingBeat: Boolean = true,
    val retailers: List<Retailer> = emptyList(),
    val selectedRetailerId: Long? = null,
    val pendingOrders: List<SalesOrder> = emptyList(),
    val isLoadingOrders: Boolean = false,
    val selectedOrderId: Long? = null,
    val showDialog: Boolean = false,
    val amount: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val referenceNumber: String = "",
    val paymentDate: String = "",
    val isSaving: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

sealed interface PaymentsIntent {
    data object LoadBeat : PaymentsIntent
    data class RetailerSelected(val id: Long?) : PaymentsIntent
    data class OrderSelected(val id: Long) : PaymentsIntent
    data object OpenDialog : PaymentsIntent
    data object CloseDialog : PaymentsIntent
    data class AmountChanged(val value: String) : PaymentsIntent
    data class MethodChanged(val method: PaymentMethod) : PaymentsIntent
    data class ReferenceChanged(val value: String) : PaymentsIntent
    data class DateChanged(val value: String) : PaymentsIntent
    data object Submit : PaymentsIntent
    data object DismissSuccess : PaymentsIntent
}
