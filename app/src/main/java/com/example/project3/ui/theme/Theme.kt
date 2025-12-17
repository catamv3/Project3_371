package com.example.project3.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Dark color scheme for the app.
 * Very dark backgrounds with light text for maximum contrast.
 * Text fields use dark blacks and greys.
 */
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = TextOnPrimary,
    primaryContainer = PrimaryBlueDark,
    onPrimaryContainer = TextDarkMode,
    secondary = SecondaryGreen,
    onSecondary = TextOnPrimary,
    secondaryContainer = SecondaryGreenDark,
    onSecondaryContainer = TextDarkMode,
    tertiary = SecondaryPink,
    onTertiary = TextOnPrimary,
    tertiaryContainer = SecondaryPinkDark,
    onTertiaryContainer = TextDarkMode,
    background = BackgroundDark,
    onBackground = TextDarkMode,
    surface = TextFieldSurfaceDark,  // Dark grey for surfaces
    onSurface = TextDarkMode,
    surfaceVariant = TextFieldBackgroundDark,  // Very dark black for text fields
    onSurfaceVariant = TextSecondaryDarkMode,
    error = ErrorRed,
    onError = TextOnPrimary,
    outline = TextFieldBorderDark,  // Dark grey borders
    outlineVariant = Color(0xFF2A2A2A),
    surfaceTint = Color(0xFF1A1A1A)
)

/**
 * Light color scheme for the app (default for kids).
 * Uses light blues and soft navy colors for a calming, friendly interface.
 */
private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = TextOnPrimary,
    primaryContainer = PrimaryBlueLight,
    onPrimaryContainer = SoftNavy,  // Soft navy for text on light blue
    secondary = SecondaryGreen,
    onSecondary = TextOnPrimary,
    secondaryContainer = Color(0xFFB2DFDB),  // Light teal
    onSecondaryContainer = Color(0xFF004D40),  // Dark teal text
    tertiary = SecondaryPink,
    onTertiary = TextOnPrimary,
    tertiaryContainer = Color(0xFFF8BBD0),  // Light pink
    onTertiaryContainer = Color(0xFF880E4F),  // Dark pink text
    background = LightBlueBackground,  // Light blue background
    onBackground = SoftNavy,  // Soft navy text
    surface = CardBackgroundLight,  // Very light blue for surfaces
    onSurface = SoftNavy,  // Soft navy text
    surfaceVariant = TextFieldBackgroundLight,  // Light blue for text fields
    onSurfaceVariant = TextFieldTextLight,  // Deep navy for text field text
    error = ErrorRed,
    onError = TextOnPrimary,
    outline = TextFieldBorderLight,  // Light blue borders
    outlineVariant = Color(0xFFBBDEFB),  // Very light blue variant
    surfaceTint = PrimaryBlue
)

/**
 * Main theme composable for the app.
 * Uses light theme by default for better visibility for children.
 *
 * @param darkTheme Whether to use dark theme
 * @param content The content to theme
 */
@Composable
fun Project3Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = if (darkTheme) {
                BackgroundDark.toArgb()  // Very dark status bar for dark mode
            } else {
                colorScheme.primary.toArgb()
            }
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
