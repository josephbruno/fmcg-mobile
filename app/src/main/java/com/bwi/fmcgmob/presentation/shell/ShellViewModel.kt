package com.bwi.fmcgmob.presentation.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bwi.fmcgmob.core.result.AppResult
import com.bwi.fmcgmob.domain.usecase.auth.LogoutUseCase
import com.bwi.fmcgmob.domain.usecase.notification.GetUnreadCountUseCase
import kotlinx.coroutines.launch

class ShellViewModel(
    private val getUnreadCountUseCase: GetUnreadCountUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    fun loadUnreadCount(onResult: (Int) -> Unit) {
        viewModelScope.launch {
            when (val result = getUnreadCountUseCase()) {
                is AppResult.Success -> onResult(result.data)
                is AppResult.Error -> onResult(0)
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onComplete()
        }
    }
}
