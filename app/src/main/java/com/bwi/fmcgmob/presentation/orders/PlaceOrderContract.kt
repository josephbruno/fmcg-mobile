package com.bwi.fmcgmob.presentation.orders

import androidx.compose.runtime.Immutable
import com.bwi.fmcgmob.domain.model.CartLine
import com.bwi.fmcgmob.domain.model.Product
import com.bwi.fmcgmob.domain.model.Retailer

@Immutable
data class PlaceOrderUiState(
    val isLoadingBeat: Boolean = true,
    val isLoadingProducts: Boolean = false,
    val error: String? = null,
    val retailers: List<Retailer> = emptyList(),
    val selectedRetailerId: Long? = null,
    val search: String = "",
    val products: List<Product> = emptyList(),
    val qtyInputs: Map<Long, String> = emptyMap(),
    val cart: List<CartLine> = emptyList(),
    val isPlacing: Boolean = false,
    val successOrderNumber: String? = null,
    val successOrderId: Long? = null,
)

sealed interface PlaceOrderIntent {
    data object LoadBeat : PlaceOrderIntent
    data class RetailerSelected(val id: Long?) : PlaceOrderIntent
    data class SearchChanged(val query: String) : PlaceOrderIntent
    data class QtyChanged(val productId: Long, val qty: String) : PlaceOrderIntent
    data class AddToCart(val product: Product) : PlaceOrderIntent
    data class RemoveFromCart(val productId: Long) : PlaceOrderIntent
    data object PlaceOrder : PlaceOrderIntent
    data object DismissSuccess : PlaceOrderIntent
}
