package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.data.model.SkyMood
import com.example.data.model.WeatherSnapshot
import com.example.data.repository.WeatherFormatters
import com.example.input.InputDebugEvent
import com.example.ui.components.AmbientWeatherLayer
import com.example.ui.components.BentoMetricsGrid
import com.example.ui.components.DailyForecastCard
import com.example.ui.components.DrivingAdvisoryBanner
import com.example.ui.components.HourlyForecastCard
import com.example.ui.components.PixelWeatherIcon
import com.example.ui.theme.AutoAccentBlue
import com.example.ui.theme.DmSansFontFamily
import com.example.ui.theme.ExpressiveBlueLight
import com.example.ui.theme.ExpressiveCyan
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.ExpressiveSunAmber
import com.example.ui.theme.LocalDisplayScale
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OnSkyPrimary
import com.example.ui.theme.OnSkySecondary
import com.example.ui.theme.OnSkyTertiary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ScallopedCookieShape
import com.example.ui.theme.SkyPalette
import com.example.ui.theme.toPalette
import com.example.ui.viewmodel.ActiveModal
import com.example.ui.viewmodel.AutoFocusZone
import com.example.ui.viewmodel.WeatherUiState
import kotlinx.coroutines.delay

@Composable
fun PixelWeatherMobileScreen(
    uiState: WeatherUiState,
    onOpenModal: (ActiveModal) -> Unit,
    onRefresh: () -> Unit,
    onToggleTheme: () -> Unit,
    onEnterAutoMode: () -> Unit,
    onStatusConsumed: () -> Unit,
    isLandscapeForced: Boolean = false,
    showModeToggleButton: Boolean = true,
    isInputFocusActive: Boolean = false,
    isCarHost: Boolean = false,
    safeContentPadding: PaddingValues = PaddingValues(0.dp),
    onFocusClick: (AutoFocusZone, Int) -> Unit = { _, _ -> }
) {
    val isDark = LocalIsDarkTheme.current
    val iconScale = LocalDisplayScale.current.iconFactor
    val topIconSize = (24.dp * iconScale.coerceAtMost(1.22f))
    val snapshot = uiState.selectedSnapshot
    val skyMood = snapshot?.condition?.skyMood ?: SkyMood.SUNNY_DAY
    val palette = skyMood.toPalette(isDark)
    val primaryInk = palette.textPrimary
    val secondaryInk = palette.textSecondary
    val pillBg = if (isDark) Color(0x2BFFFFFF) else Color(0x7DFFFFFF)
    val pillBorder = if (isDark) Color(0x52FFFFFF) else Color(0x78FFFFFF)
    val focusAccent = if (isDark) ExpressiveCyan else Color(0xFF007DA6)
    val activeFocus = uiState.autoFocus

    val headerFocused: (Int) -> Boolean = { idx ->
        isInputFocusActive &&
            (activeFocus.zone == AutoFocusZone.HEADER || activeFocus.zone == AutoFocusZone.SIDEBAR) &&
            activeFocus.headerIndex == idx
    }
    val contentFocused: (Int) -> Boolean = { idx ->
        isInputFocusActive &&
            activeFocus.zone == AutoFocusZone.CONTENT &&
            activeFocus.contentIndex == idx
    }

    LaunchedEffect(uiState.statusMessage) {
        if (uiState.statusMessage != null) {
            delay(2800)
            onStatusConsumed()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Vivid full-bleed atmospheric sky backdrop + animated weather effects
        Crossfade(
            targetState = skyMood,
            label = "sky_background"
        ) { mood ->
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
                    contentDescription = "Fond atmosphérique du ciel",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (snapshot != null) {
            AmbientWeatherLayer(visualType = snapshot.condition.visualType)
        }

        // Material You Expressive ambient tonal aura blobs behind translucent glass cards
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accentColor.copy(alpha = if (isDark) 0.24f else 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.16f),
                    radius = size.minDimension * 0.72f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.16f),
                radius = size.minDimension * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.topColor.copy(alpha = if (isDark) 0.22f else 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.62f),
                    radius = size.minDimension * 0.65f
                ),
                center = Offset(size.width * 0.12f, size.height * 0.62f),
                radius = size.minDimension * 0.65f
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.scrimTop.copy(alpha = 0.20f),
                            Color.Transparent,
                            palette.scrimBottom.copy(alpha = 0.36f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isCarHost) {
                        Modifier
                            .padding(safeContentPadding)
                            .padding(top = 20.dp)
                    } else {
                        Modifier
                            .statusBarsPadding()
                            .displayCutoutPadding()
                            .padding(safeContentPadding)
                    }
                )
        ) {
            // Unified top bar — phone keeps the exact classic bar; Android Auto moves controls
            // inline at top-left so both columns fill the full height including the former ActionStrip band.
            if (!isCarHost) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FocusableHeaderSurface(
                        shape = CircleShape,
                        containerColor = pillBg,
                        defaultBorderColor = pillBorder,
                        focused = headerFocused(0),
                        focusAccent = focusAccent
                    ) {
                        IconButton(
                            onClick = {
                                onFocusClick(AutoFocusZone.HEADER, 0)
                                onOpenModal(ActiveModal.CITIES)
                            },
                            modifier = Modifier.testTag("open_cities_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Gérer les villes enregistrées",
                                tint = primaryInk,
                                modifier = Modifier.size(topIconSize)
                            )
                        }
                    }
                    if (showModeToggleButton) {
                        Surface(
                            modifier = Modifier
                                .clip(ExpressiveShapes.Pill)
                                .clickable(onClick = onEnterAutoMode)
                                .testTag("enter_auto_mode_button"),
                            shape = ExpressiveShapes.Pill,
                            color = palette.accentContainer,
                            border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isLandscapeForced) Icons.Rounded.Smartphone else Icons.Rounded.DirectionsCar,
                                    contentDescription = null,
                                    tint = primaryInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isLandscapeForced) "Portrait" else "Paysage",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = DmSansFontFamily),
                                    color = primaryInk
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FocusableHeaderSurface(
                        shape = ExpressiveShapes.ClusterLeft,
                        containerColor = pillBg,
                        defaultBorderColor = pillBorder,
                        focused = headerFocused(1),
                        focusAccent = focusAccent
                    ) {
                        IconButton(
                            onClick = {
                                onFocusClick(AutoFocusZone.HEADER, 1)
                                onToggleTheme()
                            },
                            modifier = Modifier.testTag("mobile_theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDark) "Passer en mode clair" else "Passer en mode sombre",
                                tint = if (isDark) ExpressiveSunAmber else ExpressiveBlueLight,
                                modifier = Modifier.size(topIconSize)
                            )
                        }
                    }
                    FocusableHeaderSurface(
                        shape = RoundedCornerShape(10.dp),
                        containerColor = pillBg,
                        defaultBorderColor = pillBorder,
                        focused = headerFocused(2),
                        focusAccent = focusAccent
                    ) {
                        IconButton(
                            onClick = {
                                onFocusClick(AutoFocusZone.HEADER, 2)
                                onRefresh()
                            },
                            modifier = Modifier.testTag("refresh_weather_button")
                        ) {
                            if (uiState.isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = primaryInk,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Actualiser la météo",
                                    tint = primaryInk,
                                    modifier = Modifier.size(topIconSize)
                                )
                            }
                        }
                    }
                    FocusableHeaderSurface(
                        shape = ExpressiveShapes.ClusterRight,
                        containerColor = pillBg,
                        defaultBorderColor = pillBorder,
                        focused = headerFocused(3),
                        focusAccent = focusAccent
                    ) {
                        IconButton(
                            onClick = {
                                onFocusClick(AutoFocusZone.HEADER, 3)
                                onOpenModal(ActiveModal.SETTINGS)
                            },
                            modifier = Modifier.testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Paramètres des unités",
                                tint = primaryInk,
                                modifier = Modifier.size(topIconSize)
                            )
                        }
                    }
                }
            }
            }

            val inlineCarControls: @Composable () -> Unit = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FocusableHeaderSurface(
                        shape = CircleShape,
                        containerColor = pillBg,
                        defaultBorderColor = pillBorder,
                        focused = headerFocused(0),
                        focusAccent = focusAccent
                    ) {
                        IconButton(
                            onClick = {
                                onFocusClick(AutoFocusZone.HEADER, 0)
                                onOpenModal(ActiveModal.CITIES)
                            },
                            modifier = Modifier.testTag("open_cities_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Gérer les villes enregistrées",
                                tint = primaryInk,
                                modifier = Modifier.size(topIconSize)
                            )
                        }
                    }
                    FocusableHeaderSurface(
                        shape = ExpressiveShapes.ClusterLeft,
                        containerColor = pillBg,
                        defaultBorderColor = pillBorder,
                        focused = headerFocused(1),
                        focusAccent = focusAccent
                    ) {
                        IconButton(
                            onClick = {
                                onFocusClick(AutoFocusZone.HEADER, 1)
                                onToggleTheme()
                            },
                            modifier = Modifier.testTag("mobile_theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDark) "Passer en mode clair" else "Passer en mode sombre",
                                tint = if (isDark) ExpressiveSunAmber else ExpressiveBlueLight,
                                modifier = Modifier.size(topIconSize)
                            )
                        }
                    }
                    FocusableHeaderSurface(
                        shape = RoundedCornerShape(10.dp),
                        containerColor = pillBg,
                        defaultBorderColor = pillBorder,
                        focused = headerFocused(2),
                        focusAccent = focusAccent
                    ) {
                        IconButton(
                            onClick = {
                                onFocusClick(AutoFocusZone.HEADER, 2)
                                onRefresh()
                            },
                            modifier = Modifier.testTag("refresh_weather_button")
                        ) {
                            if (uiState.isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = primaryInk,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Actualiser la météo",
                                    tint = primaryInk,
                                    modifier = Modifier.size(topIconSize)
                                )
                            }
                        }
                    }
                    FocusableHeaderSurface(
                        shape = ExpressiveShapes.ClusterRight,
                        containerColor = pillBg,
                        defaultBorderColor = pillBorder,
                        focused = headerFocused(3),
                        focusAccent = focusAccent
                    ) {
                        IconButton(
                            onClick = {
                                onFocusClick(AutoFocusZone.HEADER, 3)
                                onOpenModal(ActiveModal.SETTINGS)
                            },
                            modifier = Modifier.testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Paramètres des unités",
                                tint = primaryInk,
                                modifier = Modifier.size(topIconSize)
                            )
                        }
                    }
                }
            }

            when {
                snapshot == null && uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = primaryInk)
                            Text(
                                text = "Chargement météo en direct…",
                                style = MaterialTheme.typography.titleSmall,
                                color = primaryInk
                            )
                        }
                    }
                }
                snapshot == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = uiState.errorMessage ?: "Impossible de récupérer la météo.",
                                style = MaterialTheme.typography.titleMedium,
                                color = primaryInk
                            )
                            Button(
                                onClick = onRefresh,
                                shape = ExpressiveShapes.Pill,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) Color.White else Color(0xFF0B57D0),
                                    contentColor = if (isDark) Color(0xFF0B2545) else Color.White
                                ),
                                modifier = Modifier.testTag("retry_weather_button")
                            ) {
                                Text("Réessayer")
                            }
                        }
                    }
                }
                else -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val paneWidth = maxWidth
                        val isSplitCompact = if (isCarHost) {
                            paneWidth < 500.dp || maxHeight < 240.dp
                        } else {
                            maxHeight < 340.dp || (paneWidth < 460.dp && maxHeight < 520.dp)
                        }
                        val isTwoColumnLandscape = !isSplitCompact && (
                            isLandscapeForced ||
                                (if (isCarHost) paneWidth >= 500.dp && maxHeight >= 240.dp else paneWidth >= 560.dp && maxHeight >= 340.dp)
                            )
                        val isCompactHeight = isTwoColumnLandscape && maxHeight < 460.dp
                        val isNarrowSplit = isTwoColumnLandscape && paneWidth < 740.dp

                        if (isSplitCompact) {
                            // Android Auto Coolwalk Split View compact card / mini pane
                            val compactListState = rememberLazyListState()
                            LaunchedEffect(activeFocus.zone, activeFocus.contentIndex, isInputFocusActive) {
                                if (isInputFocusActive && activeFocus.zone == AutoFocusZone.CONTENT) {
                                    compactListState.animateScrollToItem(activeFocus.contentIndex.coerceIn(0, 3))
                                }
                            }

                            LazyColumn(
                                state = compactListState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isCarHost) {
                                    item {
                                        inlineCarControls()
                                    }
                                }
                                item {
                                    FocusableSectionContainer(
                                        focused = contentFocused(0),
                                        focusAccent = focusAccent,
                                        shape = ExpressiveShapes.CardOuter
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(if (contentFocused(0)) 6.dp else 0.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            PixelWeatherHeroSection(
                                                snapshot = snapshot,
                                                uiState = uiState,
                                                palette = palette,
                                                isDark = isDark,
                                                tempFontSize = if (paneWidth < 360.dp) 58.sp else 68.sp,
                                                tempLineHeight = if (paneWidth < 360.dp) 54.sp else 64.sp,
                                                haloSize = if (paneWidth < 360.dp) 74.dp else 86.dp,
                                                iconSize = if (paneWidth < 360.dp) 56.dp else 64.dp,
                                                onOpenCities = {
                                                    onFocusClick(AutoFocusZone.CONTENT, 0)
                                                    onOpenModal(ActiveModal.CITIES)
                                                }
                                            )
                                            DrivingAdvisoryBanner(
                                                advisory = snapshot.drivingAdvisory,
                                                containerColor = palette.cardColor,
                                                borderColor = palette.cardBorder
                                            )
                                        }
                                    }
                                }

                                item {
                                    FocusableSectionContainer(
                                        focused = contentFocused(1),
                                        focusAccent = focusAccent,
                                        shape = ExpressiveShapes.ClusterTop
                                    ) {
                                        HourlyForecastCard(
                                            hourly = snapshot.hourly,
                                            tempUnit = uiState.preferences.tempUnit,
                                            containerColor = palette.cardColor,
                                            borderColor = palette.cardBorder
                                        )
                                    }
                                }

                                item {
                                    FocusableSectionContainer(
                                        focused = contentFocused(2),
                                        focusAccent = focusAccent,
                                        shape = ExpressiveShapes.ClusterBottom
                                    ) {
                                        DailyForecastCard(
                                            daily = snapshot.daily,
                                            currentTempC = snapshot.currentTempC,
                                            tempUnit = uiState.preferences.tempUnit,
                                            containerColor = palette.cardColor,
                                            borderColor = palette.cardBorder
                                        )
                                    }
                                }

                                item {
                                    FocusableSectionContainer(
                                        focused = contentFocused(3),
                                        focusAccent = focusAccent,
                                        shape = ExpressiveShapes.CardStandard
                                    ) {
                                        BentoMetricsGrid(
                                            snapshot = snapshot,
                                            windUnit = uiState.preferences.windUnit,
                                            containerColor = palette.cardColor,
                                            borderColor = palette.cardBorder
                                        )
                                    }
                                }

                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp, bottom = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Météo Auto v${BuildConfig.VERSION_NAME} • Open-Meteo",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = secondaryInk.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        } else if (isTwoColumnLandscape) {
                            // Full-screen Android Auto or wide Coolwalk Split View (2 columns)
                            val rightListState = rememberLazyListState()
                            LaunchedEffect(activeFocus.zone, activeFocus.contentIndex, isInputFocusActive) {
                                if (isInputFocusActive && activeFocus.zone == AutoFocusZone.CONTENT && activeFocus.contentIndex >= 1) {
                                    rightListState.animateScrollToItem((activeFocus.contentIndex - 1).coerceIn(0, 2))
                                }
                            }

                            val colSpacing = if (isNarrowSplit) 10.dp else 14.dp
                            val sidePadding = if (isNarrowSplit) 10.dp else 14.dp
                            val heroTempSize = when {
                                isCompactHeight && isCarHost -> 84.sp
                                isNarrowSplit -> 86.sp
                                isCompactHeight -> 98.sp
                                else -> 116.sp
                            }
                            val heroLineHeight = when {
                                isCompactHeight && isCarHost -> 76.sp
                                isNarrowSplit -> 80.sp
                                isCompactHeight -> 90.sp
                                else -> 106.sp
                            }
                            val heroHalo = when {
                                isCompactHeight && isCarHost -> 100.dp
                                isNarrowSplit -> 100.dp
                                isCompactHeight -> 116.dp
                                else -> 136.dp
                            }
                            val heroIcon = when {
                                isCompactHeight && isCarHost -> 76.dp
                                isNarrowSplit -> 76.dp
                                isCompactHeight -> 88.dp
                                else -> 102.dp
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = sidePadding),
                                horizontalArrangement = Arrangement.spacedBy(colSpacing)
                            ) {
                                // Left column: Inline car controls (on Android Auto) + Hero weather summary + Driving advisory
                                Column(
                                    modifier = Modifier
                                        .weight(if (isNarrowSplit) 0.42f else 0.44f)
                                        .fillMaxHeight()
                                        .verticalScroll(rememberScrollState())
                                        .then(if (isCarHost) Modifier else Modifier.navigationBarsPadding())
                                        .padding(bottom = if (isCarHost) 10.dp else 18.dp),
                                    verticalArrangement = Arrangement.spacedBy(if (isNarrowSplit || isCompactHeight) 6.dp else 12.dp)
                                ) {
                                    if (isCarHost) {
                                        inlineCarControls()
                                    }
                                    FocusableSectionContainer(
                                        focused = contentFocused(0),
                                        focusAccent = focusAccent,
                                        shape = ExpressiveShapes.CardOuter
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(if (contentFocused(0)) 6.dp else 0.dp),
                                            verticalArrangement = Arrangement.spacedBy(if (isNarrowSplit || isCompactHeight) 6.dp else 12.dp)
                                        ) {
                                            PixelWeatherHeroSection(
                                                snapshot = snapshot,
                                                uiState = uiState,
                                                palette = palette,
                                                isDark = isDark,
                                                tempFontSize = heroTempSize,
                                                tempLineHeight = heroLineHeight,
                                                haloSize = heroHalo,
                                                iconSize = heroIcon,
                                                onOpenCities = {
                                                    onFocusClick(AutoFocusZone.CONTENT, 0)
                                                    onOpenModal(ActiveModal.CITIES)
                                                }
                                            )
                                            DrivingAdvisoryBanner(
                                                advisory = snapshot.drivingAdvisory,
                                                containerColor = palette.cardColor,
                                                borderColor = palette.cardBorder
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Météo Auto v${BuildConfig.VERSION_NAME} • Open-Meteo (${WeatherFormatters.formatTimeOnly(snapshot.localTimeIso)})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = secondaryInk.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Right column: Hourly forecast + 10-day forecast + Full Bento metrics grid
                                LazyColumn(
                                    state = rightListState,
                                    modifier = Modifier
                                        .weight(0.56f)
                                        .fillMaxHeight(),
                                    contentPadding = PaddingValues(top = 2.dp, bottom = if (isCarHost) 12.dp else 28.dp),
                                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 10.dp)
                                ) {
                                    item {
                                        FocusableSectionContainer(
                                            focused = contentFocused(1),
                                            focusAccent = focusAccent,
                                            shape = ExpressiveShapes.ClusterTop,
                                            modifier = Modifier.clickable { onFocusClick(AutoFocusZone.CONTENT, 1) }
                                        ) {
                                            HourlyForecastCard(
                                                hourly = snapshot.hourly,
                                                tempUnit = uiState.preferences.tempUnit,
                                                containerColor = palette.cardColor,
                                                borderColor = palette.cardBorder
                                            )
                                        }
                                    }

                                    item {
                                        FocusableSectionContainer(
                                            focused = contentFocused(2),
                                            focusAccent = focusAccent,
                                            shape = ExpressiveShapes.ClusterBottom,
                                            modifier = Modifier.clickable { onFocusClick(AutoFocusZone.CONTENT, 2) }
                                        ) {
                                            DailyForecastCard(
                                                daily = snapshot.daily,
                                                currentTempC = snapshot.currentTempC,
                                                tempUnit = uiState.preferences.tempUnit,
                                                containerColor = palette.cardColor,
                                                borderColor = palette.cardBorder
                                            )
                                        }
                                    }

                                    item {
                                        FocusableSectionContainer(
                                            focused = contentFocused(3),
                                            focusAccent = focusAccent,
                                            shape = ExpressiveShapes.CardStandard,
                                            modifier = Modifier.clickable { onFocusClick(AutoFocusZone.CONTENT, 3) }
                                        ) {
                                            BentoMetricsGrid(
                                                snapshot = snapshot,
                                                windUnit = uiState.preferences.windUnit,
                                                containerColor = palette.cardColor,
                                                borderColor = palette.cardBorder
                                            )
                                        }
                                    }

                                    item {
                                        Spacer(Modifier.navigationBarsPadding())
                                    }
                                }
                            }
                        } else {
                            // Portrait phone single-column layout
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 600.dp)
                                    .align(Alignment.TopCenter),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    PixelWeatherHeroSection(
                                        snapshot = snapshot,
                                        uiState = uiState,
                                        palette = palette,
                                        isDark = isDark,
                                        tempFontSize = 130.sp,
                                        tempLineHeight = 118.sp,
                                        haloSize = 148.dp,
                                        iconSize = 110.dp,
                                        onOpenCities = { onOpenModal(ActiveModal.CITIES) }
                                    )
                                }

                                item {
                                    DrivingAdvisoryBanner(
                                        advisory = snapshot.drivingAdvisory,
                                        containerColor = palette.cardColor,
                                        borderColor = palette.cardBorder
                                    )
                                }

                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        HourlyForecastCard(
                                            hourly = snapshot.hourly,
                                            tempUnit = uiState.preferences.tempUnit,
                                            containerColor = palette.cardColor,
                                            borderColor = palette.cardBorder
                                        )
                                        DailyForecastCard(
                                            daily = snapshot.daily,
                                            currentTempC = snapshot.currentTempC,
                                            tempUnit = uiState.preferences.tempUnit,
                                            containerColor = palette.cardColor,
                                            borderColor = palette.cardBorder
                                        )
                                    }
                                }

                                item {
                                    BentoMetricsGrid(
                                        snapshot = snapshot,
                                        windUnit = uiState.preferences.windUnit,
                                        containerColor = palette.cardColor,
                                        borderColor = palette.cardBorder
                                    )
                                }

                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .navigationBarsPadding()
                                            .padding(top = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Météo Auto v${BuildConfig.VERSION_NAME} • Open-Meteo (${WeatherFormatters.formatTimeOnly(snapshot.localTimeIso)})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = secondaryInk.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Discreet rotary / D-pad / steering-wheel input debug overlay (toggled from Villes menu)
        AnimatedVisibility(
            visible = uiState.isInputDebugEnabled,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 16.dp)
        ) {
            InputDebugOverlayCard(events = uiState.inputDebugLogs)
        }

        AnimatedVisibility(
            visible = uiState.statusMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 22.dp)
        ) {
            Surface(
                shape = ExpressiveShapes.Pill,
                color = Color(0xEB152036),
                border = BorderStroke(1.dp, AutoAccentBlue.copy(alpha = 0.55f))
            ) {
                Text(
                    text = uiState.statusMessage.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSkyPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun PixelWeatherHeroSection(
    snapshot: WeatherSnapshot,
    uiState: WeatherUiState,
    palette: SkyPalette,
    isDark: Boolean,
    tempFontSize: TextUnit,
    tempLineHeight: TextUnit,
    haloSize: Dp,
    iconSize: Dp,
    onOpenCities: () -> Unit
) {
    val primaryInk = palette.textPrimary
    val secondaryInk = palette.textSecondary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 6.dp)
    ) {
        Surface(
            modifier = Modifier
                .clip(ExpressiveShapes.Pill)
                .clickable(onClick = onOpenCities),
            shape = ExpressiveShapes.Pill,
            color = if (isDark) Color(0x2EFFFFFF) else Color(0xA6FFFFFF),
            border = BorderStroke(1.dp, if (isDark) Color(0x38FFFFFF) else Color(0x33122A4A))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = if (snapshot.city.isCurrentLocation) Icons.Rounded.MyLocation else Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = palette.accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = snapshot.city.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = primaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = WeatherFormatters.formatTemp(
                        snapshot.currentTempC,
                        uiState.preferences.tempUnit
                    ),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = tempFontSize,
                        lineHeight = tempLineHeight,
                        letterSpacing = (-5.0).sp
                    ),
                    color = primaryInk,
                    maxLines = 1
                )
                Text(
                    text = snapshot.condition.labelFr,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = primaryInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = ExpressiveShapes.ClusterLeft,
                        color = if (isDark) Color(0x38FFFFFF) else Color(0xB3FFFFFF)
                    ) {
                        Text(
                            text = "Ressenti ${WeatherFormatters.formatTemp(snapshot.feelsLikeC, uiState.preferences.tempUnit)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = primaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = ExpressiveShapes.ClusterRight,
                        color = if (isDark) Color(0x28FFFFFF) else Color(0x99FFFFFF)
                    ) {
                        Text(
                            text = "Max ${WeatherFormatters.formatTemp(snapshot.tempMaxTodayC, uiState.preferences.tempUnit)} • Min ${WeatherFormatters.formatTemp(snapshot.tempMinTodayC, uiState.preferences.tempUnit)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = secondaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            val iconScale = LocalDisplayScale.current.iconFactor
            val effectiveHalo = (haloSize * iconScale.coerceAtMost(1.20f))
            val effectiveIcon = (iconSize * iconScale.coerceAtMost(1.22f))
            val infiniteTransition = rememberInfiniteTransition(label = "hero_scallop_spin")
            val haloRotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 28000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "halo_rotation"
            )

            Box(
                modifier = Modifier.size(effectiveHalo),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = haloRotation }
                        .background(
                            brush = Brush.radialGradient(
                                if (isDark) listOf(palette.accentColor.copy(alpha = 0.28f), Color(0x16FFFFFF))
                                else listOf(palette.accentColor.copy(alpha = 0.22f), Color(0x38FFFFFF))
                            ),
                            shape = ScallopedCookieShape(lobes = 10, innerRadiusRatio = 0.87f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.65f),
                            shape = ScallopedCookieShape(lobes = 10, innerRadiusRatio = 0.87f)
                        )
                )
                PixelWeatherIcon(
                    visualType = snapshot.condition.visualType,
                    contentDescriptionText = "Icône météo actuelle",
                    animated = true,
                    modifier = Modifier.size(effectiveIcon)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            uiState.preferences.savedCities.forEach { city ->
                val isCurrent = city.id == uiState.preferences.selectedCityId
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(7.dp)
                        .width(if (isCurrent) 24.dp else 7.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCurrent) palette.accentColor
                            else (if (isDark) Color.White.copy(alpha = 0.35f) else Color(0xFF0E1D33).copy(alpha = 0.28f))
                        )
                )
            }
        }
    }
}

@Composable
private fun FocusableHeaderSurface(
    shape: Shape,
    containerColor: Color,
    defaultBorderColor: Color,
    focused: Boolean,
    focusAccent: Color,
    content: @Composable () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "header_focus_scale"
    )
    Surface(
        modifier = Modifier.scale(scale),
        shape = shape,
        color = containerColor,
        border = if (focused) BorderStroke(3.dp, focusAccent) else BorderStroke(1.dp, defaultBorderColor),
        content = content
    )
}

@Composable
private fun FocusableSectionContainer(
    focused: Boolean,
    focusAccent: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .let { if (focused) it.border(3.dp, focusAccent, shape) else it }
            .clip(shape)
    ) {
        content()
    }
}

@Composable
private fun InputDebugOverlayCard(events: List<InputDebugEvent>) {
    Surface(
        modifier = Modifier
            .widthIn(max = 340.dp)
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
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = ExpressiveCyan
            )
            if (events.isEmpty()) {
                Text(
                    text = "Tournez la molette, appuyez DPAD / OK / BACK ou boutons volant…",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = DmSansFontFamily),
                    color = OnSkySecondary
                )
            } else {
                events.take(6).forEach { ev ->
                    Text(
                        text = "${ev.timeText.takeLast(8)} ${ev.eventType} [${ev.source}] ${ev.code}=${ev.value} → ${ev.mappedCommand}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = DmSansFontFamily,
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
