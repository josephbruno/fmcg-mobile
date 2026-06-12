package com.bwi.fmcgmob.presentation.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.domain.usecase.auth.GetSessionUseCase
import kotlinx.coroutines.launch

class SplashViewModel(
    private val getSessionUseCase: GetSessionUseCase,
) : ViewModel() {
    var isLoggedIn by mutableStateOf<Boolean?>(null)
        private set

    init {
        viewModelScope.launch {
            isLoggedIn = getSessionUseCase.isLoggedIn()
        }
    }
}
