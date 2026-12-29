package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AirQualityData
import com.example.data.model.DailyForecastItem
import com.example.data.model.DrivingAdvisory
import com.example.data.model.DrivingRisk
import com.example.data.model.HourlyForecastItem
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WindUnit
import com.example.data.model.WmoWeatherMapper
import com.example.data.repository.WeatherFormatters
import com.example.ui.theme.AqiBad
import com.example.ui.theme.AqiExcellent
import com.example.ui.theme.AqiGood
import com.example.ui.theme.AqiModerate
import com.example.ui.theme.AqiPoor
import com.example.ui.theme.IconRainBlue
import com.example.ui.theme.IconSunGold
import com.example.ui.theme.OnSkyPrimary
import com.example.ui.theme.OnSkySecondary
import com.example.ui.theme.OnSkyTertiary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StatusCaution
import com.example.ui.theme.StatusOptimal
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TempColdBlue
import com.example.ui.theme.TempCoolCyan
import com.example.ui.theme.TempHotOrange
import com.example.ui.theme.TempMildMint
import com.example.ui.theme.TempPeakCoral
import com.example.ui.theme.TempWarmYellow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GlassWeatherCard(
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(28.dp)
    val baseMod = modifier
        .clip(shape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Surface(
        modifier = baseMod,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun CardSectionHeader(
    icon: ImageVector,
    title: String,
    tint: Color = OnSkySecondary,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing?.invoke()
    }
}

@Composable
fun DrivingAdvisoryBanner(
    advisory: DrivingAdvisory,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val accent = when (advisory.risk) {
        DrivingRisk.OPTIMAL -> StatusOptimal
        DrivingRisk.CAUTION -> StatusCaution
        DrivingRisk.WARNING -> StatusWarning
    }
    val icon = when (advisory.risk) {
        DrivingRisk.OPTIMAL -> Icons.Rounded.CheckCircle
        DrivingRisk.CAUTION -> Icons.Rounded.WarningAmber
        DrivingRisk.WARNING -> Icons.Rounded.WarningAmber
    }

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = accent.copy(alpha = 0.45f),
        modifier = modifier
            .fillMaxWidth()
            .testTag("driving_advisory_banner"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accent.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = advisory.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = OnSkyPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = advisory.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSkySecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun HourlyForecastCard(
    hourly: List<HourlyForecastItem>,
    tempUnit: TemperatureUnit,
    containerColor: Color,
    borderColor: Color,
    onOpenRadar: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = modifier
            .fillMaxWidth()
            .testTag("hourly_forecast_card"),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                CardSectionHeader(
                    icon = Icons.Rounded.WbSunny,
                    title = "Prévisions horaires",
                    trailing = {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onOpenRadar)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Radar,
                                contentDescription = null,
                                tint = IconRainBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Radar",
                                style = MaterialTheme.typography.labelMedium,
                                color = IconRainBlue
                            )
                        }
                    }
                )
            }
            Spacer(Modifier.height(14.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(hourly) { index, item ->
                    val isNow = index == 0
                    val visual = WmoWeatherMapper.map(item.weatherCode, item.isDay).visualType
                    Column(
                        modifier = Modifier
                            .width(66.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (isNow) Color(0x36FFFFFF) else Color.Transparent)
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item.hourLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isNow) OnSkyPrimary else OnSkySecondary,
                            maxLines = 1
                        )
                        PixelWeatherIcon(
                            visualType = visual,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = WeatherFormatters.formatTemp(item.tempC, tempUnit),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = OnSkyPrimary
                        )
                        Text(
                            text = if (item.precipitationProb >= 10) "${item.precipitationProb}%" else " ",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = IconRainBlue,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailyForecastCard(
    daily: List<DailyForecastItem>,
    currentTempC: Double,
    tempUnit: TemperatureUnit,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    if (daily.isEmpty()) return
    val overallMin = daily.minOf { it.tempMinC }
    val overallMax = daily.maxOf { it.tempMaxC }.coerceAtLeast(overallMin + 1.0)

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_forecast_card"),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            CardSectionHeader(
                icon = Icons.Rounded.WbTwilight,
                title = "Prévisions sur 10 jours"
            )
            Spacer(Modifier.height(10.dp))
            daily.forEachIndexed { index, day ->
                val visual = WmoWeatherMapper.map(day.weatherCode, true).visualType
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = day.dayLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = OnSkyPrimary,
                        modifier = Modifier.width(50.dp),
                        maxLines = 1
                    )
                    Column(
                        modifier = Modifier.width(46.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PixelWeatherIcon(
                            visualType = visual,
                            modifier = Modifier.size(28.dp)
                        )
                        if (day.precipitationProb >= 15) {
                            Text(
                                text = "${day.precipitationProb}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = IconRainBlue,
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        text = WeatherFormatters.formatTemp(day.tempMinC, tempUnit),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = OnSkySecondary,
                        modifier = Modifier.width(38.dp)
                    )
                    TemperatureRangeBar(
                        dayMin = day.tempMinC,
                        dayMax = day.tempMaxC,
                        overallMin = overallMin,
                        overallMax = overallMax,
                        currentTemp = if (index == 0) currentTempC else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .padding(horizontal = 6.dp)
                    )
                    Text(
                        text = WeatherFormatters.formatTemp(day.tempMaxC, tempUnit),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnSkyPrimary,
                        modifier = Modifier.width(38.dp)
                    )
                }
                if (index < daily.lastIndex) {
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.12f),
                        thickness = 0.8.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun TemperatureRangeBar(
    dayMin: Double,
    dayMax: Double,
    overallMin: Double,
    overallMax: Double,
    currentTemp: Double?,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val span = (overallMax - overallMin).coerceAtLeast(1.0)
        val startFraction = ((dayMin - overallMin) / span).toFloat().coerceIn(0f, 1f)
        val endFraction = ((dayMax - overallMin) / span).toFloat().coerceIn(startFraction + 0.06f, 1f)
        val r = size.height / 2f

        // Track background
        drawRoundRect(
            color = Color.White.copy(alpha = 0.18f),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(r, r)
        )

        // Signature Pixel Weather temperature spectrum gradient
        val gradientColors = when {
            dayMax < 8 -> listOf(TempColdBlue, TempCoolCyan)
            dayMax < 16 -> listOf(TempCoolCyan, TempMildMint)
            dayMax < 24 -> listOf(TempMildMint, TempWarmYellow)
            dayMax < 30 -> listOf(TempWarmYellow, TempHotOrange)
            else -> listOf(TempHotOrange, TempPeakCoral)
        }
        val barLeft = size.width * startFraction
        val barWidth = (size.width * (endFraction - startFraction)).coerceAtLeast(size.height)

        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = gradientColors,
                startX = barLeft,
                endX = barLeft + barWidth
            ),
            topLeft = Offset(barLeft, 0f),
            size = Size(barWidth, size.height),
            cornerRadius = CornerRadius(r, r)
        )

        if (currentTemp != null) {
            val dotFrac = ((currentTemp - overallMin) / span).toFloat().coerceIn(startFraction, endFraction)
            val dotX = size.width * dotFrac
            drawCircle(color = Color(0x66000000), radius = r * 1.9f, center = Offset(dotX, r))
            drawCircle(color = Color.White, radius = r * 1.45f, center = Offset(dotX, r))
        }
    }
}

@Composable
fun BentoMetricsGrid(
    snapshot: WeatherSnapshot,
    windUnit: WindUnit,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Row 1: Wind + Sunrise/Sunset
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WindCompassCard(
                windSpeedKmh = snapshot.windSpeedKmh,
                windGustsKmh = snapshot.windGustsKmh,
                directionDeg = snapshot.windDirectionDeg,
                windUnit = windUnit,
                containerColor = containerColor,
                borderColor = borderColor,
                modifier = Modifier
                    .weight(1f)
                    .height(182.dp)
            )
            SunriseSunsetCard(
                sunriseIso = snapshot.sunriseIso,
                sunsetIso = snapshot.sunsetIso,
                localTimeIso = snapshot.localTimeIso,
                isDay = snapshot.isDay,
                containerColor = containerColor,
                borderColor = borderColor,
                modifier = Modifier
                    .weight(1f)
                    .height(182.dp)
            )
        }

        // Row 2: UV Index + Precipitation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            UvIndexCard(
                uvIndex = snapshot.uvIndex,
                containerColor = containerColor,
                borderColor = borderColor,
                modifier = Modifier
                    .weight(1f)
                    .height(172.dp)
            )
            PrecipitationCard(
                precipProb = snapshot.precipitationProbNow,
                precipMm = snapshot.precipitationMm,
                containerColor = containerColor,
                borderColor = borderColor,
                modifier = Modifier
                    .weight(1f)
                    .height(172.dp)
            )
        }

        // Row 3: Air Quality (full width Pixel Weather card)
        snapshot.airQuality?.let { aqi ->
            AirQualityCard(
                aqi = aqi,
                containerColor = containerColor,
                borderColor = borderColor,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Row 4: Humidity + Visibility & Pressure
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HumidityCard(
                humidity = snapshot.humidityPercent,
                dewPointC = snapshot.dewPointC,
                containerColor = containerColor,
                borderColor = borderColor,
                modifier = Modifier
                    .weight(1f)
                    .height(172.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(172.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompactMetricCard(
                    icon = Icons.Rounded.Visibility,
                    title = "Visibilité",
                    value = "${snapshot.visibilityKm.roundToInt()} km",
                    subtitle = if (snapshot.visibilityKm >= 10) "Excellente" else "Modérée",
                    containerColor = containerColor,
                    borderColor = borderColor,
                    modifier = Modifier.weight(1f)
                )
                CompactMetricCard(
                    icon = Icons.Rounded.Compress,
                    title = "Pression",
                    value = "${snapshot.pressureHpa.roundToInt()} hPa",
                    subtitle = if (snapshot.pressureHpa >= 1013) "Haute" else "Basse",
                    containerColor = containerColor,
                    borderColor = borderColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun WindCompassCard(
    windSpeedKmh: Double,
    windGustsKmh: Double,
    directionDeg: Int,
    windUnit: WindUnit,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardSectionHeader(icon = Icons.Rounded.Air, title = "Vent")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(96.dp)) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension / 2f - 4f

                    drawCircle(
                        color = Color.White.copy(alpha = 0.22f),
                        radius = r,
                        center = c,
                        style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
                    )
                    // Cardinal ticks
                    listOf(0, 90, 180, 270).forEach { deg ->
                        val rad = Math.toRadians((deg - 90).toDouble())
                        val p1 = Offset(c.x + (r - 6f) * cos(rad).toFloat(), c.y + (r - 6f) * sin(rad).toFloat())
                        val p2 = Offset(c.x + (r + 2f) * cos(rad).toFloat(), c.y + (r + 2f) * sin(rad).toFloat())
                        drawLine(Color.White.copy(alpha = 0.55f), p1, p2, strokeWidth = 2.5f, cap = StrokeCap.Round)
                    }
                    // Directional arrow pointing toward wind direction
                    val arrowRad = Math.toRadians((directionDeg - 90).toDouble())
                    val tip = Offset(c.x + (r - 12f) * cos(arrowRad).toFloat(), c.y + (r - 12f) * sin(arrowRad).toFloat())
                    val tail = Offset(c.x - (r - 20f) * cos(arrowRad).toFloat(), c.y - (r - 20f) * sin(arrowRad).toFloat())
                    drawLine(IconRainBlue, tail, tip, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(IconRainBlue, radius = 4.dp.toPx(), center = tip)
                    drawCircle(Color.White, radius = 3.dp.toPx(), center = tail)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = WeatherFormatters.formatWind(windSpeedKmh, windUnit).substringBefore(" "),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnSkyPrimary
                    )
                    Text(
                        text = "${WeatherFormatters.formatWind(windSpeedKmh, windUnit).substringAfter(" ")} ${WeatherFormatters.compassDirectionFr(directionDeg)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSkySecondary
                    )
                }
            }
            Text(
                text = "Rafales ${WeatherFormatters.formatWind(windGustsKmh, windUnit)}",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSkySecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SunriseSunsetCard(
    sunriseIso: String,
    sunsetIso: String,
    localTimeIso: String,
    isDay: Boolean,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val sunriseTime = WeatherFormatters.formatTimeOnly(sunriseIso)
    val sunsetTime = WeatherFormatters.formatTimeOnly(sunsetIso)
    val progress = computeSunArcProgress(sunriseIso, sunsetIso, localTimeIso, isDay)

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardSectionHeader(icon = Icons.Rounded.WbTwilight, title = "Soleil")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val horizonY = h * 0.78f

                    // Horizon baseline
                    drawLine(
                        color = Color.White.copy(alpha = 0.25f),
                        start = Offset(0f, horizonY),
                        end = Offset(w, horizonY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                    )

                    val arcPath = Path().apply {
                        moveTo(w * 0.05f, horizonY)
                        quadraticTo(w * 0.5f, -h * 0.28f, w * 0.95f, horizonY)
                    }
                    drawPath(
                        path = arcPath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFFB74D), IconSunGold, Color(0xFFFF8A65))
                        ),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Compute quadratic Bezier point at t = progress
                    val t = progress.coerceIn(0f, 1f)
                    val inv = 1f - t
                    val p0x = w * 0.05f
                    val p1x = w * 0.5f
                    val p2x = w * 0.95f
                    val p0y = horizonY
                    val p1y = -h * 0.28f
                    val p2y = horizonY
                    val sunX = inv * inv * p0x + 2 * inv * t * p1x + t * t * p2x
                    val sunY = inv * inv * p0y + 2 * inv * t * p1y + t * t * p2y

                    drawCircle(
                        color = IconSunGold.copy(alpha = 0.35f),
                        radius = 11.dp.toPx(),
                        center = Offset(sunX, sunY)
                    )
                    drawCircle(
                        color = if (isDay) IconSunGold else Color.White,
                        radius = 5.5.dp.toPx(),
                        center = Offset(sunX, sunY)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Lever", style = MaterialTheme.typography.labelSmall, color = OnSkyTertiary)
                    Text(
                        text = sunriseTime,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitFontFamily),
                        color = OnSkyPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Coucher", style = MaterialTheme.typography.labelSmall, color = OnSkyTertiary)
                    Text(
                        text = sunsetTime,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitFontFamily),
                        color = OnSkyPrimary
                    )
                }
            }
        }
    }
}

private fun computeSunArcProgress(sunriseIso: String, sunsetIso: String, localIso: String, isDay: Boolean): Float {
    fun toMinutes(iso: String): Int? {
        if (!iso.contains('T')) return null
        val t = iso.substringAfter('T')
        val parts = t.split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].take(2).toIntOrNull() ?: return null
        return h * 60 + m
    }
    val sr = toMinutes(sunriseIso) ?: return if (isDay) 0.5f else 0.05f
    val ss = toMinutes(sunsetIso) ?: return if (isDay) 0.5f else 0.95f
    val now = toMinutes(localIso) ?: return if (isDay) 0.5f else 0.95f
    return ((now - sr).toFloat() / (ss - sr).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

@Composable
fun UvIndexCard(
    uvIndex: Double,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val label = WeatherFormatters.uvLabelFr(uvIndex)
    val frac = (uvIndex / 11.0).toFloat().coerceIn(0f, 1f)

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardSectionHeader(icon = Icons.Rounded.WbSunny, title = "Indice UV")
            Column {
                Text(
                    text = "${uvIndex.roundToInt()}",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = OnSkyPrimary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = OnSkySecondary
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val r = 4.dp.toPx()
                val cy = size.height / 2f
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(AqiExcellent, TempWarmYellow, TempHotOrange, Color(0xFFE040FB))
                    ),
                    topLeft = Offset(0f, cy - r),
                    size = Size(size.width, r * 2f),
                    cornerRadius = CornerRadius(r, r)
                )
                val dotX = size.width * frac
                drawCircle(Color(0x55000000), radius = 7.dp.toPx(), center = Offset(dotX, cy))
                drawCircle(Color.White, radius = 5.5.dp.toPx(), center = Offset(dotX, cy))
            }
        }
    }
}

@Composable
fun PrecipitationCard(
    precipProb: Int,
    precipMm: Double,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardSectionHeader(icon = Icons.Rounded.Grain, title = "Précipitations")
            Column {
                Text(
                    text = "$precipProb%",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = OnSkyPrimary
                )
                Text(
                    text = "${String.format("%.1f", precipMm)} mm actuels",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSkySecondary
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            ) {
                val r = size.height / 2f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.2f),
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(r, r)
                )
                val fillW = (size.width * (precipProb / 100f)).coerceAtLeast(if (precipProb > 0) size.height else 0f)
                if (fillW > 0f) {
                    drawRoundRect(
                        color = IconRainBlue,
                        topLeft = Offset.Zero,
                        size = Size(fillW, size.height),
                        cornerRadius = CornerRadius(r, r)
                    )
                }
            }
        }
    }
}

@Composable
fun AirQualityCard(
    aqi: AirQualityData,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val frac = (aqi.europeanAqi / 100f).coerceIn(0f, 1f)
    val badgeColor = when {
        aqi.europeanAqi <= 20 -> AqiExcellent
        aqi.europeanAqi <= 40 -> AqiGood
        aqi.europeanAqi <= 60 -> AqiModerate
        aqi.europeanAqi <= 80 -> AqiPoor
        else -> AqiBad
    }

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CardSectionHeader(
                icon = Icons.Rounded.Speed,
                title = "Qualité de l'air",
                trailing = {
                    Surface(
                        color = badgeColor.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = aqi.labelFr,
                            style = MaterialTheme.typography.labelMedium,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${aqi.europeanAqi}",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = OnSkyPrimary
                )
                Text(
                    text = "IQA • ${aqi.adviceFr}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSkySecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
            ) {
                val r = 4.dp.toPx()
                val cy = size.height / 2f
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(AqiExcellent, AqiGood, AqiModerate, AqiPoor, AqiBad)
                    ),
                    topLeft = Offset(0f, cy - r),
                    size = Size(size.width, r * 2f),
                    cornerRadius = CornerRadius(r, r)
                )
                val dotX = size.width * frac
                drawCircle(Color(0x55000000), radius = 6.5.dp.toPx(), center = Offset(dotX, cy))
                drawCircle(Color.White, radius = 5.dp.toPx(), center = Offset(dotX, cy))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PollutantChip("PM2.5", "${aqi.pm25.roundToInt()} µg", Modifier.weight(1f))
                PollutantChip("PM10", "${aqi.pm10.roundToInt()} µg", Modifier.weight(1f))
                PollutantChip("O₃", "${aqi.ozone.roundToInt()} µg", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PollutantChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.12f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = OnSkyTertiary)
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = OutfitFontFamily),
                color = OnSkyPrimary
            )
        }
    }
}

@Composable
fun HumidityCard(
    humidity: Int,
    dewPointC: Double,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val sweep = (humidity / 100f) * 260f
    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardSectionHeader(icon = Icons.Rounded.WaterDrop, title = "Humidité")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(84.dp)) {
                    val stroke = 7.dp.toPx()
                    drawArc(
                        color = Color.White.copy(alpha = 0.18f),
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.horizontalGradient(listOf(TempColdBlue, IconRainBlue)),
                        startAngle = 140f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "$humidity%",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = OnSkyPrimary
                )
            }
            Text(
                text = "Point de rosée ${dewPointC.roundToInt()}°",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSkySecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CompactMetricCard(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardSectionHeader(icon = icon, title = title)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = OnSkyPrimary,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSkySecondary,
                    maxLines = 1
                )
            }
        }
    }
}
