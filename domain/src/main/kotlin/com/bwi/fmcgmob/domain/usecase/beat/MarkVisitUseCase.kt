package com.bwi.fmcgmob.domain.usecase.beat

import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.VisitStatus
import com.bwi.fmcgmob.domain.repository.BeatRepository

class MarkVisitUseCase(private val beatRepository: BeatRepository) {
    suspend operator fun invoke(
        retailerId: Long,
        status: VisitStatus,
        notes: String?,
        lat: Double? = null,
        lng: Double? = null,
    ): AppResult<Unit> = beatRepository.markVisit(retailerId, status, notes, lat, lng)
}
