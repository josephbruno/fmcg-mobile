package com.bwi.fmcgmob.presentation.retailers

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.usecase.team.CreateRetailerUseCase
import com.bwi.fmcgmob.domain.usecase.team.GetMyRetailersUseCase
import kotlinx.coroutines.launch

class RetailersViewModel(
    private val getMyRetailersUseCase: GetMyRetailersUseCase,
    private val createRetailerUseCase: CreateRetailerUseCase,
) : ViewModel() {

    var state by mutableStateOf(RetailersUiState())
        private set

    init {
        onIntent(RetailersIntent.Load)
    }

    fun onIntent(intent: RetailersIntent) {
        when (intent) {
            RetailersIntent.Load -> load()
            RetailersIntent.OpenDialog -> state = state.copy(showDialog = true, error = null)
            RetailersIntent.CloseDialog -> state = state.copy(showDialog = false)
            is RetailersIntent.NameChanged -> state = state.copy(name = intent.value)
            is RetailersIntent.EmailChanged -> state = state.copy(email = intent.value)
            is RetailersIntent.PhoneChanged -> state = state.copy(phone = intent.value)
            is RetailersIntent.AddressChanged -> state = state.copy(address = intent.value)
            is RetailersIntent.PasswordChanged -> state = state.copy(password = intent.value)
            RetailersIntent.Submit -> submit()
            RetailersIntent.DismissSuccess -> state = state.copy(success = false)
        }
    }

    private fun load() {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)
            when (val result = getMyRetailersUseCase()) {
                is AppResult.Success -> state = state.copy(isLoading = false, retailers = result.data)
                is AppResult.Error -> state = state.copy(isLoading = false, error = result.message)
            }
        }
    }

    private fun submit() {
        if (state.name.isBlank() || state.email.isBlank()) {
            state = state.copy(error = "Name and email are required")
            return
        }
        viewModelScope.launch {
            state = state.copy(isSaving = true, error = null)
            when (
                val result = createRetailerUseCase(
                    name = state.name.trim(),
                    email = state.email.trim(),
                    phone = state.phone.takeIf { it.isNotBlank() },
                    address = state.address.takeIf { it.isNotBlank() },
                    password = state.password.takeIf { it.isNotBlank() },
                )
            ) {
                is AppResult.Success -> {
                    state = state.copy(
                        isSaving = false,
                        showDialog = false,
                        success = true,
                        name = "",
                        email = "",
                        phone = "",
                        address = "",
                        password = "",
                    )
                    load()
                }
                is AppResult.Error -> state = state.copy(isSaving = false, error = result.message)
            }
        }
    }
}
