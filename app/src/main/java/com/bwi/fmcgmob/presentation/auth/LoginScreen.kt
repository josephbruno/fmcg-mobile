package com.bwi.fmcgmob.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bwi.fmcgmob.presentation.components.ErrorBanner
import com.bwi.fmcgmob.ui.theme.FmcgInfo
import com.bwi.fmcgmob.ui.theme.FmcgSurfaceCard

@Composable
fun LoginScreen(
    state: LoginUiState,
    onIntent: (LoginIntent) -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(FmcgSurfaceCard),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(260.dp),
            ) {
                LoginHeroBackground(Modifier.fillMaxSize())
                Column(
                    Modifier
                        .align(Alignment.Center)
                        .padding(top = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LoginHeroBranding()
                }
            }
            LoginFormCard(
                Modifier
                    .padding(horizontal = 20.dp)
                    .offset(y = (-24).dp),
            ) {
                LoginWelcomeHeader()
                Spacer(Modifier.height(22.dp))
                LoginEmailField(
                    value = state.email,
                    onValueChange = { onIntent(LoginIntent.EmailChanged(it)) },
                )
                Spacer(Modifier.height(16.dp))
                LoginPasswordField(
                    value = state.password,
                    onValueChange = { onIntent(LoginIntent.PasswordChanged(it)) },
                    visible = state.passwordVisible,
                    onToggleVisibility = { onIntent(LoginIntent.TogglePasswordVisibility) },
                )
                Spacer(Modifier.height(12.dp))
                LoginRememberForgotRow(
                    rememberMe = state.rememberMe,
                    onRememberMeChange = { onIntent(LoginIntent.RememberMeChanged(it)) },
                    onForgotPassword = { onIntent(LoginIntent.ForgotPassword) },
                )
                state.infoMessage?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = FmcgInfo)
                }
                state.error?.let {
                    Spacer(Modifier.height(12.dp))
                    ErrorBanner(it)
                }
                Spacer(Modifier.height(18.dp))
                LoginSignInButton(
                    onClick = { onIntent(LoginIntent.Submit) },
                    loading = state.isLoading,
                    enabled = state.email.isNotBlank() && state.password.isNotBlank(),
                )
                Spacer(Modifier.height(20.dp))
                LoginSocialDivider()
                Spacer(Modifier.height(16.dp))
                LoginSocialButtons(
                    onGoogleClick = { onIntent(LoginIntent.ContinueWithGoogle) },
                    onMobileClick = { onIntent(LoginIntent.ContinueWithMobile) },
                )
            }
            Spacer(Modifier.height(36.dp))
            LoginSecurityFooter(Modifier.padding(horizontal = 32.dp))
            Spacer(Modifier.height(32.dp))
        }
    }
}
