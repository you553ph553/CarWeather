package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.data.model.WeatherVisualType
import com.example.ui.theme.IconCloudDark
import com.example.ui.theme.IconCloudShadow
import com.example.ui.theme.IconCloudWhite
import com.example.ui.theme.IconLightningAmber
import com.example.ui.theme.IconMoonShadow
import com.example.ui.theme.IconMoonSilver
import com.example.ui.theme.IconRainBlue
import com.example.ui.theme.IconRainDeep
import com.example.ui.theme.IconSunCore
import com.example.ui.theme.IconSunGlow
import com.example.ui.theme.IconSunGold
import com.example.ui.theme.buildScallopedPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material You 2027 / M3 Expressive weather icons:
 * - Organic 10-lobe scalloped golden sun (soft breathing rotation on hero icons)
 * - Glossy soft-3D layered matte clouds with specular top highlight and ambient contact shadow
 * - Dual-tone pill raindrops with bright cyan sheen
 * - Expressive crescent moon paired with 4-point Google sparkle stars
 * - Faceted luminous lightning bolts and soft crystal snowflakes
 */
@Composable
fun PixelWeatherIcon(
    visualType: WeatherVisualType,
    modifier: Modifier = Modifier,
    contentDescriptionText: String? = null,
    animated: Boolean = false
) {
    val sunRotation = if (animated && (visualType == WeatherVisualType.CLEAR_DAY || visualType == WeatherVisualType.PARTLY_CLOUDY_DAY)) {
        val transition = rememberInfiniteTransition(label = "expressive_sun")
        val rot by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 28000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sun_rot"
        )
        rot
    } else 0f

    Canvas(
        modifier = modifier.let { mod ->
            if (contentDescriptionText != null) {
                mod.semantics { contentDescription = contentDescriptionText }
            } else mod
        }
    ) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f

        when (visualType) {
            WeatherVisualType.CLEAR_DAY -> {
                drawExpressiveSun(
                    center = Offset(cx, cy),
                    radius = s * 0.34f,
                    rotationRad = sunRotation,
                    withGlow = true
                )
            }
            WeatherVisualType.CLEAR_NIGHT -> {
                drawExpressiveMoon(center = Offset(cx - s * 0.04f, cy + s * 0.02f), radius = s * 0.30f)
                drawSparkleStar(Offset(cx + s * 0.25f, cy - s * 0.22f), s * 0.095f, Color(0xFFFFF4C7))
                drawSparkleStar(Offset(cx + s * 0.33f, cy - s * 0.01f), s * 0.055f, Color(0xFFDCE7FF))
            }
            WeatherVisualType.PARTLY_CLOUDY_DAY -> {
                drawExpressiveSun(
                    center = Offset(cx + s * 0.14f, cy - s * 0.12f),
                    radius = s * 0.25f,
                    rotationRad = sunRotation,
                    withGlow = true
                )
                drawExpressiveCloud(
                    origin = Offset(cx - s * 0.43f, cy + s * 0.01f),
                    width = s * 0.78f,
                    height = s * 0.37f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow,
                    drawShadow = true
                )
            }
            WeatherVisualType.PARTLY_CLOUDY_NIGHT -> {
                drawExpressiveMoon(center = Offset(cx + s * 0.15f, cy - s * 0.14f), radius = s * 0.21f)
                drawSparkleStar(Offset(cx - s * 0.18f, cy - s * 0.26f), s * 0.06f, Color(0xFFE7EEFF))
                drawExpressiveCloud(
                    origin = Offset(cx - s * 0.43f, cy + s * 0.02f),
                    width = s * 0.78f,
                    height = s * 0.36f,
                    topColor = Color(0xFFF3F7FF),
                    baseColor = Color(0xFFC0CFE8),
                    drawShadow = true
                )
            }
            WeatherVisualType.CLOUDY -> {
                drawExpressiveCloud(
                    origin = Offset(cx - s * 0.28f, cy - s * 0.26f),
                    width = s * 0.66f,
                    height = s * 0.31f,
                    topColor = Color(0xFFE2EBF8),
                    baseColor = IconCloudDark,
                    drawShadow = false
                )
                drawExpressiveCloud(
                    origin = Offset(cx - s * 0.42f, cy - s * 0.02f),
                    width = s * 0.80f,
                    height = s * 0.37f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow,
                    drawShadow = true
                )
            }
            WeatherVisualType.FOG -> {
                drawExpressiveCloud(
                    origin = Offset(cx - s * 0.38f, cy - s * 0.28f),
                    width = s * 0.76f,
                    height = s * 0.34f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow,
                    drawShadow = false
                )
                val strokeW = s * 0.072f
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.92f))),
                    start = Offset(cx - s * 0.33f, cy + s * 0.18f),
                    end = Offset(cx + s * 0.26f, cy + s * 0.18f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.78f), Color.White.copy(alpha = 0.35f))),
                    start = Offset(cx - s * 0.18f, cy + s * 0.32f),
                    end = Offset(cx + s * 0.34f, cy + s * 0.32f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }
            WeatherVisualType.DRIZZLE -> {
                drawExpressiveCloud(
                    origin = Offset(cx - s * 0.40f, cy - s * 0.25f),
                    width = s * 0.80f,
                    height = s * 0.35f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow,
                    drawShadow = true
                )
                drawGlossyDroplet(Offset(cx - s * 0.16f, cy + s * 0.24f), s * 0.056f)
                drawGlossyDroplet(Offset(cx + s * 0.12f, cy + s * 0.31f), s * 0.052f)
            }
            WeatherVisualType.RAIN -> {
                drawExpressiveCloud(
                    origin = Offset(cx - s * 0.40f, cy - s * 0.29f),
                    width = s * 0.80f,
                    height = s * 0.35f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow,
                    drawShadow = true
                )
                drawRainPill(Offset(cx - s * 0.19f, cy + s * 0.17f), s * 0.16f, s * 0.068f)
                drawRainPill(Offset(cx + s * 0.04f, cy + s * 0.21f), s * 0.18f, s * 0.068f)
                drawRainPill(Offset(cx + s * 0.25f, cy + s * 0.15f), s * 0.14f, s * 0.062f)
            }
            WeatherVisualType.HEAVY_RAIN -> {
                drawExpressiveCloud(
                    origin = Offset(cx - s * 0.42f, cy - s * 0.31f),
                    width = s * 0.84f,
                    height = s * 0.36f,
                    topColor = Color(0xFFDCE8F8),
                    baseColor = Color(0xFF93AACB),
                    drawShadow = true
                )
                drawRainPill(Offset(cx - s * 0.24f, cy + s * 0.15f), s * 0.19f, s * 0.068f)
                drawRainPill(Offset(cx - s * 0.03f, cy + s * 0.19f), s * 0.21f, s * 0.068f)
                drawRainPill(Offset(cx + s * 0.17f, cy + s * 0.14f), s * 0.18f, s * 0.068f)
                drawRainPill(Offset(cx + s * 0.33f, cy + s * 0.22f), s * 0.15f, s * 0.058f)
            }
            WeatherVisualType.SNOW -> {
                drawExpressiveCloud(
                    origin = Offset(cx - s * 0.40f, cy - s * 0.28f),
                    width = s * 0.80f,
                    height = s * 0.35f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow,
                    drawShadow = true
                )
                drawSparkleStar(Offset(cx - s * 0.20f, cy + s * 0.22f), s * 0.068f, Color.White)
                drawSparkleStar(Offset(cx + s * 0.02f, cy + s * 0.31f), s * 0.055f, Color(0xFFD8EBFF))
                drawSparkleStar(Offset(cx + s * 0.22f, cy + s * 0.20f), s * 0.068f, Color.White)
            }
            WeatherVisualType.THUNDERSTORM -> {
                drawExpressiveCloud(
                    origin = Offset(cx - s * 0.42f, cy - s * 0.31f),
                    width = s * 0.84f,
                    height = s * 0.35f,
                    topColor = Color(0xFFD6E2F2),
                    baseColor = Color(0xFF7D93B3),
                    drawShadow = true
                )
                val bolt = Path().apply {
                    moveTo(cx + s * 0.05f, cy + s * 0.03f)
                    lineTo(cx - s * 0.11f, cy + s * 0.24f)
                    lineTo(cx + s * 0.02f, cy + s * 0.24f)
                    lineTo(cx - s * 0.07f, cy + s * 0.44f)
                    lineTo(cx + s * 0.16f, cy + s * 0.17f)
                    lineTo(cx + s * 0.03f, cy + s * 0.17f)
                    close()
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(IconLightningAmber.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(cx + s * 0.02f, cy + s * 0.24f),
                        radius = s * 0.28f
                    ),
                    radius = s * 0.28f,
                    center = Offset(cx + s * 0.02f, cy + s * 0.24f)
                )
                drawPath(
                    path = bolt,
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), IconLightningAmber, Color(0xFFFF9800)))
                )
                drawRainPill(Offset(cx - s * 0.26f, cy + s * 0.19f), s * 0.14f, s * 0.054f)
                drawRainPill(Offset(cx + s * 0.28f, cy + s * 0.20f), s * 0.14f, s * 0.054f)
            }
        }
    }
}

private fun DrawScope.drawExpressiveSun(
    center: Offset,
    radius: Float,
    rotationRad: Float = 0f,
    withGlow: Boolean
) {
    if (withGlow) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    IconSunGlow.copy(alpha = 0.52f),
                    IconSunGold.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 1.95f
            ),
            radius = radius * 1.95f,
            center = center
        )
    }
    // Signature M3 Expressive 10-lobe scalloped sunburst
    val scalloped = buildScallopedPath(
        cx = center.x,
        cy = center.y,
        radius = radius * 1.12f,
        lobes = 10,
        innerRatio = 0.86f,
        rotationRad = rotationRad
    )
    drawPath(
        path = scalloped,
        brush = Brush.linearGradient(
            colors = listOf(IconSunCore, IconSunGold, Color(0xFFFF9B0D)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        )
    )
    // Glossy inner core disc
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF7B8), Color(0xFFFFD54F).copy(alpha = 0.25f), Color.Transparent),
            center = Offset(center.x - radius * 0.18f, center.y - radius * 0.18f),
            radius = radius * 0.72f
        ),
        radius = radius * 0.72f,
        center = Offset(center.x - radius * 0.18f, center.y - radius * 0.18f)
    )
}

private fun DrawScope.drawExpressiveMoon(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x4AD0BCFF), IconMoonSilver.copy(alpha = 0.16f), Color.Transparent),
            center = center,
            radius = radius * 2.0f
        ),
        radius = radius * 2.0f,
        center = center
    )
    val moonPath = Path().apply {
        addOval(
            Rect(
                left = center.x - radius,
                top = center.y - radius,
                right = center.x + radius,
                bottom = center.y + radius
            )
        )
    }
    val cutPath = Path().apply {
        addOval(
            Rect(
                left = center.x - radius * 0.24f,
                top = center.y - radius * 1.16f,
                right = center.x + radius * 1.38f,
                bottom = center.y + radius * 0.48f
            )
        )
    }
    val crescent = Path().apply {
        op(moonPath, cutPath, PathOperation.Difference)
    }
    drawPath(
        path = crescent,
        brush = Brush.linearGradient(
            colors = listOf(Color.White, IconMoonSilver, IconMoonShadow),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        )
    )
}

private fun DrawScope.drawExpressiveCloud(
    origin: Offset,
    width: Float,
    height: Float,
    topColor: Color,
    baseColor: Color,
    drawShadow: Boolean
) {
    val pillHeight = height * 0.58f
    val pillTop = origin.y + height - pillHeight

    if (drawShadow) {
        drawRoundRect(
            color = Color(0x2808142C),
            topLeft = Offset(origin.x + width * 0.04f, pillTop + height * 0.10f),
            size = Size(width * 0.92f, pillHeight),
            cornerRadius = CornerRadius(pillHeight / 2f, pillHeight / 2f)
        )
    }

    val brush = Brush.verticalGradient(
        colors = listOf(topColor, topColor.copy(alpha = 0.96f), baseColor),
        startY = origin.y - height * 0.2f,
        endY = origin.y + height
    )

    drawCircle(
        brush = brush,
        radius = height * 0.43f,
        center = Offset(origin.x + width * 0.30f, pillTop + pillHeight * 0.14f)
    )
    drawCircle(
        brush = brush,
        radius = height * 0.55f,
        center = Offset(origin.x + width * 0.58f, pillTop + pillHeight * 0.02f)
    )
    drawRoundRect(
        brush = brush,
        topLeft = Offset(origin.x, pillTop),
        size = Size(width, pillHeight),
        cornerRadius = CornerRadius(pillHeight / 2f, pillHeight / 2f)
    )
    // Specular M3 Expressive soft highlight arc on main cloud dome
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(origin.x + width * 0.53f, pillTop - height * 0.20f),
            radius = height * 0.34f
        ),
        radius = height * 0.34f,
        center = Offset(origin.x + width * 0.53f, pillTop - height * 0.20f)
    )
}

private fun DrawScope.drawRainPill(start: Offset, length: Float, width: Float) {
    drawLine(
        brush = Brush.verticalGradient(
            colors = listOf(IconRainBlue, IconRainDeep),
            startY = start.y,
            endY = start.y + length
        ),
        start = start,
        end = Offset(start.x - length * 0.35f, start.y + length),
        strokeWidth = width,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawGlossyDroplet(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFB3E8FF), IconRainBlue, IconRainDeep),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color) {
    // Classic 4-point Google Material You sparkle star using smooth concave Bezier curves
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + radius * 0.14f, center.y - radius * 0.14f, center.x + radius, center.y)
        quadraticTo(center.x + radius * 0.14f, center.y + radius * 0.14f, center.x, center.y + radius)
        quadraticTo(center.x - radius * 0.14f, center.y + radius * 0.14f, center.x - radius, center.y)
        quadraticTo(center.x - radius * 0.14f, center.y - radius * 0.14f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color)
}

/**
 * Ambient Material You 2027 sky atmosphere with soft drifting clouds, aurora glow orbs,
 * sparkling stars, rain streaks, or snow crystals.
 */
@Composable
fun AmbientWeatherLayer(
    visualType: WeatherVisualType,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "ambient_sky_2027")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (visualType == WeatherVisualType.SNOW) 6500 else 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase_2027"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (visualType) {
            WeatherVisualType.RAIN, WeatherVisualType.HEAVY_RAIN, WeatherVisualType.THUNDERSTORM, WeatherVisualType.DRIZZLE -> {
                val count = if (visualType == WeatherVisualType.HEAVY_RAIN || visualType == WeatherVisualType.THUNDERSTORM) 28 else 16
                for (i in 0 until count) {
                    val xSeed = ((i * 97) % 100) / 100f
                    val ySeed = ((i * 53) % 100) / 100f
                    val yPos = ((ySeed + phase) % 1f) * (h + 120f) - 60f
                    val xPos = xSeed * w - (yPos * 0.08f)
                    val len = if (visualType == WeatherVisualType.DRIZZLE) 28f else 52f
                    drawLine(
                        color = Color(0xFF9EE4FF).copy(alpha = 0.14f + (i % 3) * 0.06f),
                        start = Offset(xPos, yPos),
                        end = Offset(xPos - len * 0.18f, yPos + len),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                }
            }
            WeatherVisualType.SNOW -> {
                for (i in 0 until 22) {
                    val xSeed = ((i * 71) % 100) / 100f
                    val ySeed = ((i * 43) % 100) / 100f
                    val yPos = ((ySeed + phase) % 1f) * h
                    val drift = sin((phase * 2 * PI + i).toDouble()).toFloat() * 18f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.25f + (i % 3) * 0.14f),
                        radius = 4f + (i % 3) * 2.2f,
                        center = Offset(xSeed * w + drift, yPos)
                    )
                }
            }
            WeatherVisualType.CLEAR_NIGHT, WeatherVisualType.PARTLY_CLOUDY_NIGHT -> {
                // Soft Material You aurora glow orb at top right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x36D0BCFF), Color(0x147ADDF5), Color.Transparent),
                        center = Offset(w * 0.82f, h * 0.12f),
                        radius = w * 0.62f
                    ),
                    radius = w * 0.62f,
                    center = Offset(w * 0.82f, h * 0.12f)
                )
                for (i in 0 until 16) {
                    val xPos = ((i * 83) % 94 + 3) / 100f * w
                    val yPos = ((i * 29) % 44 + 4) / 100f * h
                    val twinkle = 0.3f + 0.6f * ((sin((phase * 2 * PI + i * 1.4).toDouble()).toFloat() + 1f) / 2f)
                    if (i % 5 == 0) {
                        drawSparkleStar(Offset(xPos, yPos), 6f + (i % 3) * 2f, Color.White.copy(alpha = twinkle * 0.55f))
                    } else {
                        drawCircle(
                            color = Color.White.copy(alpha = twinkle * 0.5f),
                            radius = 2.2f + (i % 2) * 1.5f,
                            center = Offset(xPos, yPos)
                        )
                    }
                }
            }
            WeatherVisualType.CLEAR_DAY -> {
                val glowCenter = Offset(w * 0.88f, h * 0.08f)
                val pulse = 0.94f + 0.06f * cos((phase * 2 * PI).toDouble()).toFloat()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x47FFE89C), Color(0x1CFFD54F), Color.Transparent),
                        center = glowCenter,
                        radius = w * 0.78f * pulse
                    ),
                    radius = w * 0.78f * pulse,
                    center = glowCenter
                )
            }
            else -> Unit
        }
    }
}
