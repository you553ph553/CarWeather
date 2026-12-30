package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.SkyMood

// Material You 2027 / M3 Expressive atmospheric color tokens (Dark + Light adaptive)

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
val ExpressiveBlueLight = Color(0xFF0B57D0)
val ExpressiveBlueLightContainer = Color(0xFFD3E3FD)
val ExpressiveCyan = Color(0xFF7ADDF5)
val ExpressiveCyanContainer = Color(0xFF0D4457)
val ExpressiveViolet = Color(0xFFD0BCFF)
val ExpressiveVioletContainer = Color(0xFF3E2C6E)
val ExpressiveSunAmber = Color(0xFFFFD66B)
val ExpressiveCoral = Color(0xFFFFB4A9)

// Android Auto Cockpit surfaces
val AutoCockpitBg = Color(0xFF070A14)
val AutoSurfaceCard = Color(0xD4141D31)
val AutoSurfaceElevated = Color(0xE81E2B47)
val AutoRailBg = Color(0xFF0B101D)
val AutoAccentBlue = ExpressiveBlue
val AutoAccentBlueContainer = ExpressiveBlueContainer

// Dark ink defaults (over rich dark/sky imagery)
val OnSkyPrimary = Color(0xFFFFFFFF)
val OnSkySecondary = Color(0xE0F2F6FF)
val OnSkyTertiary = Color(0xB3DCE7FF)

// Light mode crisp ink (over frosted white glass cards)
val OnLightPrimary = Color(0xFF0E1D33)
val OnLightSecondary = Color(0xFF334763)
val OnLightTertiary = Color(0xFF566B88)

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

// Status & Advisory colors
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
    val scrimBottom: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color
)

fun SkyMood.toPalette(isDark: Boolean = true): SkyPalette {
    if (!isDark) {
        return when (this) {
            SkyMood.SUNNY_DAY -> SkyPalette(
                topColor = Color(0xFF7EC2FF),
                midColor = Color(0xFFBDE0FF),
                bottomColor = Color(0xFFEAF5FF),
                cardColor = Color(0x7DF4F9FF),
                cardElevated = Color(0xA6F7FBFF),
                cardBorder = Color(0x73FFFFFF),
                accentColor = Color(0xFF0B57D0),
                accentContainer = Color(0xB8D3E3FD),
                scrimTop = Color(0x1EFFFFFF),
                scrimBottom = Color(0x38E6F2FF),
                textPrimary = OnLightPrimary,
                textSecondary = OnLightSecondary,
                textTertiary = OnLightTertiary
            )
            SkyMood.CLOUDY_DAY -> SkyPalette(
                topColor = Color(0xFFB8C7DC),
                midColor = Color(0xFFD5E0EE),
                bottomColor = Color(0xFFEEF3F9),
                cardColor = Color(0x85F1F6FC),
                cardElevated = Color(0xADF7FAFE),
                cardBorder = Color(0x6BFFFFFF),
                accentColor = Color(0xFF155C8C),
                accentContainer = Color(0xB8D6ECF9),
                scrimTop = Color(0x22FFFFFF),
                scrimBottom = Color(0x3CE4ECF6),
                textPrimary = OnLightPrimary,
                textSecondary = OnLightSecondary,
                textTertiary = OnLightTertiary
            )
            SkyMood.RAINY -> SkyPalette(
                topColor = Color(0xFF8CAEC8),
                midColor = Color(0xFFBED4E4),
                bottomColor = Color(0xFFE1ECF4),
                cardColor = Color(0x82ECF5FC),
                cardElevated = Color(0xA8F2F8FE),
                cardBorder = Color(0x6BFFFFFF),
                accentColor = Color(0xFF026AA2),
                accentContainer = Color(0xB8CCEBF9),
                scrimTop = Color(0x24FFFFFF),
                scrimBottom = Color(0x40D9E8F3),
                textPrimary = OnLightPrimary,
                textSecondary = OnLightSecondary,
                textTertiary = OnLightTertiary
            )
            SkyMood.NIGHT_CLEAR -> SkyPalette(
                topColor = Color(0xFFB5BEE8),
                midColor = Color(0xFFD7DCF5),
                bottomColor = Color(0xFFEEF0FC),
                cardColor = Color(0x85F2F3FC),
                cardElevated = Color(0xABF6F5FE),
                cardBorder = Color(0x70FFFFFF),
                accentColor = Color(0xFF4F378B),
                accentContainer = Color(0xB8EADDFF),
                scrimTop = Color(0x29F5F4FF),
                scrimBottom = Color(0x45E8E6FA),
                textPrimary = OnLightPrimary,
                textSecondary = OnLightSecondary,
                textTertiary = OnLightTertiary
            )
        }
    }

    return when (this) {
        SkyMood.SUNNY_DAY -> SkyPalette(
            topColor = SkySunnyTop,
            midColor = SkySunnyMid,
            bottomColor = SkySunnyBottom,
            cardColor = Color(0x300B2E66),
            cardElevated = Color(0x4712428C),
            cardBorder = Color(0x57FFFFFF),
            accentColor = ExpressiveSunAmber,
            accentContainer = Color(0x4DFFD66B),
            scrimTop = Color(0x24082759),
            scrimBottom = Color(0x420A2B61),
            textPrimary = OnSkyPrimary,
            textSecondary = OnSkySecondary,
            textTertiary = OnSkyTertiary
        )
        SkyMood.CLOUDY_DAY -> SkyPalette(
            topColor = SkyCloudyTop,
            midColor = SkyCloudyMid,
            bottomColor = SkyCloudyBottom,
            cardColor = Color(0x381D2A44),
            cardElevated = Color(0x522B3E62),
            cardBorder = Color(0x52FFFFFF),
            accentColor = ExpressiveCyan,
            accentContainer = Color(0x407ADDF5),
            scrimTop = Color(0x261B263D),
            scrimBottom = Color(0x45182238),
            textPrimary = OnSkyPrimary,
            textSecondary = OnSkySecondary,
            textTertiary = OnSkyTertiary
        )
        SkyMood.RAINY -> SkyPalette(
            topColor = SkyRainyTop,
            midColor = SkyRainyMid,
            bottomColor = SkyRainyBottom,
            cardColor = Color(0x3A0C1E36),
            cardElevated = Color(0x54133258),
            cardBorder = Color(0x4D9AD9FF),
            accentColor = IconRainBlue,
            accentContainer = Color(0x406CD3FF),
            scrimTop = Color(0x24081527),
            scrimBottom = Color(0x47071323),
            textPrimary = OnSkyPrimary,
            textSecondary = OnSkySecondary,
            textTertiary = OnSkyTertiary
        )
        SkyMood.NIGHT_CLEAR -> SkyPalette(
            topColor = SkyNightTop,
            midColor = SkyNightMid,
            bottomColor = SkyNightBottom,
            cardColor = Color(0x3D161B42),
            cardElevated = Color(0x59262E6B),
            cardBorder = Color(0x52D0BCFF),
            accentColor = ExpressiveViolet,
            accentContainer = Color(0x40D0BCFF),
            scrimTop = Color(0x1E07091C),
            scrimBottom = Color(0x42090C26),
            textPrimary = OnSkyPrimary,
            textSecondary = OnSkySecondary,
            textTertiary = OnSkyTertiary
        )
    }
}
