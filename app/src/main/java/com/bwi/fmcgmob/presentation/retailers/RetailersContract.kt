package com.bwi.fmcgmob.presentation.retailers

import com.bwi.fmcgmob.domain.model.TeamRetailer

data class RetailersUiState(
    val isLoading: Boolean = false,
    val retailers: List<TeamRetailer> = emptyList(),
    val showDialog: Boolean = false,
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val password: String = "",
    val isSaving: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

sealed interface RetailersIntent {
    data object Load : RetailersIntent
    data object OpenDialog : RetailersIntent
    data object CloseDialog : RetailersIntent
    data class NameChanged(val value: String) : RetailersIntent
    data class EmailChanged(val value: String) : RetailersIntent
    data class PhoneChanged(val value: String) : RetailersIntent
    data class AddressChanged(val value: String) : RetailersIntent
    data class PasswordChanged(val value: String) : RetailersIntent
    data object Submit : RetailersIntent
    data object DismissSuccess : RetailersIntent
}
