package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PhoneAndroid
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.SavedCity
import com.example.data.model.SkyMood
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WmoWeatherMapper
import com.example.data.repository.WeatherFormatters
import com.example.input.InputDebugEvent
import com.example.ui.components.AmbientWeatherLayer
import com.example.ui.components.DailyForecastCard
import com.example.ui.components.DrivingAdvisoryBanner
import com.example.ui.components.GlassWeatherCard
import com.example.ui.components.HourlyForecastCard
import com.example.ui.components.PixelWeatherIcon
import com.example.ui.theme.AutoAccentBlue
import com.example.ui.theme.AutoAccentBlueContainer
import com.example.ui.theme.AutoCockpitBg
import com.example.ui.theme.ExpressiveBlueLight
import com.example.ui.theme.ExpressiveBlueLightContainer
import com.example.ui.theme.ExpressiveCyan
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.ExpressiveSunAmber
import com.example.ui.theme.IconRainBlue
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OnLightPrimary
import com.example.ui.theme.OnLightSecondary
import com.example.ui.theme.OnLightTertiary
import com.example.ui.theme.OnSkyPrimary
import com.example.ui.theme.OnSkySecondary
import com.example.ui.theme.OnSkyTertiary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ScallopedCookieShape
import com.example.ui.theme.toPalette
import com.example.ui.viewmodel.AutoFocusZone
import com.example.ui.viewmodel.AutoNavTab
import com.example.ui.viewmodel.WeatherUiState
import kotlin.math.roundToInt

/**
 * Android Auto cockpit with:
 * - Full-bleed live atmospheric weather imagery & animated sky particles integrated in the background
 * - No Radar tab and no "Android Auto v1.x • condition" subtitle line
 * - +20% larger primary temperature readout & animated hero icon
 * - Complete rotary dial / D-pad / ENTER / BACK visual focus system + auto-scrolling
 * - Optional real-time Input Debug HUD displaying every hardware event received
 */
@Composable
fun AutoCockpitScreen(
    uiState: WeatherUiState,
    onSelectTab: (AutoNavTab) -> Unit,
    onSelectCity: (SavedCity) -> Unit,
    onOpenCitiesManager: () -> Unit,
    onRemoveCity: (String) -> Unit,
    onRefresh: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleDebug: () -> Unit,
    onFocusZoneClick: (AutoFocusZone, Int) -> Unit,
    onExitAutoMode: () -> Unit,
    showExitButton: Boolean
) {
    if (showExitButton) {
        BackHandler(onBack = onExitAutoMode)
    }

    val isDark = LocalIsDarkTheme.current
    val snapshot = uiState.selectedSnapshot
    val skyMood = snapshot?.condition?.skyMood ?: SkyMood.SUNNY_DAY
    val palette = skyMood.toPalette(isDark)
    val primaryInk = palette.textPrimary
    val secondaryInk = palette.textSecondary
    val focusAccent = if (isDark) ExpressiveCyan else Color(0xFF007DA6)
    val accentBlue = if (isDark) AutoAccentBlue else ExpressiveBlueLight
    val accentBlueContainer = if (isDark) AutoAccentBlueContainer.copy(alpha = 0.85f) else ExpressiveBlueLightContainer.copy(alpha = 0.90f)
    val focus = uiState.autoFocus

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) AutoCockpitBg else Color(0xFFEAF3FC))
    ) {
        // Rich, vividly visible live weather background image integrated across the entire cockpit
        Crossfade(targetState = skyMood, label = "auto_sky_bg") { mood ->
            val p = mood.toPalette(isDark)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(p.topColor, p.midColor, p.bottomColor)))
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(mood.backgroundRes)
                } else null

                AsyncImage(
                    model = mood.backgroundRes,
                    contentDescription = "Fond météo animé",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Animated weather particles (sun glow halo, rain streaks, snow, twinkling stars)
        if (snapshot != null) {
            AmbientWeatherLayer(visualType = snapshot.condition.visualType)
        }

        // Balanced atmospheric gradient scrim keeping the sky art rich AND text ultra-legible in Dark & Light mode
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = if (isDark) {
                            listOf(
                                Color(0x70071226),
                                Color(0x360A1830),
                                Color(0x5E071226)
                            )
                        } else {
                            listOf(
                                Color(0x66FFFFFF),
                                Color(0x28EDF5FF),
                                Color(0x4DE6F0FC)
                            )
                        }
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
                    focusZone = focus.zone,
                    focusedSidebarIndex = focus.sidebarIndex,
                    isDark = isDark,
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
                    // Clean Header: City Name + Clock + Theme Toggle + Refresh (Debug hidden in Villes)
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
                                    .size(44.dp)
                                    .background(
                                        if (isDark) Color(0x45FFFFFF) else Color(0xC9FFFFFF),
                                        ScallopedCookieShape(lobes = 8, innerRadiusRatio = 0.86f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (uiState.selectedCity.isCurrentLocation) {
                                        Icons.Rounded.MyLocation
                                    } else {
                                        Icons.Rounded.LocationOn
                                    },
                                    contentDescription = null,
                                    tint = palette.accentColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = uiState.selectedCity.name,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = primaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (snapshot != null) {
                                Surface(
                                    color = if (isDark) Color(0x400A162B) else Color(0xBFFFFFFF),
                                    shape = ExpressiveShapes.Pill,
                                    border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.24f) else Color(0x33122A4A))
                                ) {
                                    Text(
                                        text = WeatherFormatters.formatTimeOnly(snapshot.localTimeIso),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = primaryInk,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }

                            val themeFocused = focus.zone == AutoFocusZone.HEADER && focus.headerIndex == 0
                            Surface(
                                shape = ExpressiveShapes.ClusterLeft,
                                color = if (isDark) Color(0x400A162B) else Color(0xBFFFFFFF),
                                border = if (themeFocused) {
                                    BorderStroke(3.dp, focusAccent)
                                } else {
                                    BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.22f) else Color(0x33122A4A))
                                }
                            ) {
                                IconButton(
                                    onClick = {
                                        onFocusZoneClick(AutoFocusZone.HEADER, 0)
                                        onToggleTheme()
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("auto_theme_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                        contentDescription = if (isDark) "Passer en mode clair" else "Passer en mode sombre",
                                        tint = if (isDark) ExpressiveSunAmber else accentBlue
                                    )
                                }
                            }

                            val refreshFocused = focus.zone == AutoFocusZone.HEADER && focus.headerIndex == 1
                            Surface(
                                shape = ExpressiveShapes.ClusterRight,
                                color = accentBlueContainer,
                                border = if (refreshFocused) {
                                    BorderStroke(3.dp, focusAccent)
                                } else {
                                    BorderStroke(1.dp, accentBlue.copy(alpha = 0.45f))
                                }
                            ) {
                                IconButton(
                                    onClick = {
                                        onFocusZoneClick(AutoFocusZone.HEADER, 1)
                                        onRefresh()
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("auto_refresh_button")
                                ) {
                                    if (uiState.isRefreshing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = accentBlue,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "Actualiser",
                                            tint = accentBlue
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
                                CircularProgressIndicator(color = primaryInk)
                            }
                        }
                        snapshot == null -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = uiState.errorMessage ?: "Météo indisponible",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = secondaryInk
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
                                        cardColor = palette.cardColor,
                                        cardBorder = palette.cardBorder,
                                        focusedKpiIndex = if (focus.zone == AutoFocusZone.CONTENT) focus.contentIndex else null,
                                        onKpiClick = { idx ->
                                            onFocusZoneClick(AutoFocusZone.CONTENT, idx)
                                            onSelectTab(AutoNavTab.HOURLY)
                                        },
                                        onOpenHourly = { onSelectTab(AutoNavTab.HOURLY) }
                                    )
                                }
                                AutoNavTab.HOURLY -> {
                                    val listState = rememberLazyListState()
                                    LazyColumn(
                                        state = listState,
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        contentPadding = PaddingValues(bottom = 16.dp)
                                    ) {
                                        item {
                                            HourlyForecastCard(
                                                hourly = snapshot.hourly,
                                                tempUnit = uiState.preferences.tempUnit,
                                                containerColor = palette.cardColor,
                                                borderColor = palette.cardBorder,
                                                focusedIndex = if (focus.zone == AutoFocusZone.CONTENT) focus.contentIndex else null,
                                                onItemClick = { idx -> onFocusZoneClick(AutoFocusZone.CONTENT, idx) }
                                            )
                                        }
                                        item {
                                            DrivingAdvisoryBanner(
                                                advisory = snapshot.drivingAdvisory,
                                                containerColor = palette.cardColor,
                                                borderColor = palette.cardBorder
                                            )
                                        }
                                    }
                                }
                                AutoNavTab.DAILY -> {
                                    val listState = rememberLazyListState()
                                    val dailyFocusIdx = if (focus.zone == AutoFocusZone.CONTENT) focus.contentIndex else null
                                    LaunchedEffect(dailyFocusIdx) {
                                        if (dailyFocusIdx != null) {
                                            listState.animateScrollToItem(0)
                                        }
                                    }
                                    LazyColumn(
                                        state = listState,
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        contentPadding = PaddingValues(bottom = 16.dp)
                                    ) {
                                        item {
                                            DailyForecastCard(
                                                daily = snapshot.daily,
                                                currentTempC = snapshot.currentTempC,
                                                tempUnit = uiState.preferences.tempUnit,
                                                containerColor = palette.cardColor,
                                                borderColor = palette.cardBorder,
                                                focusedIndex = dailyFocusIdx,
                                                onRowClick = { idx -> onFocusZoneClick(AutoFocusZone.CONTENT, idx) }
                                            )
                                        }
                                    }
                                }
                                AutoNavTab.CITIES -> {
                                    val gridState = rememberLazyGridState()
                                    val cityFocusIdx = if (focus.zone == AutoFocusZone.CONTENT) focus.contentIndex else null
                                    val addCityFocusIdx = uiState.preferences.savedCities.size
                                    LaunchedEffect(cityFocusIdx) {
                                        if (cityFocusIdx != null && cityFocusIdx in 0..addCityFocusIdx) {
                                            gridState.animateScrollToItem(cityFocusIdx)
                                        }
                                    }
                                    LazyVerticalGrid(
                                        state = gridState,
                                        columns = GridCells.Adaptive(minSize = 232.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        contentPadding = PaddingValues(bottom = 16.dp)
                                    ) {
                                        itemsIndexed(uiState.preferences.savedCities, key = { _, c -> c.id }) { idx, city ->
                                            val citySnap = uiState.snapshots[city.id]
                                            val isSelected = city.id == uiState.preferences.selectedCityId
                                            val isFocused = cityFocusIdx == idx
                                            GlassWeatherCard(
                                                containerColor = if (isSelected) accentBlueContainer else palette.cardColor,
                                                borderColor = if (isSelected) accentBlue else palette.cardBorder,
                                                shape = ExpressiveShapes.CardStandard,
                                                focused = isFocused,
                                                onClick = {
                                                    onFocusZoneClick(AutoFocusZone.CONTENT, idx)
                                                    onSelectCity(city)
                                                },
                                                contentPadding = PaddingValues(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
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
                                                                color = primaryInk,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            if (city.isCurrentLocation) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.MyLocation,
                                                                    contentDescription = null,
                                                                    tint = accentBlue,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = citySnap?.condition?.labelFr ?: city.country,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = secondaryInk,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        if (citySnap != null) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(46.dp)
                                                                    .background(
                                                                        color = if (isDark) Color.Transparent else Color(0x283373C4),
                                                                        shape = CircleShape
                                                                    ),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                PixelWeatherIcon(
                                                                    visualType = citySnap.condition.visualType,
                                                                    modifier = Modifier.size(40.dp)
                                                                )
                                                            }
                                                            Text(
                                                                text = WeatherFormatters.formatTemp(
                                                                    citySnap.currentTempC,
                                                                    uiState.preferences.tempUnit
                                                                ),
                                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                                    fontFamily = OutfitFontFamily,
                                                                    fontWeight = FontWeight.Bold
                                                                ),
                                                                color = primaryInk
                                                            )
                                                        }
                                                        if (uiState.preferences.savedCities.size > 1) {
                                                            IconButton(
                                                                onClick = { onRemoveCity(city.id) },
                                                                modifier = Modifier
                                                                    .size(48.dp)
                                                                    .testTag("auto_delete_city_${city.id}")
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                                    contentDescription = "Supprimer ${city.name}",
                                                                    tint = secondaryInk
                                                                )
                                                            }
                                                        } else {
                                                            Spacer(Modifier.width(10.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Explicit "Ajouter une ville" card (touch + rotary dial)
                                        item(key = "add_city_tile") {
                                            val isAddFocused = cityFocusIdx == addCityFocusIdx
                                            GlassWeatherCard(
                                                containerColor = accentBlueContainer.copy(alpha = if (isDark) 0.55f else 0.78f),
                                                borderColor = accentBlue.copy(alpha = 0.65f),
                                                shape = ExpressiveShapes.CardStandard,
                                                focused = isAddFocused,
                                                onClick = {
                                                    onFocusZoneClick(AutoFocusZone.CONTENT, addCityFocusIdx)
                                                    onOpenCitiesManager()
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(114.dp)
                                                    .testTag("auto_add_city_button")
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxSize(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .background(accentBlue.copy(alpha = 0.22f), CircleShape),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Add,
                                                            contentDescription = null,
                                                            tint = accentBlue,
                                                            modifier = Modifier.size(28.dp)
                                                        )
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "Ajouter / Gérer",
                                                            style = MaterialTheme.typography.titleMedium.copy(
                                                                fontFamily = OutfitFontFamily,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = primaryInk,
                                                            maxLines = 1
                                                        )
                                                        Text(
                                                            text = "Rechercher ou GPS",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = secondaryInk,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Discrete Debug toggle tucked inside the Villes menu
                                        item(span = { GridItemSpan(maxLineSpan) }) {
                                            Spacer(Modifier.height(4.dp))
                                            GlassWeatherCard(
                                                containerColor = palette.cardColor,
                                                borderColor = palette.cardBorder,
                                                shape = ExpressiveShapes.CardStandard,
                                                onClick = onToggleDebug,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("auto_cities_debug_row"),
                                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(38.dp)
                                                                .background(
                                                                    color = if (uiState.isInputDebugEnabled) focusAccent.copy(alpha = 0.22f) else primaryInk.copy(alpha = 0.10f),
                                                                    shape = CircleShape
                                                                ),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.BugReport,
                                                                contentDescription = null,
                                                                tint = if (uiState.isInputDebugEnabled) focusAccent else secondaryInk,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                        Column {
                                                            Text(
                                                                text = "Mode debug entrées véhicule",
                                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                                color = primaryInk
                                                            )
                                                            Text(
                                                                text = "Affiche les événements molette, DPAD et volant",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = secondaryInk,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                    Spacer(Modifier.width(12.dp))
                                                    Switch(
                                                        checked = uiState.isInputDebugEnabled,
                                                        onCheckedChange = { onToggleDebug() },
                                                        modifier = Modifier.testTag("auto_debug_toggle_button")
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

        // On-screen Debug HUD for verifying rotary, D-pad, BACK, and steering-wheel events
        AnimatedVisibility(
            visible = uiState.isInputDebugEnabled,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(12.dp)
        ) {
            InputDebugOverlayCard(events = uiState.inputDebugLogs)
        }
    }
}

@Composable
private fun InputDebugOverlayCard(events: List<InputDebugEvent>) {
    Surface(
        modifier = Modifier
            .width(340.dp)
            .testTag("input_debug_hud"),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xEB070C18),
        border = BorderStroke(1.5.dp, ExpressiveCyan.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "DEBUG ENTRÉES VÉHICULE (${events.size})",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                ),
                color = ExpressiveCyan
            )
            if (events.isEmpty()) {
                Text(
                    text = "Tournez la molette, appuyez DPAD / OK / BACK ou boutons volant…",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = OnSkySecondary
                )
            } else {
                events.take(6).forEach { ev ->
                    Text(
                        text = "${ev.timeText.takeLast(8)} ${ev.eventType} [${ev.source}] ${ev.code}=${ev.value} → ${ev.mappedCommand}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            lineHeight = 13.sp
                        ),
                        color = if (ev.mappedCommand == "IGNORED") OnSkyTertiary else OnSkyPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AutoNavigationRail(
    selectedTab: AutoNavTab,
    focusZone: AutoFocusZone,
    focusedSidebarIndex: Int,
    isDark: Boolean,
    onSelectTab: (AutoNavTab) -> Unit,
    showExitButton: Boolean,
    onExitAutoMode: () -> Unit
) {
    val entries = listOf(
        Triple(AutoNavTab.OVERVIEW, Icons.Rounded.WbSunny, "Météo"),
        Triple(AutoNavTab.HOURLY, Icons.Rounded.Schedule, "Heures"),
        Triple(AutoNavTab.DAILY, Icons.Rounded.CalendarMonth, "10 j."),
        Triple(AutoNavTab.CITIES, Icons.Rounded.LocationCity, "Villes")
    )

    // Transparent full-height rail with evenly distributed +20% larger icons from top to bottom
    Column(
        modifier = Modifier
            .width(90.dp)
            .fillMaxHeight()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        entries.forEachIndexed { idx, (tab, icon, label) ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                AutoRailItem(
                    icon = icon,
                    label = label,
                    selected = selectedTab == tab,
                    focused = focusZone == AutoFocusZone.SIDEBAR && focusedSidebarIndex == idx,
                    isDark = isDark,
                    tag = "auto_tab_${tab.name.lowercase()}",
                    onClick = { onSelectTab(tab) }
                )
            }
        }

        if (showExitButton) {
            val mobileIdx = entries.size
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                AutoRailItem(
                    icon = Icons.Rounded.PhoneAndroid,
                    label = "Mobile",
                    selected = false,
                    focused = focusZone == AutoFocusZone.SIDEBAR && focusedSidebarIndex == mobileIdx,
                    isDark = isDark,
                    tag = "exit_auto_mode_button",
                    onClick = onExitAutoMode
                )
            }
        }
    }
}

@Composable
private fun AutoRailItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    focused: Boolean,
    isDark: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "rail_focus_scale"
    )
    val focusAccent = if (isDark) ExpressiveCyan else Color(0xFF007DA6)
    val activeIconTint = if (isDark) AutoAccentBlue else ExpressiveBlueLight
    val activeBg = if (isDark) AutoAccentBlueContainer.copy(alpha = 0.88f) else ExpressiveBlueLightContainer.copy(alpha = 0.92f)
    val idleTint = if (isDark) OnSkyPrimary.copy(alpha = 0.90f) else OnLightPrimary.copy(alpha = 0.86f)
    val idleBg = if (isDark) Color(0x33071226) else Color(0x6BFFFFFF)

    Column(
        modifier = Modifier
            .scale(scale)
            .width(78.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val bgShape = if (selected || focused) {
            ScallopedCookieShape(lobes = 8, innerRadiusRatio = 0.88f)
        } else {
            CircleShape
        }
        Box(
            modifier = Modifier
                .size(58.dp)
                .background(
                    color = when {
                        focused -> if (isDark) Color(0x707ADDF5) else Color(0x52007DA6)
                        selected -> activeBg
                        else -> idleBg
                    },
                    shape = bgShape
                )
                .let {
                    if (focused) it.border(3.dp, focusAccent, bgShape) else it
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = when {
                    focused -> if (isDark) Color.White else OnLightPrimary
                    selected -> activeIconTint
                    else -> idleTint
                },
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = when {
                focused -> focusAccent
                selected -> activeIconTint
                else -> idleTint
            },
            maxLines = 1
        )
    }
}

@Composable
private fun AutoOverviewContent(
    snapshot: WeatherSnapshot,
    uiState: WeatherUiState,
    isWide: Boolean,
    cardColor: Color,
    cardBorder: Color,
    focusedKpiIndex: Int?,
    onKpiClick: (Int) -> Unit,
    onOpenHourly: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val tertiaryInk = if (isDark) OnSkyTertiary else OnLightTertiary
    val heroHaloBg = if (isDark) Color.White.copy(alpha = 0.16f) else Color(0x363373C4)
    val rainTint = if (isDark) IconRainBlue else Color(0xFF006BA6)
    val windTint = if (isDark) ExpressiveCyan else Color(0xFF006780)
    val visTint = if (isDark) ExpressiveSunAmber else Color(0xFFB56900)
    val aqiTint = if (isDark) AutoAccentBlue else ExpressiveBlueLight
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
                    containerColor = cardColor,
                    borderColor = cardBorder,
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
                            // +20% larger degree readout (88sp -> 106sp)
                            Text(
                                text = WeatherFormatters.formatTemp(snapshot.currentTempC, tempUnit),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 106.sp,
                                    lineHeight = 100.sp,
                                    letterSpacing = (-4.5).sp
                                ),
                                color = primaryInk
                            )
                            // +20% larger icon halo & weather icon (108dp -> 130dp, 84dp -> 100dp)
                            Box(
                                modifier = Modifier
                                    .size(130.dp)
                                    .background(
                                        heroHaloBg,
                                        ScallopedCookieShape(lobes = 10, innerRadiusRatio = 0.88f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelWeatherIcon(
                                    visualType = snapshot.condition.visualType,
                                    animated = true,
                                    modifier = Modifier.size(100.dp)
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
                                color = primaryInk
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Ressenti ${WeatherFormatters.formatTemp(snapshot.feelsLikeC, tempUnit)}  •  Max ${WeatherFormatters.formatTemp(snapshot.tempMaxTodayC, tempUnit)} / Min ${WeatherFormatters.formatTemp(snapshot.tempMinTodayC, tempUnit)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = secondaryInk
                            )
                        }
                    }
                }

                DrivingAdvisoryBanner(
                    advisory = snapshot.drivingAdvisory,
                    containerColor = cardColor,
                    borderColor = cardBorder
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
                        accent = rainTint,
                        cardColor = cardColor,
                        cardBorder = cardBorder,
                        shape = ExpressiveShapes.ClusterTopStart,
                        focused = focusedKpiIndex == 0,
                        modifier = Modifier.weight(1f),
                        onClick = { onKpiClick(0) }
                    )
                    AutoKpiTile(
                        icon = Icons.Rounded.Air,
                        label = "Vent",
                        value = WeatherFormatters.formatWind(snapshot.windSpeedKmh, windUnit),
                        accent = windTint,
                        cardColor = cardColor,
                        cardBorder = cardBorder,
                        shape = ExpressiveShapes.ClusterTopEnd,
                        focused = focusedKpiIndex == 1,
                        modifier = Modifier.weight(1f),
                        onClick = { onKpiClick(1) }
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
                        accent = visTint,
                        cardColor = cardColor,
                        cardBorder = cardBorder,
                        shape = ExpressiveShapes.ClusterBottomStart,
                        focused = focusedKpiIndex == 2,
                        modifier = Modifier.weight(1f),
                        onClick = { onKpiClick(2) }
                    )
                    AutoKpiTile(
                        icon = Icons.Rounded.Speed,
                        label = "Air (IQA)",
                        value = snapshot.airQuality?.let { "${it.europeanAqi}" } ?: "UV ${snapshot.uvIndex.roundToInt()}",
                        accent = aqiTint,
                        cardColor = cardColor,
                        cardBorder = cardBorder,
                        shape = ExpressiveShapes.ClusterBottomEnd,
                        focused = focusedKpiIndex == 3,
                        modifier = Modifier.weight(1f),
                        onClick = { onKpiClick(3) }
                    )
                }

                Spacer(Modifier.height(4.dp))

                GlassWeatherCard(
                    containerColor = cardColor,
                    borderColor = cardBorder,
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
                            color = secondaryInk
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
                                        color = tertiaryInk
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .background(
                                                color = if (isDark) Color.Transparent else Color(0x283373C4),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        PixelWeatherIcon(
                                            visualType = visual,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                    Text(
                                        text = WeatherFormatters.formatTemp(hour.tempC, tempUnit),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = primaryInk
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
                    containerColor = cardColor,
                    borderColor = cardBorder,
                    shape = ExpressiveShapes.CardOuter,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // +20% larger degree readout (84sp -> 100sp)
                            Text(
                                text = WeatherFormatters.formatTemp(snapshot.currentTempC, tempUnit),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 100.sp,
                                    lineHeight = 96.sp,
                                    letterSpacing = (-4.5).sp
                                ),
                                color = primaryInk
                            )
                            // +20% larger hero icon halo & weather icon (98dp -> 118dp, 76dp -> 92dp)
                            Box(
                                modifier = Modifier
                                    .size(118.dp)
                                    .background(
                                        heroHaloBg,
                                        ScallopedCookieShape(lobes = 10, innerRadiusRatio = 0.88f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelWeatherIcon(
                                    visualType = snapshot.condition.visualType,
                                    animated = true,
                                    modifier = Modifier.size(92.dp)
                                )
                            }
                        }
                        Text(
                            text = "${snapshot.condition.labelFr}  •  Ressenti ${WeatherFormatters.formatTemp(snapshot.feelsLikeC, tempUnit)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = secondaryInk
                        )
                    }
                }
            }
            item {
                DrivingAdvisoryBanner(
                    advisory = snapshot.drivingAdvisory,
                    containerColor = cardColor,
                    borderColor = cardBorder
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
                            accent = rainTint,
                            cardColor = cardColor,
                            cardBorder = cardBorder,
                            shape = ExpressiveShapes.ClusterTopStart,
                            focused = focusedKpiIndex == 0,
                            modifier = Modifier.weight(1f),
                            onClick = { onKpiClick(0) }
                        )
                        AutoKpiTile(
                            icon = Icons.Rounded.Air,
                            label = "Vent",
                            value = WeatherFormatters.formatWind(snapshot.windSpeedKmh, windUnit),
                            accent = windTint,
                            cardColor = cardColor,
                            cardBorder = cardBorder,
                            shape = ExpressiveShapes.ClusterTopEnd,
                            focused = focusedKpiIndex == 1,
                            modifier = Modifier.weight(1f),
                            onClick = { onKpiClick(1) }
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
                            accent = visTint,
                            cardColor = cardColor,
                            cardBorder = cardBorder,
                            shape = ExpressiveShapes.ClusterBottomStart,
                            focused = focusedKpiIndex == 2,
                            modifier = Modifier.weight(1f),
                            onClick = { onKpiClick(2) }
                        )
                        AutoKpiTile(
                            icon = Icons.Rounded.Speed,
                            label = "Air (IQA)",
                            value = snapshot.airQuality?.let { "${it.europeanAqi}" } ?: "UV ${snapshot.uvIndex.roundToInt()}",
                            accent = aqiTint,
                            cardColor = cardColor,
                            cardBorder = cardBorder,
                            shape = ExpressiveShapes.ClusterBottomEnd,
                            focused = focusedKpiIndex == 3,
                            modifier = Modifier.weight(1f),
                            onClick = { onKpiClick(3) }
                        )
                    }
                }
            }
            item {
                HourlyForecastCard(
                    hourly = snapshot.hourly.take(8),
                    tempUnit = tempUnit,
                    containerColor = cardColor,
                    borderColor = cardBorder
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
    cardColor: Color,
    cardBorder: Color,
    shape: Shape = ExpressiveShapes.CardStandard,
    focused: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary

    GlassWeatherCard(
        containerColor = cardColor,
        borderColor = cardBorder,
        shape = shape,
        focused = focused,
        onClick = onClick,
        modifier = modifier.height(102.dp),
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
                        .size(32.dp)
                        .background(accent.copy(alpha = if (isDark) 0.22f else 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = secondaryInk,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = primaryInk,
                maxLines = 1
            )
        }
    }
}
