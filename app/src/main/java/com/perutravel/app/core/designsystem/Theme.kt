package com.perutravel.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = TerracottaOnPrimary,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = TerracottaOnContainer,
    secondary = TiticacaSecondary,
    onSecondary = TiticacaOnSecondary,
    secondaryContainer = TiticacaContainer,
    onSecondaryContainer = TiticacaOnContainer,
    tertiary = IntiTertiary,
    onTertiary = IntiOnTertiary,
    tertiaryContainer = IntiContainer,
    onTertiaryContainer = IntiOnContainer,
    background = AltiplanoBackgroundLight,
    onBackground = AltiplanoOnSurfaceLight,
    surface = AltiplanoSurfaceLight,
    onSurface = AltiplanoOnSurfaceLight,
    surfaceVariant = AltiplanoSurfaceVariantLight,
    onSurfaceVariant = AltiplanoOnSurfaceVariantLight
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB4A8),
    onPrimary = Color(0xFF690001),
    primaryContainer = Color(0xFF912516),
    onPrimaryContainer = Color(0xFFFFDAD4),
    secondary = Color(0xFF93CFE6),
    onSecondary = Color(0xFF003546),
    secondaryContainer = Color(0xFF004D63),
    onSecondaryContainer = Color(0xFFCAE6F2),
    tertiary = Color(0xFFEAC15F),
    onTertiary = Color(0xFF473200),
    tertiaryContainer = Color(0xFF664900),
    onTertiaryContainer = Color(0xFFFFDF9B),
    background = AltiplanoBackgroundDark,
    onBackground = AltiplanoOnSurfaceDark,
    surface = AltiplanoSurfaceDark,
    onSurface = AltiplanoOnSurfaceDark,
    surfaceVariant = AltiplanoSurfaceVariantDark,
    onSurfaceVariant = AltiplanoOnSurfaceVariantDark
)

@Composable
fun PeruTravelTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = PeruTravelTypography,
        content = content
    )
}
