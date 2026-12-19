/*
 * Pasture Brand Colors — Jetpack Compose / Kotlin
 * Friendly & Approachable: Terracotta, Mustard, Soft Blue, Cream
 * Drop into: app/src/main/java/com/farm/cattlemanager/core/ui/PastureColors.kt
 */

package com.farm.cattlemanager.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.ColorScheme

object PastureColors {

    // --- Raw brand palette ---
    val Terracotta = Color(0xFFC96A4A)
    val TerracottaDark = Color(0xFFB55A3D)
    val TerracottaLight = Color(0xFFE89B7A)

    val Mustard = Color(0xFFD4A843)
    val MustardDark = Color(0xFFB88F36)
    val MustardLight = Color(0xFFE8C47A)

    val Sky = Color(0xFF6BA3D6)
    val SkyDark = Color(0xFF548BC4)
    val SkyLight = Color(0xFF9BC4E8)

    val Cream = Color(0xFFFDF6E3)
    val CreamDark = Color(0xFFF0E8D0)

    val Charcoal = Color(0xFF2D2D2D)
    val CharcoalLight = Color(0xFF5A5A5A)
    val CharcoalLighter = Color(0xFF8A8A8A)

    // Semantic status colors (harmonized)
    val Success = Color(0xFF7DB87D)
    val Warning = Mustard
    val Error = Color(0xFFD67A6B)
    val Info = Sky

    // --- Light ColorScheme (Material 3) ---
    val LightColorScheme = lightColorScheme(
        primary = Terracotta,
        onPrimary = Color.White,
        primaryContainer = TerracottaLight.copy(alpha = 0.2f),
        onPrimaryContainer = TerracottaDark,

        secondary = Mustard,
        onSecondary = Charcoal,
        secondaryContainer = MustardLight.copy(alpha = 0.2f),
        onSecondaryContainer = MustardDark,

        tertiary = Sky,
        onTertiary = Color.White,
        tertiaryContainer = SkyLight.copy(alpha = 0.2f),
        onTertiaryContainer = SkyDark,

        error = Error,
        onError = Color.White,
        errorContainer = Error.copy(alpha = 0.15f),
        onErrorContainer = Error,

        background = Cream,
        onBackground = Charcoal,

        surface = Cream,
        onSurface = Charcoal,
        surfaceVariant = CreamDark,
        onSurfaceVariant = CharcoalLight,

        outline = TerracottaLight.copy(alpha = 0.4f),
        outlineVariant = TerracottaLight.copy(alpha = 0.2f),

        inverseSurface = Charcoal,
        inverseOnSurface = Cream,
        inversePrimary = TerracottaLight,

        shadow = Charcoal.copy(alpha = 0.1f),
        scrim = Charcoal.copy(alpha = 0.6f),

        surfaceTint = Terracotta,
    )

    // --- Dark ColorScheme (Material 3) ---
    val DarkColorScheme = darkColorScheme(
        primary = TerracottaLight,
        onPrimary = Charcoal,
        primaryContainer = TerracottaDark,
        onPrimaryContainer = Cream,

        secondary = MustardLight,
        onSecondary = Charcoal,
        secondaryContainer = MustardDark,
        onSecondaryContainer = Cream,

        tertiary = SkyLight,
        onTertiary = Charcoal,
        tertiaryContainer = SkyDark,
        onTertiaryContainer = Cream,

        error = Error.copy(alpha = 0.9f),
        onError = Charcoal,
        errorContainer = Error.copy(alpha = 0.2f),
        onErrorContainer = MustardLight,

        background = Color(0xFF1E1C18),
        onBackground = Color(0xFFF5F0E8),

        surface = Color(0xFF1E1C18),
        onSurface = Color(0xFFF5F0E8),
        surfaceVariant = Color(0xFF28251F),
        onSurfaceVariant = Color(0xFFC8C0B0),

        outline = Color(0xFF4A3D32),
        outlineVariant = Color(0xFF4A3D32).copy(alpha = 0.5f),

        inverseSurface = Cream,
        inverseOnSurface = Charcoal,
        inversePrimary = Terracotta,

        shadow = Color.Black.copy(alpha = 0.3f),
        scrim = Color.Black.copy(alpha = 0.6f),

        surfaceTint = TerracottaLight,
    )

    // --- Convenience accessors ---
    @Composable
    fun pastureColors(): PastureColorPalette = MaterialTheme.colorScheme
        .let { scheme ->
            PastureColorPalette(
                terracotta = Terracotta,
                terracottaDark = TerracottaDark,
                terracottaLight = TerracottaLight,
                mustard = Mustard,
                mustardDark = MustardDark,
                mustardLight = MustardLight,
                sky = Sky,
                skyDark = SkyDark,
                skyLight = SkyLight,
                cream = Cream,
                creamDark = CreamDark,
                charcoal = Charcoal,
                charcoalLight = CharcoalLight,
                charcoalLighter = CharcoalLighter,
                success = Success,
                warning = Warning,
                error = Error,
                info = Info,
            )
        }
}

@Immutable
data class PastureColorPalette(
    val terracotta: Color,
    val terracottaDark: Color,
    val terracottaLight: Color,
    val mustard: Color,
    val mustardDark: Color,
    val mustardLight: Color,
    val sky: Color,
    val skyDark: Color,
    val skyLight: Color,
    val cream: Color,
    val creamDark: Color,
    val charcoal: Color,
    val charcoalLight: Color,
    val charcoalLighter: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val info: Color,
) {
    // Semantic aliases for easy migration from UiTokens
    val primary = terracotta
    val primaryContainer = terracottaLight.copy(alpha = 0.2f)
    val accent = mustard
    val secondary = sky
    val background = cream
    val surface = cream
    val onBackground = charcoal
    val onSurface = charcoal
}