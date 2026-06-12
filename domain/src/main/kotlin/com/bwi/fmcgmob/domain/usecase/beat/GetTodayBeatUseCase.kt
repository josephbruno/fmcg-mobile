package com.bwi.fmcgmob.domain.usecase.beat

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.Retailer
import com.bwi.fmcgmob.domain.repository.BeatRepository

class GetTodayBeatUseCase(private val beatRepository: BeatRepository) {
    suspend operator fun invoke(): AppResult<List<Retailer>> = beatRepository.getTodayRetailers()
}
