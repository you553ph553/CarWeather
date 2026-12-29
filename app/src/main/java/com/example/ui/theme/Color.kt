package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.SkyMood

// Material You 2027 / M3 Expressive atmospheric color tokens
// Rich tonal sky ramps with luminous accent pops and crisp high-contrast ink

val SkySunnyTop = Color(0xFF0E53C9)
val SkySunnyMid = Color(0xFF2F83F5)
val SkySunnyBottom = Color(0xFF83D4FF)

val SkyCloudyTop = Color(0xFF3E4E6E)
val SkyCloudyMid = Color(0xFF5F7096)
val SkyCloudyBottom = Color(0xFF93A5C9)

val SkyRainyTop = Color(0xFF132642)
val SkyRainyMid = Color(0xFF1E3E62)
val SkyRainyBottom = Color(0xFF386487)

val SkyNightTop = Color(0xFF090B24)
val SkyNightMid = Color(0xFF171B4B)
val SkyNightBottom = Color(0xFF30387A)

// M3 Expressive dynamic accent & container tokens
val ExpressiveBlue = Color(0xFFA8C7FA)
val ExpressiveBlueContainer = Color(0xFF183D78)
val ExpressiveCyan = Color(0xFF7ADDF5)
val ExpressiveCyanContainer = Color(0xFF0D4457)
val ExpressiveViolet = Color(0xFFD0BCFF)
val ExpressiveVioletContainer = Color(0xFF3E2C6E)
val ExpressiveSunAmber = Color(0xFFFFD66B)
val ExpressiveSunContainer = Color(0xFF593D00)
val ExpressiveCoral = Color(0xFFFFB4A9)

// Android Auto Cockpit high-contrast expressive dark surfaces
val AutoCockpitBg = Color(0xFF070A14)
val AutoSurfaceCard = Color(0xD4141D31)
val AutoSurfaceElevated = Color(0xE81E2B47)
val AutoRailBg = Color(0xFF0B101D)
val AutoAccentBlue = ExpressiveBlue
val AutoAccentBlueContainer = ExpressiveBlueContainer

// Text & Ink colors
val OnSkyPrimary = Color(0xFFFFFFFF)
val OnSkySecondary = Color(0xE0F2F6FF)
val OnSkyTertiary = Color(0xB3DCE7FF)

// Signature expressive temperature spectrum ramp
val TempColdBlue = Color(0xFF58C7FF)
val TempCoolCyan = Color(0xFF5BE4D5)
val TempMildMint = Color(0xFFB5F07F)
val TempWarmYellow = Color(0xFFFFDE67)
val TempHotOrange = Color(0xFFFF9B42)
val TempPeakCoral = Color(0xFFFF686B)

// Expressive multi-layered weather icon palette
val IconSunGold = Color(0xFFFFCC29)
val IconSunCore = Color(0xFFFFEE85)
val IconSunGlow = Color(0xFFFFE07D)
val IconMoonSilver = Color(0xFFEAF1FF)
val IconMoonShadow = Color(0xFFAFC4EA)
val IconCloudWhite = Color(0xFFFFFFFF)
val IconCloudShadow = Color(0xFFD3E1F5)
val IconCloudDark = Color(0xFF93AACB)
val IconRainBlue = Color(0xFF6CD3FF)
val IconRainDeep = Color(0xFF2FA8F6)
val IconLightningAmber = Color(0xFFFFDE3B)

// Status & Advisory colors (M3 Expressive vibrant pastels)
val StatusOptimal = Color(0xFF6FF2B3)
val StatusCaution = Color(0xFFFFD86A)
val StatusWarning = Color(0xFFFF827A)

val AqiExcellent = Color(0xFF4BE89E)
val AqiGood = Color(0xFFB2EE49)
val AqiModerate = Color(0xFFFFDE4D)
val AqiPoor = Color(0xFFFF9A45)
val AqiBad = Color(0xFFFF6D78)

// Material 3 Theme seed tokens
val PrimaryBlue = ExpressiveBlue
val OnPrimaryDark = Color(0xFF042B68)
val SecondarySky = ExpressiveCyan
val SurfaceDark = Color(0xFF0D1424)
val SurfaceVariantDark = Color(0xFF1A2540)

data class SkyPalette(
    val topColor: Color,
    val midColor: Color,
    val bottomColor: Color,
    val cardColor: Color,
    val cardElevated: Color,
    val cardBorder: Color,
    val accentColor: Color,
    val accentContainer: Color,
    val scrimTop: Color,
    val scrimBottom: Color
)

fun SkyMood.toPalette(): SkyPalette = when (this) {
    SkyMood.SUNNY_DAY -> SkyPalette(
        topColor = SkySunnyTop,
        midColor = SkySunnyMid,
        bottomColor = SkySunnyBottom,
        cardColor = Color(0x470B2E66),
        cardElevated = Color(0x5E0F3B80),
        cardBorder = Color(0x40FFFFFF),
        accentColor = ExpressiveSunAmber,
        accentContainer = Color(0x55FFD66B),
        scrimTop = Color(0x4F082759),
        scrimBottom = Color(0x750A2B61)
    )
    SkyMood.CLOUDY_DAY -> SkyPalette(
        topColor = SkyCloudyTop,
        midColor = SkyCloudyMid,
        bottomColor = SkyCloudyBottom,
        cardColor = Color(0x5C1D2A44),
        cardElevated = Color(0x73263656),
        cardBorder = Color(0x3DFFFFFF),
        accentColor = ExpressiveCyan,
        accentContainer = Color(0x457ADDF5),
        scrimTop = Color(0x4F1B263D),
        scrimBottom = Color(0x7A182238)
    )
    SkyMood.RAINY -> SkyPalette(
        topColor = SkyRainyTop,
        midColor = SkyRainyMid,
        bottomColor = SkyRainyBottom,
        cardColor = Color(0x630C1E36),
        cardElevated = Color(0x7A112A4A),
        cardBorder = Color(0x389AD9FF),
        accentColor = IconRainBlue,
        accentContainer = Color(0x456CD3FF),
        scrimTop = Color(0x47081527),
        scrimBottom = Color(0x82071323)
    )
    SkyMood.NIGHT_CLEAR -> SkyPalette(
        topColor = SkyNightTop,
        midColor = SkyNightMid,
        bottomColor = SkyNightBottom,
        cardColor = Color(0x66161B42),
        cardElevated = Color(0x8021275B),
        cardBorder = Color(0x3DD0BCFF),
        accentColor = ExpressiveViolet,
        accentContainer = Color(0x45D0BCFF),
        scrimTop = Color(0x3807091C),
        scrimBottom = Color(0x78090C26)
    )
}
