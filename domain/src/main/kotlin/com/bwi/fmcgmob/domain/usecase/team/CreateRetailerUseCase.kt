package com.bwi.fmcgmob.domain.usecase.team

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.TeamRetailer
import com.bwi.fmcgmob.domain.repository.TeamRepository

class CreateRetailerUseCase(private val repository: TeamRepository) {
    suspend operator fun invoke(
        name: String,
        email: String,
        phone: String?,
        address: String?,
        password: String?,
    ): AppResult<TeamRetailer> = repository.createRetailer(name, email, phone, address, password)
}
