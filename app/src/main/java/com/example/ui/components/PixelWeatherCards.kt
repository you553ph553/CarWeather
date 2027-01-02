package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Grain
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import com.example.ui.theme.DmSansFontFamily
import com.example.ui.theme.ExpressiveCyan
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.ExpressiveSunAmber
import com.example.ui.theme.ExpressiveViolet
import com.example.ui.theme.IconRainBlue
import com.example.ui.theme.IconSunGold
import com.example.ui.theme.LocalDisplayScale
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OnLightPrimary
import com.example.ui.theme.OnLightSecondary
import com.example.ui.theme.OnLightTertiary
import com.example.ui.theme.OnSkyPrimary
import com.example.ui.theme.OnSkySecondary
import com.example.ui.theme.OnSkyTertiary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ScallopedCookieShape
import com.example.ui.theme.StatusCaution
import com.example.ui.theme.StatusOptimal
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TempColdBlue
import com.example.ui.theme.TempCoolCyan
import com.example.ui.theme.TempHotOrange
import com.example.ui.theme.TempMildMint
import com.example.ui.theme.TempPeakCoral
import com.example.ui.theme.TempWarmYellow
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GlassWeatherCard(
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    shape: Shape = ExpressiveShapes.CardStandard,
    focused: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "focus_scale"
    )
    val effectiveBorder = if (focused) {
        BorderStroke(3.dp, ExpressiveCyan)
    } else {
        BorderStroke(1.dp, borderColor)
    }
    val isDark = LocalIsDarkTheme.current
    val effectiveBg = if (focused) containerColor.copy(alpha = (containerColor.alpha + 0.22f).coerceAtMost(0.92f)) else containerColor
    val sheenBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(
                Color.White.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.03f),
                Color.Transparent
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.42f),
                Color.White.copy(alpha = 0.12f),
                Color.Transparent
            )
        }
    )

    val baseMod = modifier
        .scale(scale)
        .clip(shape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Surface(
        modifier = baseMod,
        shape = shape,
        color = effectiveBg,
        border = effectiveBorder,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .background(sheenBrush)
                .padding(contentPadding)
        ) {
            content()
        }
    }
}

@Composable
fun CardSectionHeader(
    icon: ImageVector,
    title: String,
    tint: Color? = null,
    iconBg: Color? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val isDark = LocalIsDarkTheme.current
    val iconScale = LocalDisplayScale.current.iconFactor
    val resolvedTint = tint ?: if (isDark) OnSkySecondary else OnLightSecondary
    val resolvedBg = iconBg ?: if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.46f)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp * iconScale)
                    .background(resolvedBg, ScallopedCookieShape(lobes = 8, innerRadiusRatio = 0.88f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = resolvedTint,
                    modifier = Modifier.size(19.dp * iconScale)
                )
            }
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = DmSansFontFamily,
                    letterSpacing = 0.85.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = resolvedTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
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
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val accent = when (advisory.risk) {
        DrivingRisk.OPTIMAL -> if (isDark) StatusOptimal else Color(0xFF0A7D4D)
        DrivingRisk.CAUTION -> if (isDark) StatusCaution else Color(0xFF9E6A00)
        DrivingRisk.WARNING -> if (isDark) StatusWarning else Color(0xFFB3261E)
    }
    val icon = when (advisory.risk) {
        DrivingRisk.OPTIMAL -> Icons.Rounded.CheckCircle
        DrivingRisk.CAUTION -> Icons.Rounded.WarningAmber
        DrivingRisk.WARNING -> Icons.Rounded.WarningAmber
    }

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = accent.copy(alpha = if (isDark) 0.50f else 0.45f),
        shape = ExpressiveShapes.CardOuter,
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .testTag("driving_advisory_banner"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val iconScale = LocalDisplayScale.current.iconFactor
            Box(
                modifier = Modifier
                    .size(54.dp * iconScale)
                    .background(accent.copy(alpha = if (isDark) 0.24f else 0.16f), ScallopedCookieShape(lobes = 8, innerRadiusRatio = 0.86f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp * iconScale)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = advisory.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = primaryInk
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = advisory.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryInk,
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
    focusedIndex: Int? = null,
    onItemClick: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val headerAccent = if (isDark) ExpressiveSunAmber else Color(0xFFB56900)
    val rainTint = if (isDark) IconRainBlue else Color(0xFF006BA6)
    val listState = rememberLazyListState()

    LaunchedEffect(focusedIndex) {
        if (focusedIndex != null && focusedIndex in hourly.indices) {
            listState.animateScrollToItem(focusedIndex)
        }
    }

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        shape = ExpressiveShapes.ClusterTop,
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
                    tint = headerAccent,
                    iconBg = headerAccent.copy(alpha = 0.16f)
                )
            }
            Spacer(Modifier.height(14.dp))
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(hourly) { index, item ->
                    val isNow = index == 0
                    val isFocused = focusedIndex == index
                    val visual = WmoWeatherMapper.map(item.weatherCode, item.isDay).visualType
                    Surface(
                        modifier = Modifier
                            .width(78.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .let {
                                if (onItemClick != null) it.clickable { onItemClick(index) } else it
                            },
                        shape = RoundedCornerShape(26.dp),
                        color = when {
                            isFocused -> if (isDark) Color(0x527ADDF5) else Color(0x40007DA6)
                            isNow -> if (isDark) Color(0x40FFFFFF) else Color(0x241B5BBF)
                            else -> Color.Transparent
                        },
                        border = if (isFocused) BorderStroke(2.5.dp, if (isDark) ExpressiveCyan else Color(0xFF007DA6)) else null
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = item.hourLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isNow || isFocused) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = if (isNow || isFocused) primaryInk else secondaryInk,
                                maxLines = 1
                            )
                            val iconScale = LocalDisplayScale.current.iconFactor
                            Box(
                                modifier = Modifier
                                    .size(44.dp * iconScale)
                                    .background(
                                        color = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0x303373C4),
                                        shape = ScallopedCookieShape(lobes = 9, innerRadiusRatio = 0.90f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelWeatherIcon(
                                    visualType = visual,
                                    modifier = Modifier.size(38.dp * iconScale)
                                )
                            }
                            Text(
                                text = WeatherFormatters.formatTemp(item.tempC, tempUnit),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = primaryInk
                            )
                            if (item.precipitationProb >= 10) {
                                Box(
                                    modifier = Modifier
                                        .clip(ExpressiveShapes.Pill)
                                        .background(rainTint.copy(alpha = 0.16f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${item.precipitationProb}%",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = rainTint,
                                        maxLines = 1
                                    )
                                }
                            } else {
                                Spacer(Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
            if (hourly.size >= 4) {
                Spacer(Modifier.height(12.dp))
                HourlyTemperatureSparkline(
                    hourly = hourly.take(10),
                    isDark = isDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .padding(horizontal = 18.dp)
                )
            }
        }
    }
}

@Composable
private fun HourlyTemperatureSparkline(
    hourly: List<HourlyForecastItem>,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val minT = hourly.minOf { it.tempC }
        val maxT = hourly.maxOf { it.tempC }.coerceAtLeast(minT + 1.0)
        val span = maxT - minT
        val padY = 6.dp.toPx()
        val usableH = (size.height - padY * 2f).coerceAtLeast(1f)
        val stepX = size.width / (hourly.size - 1).coerceAtLeast(1)

        val points = hourly.mapIndexed { idx, item ->
            val norm = ((item.tempC - minT) / span).toFloat()
            Offset(idx * stepX, padY + usableH * (1f - norm))
        }

        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val midX = (p0.x + p1.x) / 2f
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(
                    (if (isDark) ExpressiveCyan else Color(0xFF007DA6)).copy(alpha = 0.24f),
                    Color.Transparent
                )
            )
        )
        drawPath(
            path = linePath,
            brush = Brush.horizontalGradient(
                listOf(TempCoolCyan, TempWarmYellow, TempHotOrange)
            ),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
        val dotColor = if (isDark) Color.White else Color(0xFF0E1D33)
        drawCircle(dotColor.copy(alpha = 0.30f), radius = 6.dp.toPx(), center = points.first())
        drawCircle(dotColor, radius = 3.5.dp.toPx(), center = points.first())
    }
}

@Composable
fun DailyForecastCard(
    daily: List<DailyForecastItem>,
    currentTempC: Double,
    tempUnit: TemperatureUnit,
    containerColor: Color,
    borderColor: Color,
    focusedIndex: Int? = null,
    onRowClick: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (daily.isEmpty()) return
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val dividerColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF1A3152).copy(alpha = 0.12f)
    val headerTint = if (isDark) ExpressiveCyan else Color(0xFF006780)
    val rainTint = if (isDark) IconRainBlue else Color(0xFF006BA6)
    val overallMin = daily.minOf { it.tempMinC }
    val overallMax = daily.maxOf { it.tempMaxC }.coerceAtLeast(overallMin + 1.0)

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        shape = ExpressiveShapes.ClusterBottom,
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_forecast_card"),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.padding(horizontal = 6.dp)) {
                CardSectionHeader(
                    icon = Icons.Rounded.WbTwilight,
                    title = "Prévisions sur 10 jours",
                    tint = headerTint,
                    iconBg = headerTint.copy(alpha = 0.16f)
                )
            }
            Spacer(Modifier.height(10.dp))
            daily.forEachIndexed { index, day ->
                val isFocused = focusedIndex == index
                val visual = WmoWeatherMapper.map(day.weatherCode, true).visualType
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .let { if (onRowClick != null) it.clickable { onRowClick(index) } else it },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isFocused) (if (isDark) Color(0x457ADDF5) else Color(0x33007DA6)) else Color.Transparent,
                    border = if (isFocused) BorderStroke(2.5.dp, if (isDark) ExpressiveCyan else Color(0xFF007DA6)) else null
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = day.dayLabel,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (index == 0 || isFocused) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = primaryInk,
                            modifier = Modifier.width(50.dp),
                            maxLines = 1
                        )
                        Column(
                            modifier = Modifier.width(52.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val iconScale = LocalDisplayScale.current.iconFactor
                            Box(
                                modifier = Modifier
                                    .size(40.dp * iconScale)
                                    .background(
                                        color = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0x2B3373C4),
                                        shape = ScallopedCookieShape(lobes = 9, innerRadiusRatio = 0.90f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelWeatherIcon(
                                    visualType = visual,
                                    modifier = Modifier.size(36.dp * iconScale)
                                )
                            }
                            if (day.precipitationProb >= 15) {
                                Text(
                                    text = "${day.precipitationProb}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = rainTint,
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
                            color = secondaryInk,
                            modifier = Modifier.width(38.dp)
                        )
                        TemperatureRangeBar(
                            dayMin = day.tempMinC,
                            dayMax = day.tempMaxC,
                            overallMin = overallMin,
                            overallMax = overallMax,
                            currentTemp = if (index == 0) currentTempC else null,
                            isDark = isDark,
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .padding(horizontal = 6.dp)
                        )
                        Text(
                            text = WeatherFormatters.formatTemp(day.tempMaxC, tempUnit),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = primaryInk,
                            modifier = Modifier.width(38.dp)
                        )
                    }
                }
                if (index < daily.lastIndex && !isFocused) {
                    HorizontalDivider(
                        color = dividerColor,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 8.dp)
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
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val span = (overallMax - overallMin).coerceAtLeast(1.0)
        val startFraction = ((dayMin - overallMin) / span).toFloat().coerceIn(0f, 1f)
        val endFraction = ((dayMax - overallMin) / span).toFloat().coerceIn(startFraction + 0.08f, 1f)
        val r = size.height / 2f

        drawRoundRect(
            color = if (isDark) Color.White.copy(alpha = 0.16f) else Color(0xFF1A3152).copy(alpha = 0.14f),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(r, r)
        )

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
            drawCircle(color = Color(0x66000000), radius = r * 1.85f, center = Offset(dotX, r))
            drawCircle(color = Color.White, radius = r * 1.35f, center = Offset(dotX, r))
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
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WindCompassCard(
                windSpeedKmh = snapshot.windSpeedKmh,
                windGustsKmh = snapshot.windGustsKmh,
                directionDeg = snapshot.windDirectionDeg,
                windUnit = windUnit,
                containerColor = containerColor,
                borderColor = borderColor,
                shape = ExpressiveShapes.ClusterTopStart,
                modifier = Modifier
                    .weight(1f)
                    .height(188.dp)
            )
            SunriseSunsetCard(
                sunriseIso = snapshot.sunriseIso,
                sunsetIso = snapshot.sunsetIso,
                localTimeIso = snapshot.localTimeIso,
                isDay = snapshot.isDay,
                containerColor = containerColor,
                borderColor = borderColor,
                shape = ExpressiveShapes.ClusterTopEnd,
                modifier = Modifier
                    .weight(1f)
                    .height(188.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            UvIndexCard(
                uvIndex = snapshot.uvIndex,
                containerColor = containerColor,
                borderColor = borderColor,
                shape = ExpressiveShapes.ClusterBottomStart,
                modifier = Modifier
                    .weight(1f)
                    .height(178.dp)
            )
            PrecipitationCard(
                precipProb = snapshot.precipitationProbNow,
                precipMm = snapshot.precipitationMm,
                containerColor = containerColor,
                borderColor = borderColor,
                shape = ExpressiveShapes.ClusterBottomEnd,
                modifier = Modifier
                    .weight(1f)
                    .height(178.dp)
            )
        }

        Spacer(Modifier.height(6.dp))

        snapshot.airQuality?.let { aqi ->
            AirQualityCard(
                aqi = aqi,
                containerColor = containerColor,
                borderColor = borderColor,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HumidityCard(
                humidity = snapshot.humidityPercent,
                dewPointC = snapshot.dewPointC,
                containerColor = containerColor,
                borderColor = borderColor,
                shape = ExpressiveShapes.ClusterLeft,
                modifier = Modifier
                    .weight(1f)
                    .height(182.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(182.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactMetricCard(
                    icon = Icons.Rounded.Visibility,
                    title = "Visibilité",
                    value = "${snapshot.visibilityKm.roundToInt()} km",
                    subtitle = if (snapshot.visibilityKm >= 10) "Excellente" else "Modérée",
                    containerColor = containerColor,
                    borderColor = borderColor,
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 28.dp, bottomStart = 10.dp, bottomEnd = 12.dp),
                    modifier = Modifier.weight(1f)
                )
                CompactMetricCard(
                    icon = Icons.Rounded.Compress,
                    title = "Pression",
                    value = "${snapshot.pressureHpa.roundToInt()} hPa",
                    subtitle = if (snapshot.pressureHpa >= 1013) "Haute" else "Basse",
                    containerColor = containerColor,
                    borderColor = borderColor,
                    shape = RoundedCornerShape(topStart = 10.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 28.dp),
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
    shape: Shape = ExpressiveShapes.CardStandard,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val accentTint = if (isDark) ExpressiveCyan else Color(0xFF006780)
    val compassRingColor = if (isDark) Color.White.copy(alpha = 0.22f) else Color(0xFF1A3152).copy(alpha = 0.24f)
    val tickColor = if (isDark) Color.White.copy(alpha = 0.65f) else Color(0xFF1A3152).copy(alpha = 0.55f)
    val tailColor = if (isDark) Color.White else Color(0xFF0E1D33)

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        shape = shape,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardSectionHeader(
                icon = Icons.Rounded.Air,
                title = "Vent",
                tint = accentTint,
                iconBg = accentTint.copy(alpha = 0.16f)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(98.dp)) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension / 2f - 4f

                    drawCircle(
                        color = compassRingColor,
                        radius = r,
                        center = c,
                        style = Stroke(width = 2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 7f)))
                    )
                    listOf(0, 90, 180, 270).forEach { deg ->
                        val rad = Math.toRadians((deg - 90).toDouble())
                        val p1 = Offset(c.x + (r - 6f) * cos(rad).toFloat(), c.y + (r - 6f) * sin(rad).toFloat())
                        val p2 = Offset(c.x + (r + 3f) * cos(rad).toFloat(), c.y + (r + 3f) * sin(rad).toFloat())
                        drawLine(tickColor, p1, p2, strokeWidth = 3f, cap = StrokeCap.Round)
                    }
                    val arrowRad = Math.toRadians((directionDeg - 90).toDouble())
                    val tip = Offset(c.x + (r - 10f) * cos(arrowRad).toFloat(), c.y + (r - 10f) * sin(arrowRad).toFloat())
                    val tail = Offset(c.x - (r - 18f) * cos(arrowRad).toFloat(), c.y - (r - 18f) * sin(arrowRad).toFloat())
                    drawLine(accentTint, tail, tip, strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(accentTint, radius = 4.5.dp.toPx(), center = tip)
                    drawCircle(tailColor, radius = 3.dp.toPx(), center = tail)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = WeatherFormatters.formatWind(windSpeedKmh, windUnit).substringBefore(" "),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = primaryInk
                    )
                    Text(
                        text = "${WeatherFormatters.formatWind(windSpeedKmh, windUnit).substringAfter(" ")} ${WeatherFormatters.compassDirectionFr(directionDeg)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryInk
                    )
                }
            }
            Text(
                text = "Rafales ${WeatherFormatters.formatWind(windGustsKmh, windUnit)}",
                style = MaterialTheme.typography.bodyMedium,
                color = secondaryInk,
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
    shape: Shape = ExpressiveShapes.CardStandard,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val tertiaryInk = if (isDark) OnSkyTertiary else OnLightTertiary
    val headerTint = if (isDark) ExpressiveSunAmber else Color(0xFFB56900)
    val horizonColor = if (isDark) Color.White.copy(alpha = 0.25f) else Color(0xFF1A3152).copy(alpha = 0.28f)
    val sunriseTime = WeatherFormatters.formatTimeOnly(sunriseIso)
    val sunsetTime = WeatherFormatters.formatTimeOnly(sunsetIso)
    val progress = computeSunArcProgress(sunriseIso, sunsetIso, localTimeIso, isDay)

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        shape = shape,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardSectionHeader(
                icon = Icons.Rounded.WbTwilight,
                title = "Soleil",
                tint = headerTint,
                iconBg = headerTint.copy(alpha = 0.16f)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val horizonY = h * 0.78f

                    drawLine(
                        color = horizonColor,
                        start = Offset(0f, horizonY),
                        end = Offset(w, horizonY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 7f))
                    )

                    val arcPath = Path().apply {
                        moveTo(w * 0.05f, horizonY)
                        quadraticTo(w * 0.5f, -h * 0.30f, w * 0.95f, horizonY)
                    }
                    drawPath(
                        path = arcPath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFFB74D), IconSunGold, Color(0xFFFF7A65))
                        ),
                        style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    val t = progress.coerceIn(0f, 1f)
                    val inv = 1f - t
                    val p0x = w * 0.05f
                    val p1x = w * 0.5f
                    val p2x = w * 0.95f
                    val p0y = horizonY
                    val p1y = -h * 0.30f
                    val p2y = horizonY
                    val sunX = inv * inv * p0x + 2 * inv * t * p1x + t * t * p2x
                    val sunY = inv * inv * p0y + 2 * inv * t * p1y + t * t * p2y

                    drawCircle(
                        color = IconSunGold.copy(alpha = 0.38f),
                        radius = 12.dp.toPx(),
                        center = Offset(sunX, sunY)
                    )
                    drawCircle(
                        color = if (isDay) IconSunGold else ExpressiveViolet,
                        radius = 6.dp.toPx(),
                        center = Offset(sunX, sunY)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Lever", style = MaterialTheme.typography.labelSmall, color = tertiaryInk)
                    Text(
                        text = sunriseTime,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold),
                        color = primaryInk
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Coucher", style = MaterialTheme.typography.labelSmall, color = tertiaryInk)
                    Text(
                        text = sunsetTime,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold),
                        color = primaryInk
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
    shape: Shape = ExpressiveShapes.CardStandard,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val headerTint = if (isDark) ExpressiveSunAmber else Color(0xFFB56900)
    val label = WeatherFormatters.uvLabelFr(uvIndex)
    val frac = (uvIndex / 11.0).toFloat().coerceIn(0f, 1f)

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        shape = shape,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardSectionHeader(
                icon = Icons.Rounded.WbSunny,
                title = "Indice UV",
                tint = headerTint,
                iconBg = headerTint.copy(alpha = 0.16f)
            )
            Column {
                Text(
                    text = "${uvIndex.roundToInt()}",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = primaryInk
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = secondaryInk
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
            ) {
                val r = 5.5.dp.toPx()
                val cy = size.height / 2f
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(AqiExcellent, TempWarmYellow, TempHotOrange, Color(0xFFE066FF))
                    ),
                    topLeft = Offset(0f, cy - r),
                    size = Size(size.width, r * 2f),
                    cornerRadius = CornerRadius(r, r)
                )
                val dotX = size.width * frac
                drawCircle(Color(0x66000000), radius = 8.dp.toPx(), center = Offset(dotX, cy))
                drawCircle(Color.White, radius = 6.dp.toPx(), center = Offset(dotX, cy))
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
    shape: Shape = ExpressiveShapes.CardStandard,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val rainTint = if (isDark) IconRainBlue else Color(0xFF006BA6)
    val trackColor = if (isDark) Color.White.copy(alpha = 0.18f) else Color(0xFF1A3152).copy(alpha = 0.14f)

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        shape = shape,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardSectionHeader(
                icon = Icons.Rounded.Grain,
                title = "Pluie",
                tint = rainTint,
                iconBg = rainTint.copy(alpha = 0.16f)
            )
            Column {
                Text(
                    text = "$precipProb%",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = primaryInk
                )
                Text(
                    text = "${String.format("%.1f", precipMm)} mm actuels",
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryInk
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
            ) {
                val r = size.height / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(r, r)
                )
                val fillW = (size.width * (precipProb / 100f)).coerceAtLeast(if (precipProb > 0) size.height else 0f)
                if (fillW > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(rainTint, ExpressiveCyan)),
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
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val frac = (aqi.europeanAqi / 100f).coerceIn(0f, 1f)
    val badgeColor = when {
        aqi.europeanAqi <= 20 -> if (isDark) AqiExcellent else Color(0xFF0A7D4D)
        aqi.europeanAqi <= 40 -> if (isDark) AqiGood else Color(0xFF4F7A00)
        aqi.europeanAqi <= 60 -> if (isDark) AqiModerate else Color(0xFF9E6A00)
        aqi.europeanAqi <= 80 -> if (isDark) AqiPoor else Color(0xFFB35300)
        else -> if (isDark) AqiBad else Color(0xFFB3261E)
    }

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        shape = ExpressiveShapes.CardOuter,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CardSectionHeader(
                icon = Icons.Rounded.Speed,
                title = "Qualité de l'air",
                tint = badgeColor,
                iconBg = badgeColor.copy(alpha = 0.16f),
                trailing = {
                    Surface(
                        color = badgeColor.copy(alpha = if (isDark) 0.24f else 0.14f),
                        shape = ExpressiveShapes.Pill,
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.50f))
                    ) {
                        Text(
                            text = aqi.labelFr,
                            style = MaterialTheme.typography.labelMedium,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${aqi.europeanAqi}",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = primaryInk
                )
                Text(
                    text = "IQA • ${aqi.adviceFr}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val r = 5.dp.toPx()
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
                drawCircle(Color(0x55000000), radius = 7.dp.toPx(), center = Offset(dotX, cy))
                drawCircle(Color.White, radius = 5.5.dp.toPx(), center = Offset(dotX, cy))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PollutantChip("PM2.5", "${aqi.pm25.roundToInt()} µg", ExpressiveShapes.ClusterLeft, Modifier.weight(1f))
                PollutantChip("PM10", "${aqi.pm10.roundToInt()} µg", RoundedCornerShape(10.dp), Modifier.weight(1f))
                PollutantChip("O₃", "${aqi.ozone.roundToInt()} µg", ExpressiveShapes.ClusterRight, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PollutantChip(
    label: String,
    value: String,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val tertiaryInk = if (isDark) OnSkyTertiary else OnLightTertiary

    Surface(
        modifier = modifier,
        color = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFF1A3152).copy(alpha = 0.08f),
        shape = shape
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = tertiaryInk)
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = OutfitFontFamily),
                color = primaryInk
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
    shape: Shape = ExpressiveShapes.CardStandard,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val rainTint = if (isDark) IconRainBlue else Color(0xFF006BA6)
    val trackColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color(0xFF1A3152).copy(alpha = 0.14f)
    val sweep = (humidity / 100f) * 260f

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        shape = shape,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardSectionHeader(
                icon = Icons.Rounded.WaterDrop,
                title = "Humidité",
                tint = rainTint,
                iconBg = rainTint.copy(alpha = 0.16f)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(90.dp)) {
                    val stroke = 10.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.horizontalGradient(listOf(TempColdBlue, rainTint, ExpressiveViolet)),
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
                        fontWeight = FontWeight.Bold
                    ),
                    color = primaryInk
                )
            }
            Text(
                text = "Point de rosée ${dewPointC.roundToInt()}°",
                style = MaterialTheme.typography.bodyMedium,
                color = secondaryInk,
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
    shape: Shape = ExpressiveShapes.CardStandard,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary

    GlassWeatherCard(
        containerColor = containerColor,
        borderColor = borderColor,
        shape = shape,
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
                        fontWeight = FontWeight.Bold
                    ),
                    color = primaryInk,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryInk,
                    maxLines = 1
                )
            }
        }
    }
}
