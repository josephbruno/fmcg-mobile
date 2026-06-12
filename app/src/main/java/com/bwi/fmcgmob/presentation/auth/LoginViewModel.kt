package com.bwi.fmcgmob.presentation.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.usecase.auth.LoginUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    var state by mutableStateOf(LoginUiState())
        private set

    private val _loginSuccess = MutableSharedFlow<Unit>()
    val loginSuccess: SharedFlow<Unit> = _loginSuccess.asSharedFlow()

    fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.EmailChanged -> state = state.copy(email = intent.value, error = null, infoMessage = null)
            is LoginIntent.PasswordChanged -> state = state.copy(password = intent.value, error = null, infoMessage = null)
            is LoginIntent.RememberMeChanged -> state = state.copy(rememberMe = intent.value)
            LoginIntent.TogglePasswordVisibility -> state = state.copy(passwordVisible = !state.passwordVisible)
            LoginIntent.Submit -> submit()
            LoginIntent.ForgotPassword -> state = state.copy(
                error = null,
                infoMessage = "Contact your distributor admin to reset your password.",
            )
            LoginIntent.ContinueWithGoogle,
            LoginIntent.ContinueWithMobile,
            -> state = state.copy(
                error = null,
                infoMessage = "This sign-in option is not available yet. Use email and password.",
            )
        }
    }

    private fun submit() {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)
            when (val result = loginUseCase(state.email, state.password)) {
                is AppResult.Success -> {
                    state = state.copy(isLoading = false)
                    _loginSuccess.emit(Unit)
                }
                is AppResult.Error -> state = state.copy(isLoading = false, error = result.message)
            }
        }
    }
}
