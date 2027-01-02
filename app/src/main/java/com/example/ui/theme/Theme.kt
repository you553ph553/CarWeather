package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.data.model.DisplayScale

val LocalIsDarkTheme = compositionLocalOf { true }
val LocalDisplayScale = compositionLocalOf { DisplayScale.NORMAL }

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

private val PixelWeatherLightColorScheme = lightColorScheme(
    primary = ExpressiveBlueLight,
    onPrimary = Color.White,
    primaryContainer = ExpressiveBlueLightContainer,
    onPrimaryContainer = Color(0xFF042B68),
    secondary = Color(0xFF006780),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC2ECFF),
    onSecondaryContainer = Color(0xFF001F2A),
    tertiary = Color(0xFF5B3F9E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEADDFF),
    onTertiaryContainer = Color(0xFF220B55),
    background = Color(0xFFEEF4FC),
    onBackground = OnLightPrimary,
    surface = Color(0xFFF6F9FF),
    onSurface = OnLightPrimary,
    surfaceVariant = Color(0xFFE1E9F5),
    onSurfaceVariant = OnLightSecondary,
    outline = Color(0x3312233B)
)

val PixelWeatherShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun MyApplicationTheme(
    isDarkTheme: Boolean = true,
    dynamicColor: Boolean = true,
    displayScale: DisplayScale = DisplayScale.NORMAL,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDarkTheme -> PixelWeatherDarkColorScheme
        else -> PixelWeatherLightColorScheme
    }
    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = (baseDensity.fontScale * displayScale.fontFactor).coerceIn(0.85f, 1.85f)
    )
    CompositionLocalProvider(
        LocalIsDarkTheme provides isDarkTheme,
        LocalDisplayScale provides displayScale,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PixelWeatherTypography,
            shapes = PixelWeatherShapes,
            content = content
        )
    }
}
