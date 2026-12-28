package com.example.grocytrack.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SoftGreen,
    onPrimary = Color.Black,
    primaryContainer = EmeraldGreenDark,
    onPrimaryContainer = Color.White,
    secondary = SoftGreen,
    onSecondary = Color.Black,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = Color.White,
    tertiary = ExpenseOrange,
    background = DarkCharcoal,
    onBackground = Color.White,
    surface = DarkSurface,
    onSurface = Color.White,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCCCCCC),
    error = ErrorRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldGreen,
    onPrimary = Color.White,
    primaryContainer = SoftGreenContainer,
    onPrimaryContainer = EmeraldGreenDark,
    secondary = SoftGreen,
    onSecondary = Color.White,
    secondaryContainer = SoftGreenLight,
    onSecondaryContainer = EmeraldGreenDark,
    tertiary = ExpenseOrange,
    background = LightBackground,
    onBackground = Color(0xFF1F1F1F),
    surface = LightSurface,
    onSurface = Color(0xFF1F1F1F),
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF555555),
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun GrocyTrackTheme(
    themePreference: String = "System",
    darkTheme: Boolean = when (themePreference) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemInDarkTheme()
    },
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
