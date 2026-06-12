package com.bwi.fmcgmob.presentation.visits

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.model.VisitStatus
import com.bwi.fmcgmob.domain.usecase.beat.GetTodayBeatUseCase
import com.bwi.fmcgmob.domain.usecase.beat.MarkVisitUseCase
import kotlinx.coroutines.launch

class VisitsViewModel(
    private val getTodayBeatUseCase: GetTodayBeatUseCase,
    private val markVisitUseCase: MarkVisitUseCase,
) : ViewModel() {

    var state by mutableStateOf(VisitsUiState())
        private set

    init {
        onIntent(VisitsIntent.Load)
    }

    fun onIntent(intent: VisitsIntent) {
        when (intent) {
            VisitsIntent.Load -> load()
            is VisitsIntent.OpenVisit -> state = state.copy(
                showVisitDialog = true,
                selectedRetailer = intent.retailer,
                visitStatus = VisitStatus.VISITED,
                visitNotes = "",
            )
            VisitsIntent.DismissVisit -> state = state.copy(showVisitDialog = false, selectedRetailer = null)
            is VisitsIntent.StatusChanged -> state = state.copy(visitStatus = intent.status)
            is VisitsIntent.NotesChanged -> state = state.copy(visitNotes = intent.notes)
            is VisitsIntent.SubmitVisit -> submitVisit(intent.lat, intent.lng)
            VisitsIntent.LocationFetchStarted -> state = state.copy(isFetchingLocation = true, error = null)
        }
    }

    private fun load() {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)
            when (val result = getTodayBeatUseCase()) {
                is AppResult.Success -> state = state.copy(isLoading = false, retailers = result.data)
                is AppResult.Error -> state = state.copy(isLoading = false, error = result.message)
            }
        }
    }

    private fun submitVisit(lat: Double?, lng: Double?) {
        val retailer = state.selectedRetailer ?: return
        if (state.visitStatus == VisitStatus.VISITED && (lat == null || lng == null)) {
            state = state.copy(
                isFetchingLocation = false,
                error = "GPS location is required when marking a visit as visited",
            )
            return
        }
        viewModelScope.launch {
            state = state.copy(isSaving = true, isFetchingLocation = false, error = null)
            when (
                val result = markVisitUseCase(
                    retailerId = retailer.id,
                    status = state.visitStatus,
                    notes = state.visitNotes.takeIf { it.isNotBlank() },
                    lat = lat,
                    lng = lng,
                )
            ) {
                is AppResult.Success -> {
                    state = state.copy(isSaving = false, showVisitDialog = false, selectedRetailer = null)
                    load()
                }
                is AppResult.Error -> state = state.copy(isSaving = false, error = result.message)
            }
        }
    }
}
