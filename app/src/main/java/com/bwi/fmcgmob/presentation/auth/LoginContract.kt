package com.bwi.fmcgmob.presentation.auth

import androidx.compose.runtime.Immutable

@Immutable
data class LoginUiState(
    val email: String = "salesman1@fmcg.com",
    val password: String = "password",
    val passwordVisible: Boolean = false,
    val rememberMe: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null,
    val infoMessage: String? = null,
)

sealed interface LoginIntent {
    data class EmailChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data class RememberMeChanged(val value: Boolean) : LoginIntent
    data object TogglePasswordVisibility : LoginIntent
    data object Submit : LoginIntent
    data object ForgotPassword : LoginIntent
    data object ContinueWithGoogle : LoginIntent
    data object ContinueWithMobile : LoginIntent
}
