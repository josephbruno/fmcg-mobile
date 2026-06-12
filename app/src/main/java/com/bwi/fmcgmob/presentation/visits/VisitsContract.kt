package com.bwi.fmcgmob.presentation.visits

import androidx.compose.runtime.Immutable
import com.bwi.fmcgmob.domain.model.Retailer
import com.bwi.fmcgmob.domain.model.VisitStatus

@Immutable
data class VisitsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val retailers: List<Retailer> = emptyList(),
    val showVisitDialog: Boolean = false,
    val selectedRetailer: Retailer? = null,
    val visitStatus: VisitStatus = VisitStatus.VISITED,
    val visitNotes: String = "",
    val isSaving: Boolean = false,
    val isFetchingLocation: Boolean = false,
)

sealed interface VisitsIntent {
    data object Load : VisitsIntent
    data class OpenVisit(val retailer: Retailer) : VisitsIntent
    data object DismissVisit : VisitsIntent
    data class StatusChanged(val status: VisitStatus) : VisitsIntent
    data class NotesChanged(val notes: String) : VisitsIntent
    data class SubmitVisit(val lat: Double? = null, val lng: Double? = null) : VisitsIntent
    data object LocationFetchStarted : VisitsIntent
}
