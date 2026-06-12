package com.bwi.fmcgmob.domain.usecase.team

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.TeamRetailer
import com.bwi.fmcgmob.domain.repository.TeamRepository

class GetMyRetailersUseCase(private val repository: TeamRepository) {
    suspend operator fun invoke(): AppResult<List<TeamRetailer>> = repository.getMyRetailers()
}
