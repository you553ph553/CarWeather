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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.data.model.WeatherVisualType
import com.example.ui.theme.IconCloudDark
import com.example.ui.theme.IconCloudShadow
import com.example.ui.theme.IconCloudWhite
import com.example.ui.theme.IconLightningAmber
import com.example.ui.theme.IconMoonSilver
import com.example.ui.theme.IconRainBlue
import com.example.ui.theme.IconSunGlow
import com.example.ui.theme.IconSunGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Canvas-rendered weather icons inspired directly by Google Pixel Weather:
 * soft matte layered clouds, warm golden sun spheres, crisp slanted raindrops,
 * luminous crescents, and glowing lightning bolts.
 */
@Composable
fun PixelWeatherIcon(
    visualType: WeatherVisualType,
    modifier: Modifier = Modifier,
    contentDescriptionText: String? = null
) {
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
                drawSun(center = Offset(cx, cy), radius = s * 0.30f, withGlow = true)
            }
            WeatherVisualType.CLEAR_NIGHT -> {
                drawCrescentMoon(center = Offset(cx, cy), radius = s * 0.29f)
                drawStar(Offset(cx + s * 0.24f, cy - s * 0.22f), s * 0.05f, Color.White.copy(alpha = 0.9f))
                drawStar(Offset(cx + s * 0.32f, cy - s * 0.06f), s * 0.03f, Color.White.copy(alpha = 0.65f))
            }
            WeatherVisualType.PARTLY_CLOUDY_DAY -> {
                drawSun(center = Offset(cx + s * 0.12f, cy - s * 0.11f), radius = s * 0.23f, withGlow = true)
                drawCloud(
                    origin = Offset(cx - s * 0.42f, cy + s * 0.02f),
                    width = s * 0.78f,
                    height = s * 0.36f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow
                )
            }
            WeatherVisualType.PARTLY_CLOUDY_NIGHT -> {
                drawCrescentMoon(center = Offset(cx + s * 0.14f, cy - s * 0.13f), radius = s * 0.20f)
                drawCloud(
                    origin = Offset(cx - s * 0.42f, cy + s * 0.02f),
                    width = s * 0.78f,
                    height = s * 0.36f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow
                )
            }
            WeatherVisualType.CLOUDY -> {
                drawCloud(
                    origin = Offset(cx - s * 0.28f, cy - s * 0.24f),
                    width = s * 0.66f,
                    height = s * 0.30f,
                    topColor = IconCloudShadow,
                    baseColor = IconCloudDark
                )
                drawCloud(
                    origin = Offset(cx - s * 0.42f, cy - s * 0.02f),
                    width = s * 0.80f,
                    height = s * 0.36f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow
                )
            }
            WeatherVisualType.FOG -> {
                drawCloud(
                    origin = Offset(cx - s * 0.38f, cy - s * 0.26f),
                    width = s * 0.76f,
                    height = s * 0.33f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow
                )
                val strokeW = s * 0.065f
                drawLine(
                    color = Color.White.copy(alpha = 0.82f),
                    start = Offset(cx - s * 0.32f, cy + s * 0.19f),
                    end = Offset(cx + s * 0.24f, cy + s * 0.19f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.58f),
                    start = Offset(cx - s * 0.20f, cy + s * 0.32f),
                    end = Offset(cx + s * 0.34f, cy + s * 0.32f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }
            WeatherVisualType.DRIZZLE -> {
                drawCloud(
                    origin = Offset(cx - s * 0.40f, cy - s * 0.24f),
                    width = s * 0.80f,
                    height = s * 0.35f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow
                )
                drawCircle(IconRainBlue, radius = s * 0.042f, center = Offset(cx - s * 0.16f, cy + s * 0.25f))
                drawCircle(IconRainBlue, radius = s * 0.042f, center = Offset(cx + s * 0.10f, cy + s * 0.31f))
            }
            WeatherVisualType.RAIN -> {
                drawCloud(
                    origin = Offset(cx - s * 0.40f, cy - s * 0.28f),
                    width = s * 0.80f,
                    height = s * 0.35f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow
                )
                drawRainDrop(Offset(cx - s * 0.18f, cy + s * 0.18f), s * 0.15f, s * 0.055f)
                drawRainDrop(Offset(cx + s * 0.04f, cy + s * 0.22f), s * 0.17f, s * 0.055f)
                drawRainDrop(Offset(cx + s * 0.24f, cy + s * 0.16f), s * 0.13f, s * 0.055f)
            }
            WeatherVisualType.HEAVY_RAIN -> {
                drawCloud(
                    origin = Offset(cx - s * 0.42f, cy - s * 0.30f),
                    width = s * 0.84f,
                    height = s * 0.36f,
                    topColor = Color(0xFFD8E4F0),
                    baseColor = Color(0xFF9EB0C5)
                )
                drawRainDrop(Offset(cx - s * 0.24f, cy + s * 0.16f), s * 0.18f, s * 0.056f)
                drawRainDrop(Offset(cx - s * 0.04f, cy + s * 0.20f), s * 0.20f, s * 0.056f)
                drawRainDrop(Offset(cx + s * 0.16f, cy + s * 0.15f), s * 0.18f, s * 0.056f)
                drawRainDrop(Offset(cx + s * 0.32f, cy + s * 0.22f), s * 0.14f, s * 0.050f)
            }
            WeatherVisualType.SNOW -> {
                drawCloud(
                    origin = Offset(cx - s * 0.40f, cy - s * 0.28f),
                    width = s * 0.80f,
                    height = s * 0.35f,
                    topColor = IconCloudWhite,
                    baseColor = IconCloudShadow
                )
                drawCircle(Color.White, radius = s * 0.048f, center = Offset(cx - s * 0.20f, cy + s * 0.22f))
                drawCircle(Color.White, radius = s * 0.042f, center = Offset(cx + s * 0.02f, cy + s * 0.31f))
                drawCircle(Color.White, radius = s * 0.048f, center = Offset(cx + s * 0.22f, cy + s * 0.21f))
            }
            WeatherVisualType.THUNDERSTORM -> {
                drawCloud(
                    origin = Offset(cx - s * 0.42f, cy - s * 0.30f),
                    width = s * 0.84f,
                    height = s * 0.35f,
                    topColor = Color(0xFFD0DDEA),
                    baseColor = Color(0xFF8CA0B7)
                )
                val bolt = Path().apply {
                    moveTo(cx + s * 0.04f, cy + s * 0.04f)
                    lineTo(cx - s * 0.10f, cy + s * 0.23f)
                    lineTo(cx + s * 0.02f, cy + s * 0.23f)
                    lineTo(cx - s * 0.06f, cy + s * 0.42f)
                    lineTo(cx + s * 0.15f, cy + s * 0.18f)
                    lineTo(cx + s * 0.03f, cy + s * 0.18f)
                    close()
                }
                drawPath(bolt, color = IconLightningAmber)
                drawRainDrop(Offset(cx - s * 0.26f, cy + s * 0.19f), s * 0.13f, s * 0.045f)
                drawRainDrop(Offset(cx + s * 0.28f, cy + s * 0.20f), s * 0.13f, s * 0.045f)
            }
        }
    }
}

private fun DrawScope.drawSun(center: Offset, radius: Float, withGlow: Boolean) {
    if (withGlow) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(IconSunGlow.copy(alpha = 0.55f), IconSunGold.copy(alpha = 0.14f), Color.Transparent),
                center = center,
                radius = radius * 1.95f
            ),
            radius = radius * 1.95f,
            center = center
        )
    }
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFDF5A), IconSunGold, Color(0xFFFFA914)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawCrescentMoon(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(IconMoonSilver.copy(alpha = 0.28f), Color.Transparent),
            center = center,
            radius = radius * 1.9f
        ),
        radius = radius * 1.9f,
        center = center
    )
    val moonPath = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = center.x - radius,
                top = center.y - radius,
                right = center.x + radius,
                bottom = center.y + radius
            )
        )
    }
    val cutPath = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = center.x - radius * 0.26f,
                top = center.y - radius * 1.18f,
                right = center.x + radius * 1.38f,
                bottom = center.y + radius * 0.50f
            )
        )
    }
    val crescent = Path().apply {
        op(moonPath, cutPath, androidx.compose.ui.graphics.PathOperation.Difference)
    }
    drawPath(
        path = crescent,
        brush = Brush.linearGradient(
            colors = listOf(Color.White, IconMoonSilver, Color(0xFFBACAE4)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        )
    )
}

private fun DrawScope.drawCloud(
    origin: Offset,
    width: Float,
    height: Float,
    topColor: Color,
    baseColor: Color
) {
    val pillHeight = height * 0.56f
    val pillTop = origin.y + height - pillHeight

    val brush = Brush.verticalGradient(
        colors = listOf(topColor, baseColor),
        startY = origin.y,
        endY = origin.y + height
    )

    // Soft left puff
    drawCircle(
        brush = brush,
        radius = height * 0.42f,
        center = Offset(origin.x + width * 0.30f, pillTop + pillHeight * 0.16f)
    )
    // Tall main dome
    drawCircle(
        brush = brush,
        radius = height * 0.54f,
        center = Offset(origin.x + width * 0.57f, pillTop + pillHeight * 0.04f)
    )
    // Pill base creating signature plump Pixel Weather cloud silhouette
    drawRoundRect(
        brush = brush,
        topLeft = Offset(origin.x, pillTop),
        size = Size(width, pillHeight),
        cornerRadius = CornerRadius(pillHeight / 2f, pillHeight / 2f)
    )
}

private fun DrawScope.drawRainDrop(start: Offset, length: Float, width: Float) {
    drawLine(
        color = IconRainBlue,
        start = start,
        end = Offset(start.x - length * 0.36f, start.y + length),
        strokeWidth = width,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawStar(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius * 1.4f)
        lineTo(center.x + radius * 0.38f, center.y - radius * 0.38f)
        lineTo(center.x + radius * 1.4f, center.y)
        lineTo(center.x + radius * 0.38f, center.y + radius * 0.38f)
        lineTo(center.x, center.y + radius * 1.4f)
        lineTo(center.x - radius * 0.38f, center.y + radius * 0.38f)
        lineTo(center.x - radius * 1.4f, center.y)
        lineTo(center.x - radius * 0.38f, center.y - radius * 0.38f)
        close()
    }
    drawPath(path, color)
}

/**
 * Lightweight animated sky particles matching live conditions (rain streaks, snow dots, or twinkling stars).
 */
@Composable
fun AmbientWeatherLayer(
    visualType: WeatherVisualType,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "ambient_sky")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (visualType == WeatherVisualType.SNOW) 6500 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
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
                    val len = if (visualType == WeatherVisualType.DRIZZLE) 26f else 48f
                    drawLine(
                        color = Color.White.copy(alpha = 0.14f + (i % 3) * 0.06f),
                        start = Offset(xPos, yPos),
                        end = Offset(xPos - len * 0.18f, yPos + len),
                        strokeWidth = 2.2f,
                        cap = StrokeCap.Round
                    )
                }
            }
            WeatherVisualType.SNOW -> {
                for (i in 0 until 24) {
                    val xSeed = ((i * 71) % 100) / 100f
                    val ySeed = ((i * 43) % 100) / 100f
                    val yPos = ((ySeed + phase) % 1f) * h
                    val drift = sin((phase * 2 * PI + i).toDouble()).toFloat() * 18f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.25f + (i % 3) * 0.12f),
                        radius = 3.5f + (i % 3) * 2f,
                        center = Offset(xSeed * w + drift, yPos)
                    )
                }
            }
            WeatherVisualType.CLEAR_NIGHT, WeatherVisualType.PARTLY_CLOUDY_NIGHT -> {
                for (i in 0 until 18) {
                    val xPos = ((i * 83) % 96 + 2) / 100f * w
                    val yPos = ((i * 29) % 45 + 3) / 100f * h
                    val twinkle = 0.3f + 0.5f * ((sin((phase * 2 * PI + i * 1.4).toDouble()).toFloat() + 1f) / 2f)
                    drawCircle(
                        color = Color.White.copy(alpha = twinkle * 0.55f),
                        radius = 2f + (i % 2) * 1.5f,
                        center = Offset(xPos, yPos)
                    )
                }
            }
            WeatherVisualType.CLEAR_DAY -> {
                val glowCenter = Offset(w * 0.85f, h * 0.08f)
                val pulse = 0.92f + 0.08f * cos((phase * 2 * PI).toDouble()).toFloat()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x38FFE89C), Color(0x14FFD54F), Color.Transparent),
                        center = glowCenter,
                        radius = w * 0.72f * pulse
                    ),
                    radius = w * 0.72f * pulse,
                    center = glowCenter
                )
            }
            else -> Unit
        }
    }
}
