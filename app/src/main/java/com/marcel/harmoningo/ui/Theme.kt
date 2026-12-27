package com.marcel.harmoningo.ui

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.marcel.harmoningo.model.ThemePreference

/** The black and the lit key of the piano; everything else on screen stays neutral. */
val Ink = Color(0xFF15171C)
val Lit = Color(0xFFFFCB3D)

/**
 * Yellow (`secondaryContainer`) means "lit": a pressed key, the current lesson, a choice.
 * `tertiaryContainer` is a right answer, `errorContainer` a wrong one and
 * `inverseSurface` the dark panel of the home screen.
 */
private val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Color.White,
    secondary = Color(0xFF5A5E69),
    onSecondary = Color.White,
    secondaryContainer = Lit,
    onSecondaryContainer = Ink,
    tertiaryContainer = Color(0xFFCFEFD6),
    onTertiaryContainer = Color(0xFF0C3B1D),
    errorContainer = Color(0xFFFFDAD3),
    onErrorContainer = Color(0xFF611409),
    background = Color(0xFFF1F2EF),
    onBackground = Ink,
    surface = Color(0xFFF1F2EF),
    onSurface = Ink,
    onSurfaceVariant = Color(0xFF5A5E69),
    surfaceContainerLow = Color.White,
    surfaceContainerHigh = Color(0xFFE1E3DE),
    outline = Color(0xFF7B7F89),
    outlineVariant = Color(0xFFCBCDC8),
    inverseSurface = Ink,
    inverseOnSurface = Color.White,
    inversePrimary = Lit,
)

private val DarkColors = darkColorScheme(
    primary = Lit,
    onPrimary = Ink,
    secondary = Color(0xFFAEB2BE),
    onSecondary = Ink,
    secondaryContainer = Lit,
    onSecondaryContainer = Ink,
    tertiaryContainer = Color(0xFF1D4A2B),
    onTertiaryContainer = Color(0xFFCFF3D8),
    errorContainer = Color(0xFF64211A),
    onErrorContainer = Color(0xFFFFDAD3),
    background = Color(0xFF101115),
    onBackground = Color(0xFFF1F2EF),
    surface = Color(0xFF101115),
    onSurface = Color(0xFFF1F2EF),
    onSurfaceVariant = Color(0xFFAEB2BE),
    surfaceContainerLow = Color(0xFF23262E),
    surfaceContainerHigh = Color(0xFF343843),
    outline = Color(0xFF8B8F9B),
    outlineVariant = Color(0xFF3E424D),
    inverseSurface = Color(0xFF23262E),
    inverseOnSurface = Color.White,
    inversePrimary = Lit,
)

private val AppTypography = with(Typography()) {
    val tight = (-0.02).em
    copy(
        displayLarge = displayLarge.copy(fontWeight = FontWeight.Black, letterSpacing = tight),
        displayMedium = displayMedium.copy(fontWeight = FontWeight.Black, letterSpacing = tight),
        headlineLarge = headlineLarge.copy(fontWeight = FontWeight.Black, letterSpacing = tight),
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.Black, letterSpacing = tight),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = tight),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = tight),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.Bold),
        bodyLarge = bodyLarge.copy(letterSpacing = 0.em),
        bodyMedium = bodyMedium.copy(letterSpacing = 0.em),
        labelLarge = labelLarge.copy(fontWeight = FontWeight.Bold),
    )
}

/** Small corners for keys and controls, larger ones only for whole panels. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun AppTheme(themePreference: ThemePreference, content: @Composable () -> Unit) {
    val darkTheme = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    val activity = LocalActivity.current as? ComponentActivity
    SideEffect {
        val transparent = Color.Transparent.toArgb()
        val bars = SystemBarStyle.auto(transparent, transparent) { darkTheme }
        activity?.enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
