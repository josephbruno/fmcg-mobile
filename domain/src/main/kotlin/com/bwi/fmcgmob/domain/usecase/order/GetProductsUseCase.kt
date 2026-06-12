package com.bwi.fmcgmob.domain.usecase.order

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.Product
import com.bwi.fmcgmob.domain.repository.OrderRepository

class GetProductsUseCase(private val orderRepository: OrderRepository) {
    suspend operator fun invoke(search: String? = null): AppResult<List<Product>> =
        orderRepository.getProducts(search?.takeIf { it.isNotBlank() })
}
