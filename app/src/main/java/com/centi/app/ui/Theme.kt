package com.centi.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CentiColors = darkColorScheme(
    primary = Color(0xFF3DDC57),
    onPrimary = Color(0xFF03230B),
    primaryContainer = Color(0xFF123A1E),
    onPrimaryContainer = Color(0xFFB8F5C4),
    secondary = Color(0xFF9DFF70),
    onSecondary = Color(0xFF0B2A06),
    secondaryContainer = Color(0xFF1C3A22),
    onSecondaryContainer = Color(0xFFD7FFC4),
    background = Color(0xFF0E111A),
    onBackground = Color(0xFFECEFF4),
    surface = Color(0xFF161A27),
    onSurface = Color(0xFFECEFF4),
    surfaceVariant = Color(0xFF1E2333),
    onSurfaceVariant = Color(0xFFA3A9BD),
    outline = Color(0xFF3A4157),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF4A1A1A),
    onErrorContainer = Color(0xFFFFDAD6)
)

/** Centi is dark-only: navy background, neon-green accents. */
@Composable
fun CentiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CentiColors, content = content)
}
