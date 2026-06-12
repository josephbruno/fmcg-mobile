package com.bwi.fmcgmob.presentation.orders

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.usecase.order.GetSalesmanOrdersUseCase
import kotlinx.coroutines.launch

class OrdersListViewModel(
    private val getSalesmanOrdersUseCase: GetSalesmanOrdersUseCase,
) : ViewModel() {

    var state by mutableStateOf(OrdersListUiState())
        private set

    init {
        onIntent(OrdersListIntent.Load)
    }

    fun onIntent(intent: OrdersListIntent) {
        when (intent) {
            OrdersListIntent.Load -> load(page = 1)
            is OrdersListIntent.PageChanged -> load(page = intent.page)
            is OrdersListIntent.DateChanged -> {
                state = state.copy(filterDate = intent.value)
                load(page = 1)
            }
            is OrdersListIntent.OrderStatusChanged -> {
                state = state.copy(filterOrderStatus = intent.value)
                load(page = 1)
            }
            is OrdersListIntent.PaymentStatusChanged -> {
                state = state.copy(filterPaymentStatus = intent.value)
                load(page = 1)
            }
        }
    }

    private fun load(page: Int) {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)
            when (
                val result = getSalesmanOrdersUseCase(
                    page = page,
                    date = state.filterDate.takeIf { it.isNotBlank() },
                    orderStatus = state.filterOrderStatus.takeIf { it.isNotBlank() },
                    paymentStatus = state.filterPaymentStatus.takeIf { it.isNotBlank() },
                )
            ) {
                is AppResult.Success -> state = state.copy(
                    isLoading = false,
                    orders = result.data.orders,
                    currentPage = result.data.currentPage,
                    lastPage = result.data.lastPage,
                )
                is AppResult.Error -> state = state.copy(isLoading = false, error = result.message)
            }
        }
    }
}
