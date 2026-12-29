package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.SkyMood
import com.example.data.repository.WeatherFormatters
import com.example.ui.components.AmbientWeatherLayer
import com.example.ui.components.BentoMetricsGrid
import com.example.ui.components.DailyForecastCard
import com.example.ui.components.DrivingAdvisoryBanner
import com.example.ui.components.HourlyForecastCard
import com.example.ui.components.PixelWeatherIcon
import com.example.ui.theme.AutoAccentBlue
import com.example.ui.theme.DmSansFontFamily
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.OnSkyPrimary
import com.example.ui.theme.OnSkySecondary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ScallopedCookieShape
import com.example.ui.theme.toPalette
import com.example.ui.viewmodel.ActiveModal
import com.example.ui.viewmodel.WeatherUiState
import kotlinx.coroutines.delay

@Composable
fun PixelWeatherMobileScreen(
    uiState: WeatherUiState,
    onOpenModal: (ActiveModal) -> Unit,
    onRefresh: () -> Unit,
    onEnterAutoMode: () -> Unit,
    onStatusConsumed: () -> Unit
) {
    val snapshot = uiState.selectedSnapshot
    val skyMood = snapshot?.condition?.skyMood ?: SkyMood.SUNNY_DAY
    val palette = skyMood.toPalette()

    LaunchedEffect(uiState.statusMessage) {
        if (uiState.statusMessage != null) {
            delay(2800)
            onStatusConsumed()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = skyMood,
            label = "sky_background"
        ) { mood ->
            val p = mood.toPalette()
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.scrimTop,
                            Color.Transparent,
                            palette.scrimBottom
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // M3 Expressive Floating Pill Toolbar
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
                    Surface(
                        shape = CircleShape,
                        color = Color(0x3DFFFFFF),
                        border = BorderStroke(1.dp, Color(0x47FFFFFF))
                    ) {
                        IconButton(
                            onClick = { onOpenModal(ActiveModal.CITIES) },
                            modifier = Modifier.testTag("open_cities_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Gérer les villes enregistrées",
                                tint = OnSkyPrimary
                            )
                        }
                    }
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
                                imageVector = Icons.Rounded.DirectionsCar,
                                contentDescription = null,
                                tint = OnSkyPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Mode Auto",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = DmSansFontFamily),
                                color = OnSkyPrimary
                            )
                        }
                    }
                }

                // Connected pill cluster for Refresh & Units
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = ExpressiveShapes.ClusterLeft,
                        color = Color(0x3DFFFFFF),
                        border = BorderStroke(1.dp, Color(0x40FFFFFF))
                    ) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("refresh_weather_button")
                        ) {
                            if (uiState.isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = OnSkyPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Actualiser la météo",
                                    tint = OnSkyPrimary
                                )
                            }
                        }
                    }
                    Surface(
                        shape = ExpressiveShapes.ClusterRight,
                        color = Color(0x3DFFFFFF),
                        border = BorderStroke(1.dp, Color(0x40FFFFFF))
                    ) {
                        IconButton(
                            onClick = { onOpenModal(ActiveModal.SETTINGS) },
                            modifier = Modifier.testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Paramètres des unités",
                                tint = OnSkyPrimary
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
                            CircularProgressIndicator(color = OnSkyPrimary)
                            Text(
                                text = "Chargement météo en direct…",
                                style = MaterialTheme.typography.titleSmall,
                                color = OnSkyPrimary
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
                                color = OnSkyPrimary
                            )
                            Button(
                                onClick = onRefresh,
                                shape = ExpressiveShapes.Pill,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF0B2545)
                                ),
                                modifier = Modifier.testTag("retry_weather_button")
                            ) {
                                Text("Réessayer")
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                            .align(Alignment.CenterHorizontally),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Material You 2027 Expressive Hero Section
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, bottom = 6.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .clip(ExpressiveShapes.Pill)
                                        .clickable { onOpenModal(ActiveModal.CITIES) },
                                    shape = ExpressiveShapes.Pill,
                                    color = Color(0x2EFFFFFF),
                                    border = BorderStroke(1.dp, Color(0x38FFFFFF))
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
                                            color = OnSkyPrimary,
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
                                                fontSize = 108.sp,
                                                lineHeight = 98.sp,
                                                letterSpacing = (-5).sp
                                            ),
                                            color = OnSkyPrimary
                                        )
                                        Text(
                                            text = snapshot.condition.labelFr,
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = OnSkyPrimary
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        // Connected expressive pill badges for Feels Like & High/Low
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Surface(
                                                shape = ExpressiveShapes.ClusterLeft,
                                                color = Color(0x38FFFFFF)
                                            ) {
                                                Text(
                                                    text = "Ressenti ${WeatherFormatters.formatTemp(snapshot.feelsLikeC, uiState.preferences.tempUnit)}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = OnSkyPrimary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                            Surface(
                                                shape = ExpressiveShapes.ClusterRight,
                                                color = Color(0x28FFFFFF)
                                            ) {
                                                Text(
                                                    text = "Max ${WeatherFormatters.formatTemp(snapshot.tempMaxTodayC, uiState.preferences.tempUnit)} • Min ${WeatherFormatters.formatTemp(snapshot.tempMinTodayC, uiState.preferences.tempUnit)}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = OnSkySecondary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Animated hero weather icon framed in a soft scalloped Material You 2027 cookie halo
                                    Box(
                                        modifier = Modifier
                                            .size(124.dp)
                                            .background(
                                                brush = Brush.radialGradient(
                                                    listOf(Color(0x36FFFFFF), Color(0x14FFFFFF))
                                                ),
                                                shape = ScallopedCookieShape(lobes = 10, innerRadiusRatio = 0.88f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        PixelWeatherIcon(
                                            visualType = snapshot.condition.visualType,
                                            contentDescriptionText = "Icône météo actuelle",
                                            animated = true,
                                            modifier = Modifier.size(92.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(12.dp))

                                // Page indicator dots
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
                                                    if (isCurrent) palette.accentColor else Color.White.copy(alpha = 0.35f)
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            DrivingAdvisoryBanner(
                                advisory = snapshot.drivingAdvisory,
                                containerColor = palette.cardColor,
                                borderColor = palette.cardBorder
                            )
                        }

                        // Connected M3 Expressive Hourly + 10-Day forecast cluster
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                HourlyForecastCard(
                                    hourly = snapshot.hourly,
                                    tempUnit = uiState.preferences.tempUnit,
                                    containerColor = palette.cardColor,
                                    borderColor = palette.cardBorder,
                                    onOpenRadar = { onOpenModal(ActiveModal.RADAR) }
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
                                    color = OnSkySecondary.copy(alpha = 0.80f)
                                )
                            }
                        }
                    }
                }
            }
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
