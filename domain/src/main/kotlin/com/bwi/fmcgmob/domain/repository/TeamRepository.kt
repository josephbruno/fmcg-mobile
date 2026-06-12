package com.bwi.fmcgmob.domain.repository

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.TeamRetailer

interface TeamRepository {
    suspend fun getMyRetailers(): AppResult<List<TeamRetailer>>
    suspend fun createRetailer(
        name: String,
        email: String,
        phone: String?,
        address: String?,
        password: String?,
    ): AppResult<TeamRetailer>
}
