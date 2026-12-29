package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.SkyMood

// Core atmospheric tokens inspired by Google Pixel Weather
val SkySunnyTop = Color(0xFF1565C0)
val SkySunnyMid = Color(0xFF2B88DF)
val SkySunnyBottom = Color(0xFF7EC8F2)

val SkyCloudyTop = Color(0xFF475B70)
val SkyCloudyMid = Color(0xFF64788E)
val SkyCloudyBottom = Color(0xFF8FA1B4)

val SkyRainyTop = Color(0xFF1A2D3E)
val SkyRainyMid = Color(0xFF264053)
val SkyRainyBottom = Color(0xFF3E5B6E)

val SkyNightTop = Color(0xFF0A1026)
val SkyNightMid = Color(0xFF141E3E)
val SkyNightBottom = Color(0xFF25375C)

// Glass card surfaces matching Material You translucent weather tiles
val GlassSurfaceLight = Color(0x30FFFFFF)
val GlassSurfaceDark = Color(0x420C1A2B)
val GlassBorder = Color(0x38FFFFFF)
val GlassBorderStrong = Color(0x55FFFFFF)
val GlassPillActive = Color(0x40FFFFFF)

// Android Auto Cockpit high-contrast dark surfaces
val AutoCockpitBg = Color(0xFF090D16)
val AutoSurfaceCard = Color(0xCC161F30)
val AutoSurfaceElevated = Color(0xE61F2A3F)
val AutoRailBg = Color(0xFF0E1420)
val AutoAccentBlue = Color(0xFF8AB4F8)
val AutoAccentBlueContainer = Color(0xFF1C3A63)

// Text colors
val OnSkyPrimary = Color(0xFFFFFFFF)
val OnSkySecondary = Color(0xD6FFFFFF)
val OnSkyTertiary = Color(0xA6FFFFFF)

// Signature Pixel Weather temperature range gradient
val TempColdBlue = Color(0xFF4FC3F7)
val TempCoolCyan = Color(0xFF64D8CB)
val TempMildMint = Color(0xFFB4E67E)
val TempWarmYellow = Color(0xFFFFD54F)
val TempHotOrange = Color(0xFFFF9800)
val TempPeakCoral = Color(0xFFFF6D5E)

// Weather iconography palette
val IconSunGold = Color(0xFFFFC928)
val IconSunGlow = Color(0xFFFFE082)
val IconMoonSilver = Color(0xFFE3ECFA)
val IconCloudWhite = Color(0xFFFFFFFF)
val IconCloudShadow = Color(0xFFD5E1EE)
val IconCloudDark = Color(0xFF9EB0C4)
val IconRainBlue = Color(0xFF6BC5FF)
val IconLightningAmber = Color(0xFFFFD93D)

// Status & Advisory colors
val StatusOptimal = Color(0xFF6FE3A0)
val StatusCaution = Color(0xFFFFD166)
val StatusWarning = Color(0xFFFF7A6E)

val AqiExcellent = Color(0xFF4AD991)
val AqiGood = Color(0xFFA3E635)
val AqiModerate = Color(0xFFFACC15)
val AqiPoor = Color(0xFFFB923C)
val AqiBad = Color(0xFFF87171)

// Material 3 Theme seed tokens
val PrimaryBlue = Color(0xFF8AB4F8)
val OnPrimaryDark = Color(0xFF062E6F)
val SecondarySky = Color(0xFFBCE3FF)
val SurfaceDark = Color(0xFF0F1724)
val SurfaceVariantDark = Color(0xFF1D293B)

data class SkyPalette(
    val topColor: Color,
    val midColor: Color,
    val bottomColor: Color,
    val cardColor: Color,
    val cardBorder: Color,
    val scrimTop: Color,
    val scrimBottom: Color
)

fun SkyMood.toPalette(): SkyPalette = when (this) {
    SkyMood.SUNNY_DAY -> SkyPalette(
        topColor = SkySunnyTop,
        midColor = SkySunnyMid,
        bottomColor = SkySunnyBottom,
        cardColor = Color(0x3D0B3363),
        cardBorder = Color(0x3BFFFFFF),
        scrimTop = Color(0x52092B57),
        scrimBottom = Color(0x6E0B3363)
    )
    SkyMood.CLOUDY_DAY -> SkyPalette(
        topColor = SkyCloudyTop,
        midColor = SkyCloudyMid,
        bottomColor = SkyCloudyBottom,
        cardColor = Color(0x551F2D3B),
        cardBorder = Color(0x36FFFFFF),
        scrimTop = Color(0x551D2B38),
        scrimBottom = Color(0x78182633)
    )
    SkyMood.RAINY -> SkyPalette(
        topColor = SkyRainyTop,
        midColor = SkyRainyMid,
        bottomColor = SkyRainyBottom,
        cardColor = Color(0x5C0E1E2C),
        cardBorder = Color(0x30FFFFFF),
        scrimTop = Color(0x4D0A1622),
        scrimBottom = Color(0x80091520)
    )
    SkyMood.NIGHT_CLEAR -> SkyPalette(
        topColor = SkyNightTop,
        midColor = SkyNightMid,
        bottomColor = SkyNightBottom,
        cardColor = Color(0x5C121D3A),
        cardBorder = Color(0x33FFFFFF),
        scrimTop = Color(0x3D060A18),
        scrimBottom = Color(0x70080E22)
    )
}
