package com.bwi.fmcgmob.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bwi.fmcgmob.ui.theme.FmcgOnSurfaceVariant
import com.bwi.fmcgmob.ui.theme.FmcgOutline
import com.bwi.fmcgmob.ui.theme.FmcgPrimary
import com.bwi.fmcgmob.ui.theme.FmcgPrimaryContainer
import com.bwi.fmcgmob.ui.theme.FmcgPrimaryDark
import com.bwi.fmcgmob.ui.theme.FmcgPrimaryLight
import com.bwi.fmcgmob.ui.theme.FmcgSecondary
import com.bwi.fmcgmob.ui.theme.FmcgSecondaryContainer
import com.bwi.fmcgmob.ui.theme.FmcgSuccess
import com.bwi.fmcgmob.ui.theme.FmcgSurface
import com.bwi.fmcgmob.ui.theme.FmcgSurfaceCard

private val LoginCardShape = RoundedCornerShape(24.dp)
private val FieldShape = RoundedCornerShape(12.dp)
private val IconPurple = FmcgPrimaryLight

@Composable
fun LoginHeroBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(FmcgPrimaryDark, FmcgPrimary, FmcgPrimaryLight.copy(alpha = 0.85f)),
            ),
        ),
    ) {
        Box(
            Modifier
                .size(180.dp)
                .offset(x = (-40).dp, y = 20.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f)),
        )
        Box(
            Modifier
                .size(120.dp)
                .align(Alignment.TopEnd)
                .offset(x = 30.dp, y = 48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f)),
        )
        Box(
            Modifier
                .size(90.dp)
                .align(Alignment.CenterEnd)
                .offset(x = (-20).dp, y = 100.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f)),
        )
    }
}

@Composable
fun LoginHeroBranding(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.Shield,
                contentDescription = null,
                tint = FmcgPrimary,
                modifier = Modifier.size(30.dp),
            )
        }
        Text(
            "FMCG Field",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Text(
            "Salesman mobile app",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.88f),
        )
    }
}

@Composable
fun LoginFormCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = LoginCardShape,
        colors = CardDefaults.cardColors(containerColor = FmcgSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(
            Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
            content = { content() },
        )
    }
}

@Composable
fun LoginWelcomeHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(FmcgPrimaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Shield, contentDescription = null, tint = FmcgPrimary, modifier = Modifier.size(26.dp))
        }
        Column {
            Text(
                "Welcome back!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = FmcgPrimary,
            )
            Text(
                "Sign in to continue to your account",
                style = MaterialTheme.typography.bodySmall,
                color = FmcgOnSurfaceVariant,
            )
        }
    }
}

@Composable
fun LoginEmailField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isValid = value.contains('@') && value.contains('.') && value.length >= 5
    val fieldColors = loginFieldColors()

    Column(modifier) {
        Text("Email", style = MaterialTheme.typography.labelMedium, color = FmcgPrimary, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Enter your email", color = FmcgOnSurfaceVariant.copy(alpha = 0.6f)) },
            leadingIcon = {
                Icon(Icons.Outlined.Email, contentDescription = null, tint = IconPurple)
            },
            trailingIcon = {
                if (isValid) {
                    Icon(Icons.Default.Check, contentDescription = "Valid", tint = FmcgSuccess)
                }
            },
            colors = fieldColors,
            shape = FieldShape,
        )
    }
}

@Composable
fun LoginPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fieldColors = loginFieldColors()

    Column(modifier) {
        Text("Password", style = MaterialTheme.typography.labelMedium, color = FmcgPrimary, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Enter your password", color = FmcgOnSurfaceVariant.copy(alpha = 0.6f)) },
            leadingIcon = {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = IconPurple)
            },
            trailingIcon = {
                IconButton(onClick = onToggleVisibility) {
                    Icon(
                        if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (visible) "Hide password" else "Show password",
                        tint = IconPurple,
                    )
                }
            },
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            colors = fieldColors,
            shape = FieldShape,
        )
    }
}

@Composable
fun LoginRememberForgotRow(
    rememberMe: Boolean,
    onRememberMeChange: (Boolean) -> Unit,
    onForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onRememberMeChange(!rememberMe) },
        ) {
            Checkbox(
                checked = rememberMe,
                onCheckedChange = onRememberMeChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = FmcgSecondary,
                    checkmarkColor = Color.White,
                    uncheckedColor = FmcgOutline,
                ),
            )
            Text("Remember me", style = MaterialTheme.typography.bodyMedium, color = FmcgPrimary)
        }
        TextButton(onClick = onForgotPassword) {
            Text("Forgot password?", color = FmcgSecondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun LoginSignInButton(
    onClick: () -> Unit,
    loading: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = FmcgSecondary,
            contentColor = Color.White,
            disabledContainerColor = FmcgSecondary.copy(alpha = 0.45f),
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
        } else {
            Text("Sign in", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun LoginSocialDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HorizontalDivider(Modifier.weight(1f), color = FmcgOutline)
        Text("or continue with", style = MaterialTheme.typography.bodySmall, color = FmcgOnSurfaceVariant)
        HorizontalDivider(Modifier.weight(1f), color = FmcgOutline)
    }
}

@Composable
fun LoginSocialButtons(
    onGoogleClick: () -> Unit,
    onMobileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LoginSocialButton(
            label = "Google",
            modifier = Modifier.weight(1f),
            onClick = onGoogleClick,
            leading = { GoogleMark() },
        )
        LoginSocialButton(
            label = "Mobile number",
            modifier = Modifier.weight(1f),
            onClick = onMobileClick,
            leading = {
                Icon(Icons.Outlined.Phone, contentDescription = null, tint = IconPurple, modifier = Modifier.size(20.dp))
            },
        )
    }
}

@Composable
private fun LoginSocialButton(
    label: String,
    onClick: () -> Unit,
    leading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, FmcgOutline),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = FmcgSurface),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
    ) {
        leading()
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = FmcgPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun GoogleMark() {
    Box(
        modifier = Modifier.size(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "G",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFF4285F4),
        )
    }
}

@Composable
fun LoginSecurityFooter(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(FmcgSecondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Shield, contentDescription = null, tint = FmcgSecondary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                "Secure and trusted login",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = FmcgPrimary,
            )
            Text(
                "Your data is protected with us",
                style = MaterialTheme.typography.bodySmall,
                color = FmcgOnSurfaceVariant,
                textAlign = TextAlign.Start,
            )
        }
    }
}

@Composable
private fun loginFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = FmcgSecondary,
    unfocusedBorderColor = FmcgOutline,
    focusedLabelColor = FmcgSecondary,
    cursorColor = FmcgSecondary,
    focusedLeadingIconColor = IconPurple,
    unfocusedLeadingIconColor = IconPurple,
)
