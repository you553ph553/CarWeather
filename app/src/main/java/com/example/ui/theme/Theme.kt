package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PixelWeatherDarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimaryDark,
    primaryContainer = AutoAccentBlueContainer,
    onPrimaryContainer = Color(0xFFDCE8FF),
    secondary = SecondarySky,
    onSecondary = Color(0xFF003644),
    secondaryContainer = ExpressiveCyanContainer,
    onSecondaryContainer = Color(0xFFBDF2FF),
    tertiary = ExpressiveViolet,
    onTertiary = Color(0xFF28125C),
    tertiaryContainer = ExpressiveVioletContainer,
    onTertiaryContainer = Color(0xFFEADDFF),
    background = AutoCockpitBg,
    onBackground = OnSkyPrimary,
    surface = SurfaceDark,
    onSurface = OnSkyPrimary,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSkySecondary,
    outline = Color(0x47FFFFFF)
)

val PixelWeatherShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PixelWeatherDarkColorScheme,
        typography = PixelWeatherTypography,
        shapes = PixelWeatherShapes,
        content = content
    )
}
