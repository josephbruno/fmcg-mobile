package com.bwi.fmcgmob.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val FmcgLightColorScheme = lightColorScheme(
    primary = FmcgPrimary,
    onPrimary = FmcgSurface,
    primaryContainer = FmcgPrimaryContainer,
    onPrimaryContainer = FmcgPrimary,
    secondary = FmcgSecondary,
    onSecondary = FmcgSurface,
    secondaryContainer = FmcgSecondaryContainer,
    onSecondaryContainer = FmcgSecondaryDark,
    tertiary = FmcgPrimaryLight,
    background = FmcgBackground,
    onBackground = FmcgOnSurface,
    surface = FmcgSurface,
    onSurface = FmcgOnSurface,
    surfaceVariant = FmcgSurfaceVariant,
    onSurfaceVariant = FmcgOnSurfaceVariant,
    outline = FmcgOutline,
    outlineVariant = FmcgOutline,
    error = FmcgError,
    onError = FmcgSurface,
    errorContainer = FmcgErrorContainer,
    onErrorContainer = FmcgOnErrorContainer,
)

@Composable
fun FMCGMOBTheme(content: @Composable () -> Unit) {
    val colorScheme = FmcgLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = FmcgPrimaryDark.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = FmcgShapes,
        content = content,
    )
}
