package com.aininja.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = DeepTeal,
    onPrimary = White,
    primaryContainer = DeepTeal.copy(alpha = 0.15f),
    onPrimaryContainer = DeepTeal,
    secondary = ElectricBlue,
    onSecondary = White,
    secondaryContainer = ElectricBlue.copy(alpha = 0.15f),
    onSecondaryContainer = ElectricBlue,
    tertiary = WarmAmber,
    background = DeepNavy,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    outlineVariant = SubtleBorder,
    error = WrongRed,
    onError = White,
    surfaceTint = DeepTeal,
    inverseSurface = Color(0xFFF0F0FF),
    inverseOnSurface = DeepNavy,
    inversePrimary = DeepTeal,
    scrim = Color(0xFF000000),
)

@Composable
fun AINinjaTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
