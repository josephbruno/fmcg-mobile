package com.bwi.fmcgmob.presentation.orders

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.CartLine
import com.bwi.fmcgmob.domain.model.Product
import com.bwi.fmcgmob.domain.usecase.beat.GetTodayBeatUseCase
import com.bwi.fmcgmob.domain.usecase.order.GetProductsUseCase
import com.bwi.fmcgmob.domain.usecase.order.PlaceOrderUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PlaceOrderViewModel(
    private val getTodayBeatUseCase: GetTodayBeatUseCase,
    private val getProductsUseCase: GetProductsUseCase,
    private val placeOrderUseCase: PlaceOrderUseCase,
) : ViewModel() {

    var state by mutableStateOf(PlaceOrderUiState())
        private set

    private var searchJob: Job? = null
    private var fetchJob: Job? = null

    init {
        onIntent(PlaceOrderIntent.LoadBeat)
    }

    fun onIntent(intent: PlaceOrderIntent) {
        when (intent) {
            PlaceOrderIntent.LoadBeat -> loadBeat()
            is PlaceOrderIntent.RetailerSelected -> {
                state = state.copy(selectedRetailerId = intent.id, products = emptyList(), cart = emptyList())
                if (intent.id != null) loadProducts()
            }
            is PlaceOrderIntent.SearchChanged -> {
                state = state.copy(search = intent.query)
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(300)
                    loadProducts()
                }
            }
            is PlaceOrderIntent.QtyChanged -> state = state.copy(
                qtyInputs = state.qtyInputs + (intent.productId to intent.qty),
            )
            is PlaceOrderIntent.AddToCart -> addToCart(intent.product)
            is PlaceOrderIntent.RemoveFromCart -> state = state.copy(
                cart = state.cart.filter { it.productId != intent.productId },
            )
            PlaceOrderIntent.PlaceOrder -> placeOrder()
            PlaceOrderIntent.DismissSuccess -> state = state.copy(successOrderNumber = null)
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

    private fun loadProducts() {
        if (state.selectedRetailerId == null) return
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            state = state.copy(isLoadingProducts = true)
            when (val result = getProductsUseCase(state.search)) {
                is AppResult.Success -> state = state.copy(isLoadingProducts = false, products = result.data)
                is AppResult.Error -> state = state.copy(isLoadingProducts = false, error = result.message)
            }
        }
    }

    private fun addToCart(product: Product) {
        val qty = state.qtyInputs[product.id]?.toIntOrNull() ?: 0
        if (qty <= 0) return
        val line = CartLine(product.id, product.name, qty, product.retailerPrice)
        val updated = state.cart.filter { it.productId != product.id } + line
        state = state.copy(cart = updated, qtyInputs = state.qtyInputs + (product.id to ""))
    }

    private fun placeOrder() {
        val retailerId = state.selectedRetailerId ?: return
        viewModelScope.launch {
            state = state.copy(isPlacing = true, error = null)
            when (val result = placeOrderUseCase(retailerId, state.cart)) {
                is AppResult.Success -> state = state.copy(
                    isPlacing = false,
                    successOrderNumber = result.data.orderNumber,
                    successOrderId = result.data.id,
                    cart = emptyList(),
                )
                is AppResult.Error -> state = state.copy(isPlacing = false, error = result.message)
            }
        }
    }
}
