package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.HourlyForecastItem
import com.example.ui.theme.AutoAccentBlue
import com.example.ui.theme.IconRainBlue
import com.example.ui.theme.OnSkyPrimary
import com.example.ui.theme.OnSkySecondary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StatusCaution
import com.example.ui.theme.StatusOptimal
import com.example.ui.theme.StatusWarning
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive precipitation radar visualization driven by live Open-Meteo hourly precipitation
 * probabilities and rainfall intensity for the selected city.
 */
@Composable
fun PrecipitationRadarPanel(
    cityName: String,
    latitude: Double,
    longitude: Double,
    hourly: List<HourlyForecastItem>,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val frames = remember(hourly) { hourly.take(12).ifEmpty { emptyList() } }
    var frameIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }

    LaunchedEffect(isPlaying, frames.size) {
        if (isPlaying && frames.isNotEmpty()) {
            while (true) {
                delay(950)
                frameIndex = (frameIndex + 1) % frames.size
            }
        }
    }

    val activeFrame = frames.getOrNull(frameIndex)
    val prob = activeFrame?.precipitationProb ?: 0
    val mm = activeFrame?.precipitationMm ?: 0.0
    val windDeg = (frameIndex * 18) % 360

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("precipitation_radar_panel"),
        shape = RoundedCornerShape(28.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CardSectionHeader(
                icon = Icons.Rounded.Radar,
                title = "Radar des précipitations",
                trailing = {
                    Text(
                        text = activeFrame?.hourLabel ?: "Maint.",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = IconRainBlue
                    )
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF0A1624))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val center = Offset(w / 2f, h / 2f)
                    val maxR = minOf(w, h) * 0.45f

                    // Subtle coordinate grid
                    val step = w / 8f
                    for (i in 1..7) {
                        drawLine(
                            Color.White.copy(alpha = 0.06f),
                            Offset(i * step, 0f),
                            Offset(i * step, h),
                            strokeWidth = 1f
                        )
                    }
                    val vStep = h / 5f
                    for (i in 1..4) {
                        drawLine(
                            Color.White.copy(alpha = 0.06f),
                            Offset(0f, i * vStep),
                            Offset(w, i * vStep),
                            strokeWidth = 1f
                        )
                    }

                    // Range rings
                    listOf(0.33f, 0.66f, 1.0f).forEach { factor ->
                        drawCircle(
                            color = Color.White.copy(alpha = 0.14f),
                            radius = maxR * factor,
                            center = center,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }

                    // Precipitation blobs scaled by REAL Open-Meteo precipitation probability & mm
                    val intensity = (prob / 100f).coerceIn(0f, 1f)
                    if (intensity > 0.05f) {
                        val driftX = (frameIndex - 5) * (w * 0.045f)
                        val driftY = (frameIndex - 5) * (h * 0.02f)

                        val blobs = listOf(
                            Triple(0.0f, -0.05f, 0.48f),
                            Triple(-0.22f, 0.12f, 0.34f),
                            Triple(0.24f, -0.18f, 0.30f),
                            Triple(0.14f, 0.22f, 0.26f)
                        )
                        blobs.forEachIndexed { idx, (ox, oy, radFactor) ->
                            val bc = Offset(
                                center.x + ox * maxR + driftX * (0.7f + idx * 0.15f),
                                center.y + oy * maxR + driftY * (0.7f + idx * 0.12f)
                            )
                            val br = maxR * radFactor * (0.65f + intensity * 0.5f)
                            val coreColor = when {
                                mm >= 4.0 -> StatusWarning.copy(alpha = 0.55f)
                                mm >= 1.5 -> StatusCaution.copy(alpha = 0.5f)
                                else -> IconRainBlue.copy(alpha = 0.42f * intensity + 0.14f)
                            }
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        coreColor,
                                        IconRainBlue.copy(alpha = 0.20f * intensity),
                                        Color.Transparent
                                    ),
                                    center = bc,
                                    radius = br
                                ),
                                radius = br,
                                center = bc
                            )
                        }
                    }

                    // Rotating radar sweep line
                    val rad = Math.toRadians(windDeg.toDouble())
                    drawLine(
                        color = AutoAccentBlue.copy(alpha = 0.6f),
                        start = center,
                        end = Offset(center.x + maxR * cos(rad).toFloat(), center.y + maxR * sin(rad).toFloat()),
                        strokeWidth = 2.dp.toPx()
                    )

                    // Center city marker
                    drawCircle(color = Color.White.copy(alpha = 0.3f), radius = 9.dp.toPx(), center = center)
                    drawCircle(color = Color.White, radius = 4.dp.toPx(), center = center)
                }

                // City coordinate chip
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    color = Color(0xAA0C1726),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "$cityName  •  ${String.format("%.2f°, %.2f°", latitude, longitude)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSkyPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Live intensity badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    color = Color(0xAA0C1726),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (prob >= 10) "Pluie $prob% • ${String.format("%.1f", mm)} mm" else "Ciel sec ($prob%)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (prob >= 10) IconRainBlue else StatusOptimal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (frames.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledIconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("radar_play_pause_button"),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = OnSkyPrimary
                        )
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Lecture"
                        )
                    }
                    Slider(
                        value = frameIndex.toFloat(),
                        onValueChange = {
                            isPlaying = false
                            frameIndex = it.toInt().coerceIn(0, frames.lastIndex)
                        },
                        valueRange = 0f..frames.lastIndex.toFloat(),
                        steps = (frames.size - 2).coerceAtLeast(0),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = IconRainBlue,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadarLegendDot(IconRainBlue, "Faible")
                RadarLegendDot(StatusCaution, "Modérée")
                RadarLegendDot(StatusWarning, "Forte")
            }
        }
    }
}

@Composable
private fun RadarLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = OnSkySecondary)
    }
}
