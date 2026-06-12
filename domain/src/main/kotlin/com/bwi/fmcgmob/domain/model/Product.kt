package com.bwi.fmcgmob.domain.model

data class Product(
    val id: Long,
    val name: String,
    val retailerPrice: Double,
    val imageUrl: String?,
)

data class CartLine(
    val productId: Long,
    val name: String,
    val qty: Int,
    val unitPrice: Double,
) {
    val lineTotal: Double get() = unitPrice * qty
}
