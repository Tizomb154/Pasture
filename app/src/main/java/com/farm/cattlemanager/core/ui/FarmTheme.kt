package com.farm.cattlemanager.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Pasture Brand Colors (from BRAND_GUIDE.md)
// Primary: Terracotta #C96A4A / #E89B7A (light)
// Primary Dark: #B55A3D
// Accent: Mustard #D4A843 / #E8C47A (light)
// Secondary: Sky #6BA3D6 / #9BC4E8 (light)
// Background: Cream #FDF6E3 / #1E1C18 (dark)
// Surface: Cream Dark #F0E8D0 / #28251F (dark)
// Text Primary: Charcoal #2D2D2D / #F5F0E8 (dark)
// Text Secondary: #5A5A5A / #C8C0B0 (dark)
// Text Muted: #8A8A8A / #9A9282 (dark)
// Success: #7DB87D
// Warning: #D4A843
// Error: #D67A6B
// Info: #6BA3D6

private val PastureLightColors = lightColorScheme(
    primary = Color(0xFFC96A4A),       // Terracotta
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE89B7A), // Terracotta Light
    onPrimaryContainer = Color(0xFF2D2D2D),
    secondary = Color(0xFF6BA3D6),      // Sky
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF9BC4E8), // Sky Light
    onSecondaryContainer = Color(0xFF2D2D2D),
    tertiary = Color(0xFFD4A843),       // Mustard
    onTertiary = Color(0xFF2D2D2D),
    tertiaryContainer = Color(0xFFE8C47A), // Mustard Light
    onTertiaryContainer = Color(0xFF2D2D2D),
    surface = Color(0xFFFDF6E3),        // Cream
    onSurface = Color(0xFF2D2D2D),      // Charcoal
    surfaceContainerLow = Color(0xFFF0E8D0),  // Cream Dark
    surfaceContainer = Color(0xFFE8DCC8),
    surfaceContainerHigh = Color(0xFFDCC8B0),
    surfaceContainerHighest = Color(0xFFD0BCA0),
    surfaceVariant = Color(0xFFE8DCC8),
    onSurfaceVariant = Color(0xFF5A5A5A),
    outline = Color(0xFFC96A4A),
    outlineVariant = Color(0xFFE89B7A),
    error = Color(0xFFD67A6B),
    onError = Color.White,
    errorContainer = Color(0xFFFCE4EC),
    onErrorContainer = Color(0xFF2D2D2D),
    inverseSurface = Color(0xFF2D2D2D),
    inverseOnSurface = Color(0xFFFDF6E3),
    inversePrimary = Color(0xFFE89B7A),
)

private val PastureDarkColors = darkColorScheme(
    primary = Color(0xFFE89B7A),        // Terracotta Light
    onPrimary = Color(0xFF2D2D2D),
    primaryContainer = Color(0xFFC96A4A),
    onPrimaryContainer = Color(0xFFF5F0E8),
    secondary = Color(0xFF9BC4E8),      // Sky Light
    onSecondary = Color(0xFF2D2D2D),
    secondaryContainer = Color(0xFF6BA3D6),
    onSecondaryContainer = Color(0xFFF5F0E8),
    tertiary = Color(0xFFE8C47A),       // Mustard Light
    onTertiary = Color(0xFF2D2D2D),
    tertiaryContainer = Color(0xFFD4A843),
    onTertiaryContainer = Color(0xFFF5F0E8),
    surface = Color(0xFF1E1C18),        // Dark Warm
    onSurface = Color(0xFFF5F0E8),      // Warm White
    surfaceContainerLow = Color(0xFF28251F),  // Darker Warm
    surfaceContainer = Color(0xFF3D3830),
    surfaceContainerHigh = Color(0xFF4A453B),
    surfaceContainerHighest = Color(0xFF575146),
    surfaceVariant = Color(0xFF3D3830),
    onSurfaceVariant = Color(0xFFC8C0B0),
    outline = Color(0xFFE89B7A),
    outlineVariant = Color(0xFFC96A4A),
    error = Color(0xFFD67A6B),
    onError = Color(0xFF2D2D2D),
    errorContainer = Color(0xFF5D2B2B),
    onErrorContainer = Color(0xFFF5F0E8),
    inverseSurface = Color(0xFFF5F0E8),
    inverseOnSurface = Color(0xFF2D2D2D),
    inversePrimary = Color(0xFFC96A4A),
)

@Composable
fun FarmTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PastureDarkColors else PastureLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = FarmTypography,
        shapes = FarmShapes,
        content = content,
    )
}