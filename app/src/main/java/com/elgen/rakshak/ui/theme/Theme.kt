package com.elgen.rakshak.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ElgenLightColorScheme = lightColorScheme(
    primary = ElgenNavy,
    onPrimary = ElgenOnNavy,
    primaryContainer = ElgenNavyContainer,
    onPrimaryContainer = ElgenNavyDark,

    secondary = ElgenAmber,
    onSecondary = ElgenOnAmber,
    secondaryContainer = ElgenAmberContainer,
    onSecondaryContainer = ElgenAmberDark,

    tertiary = ElgenSuccess,
    onTertiary = ElgenOnNavy,
    tertiaryContainer = ElgenSuccessContainer,
    onTertiaryContainer = ElgenSuccess,

    error = ElgenError,
    onError = ElgenOnNavy,
    errorContainer = ElgenErrorContainer,
    onErrorContainer = ElgenError,

    background = ElgenBackground,
    onBackground = ElgenOnBackground,

    surface = ElgenSurface,
    onSurface = ElgenOnSurface,
    surfaceVariant = ElgenSurfaceVariant,
    onSurfaceVariant = ElgenOnSurfaceVariant,

    outline = ElgenOutline,
    outlineVariant = ElgenOutlineVariant,
)

private val ElgenDarkColorScheme = darkColorScheme(
    primary = ElgenNavyLight,
    onPrimary = ElgenNavyDark,
    primaryContainer = ElgenNavyDark,
    onPrimaryContainer = ElgenNavyContainer,

    secondary = ElgenAmberLight,
    onSecondary = ElgenAmberDark,
    secondaryContainer = ElgenAmberDark,
    onSecondaryContainer = ElgenAmberContainer,

    error = Color(0xFFFF6B6B),
    background = Color(0xFF0D1117),
    surface = Color(0xFF161B22),
    onBackground = Color(0xFFE6EDF3),
    onSurface = Color(0xFFE6EDF3),
)

@Composable
fun ElgenRakshakTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) ElgenDarkColorScheme else ElgenLightColorScheme

    // Status bar appearance (transparent + light/white icons) is set once, app-wide, in
    // MainActivity.enableEdgeToEdge() — doing it again here on every composition previously
    // fought with that and always won, forcing dark icons regardless of what edge-to-edge set.

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ElgenTypography,
        content = content,
    )
}

// Convenience extension
val ColorScheme.success get() = ElgenSuccess
val ColorScheme.successContainer get() = ElgenSuccessContainer
val ColorScheme.warning get() = ElgenWarning
val ColorScheme.warningContainer get() = ElgenWarningContainer
val ColorScheme.subText get() = ElgenSubText
