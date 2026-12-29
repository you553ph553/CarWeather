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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.model.SkyMood
import com.example.data.repository.WeatherFormatters
import com.example.ui.components.AmbientWeatherLayer
import com.example.ui.components.BentoMetricsGrid
import com.example.ui.components.DailyForecastCard
import com.example.ui.components.DrivingAdvisoryBanner
import com.example.ui.components.HourlyForecastCard
import com.example.ui.components.PixelWeatherIcon
import com.example.ui.theme.AutoAccentBlue
import com.example.ui.theme.OnSkyPrimary
import com.example.ui.theme.OnSkySecondary
import com.example.ui.theme.OutfitFontFamily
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
        // Crossfading atmospheric Pixel Weather sky backdrop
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

        // Animated atmospheric particles matching live weather
        if (snapshot != null) {
            AmbientWeatherLayer(visualType = snapshot.condition.visualType)
        }

        // Legibility gradient scrim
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
            // Clean Pixel Weather Top Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onEnterAutoMode)
                            .testTag("enter_auto_mode_button"),
                        shape = RoundedCornerShape(50),
                        color = Color(0x38FFFFFF),
                        border = BorderStroke(1.dp, Color(0x45FFFFFF))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
                                style = MaterialTheme.typography.labelLarge,
                                color = OnSkyPrimary
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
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

            // Content Area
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Hero Header matching Google Pixel Weather proportions
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, bottom = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onOpenModal(ActiveModal.CITIES) }
                                        .padding(vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = if (snapshot.city.isCurrentLocation) Icons.Rounded.MyLocation else Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = OnSkyPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = snapshot.city.name,
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = OnSkyPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = WeatherFormatters.formatTemp(
                                                snapshot.currentTempC,
                                                uiState.preferences.tempUnit
                                            ),
                                            style = MaterialTheme.typography.displayLarge.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Light,
                                                fontSize = 104.sp,
                                                lineHeight = 98.sp
                                            ),
                                            color = OnSkyPrimary
                                        )
                                        Text(
                                            text = snapshot.condition.labelFr,
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = OnSkyPrimary
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Ressenti ${WeatherFormatters.formatTemp(snapshot.feelsLikeC, uiState.preferences.tempUnit)}  •  Max ${WeatherFormatters.formatTemp(snapshot.tempMaxTodayC, uiState.preferences.tempUnit)} / Min ${WeatherFormatters.formatTemp(snapshot.tempMinTodayC, uiState.preferences.tempUnit)}",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = OnSkySecondary
                                        )
                                    }

                                    PixelWeatherIcon(
                                        visualType = snapshot.condition.visualType,
                                        contentDescriptionText = "Icône météo actuelle",
                                        modifier = Modifier
                                            .size(104.dp)
                                            .padding(end = 4.dp)
                                    )
                                }

                                Spacer(Modifier.height(10.dp))

                                // Saved city page indicator dots (signature Pixel Weather cue)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    uiState.preferences.savedCities.forEach { city ->
                                        val isCurrent = city.id == uiState.preferences.selectedCityId
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 4.dp)
                                                .height(6.dp)
                                                .width(if (isCurrent) 20.dp else 6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isCurrent) Color.White else Color.White.copy(alpha = 0.4f)
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        // Android Auto Driving Advisory Banner
                        item {
                            DrivingAdvisoryBanner(
                                advisory = snapshot.drivingAdvisory,
                                containerColor = palette.cardColor,
                                borderColor = palette.cardBorder
                            )
                        }

                        // Signature Pixel Weather Hourly Card
                        item {
                            HourlyForecastCard(
                                hourly = snapshot.hourly,
                                tempUnit = uiState.preferences.tempUnit,
                                containerColor = palette.cardColor,
                                borderColor = palette.cardBorder,
                                onOpenRadar = { onOpenModal(ActiveModal.RADAR) }
                            )
                        }

                        // Signature Pixel Weather 10-Day Forecast Card
                        item {
                            DailyForecastCard(
                                daily = snapshot.daily,
                                currentTempC = snapshot.currentTempC,
                                tempUnit = uiState.preferences.tempUnit,
                                containerColor = palette.cardColor,
                                borderColor = palette.cardBorder
                            )
                        }

                        // 2-Column Bento Detail Cards
                        item {
                            BentoMetricsGrid(
                                snapshot = snapshot,
                                windUnit = uiState.preferences.windUnit,
                                containerColor = palette.cardColor,
                                borderColor = palette.cardBorder
                            )
                        }

                        // Bottom Attribution + Footer Space
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(top = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Données en direct Open-Meteo • Mis à jour ${WeatherFormatters.formatTimeOnly(snapshot.localTimeIso)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSkySecondary.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating toast message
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
                shape = RoundedCornerShape(50),
                color = Color(0xE6152032),
                border = BorderStroke(1.dp, AutoAccentBlue.copy(alpha = 0.5f))
            ) {
                Text(
                    text = uiState.statusMessage.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSkyPrimary,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
}
