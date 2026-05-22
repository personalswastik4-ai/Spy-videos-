package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = NeonRed,
    onPrimary = PureWhite,
    primaryContainer = VelvetMaroon,
    onPrimaryContainer = PureWhite,
    secondary = BloodRed,
    onSecondary = PureWhite,
    tertiary = GlowCrimson,
    background = PitchBlack,
    onBackground = SilverLight,
    surface = CarbonGrey,
    onSurface = PureWhite,
    surfaceVariant = DarkCharcoal,
    onSurfaceVariant = SilverLight,
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Standardized branding: DarkVerse is exclusively a cinematic dark app!
    dynamicColor: Boolean = false, // Forced brand colors for consistent mysterious vibes
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = PitchBlack.toArgb()
            window.navigationBarColor = PitchBlack.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
