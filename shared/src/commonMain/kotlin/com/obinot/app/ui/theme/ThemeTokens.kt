package com.obinot.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Color styles available. Each one generates a palette from the same seed.
 * (Moved here from Theme.kt so shared Compose screens and settings can use it.)
 */
enum class ColorStyle(val label: String) {
    TONAL_SPOT("Tonal Spot"),
    VIBRANT("Vibrant"),
    EXPRESSIVE("Expressive"),
    FRUIT_SALAD("Fruit Salad"),
    NEUTRAL("Neutral"),
    FIDELITY("Fidelity"),
    MONOCHROME("Monochrome"),
    DUO_MODE("Duo Mode")
}

/** true cuando la composición actual usa Duo Mode (para preservar colores de labels, acentos, etc.). */
val LocalIsDuoMode = compositionLocalOf { false }

/** true cuando el tema activo es AMOLED (negro puro). */
val LocalIsAmoled = compositionLocalOf { false }

/**
 * Fondo para pantallas de lectura de notas: negro puro en AMOLED, gris oscuro
 * cuando el tema es oscuro normal y superficie clara en modo claro.
 */
@Composable
fun readerBackgroundColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return when {
        LocalIsAmoled.current -> Color.Black
        scheme.background.luminance() < 0.5f -> scheme.surfaceContainer
        else -> scheme.surface
    }
}

/**
 * Modo desértico como variante de Duo Mode (misma identidad: tinta oscura sobre
 * papel + acentos violeta/cian), pero con papel arena cálido en vez de blanco.
 * Se usa cuando el estilo activo es Duo Mode y el usuario activa "Desértico".
 */
val DuoDesertColorScheme = lightColorScheme(
    primary = Color(0xFF2A2118),
    onPrimary = Color(0xFFFFFBF2),
    primaryContainer = Color(0xFF3A2E20),
    onPrimaryContainer = Color(0xFFFFFBF2),
    inversePrimary = Color(0xFFD8C7AC),
    secondary = DuoVioletLight,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = DuoVioletContainerLight,
    onSecondaryContainer = Color(0xFF1B0F5C),
    tertiary = DuoCyanLight,
    onTertiary = Color(0xFF002B33),
    tertiaryContainer = DuoCyanContainerLight,
    onTertiaryContainer = Color(0xFF003641),
    background = Color(0xFFFAF1DF),
    onBackground = Color(0xFF2A2118),
    surface = Color(0xFFFAF1DF),
    onSurface = Color(0xFF2A2118),
    surfaceVariant = Color(0xFFEFE0C6),
    onSurfaceVariant = Color(0xFF5C4E3A),
    surfaceTint = Color(0xFF2A2118),
    surfaceBright = Color(0xFFFFF8EA),
    surfaceDim = Color(0xFFE6D7BB),
    surfaceContainerLowest = Color(0xFFFFFAF0),
    surfaceContainerLow = Color(0xFFF7EDDA),
    surfaceContainer = Color(0xFFF7EDDA),
    surfaceContainerHigh = Color(0xFFF0E2C8),
    surfaceContainerHighest = Color(0xFFE8D9BC),
    inverseSurface = Color(0xFF2A2118),
    inverseOnSurface = Color(0xFFFAF1DF),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFFB9A88C),
    outlineVariant = Color(0xFFD9C8AB),
    scrim = Color(0xFF000000),
    primaryFixed = Color(0xFFEFE0C6),
    primaryFixedDim = Color(0xFFD9C8AB),
    onPrimaryFixed = Color(0xFF2A2118),
    onPrimaryFixedVariant = Color(0xFF3A2E20),
    secondaryFixed = Color(0xFFDCE7FF),
    secondaryFixedDim = Color(0xFFB9D0FF),
    onSecondaryFixed = Color(0xFF0B2B59),
    onSecondaryFixedVariant = Color(0xFF1F4A8A),
    tertiaryFixed = Color(0xFFD7EEE9),
    tertiaryFixedDim = Color(0xFFB2DCD3),
    onTertiaryFixed = Color(0xFF043B36),
    onTertiaryFixedVariant = Color(0xFF0B544D)
)

/** Modo desértico (light cálido): tonos arena para lectura prolongada. */
val DesertLightColorScheme = lightColorScheme(
    primary = Color(0xFF7A5230),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF0DCC3),
    onPrimaryContainer = Color(0xFF2E1F0F),
    inversePrimary = Color(0xFFE7C6A0),
    secondary = Color(0xFF6B5B3E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEFE2CC),
    onSecondaryContainer = Color(0xFF241B0A),
    tertiary = Color(0xFF8A6A2F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF5E3BF),
    onTertiaryContainer = Color(0xFF2B1F05),
    background = Color(0xFFF7F1E3),
    onBackground = Color(0xFF2B2418),
    surface = Color(0xFFFBF6EA),
    onSurface = Color(0xFF2B2418),
    surfaceVariant = Color(0xFFEDE3CF),
    onSurfaceVariant = Color(0xFF5A4D3A),
    surfaceTint = Color(0xFF7A5230),
    surfaceBright = Color(0xFFFDF9F0),
    surfaceDim = Color(0xFFE3D9C4),
    surfaceContainerLowest = Color(0xFFFDF9F0),
    surfaceContainerLow = Color(0xFFF8F1E2),
    surfaceContainer = Color(0xFFF3EBDA),
    surfaceContainerHigh = Color(0xFFEDE4D1),
    surfaceContainerHighest = Color(0xFFE7DDC8),
    inverseSurface = Color(0xFF33291C),
    inverseOnSurface = Color(0xFFF7F1E3),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFF8A7A62),
    outlineVariant = Color(0xFFD8CCB6),
    scrim = Color(0xFF000000),
    primaryFixed = Color(0xFFF0DCC3),
    primaryFixedDim = Color(0xFFE0C4A0),
    onPrimaryFixed = Color(0xFF2E1F0F),
    onPrimaryFixedVariant = Color(0xFF5C3D1E),
    secondaryFixed = Color(0xFFEFE2CC),
    secondaryFixedDim = Color(0xFFD5C4A4),
    onSecondaryFixed = Color(0xFF241B0A),
    onSecondaryFixedVariant = Color(0xFF4A3D24),
    tertiaryFixed = Color(0xFFF5E3BF),
    tertiaryFixedDim = Color(0xFFE3CB9A),
    onTertiaryFixed = Color(0xFF2B1F05),
    onTertiaryFixedVariant = Color(0xFF5C4519)
)

/**
 * Parses "#RRGGBB", "RRGGBB" or "#AARRGGBB" into a Compose Color.
 * Replaces android.graphics.Color.parseColor so label colors resolve on every platform.
 */
fun parseHexColor(hex: String): Color? {
    val cleaned = hex.trim().removePrefix("#")
    val value = when (cleaned.length) {
        6 -> cleaned.toLongOrNull(16)?.let { 0xFF000000L or it }
        8 -> cleaned.toLongOrNull(16)
        else -> null
    } ?: return null
    return Color(value)
}
