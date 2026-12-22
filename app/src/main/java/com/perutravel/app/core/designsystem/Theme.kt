package com.perutravel.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = P3CobaltPrimary,
    onPrimary = P3OnCobaltPrimary,
    primaryContainer = P3ElectricCyanContainer,
    onPrimaryContainer = P3OnElectricCyanContainer,
    secondary = P3MidnightSecondary,
    onSecondary = P3OnMidnightSecondary,
    secondaryContainer = P3SkyContainer,
    onSecondaryContainer = P3OnSkyContainer,
    tertiary = P3AquaTertiary,
    onTertiary = P3OnAquaTertiary,
    tertiaryContainer = P3IceContainer,
    onTertiaryContainer = P3OnIceContainer,
    background = P3BackgroundLight,
    onBackground = P3OnSurfaceLight,
    surface = P3SurfaceLight,
    onSurface = P3OnSurfaceLight,
    surfaceVariant = P3SurfaceVariantLight,
    onSurfaceVariant = P3OnSurfaceVariantLight,
    outline = P3OutlineLight,
    error = P3ErrorLight
)

private val DarkColorScheme = darkColorScheme(
    primary = P3CyanPrimaryDark,
    onPrimary = P3OnCyanPrimaryDark,
    primaryContainer = P3CobaltContainerDark,
    onPrimaryContainer = P3OnCobaltContainerDark,
    secondary = P3BlueSecondaryDark,
    onSecondary = P3OnBlueSecondaryDark,
    secondaryContainer = P3NavyContainerDark,
    onSecondaryContainer = P3OnNavyContainerDark,
    tertiary = P3GlowTertiaryDark,
    onTertiary = P3OnGlowTertiaryDark,
    tertiaryContainer = P3DeepAquaContainerDark,
    onTertiaryContainer = P3OnDeepAquaContainerDark,
    background = P3BackgroundDark,
    onBackground = P3OnSurfaceDark,
    surface = P3SurfaceDark,
    onSurface = P3OnSurfaceDark,
    surfaceVariant = P3SurfaceVariantDark,
    onSurfaceVariant = P3OnSurfaceVariantDark,
    outline = P3OutlineDark,
    error = P3ErrorDark
)

private val PeruTravelShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PeruTravelTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = PeruTravelTypography,
        shapes = PeruTravelShapes,
        content = content
    )
}
