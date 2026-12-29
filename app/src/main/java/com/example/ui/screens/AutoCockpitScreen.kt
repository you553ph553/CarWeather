package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.data.model.SavedCity
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WmoWeatherMapper
import com.example.data.repository.WeatherFormatters
import com.example.ui.components.AmbientWeatherLayer
import com.example.ui.components.DailyForecastCard
import com.example.ui.components.DrivingAdvisoryBanner
import com.example.ui.components.GlassWeatherCard
import com.example.ui.components.HourlyForecastCard
import com.example.ui.components.PixelWeatherIcon
import com.example.ui.components.PrecipitationRadarPanel
import com.example.ui.theme.AutoAccentBlue
import com.example.ui.theme.AutoAccentBlueContainer
import com.example.ui.theme.AutoCockpitBg
import com.example.ui.theme.AutoRailBg
import com.example.ui.theme.AutoSurfaceCard
import com.example.ui.theme.ExpressiveCyan
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.ExpressiveSunAmber
import com.example.ui.theme.IconRainBlue
import com.example.ui.theme.OnSkyPrimary
import com.example.ui.theme.OnSkySecondary
import com.example.ui.theme.OnSkyTertiary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ScallopedCookieShape
import com.example.ui.viewmodel.AutoNavTab
import com.example.ui.viewmodel.WeatherUiState
import kotlin.math.roundToInt

/**
 * Android Auto cockpit inspired by Material You 2027 / M3 Expressive:
 * scalloped glowing weather badge, connected bento corner clustering, chunky capsule rail,
 * bold Outfit geometric numerals, and high-contrast driving-safe KPI tiles.
 */
@Composable
fun AutoCockpitScreen(
    uiState: WeatherUiState,
    onSelectTab: (AutoNavTab) -> Unit,
    onSelectCity: (SavedCity) -> Unit,
    onRefresh: () -> Unit,
    onExitAutoMode: () -> Unit,
    showExitButton: Boolean
) {
    if (showExitButton) {
        BackHandler(onBack = onExitAutoMode)
    }

    val snapshot = uiState.selectedSnapshot
    val skyMood = snapshot?.condition?.skyMood

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AutoCockpitBg)
    ) {
        if (skyMood != null) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(skyMood.backgroundRes)
            } else null

            AsyncImage(
                model = skyMood.backgroundRes,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.42f)
            )
            AmbientWeatherLayer(
                visualType = snapshot.condition.visualType,
                modifier = Modifier.alpha(0.65f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xDE070A14),
                            Color(0xBA0C1226),
                            Color(0xCC070A14)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isWide = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                AutoNavigationRail(
                    selectedTab = uiState.selectedAutoTab,
                    onSelectTab = onSelectTab,
                    showExitButton = showExitButton,
                    onExitAutoMode = onExitAutoMode
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        AutoAccentBlueContainer,
                                        ScallopedCookieShape(lobes = 8, innerRadiusRatio = 0.86f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DirectionsCar,
                                    contentDescription = null,
                                    tint = AutoAccentBlue,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = uiState.selectedCity.name,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = OnSkyPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Android Auto v${BuildConfig.VERSION_NAME} • ${snapshot?.condition?.labelFr ?: "En direct"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AutoAccentBlue,
                                    maxLines = 1
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (snapshot != null) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.12f),
                                    shape = ExpressiveShapes.ClusterLeft,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                                ) {
                                    Text(
                                        text = WeatherFormatters.formatTimeOnly(snapshot.localTimeIso),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = OnSkyPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = ExpressiveShapes.ClusterRight,
                                color = AutoAccentBlueContainer,
                                border = BorderStroke(1.dp, AutoAccentBlue.copy(alpha = 0.35f))
                            ) {
                                IconButton(
                                    onClick = onRefresh,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("auto_refresh_button")
                                ) {
                                    if (uiState.isRefreshing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = AutoAccentBlue,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "Actualiser",
                                            tint = AutoAccentBlue
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    when {
                        snapshot == null && uiState.isLoading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = AutoAccentBlue)
                            }
                        }
                        snapshot == null -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = uiState.errorMessage ?: "Météo indisponible",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnSkySecondary
                                )
                            }
                        }
                        else -> {
                            when (uiState.selectedAutoTab) {
                                AutoNavTab.OVERVIEW -> {
                                    AutoOverviewContent(
                                        snapshot = snapshot,
                                        uiState = uiState,
                                        isWide = isWide,
                                        onOpenRadar = { onSelectTab(AutoNavTab.RADAR) },
                                        onOpenHourly = { onSelectTab(AutoNavTab.HOURLY) }
                                    )
                                }
                                AutoNavTab.HOURLY -> {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        contentPadding = PaddingValues(bottom = 16.dp)
                                    ) {
                                        item {
                                            HourlyForecastCard(
                                                hourly = snapshot.hourly,
                                                tempUnit = uiState.preferences.tempUnit,
                                                containerColor = AutoSurfaceCard,
                                                borderColor = Color.White.copy(alpha = 0.14f),
                                                onOpenRadar = { onSelectTab(AutoNavTab.RADAR) }
                                            )
                                        }
                                        item {
                                            DrivingAdvisoryBanner(
                                                advisory = snapshot.drivingAdvisory,
                                                containerColor = AutoSurfaceCard,
                                                borderColor = Color.White.copy(alpha = 0.14f)
                                            )
                                        }
                                    }
                                }
                                AutoNavTab.DAILY -> {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        contentPadding = PaddingValues(bottom = 16.dp)
                                    ) {
                                        item {
                                            DailyForecastCard(
                                                daily = snapshot.daily,
                                                currentTempC = snapshot.currentTempC,
                                                tempUnit = uiState.preferences.tempUnit,
                                                containerColor = AutoSurfaceCard,
                                                borderColor = Color.White.copy(alpha = 0.14f)
                                            )
                                        }
                                    }
                                }
                                AutoNavTab.RADAR -> {
                                    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                                        item {
                                            PrecipitationRadarPanel(
                                                cityName = snapshot.city.name,
                                                latitude = snapshot.city.latitude,
                                                longitude = snapshot.city.longitude,
                                                hourly = snapshot.hourly,
                                                containerColor = AutoSurfaceCard,
                                                borderColor = Color.White.copy(alpha = 0.14f)
                                            )
                                        }
                                    }
                                }
                                AutoNavTab.CITIES -> {
                                    LazyVerticalGrid(
                                        columns = GridCells.Adaptive(minSize = 200.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(bottom = 16.dp)
                                    ) {
                                        items(uiState.preferences.savedCities, key = { it.id }) { city ->
                                            val citySnap = uiState.snapshots[city.id]
                                            val isSelected = city.id == uiState.preferences.selectedCityId
                                            GlassWeatherCard(
                                                containerColor = if (isSelected) AutoAccentBlueContainer else AutoSurfaceCard,
                                                borderColor = if (isSelected) AutoAccentBlue else Color.White.copy(alpha = 0.14f),
                                                shape = ExpressiveShapes.CardStandard,
                                                onClick = { onSelectCity(city) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(114.dp)
                                                    .testTag("auto_city_tile_${city.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxSize(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Text(
                                                                text = city.name,
                                                                style = MaterialTheme.typography.titleMedium.copy(
                                                                    fontFamily = OutfitFontFamily,
                                                                    fontWeight = FontWeight.Bold
                                                                ),
                                                                color = OnSkyPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            if (city.isCurrentLocation) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.MyLocation,
                                                                    contentDescription = null,
                                                                    tint = AutoAccentBlue,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = citySnap?.condition?.labelFr ?: city.country,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = OnSkySecondary,
                                                            maxLines = 1
                                                        )
                                                    }
                                                    if (citySnap != null) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            PixelWeatherIcon(
                                                                visualType = citySnap.condition.visualType,
                                                                modifier = Modifier.size(36.dp)
                                                            )
                                                            Text(
                                                                text = WeatherFormatters.formatTemp(
                                                                    citySnap.currentTempC,
                                                                    uiState.preferences.tempUnit
                                                                ),
                                                                style = MaterialTheme.typography.headlineLarge.copy(
                                                                    fontFamily = OutfitFontFamily,
                                                                    fontWeight = FontWeight.Bold
                                                                ),
                                                                color = OnSkyPrimary
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoNavigationRail(
    selectedTab: AutoNavTab,
    onSelectTab: (AutoNavTab) -> Unit,
    showExitButton: Boolean,
    onExitAutoMode: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(78.dp)
            .fillMaxHeight()
            .background(AutoRailBg.copy(alpha = 0.94f))
            .navigationBarsPadding()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AutoRailItem(
                icon = Icons.Rounded.WbSunny,
                label = "Météo",
                selected = selectedTab == AutoNavTab.OVERVIEW,
                tag = "auto_tab_overview",
                onClick = { onSelectTab(AutoNavTab.OVERVIEW) }
            )
            AutoRailItem(
                icon = Icons.Rounded.Schedule,
                label = "Heures",
                selected = selectedTab == AutoNavTab.HOURLY,
                tag = "auto_tab_hourly",
                onClick = { onSelectTab(AutoNavTab.HOURLY) }
            )
            AutoRailItem(
                icon = Icons.Rounded.CalendarMonth,
                label = "10 j.",
                selected = selectedTab == AutoNavTab.DAILY,
                tag = "auto_tab_daily",
                onClick = { onSelectTab(AutoNavTab.DAILY) }
            )
            AutoRailItem(
                icon = Icons.Rounded.Radar,
                label = "Radar",
                selected = selectedTab == AutoNavTab.RADAR,
                tag = "auto_tab_radar",
                onClick = { onSelectTab(AutoNavTab.RADAR) }
            )
            AutoRailItem(
                icon = Icons.Rounded.LocationCity,
                label = "Villes",
                selected = selectedTab == AutoNavTab.CITIES,
                tag = "auto_tab_cities",
                onClick = { onSelectTab(AutoNavTab.CITIES) }
            )
        }

        if (showExitButton) {
            AutoRailItem(
                icon = Icons.Rounded.PhoneAndroid,
                label = "Mobile",
                selected = false,
                tag = "exit_auto_mode_button",
                onClick = onExitAutoMode
            )
        }
    }
}

@Composable
private fun AutoRailItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(64.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(
                    color = if (selected) AutoAccentBlueContainer else Color.Transparent,
                    shape = if (selected) ScallopedCookieShape(lobes = 8, innerRadiusRatio = 0.88f) else CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) AutoAccentBlue else OnSkySecondary,
                modifier = Modifier.size(23.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) AutoAccentBlue else OnSkySecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun AutoOverviewContent(
    snapshot: WeatherSnapshot,
    uiState: WeatherUiState,
    isWide: Boolean,
    onOpenRadar: () -> Unit,
    onOpenHourly: () -> Unit
) {
    val tempUnit = uiState.preferences.tempUnit
    val windUnit = uiState.preferences.windUnit

    if (isWide) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassWeatherCard(
                    containerColor = AutoSurfaceCard,
                    borderColor = Color.White.copy(alpha = 0.14f),
                    shape = ExpressiveShapes.CardOuter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = WeatherFormatters.formatTemp(snapshot.currentTempC, tempUnit),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 88.sp,
                                    lineHeight = 86.sp,
                                    letterSpacing = (-4).sp
                                ),
                                color = OnSkyPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .size(108.dp)
                                    .background(
                                        Color.White.copy(alpha = 0.10f),
                                        ScallopedCookieShape(lobes = 10, innerRadiusRatio = 0.88f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelWeatherIcon(
                                    visualType = snapshot.condition.visualType,
                                    animated = true,
                                    modifier = Modifier.size(84.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = snapshot.condition.labelFr,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = OnSkyPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Ressenti ${WeatherFormatters.formatTemp(snapshot.feelsLikeC, tempUnit)}  •  Max ${WeatherFormatters.formatTemp(snapshot.tempMaxTodayC, tempUnit)} / Min ${WeatherFormatters.formatTemp(snapshot.tempMinTodayC, tempUnit)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = OnSkySecondary
                            )
                        }
                    }
                }

                DrivingAdvisoryBanner(
                    advisory = snapshot.drivingAdvisory,
                    containerColor = AutoSurfaceCard,
                    borderColor = Color.White.copy(alpha = 0.14f)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AutoKpiTile(
                        icon = Icons.Rounded.Grain,
                        label = "Pluie",
                        value = "${snapshot.precipitationProbNow}%",
                        accent = IconRainBlue,
                        shape = ExpressiveShapes.ClusterTopStart,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenRadar
                    )
                    AutoKpiTile(
                        icon = Icons.Rounded.Air,
                        label = "Vent",
                        value = WeatherFormatters.formatWind(snapshot.windSpeedKmh, windUnit),
                        accent = ExpressiveCyan,
                        shape = ExpressiveShapes.ClusterTopEnd,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AutoKpiTile(
                        icon = Icons.Rounded.Visibility,
                        label = "Visibilité",
                        value = "${snapshot.visibilityKm.roundToInt()} km",
                        accent = ExpressiveSunAmber,
                        shape = ExpressiveShapes.ClusterBottomStart,
                        modifier = Modifier.weight(1f)
                    )
                    AutoKpiTile(
                        icon = Icons.Rounded.Speed,
                        label = "Air (IQA)",
                        value = snapshot.airQuality?.let { "${it.europeanAqi}" } ?: "UV ${snapshot.uvIndex.roundToInt()}",
                        accent = AutoAccentBlue,
                        shape = ExpressiveShapes.ClusterBottomEnd,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(4.dp))

                GlassWeatherCard(
                    containerColor = AutoSurfaceCard,
                    borderColor = Color.White.copy(alpha = 0.14f),
                    shape = ExpressiveShapes.CardOuter,
                    onClick = onOpenHourly,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PROCHAINES HEURES",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.85.sp),
                            color = OnSkySecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            snapshot.hourly.take(5).forEach { hour ->
                                val visual = WmoWeatherMapper.map(hour.weatherCode, hour.isDay).visualType
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = hour.hourLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSkyTertiary
                                    )
                                    PixelWeatherIcon(
                                        visualType = visual,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Text(
                                        text = WeatherFormatters.formatTemp(hour.tempC, tempUnit),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = OnSkyPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                GlassWeatherCard(
                    containerColor = AutoSurfaceCard,
                    borderColor = Color.White.copy(alpha = 0.14f),
                    shape = ExpressiveShapes.CardOuter,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = WeatherFormatters.formatTemp(snapshot.currentTempC, tempUnit),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 84.sp,
                                    lineHeight = 82.sp,
                                    letterSpacing = (-4).sp
                                ),
                                color = OnSkyPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .size(98.dp)
                                    .background(
                                        Color.White.copy(alpha = 0.10f),
                                        ScallopedCookieShape(lobes = 10, innerRadiusRatio = 0.88f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelWeatherIcon(
                                    visualType = snapshot.condition.visualType,
                                    animated = true,
                                    modifier = Modifier.size(76.dp)
                                )
                            }
                        }
                        Text(
                            text = "${snapshot.condition.labelFr}  •  Ressenti ${WeatherFormatters.formatTemp(snapshot.feelsLikeC, tempUnit)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSkySecondary
                        )
                    }
                }
            }
            item {
                DrivingAdvisoryBanner(
                    advisory = snapshot.drivingAdvisory,
                    containerColor = AutoSurfaceCard,
                    borderColor = Color.White.copy(alpha = 0.14f)
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AutoKpiTile(
                            icon = Icons.Rounded.Grain,
                            label = "Pluie",
                            value = "${snapshot.precipitationProbNow}%",
                            accent = IconRainBlue,
                            shape = ExpressiveShapes.ClusterTopStart,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenRadar
                        )
                        AutoKpiTile(
                            icon = Icons.Rounded.Air,
                            label = "Vent",
                            value = WeatherFormatters.formatWind(snapshot.windSpeedKmh, windUnit),
                            accent = ExpressiveCyan,
                            shape = ExpressiveShapes.ClusterTopEnd,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AutoKpiTile(
                            icon = Icons.Rounded.Visibility,
                            label = "Visibilité",
                            value = "${snapshot.visibilityKm.roundToInt()} km",
                            accent = ExpressiveSunAmber,
                            shape = ExpressiveShapes.ClusterBottomStart,
                            modifier = Modifier.weight(1f)
                        )
                        AutoKpiTile(
                            icon = Icons.Rounded.Speed,
                            label = "Air (IQA)",
                            value = snapshot.airQuality?.let { "${it.europeanAqi}" } ?: "UV ${snapshot.uvIndex.roundToInt()}",
                            accent = AutoAccentBlue,
                            shape = ExpressiveShapes.ClusterBottomEnd,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            item {
                HourlyForecastCard(
                    hourly = snapshot.hourly.take(8),
                    tempUnit = tempUnit,
                    containerColor = AutoSurfaceCard,
                    borderColor = Color.White.copy(alpha = 0.14f),
                    onOpenRadar = onOpenRadar
                )
            }
        }
    }
}

@Composable
private fun AutoKpiTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    shape: Shape = ExpressiveShapes.CardStandard,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    GlassWeatherCard(
        containerColor = AutoSurfaceCard,
        borderColor = Color.White.copy(alpha = 0.14f),
        shape = shape,
        onClick = onClick,
        modifier = modifier.height(94.dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(accent.copy(alpha = 0.20f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSkySecondary,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = OnSkyPrimary,
                maxLines = 1
            )
        }
    }
}
