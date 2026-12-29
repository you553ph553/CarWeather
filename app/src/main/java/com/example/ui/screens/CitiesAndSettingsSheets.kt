package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.SavedCity
import com.example.data.model.SkyMood
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WindUnit
import com.example.data.repository.WeatherFormatters
import com.example.ui.components.GlassWeatherCard
import com.example.ui.components.PixelWeatherIcon
import com.example.ui.components.PrecipitationRadarPanel
import com.example.ui.theme.AutoAccentBlue
import com.example.ui.theme.AutoAccentBlueContainer
import com.example.ui.theme.AutoCockpitBg
import com.example.ui.theme.AutoSurfaceCard
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.IconRainBlue
import com.example.ui.theme.OnSkyPrimary
import com.example.ui.theme.OnSkySecondary
import com.example.ui.theme.OnSkyTertiary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ScallopedCookieShape
import com.example.ui.theme.toPalette

@Composable
fun CitiesManagerScreen(
    savedCities: List<SavedCity>,
    selectedCityId: String,
    snapshots: Map<String, WeatherSnapshot>,
    tempUnit: TemperatureUnit,
    searchQuery: String,
    searchResults: List<SavedCity>,
    isSearching: Boolean,
    isLocatingGps: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectCity: (SavedCity) -> Unit,
    onAddCity: (SavedCity) -> Unit,
    onRemoveCity: (String) -> Unit,
    onUseGps: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0C1524), Color(0xFF132033), AutoCockpitBg)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("cities_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Retour",
                            tint = OnSkyPrimary
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Lieux enregistrés",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnSkyPrimary
                    )
                }
                IconButton(
                    onClick = onUseGps,
                    enabled = !isLocatingGps,
                    modifier = Modifier.testTag("cities_gps_button")
                ) {
                    if (isLocatingGps) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = AutoAccentBlue,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Utiliser ma position actuelle",
                            tint = AutoAccentBlue
                        )
                    }
                }
            }

            // Search Pill Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Rechercher une ville...",
                        color = OnSkyTertiary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = OnSkySecondary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Effacer",
                                tint = OnSkySecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF1A263A),
                    unfocusedContainerColor = Color(0xFF152032),
                    focusedBorderColor = AutoAccentBlue.copy(alpha = 0.7f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                    focusedTextColor = OnSkyPrimary,
                    unfocusedTextColor = OnSkyPrimary,
                    cursorColor = AutoAccentBlue
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input")
            )

            Spacer(Modifier.height(14.dp))

            if (searchQuery.trim().length >= 2) {
                if (isSearching) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AutoAccentBlue)
                    }
                } else if (searchResults.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aucune ville trouvée",
                            style = MaterialTheme.typography.bodyLarge,
                            color = OnSkySecondary
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(searchResults, key = { it.id }) { city ->
                            val alreadySaved = savedCities.any { it.id == city.id }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { onAddCity(city) }
                                    .testTag("search_result_${city.id}"),
                                shape = RoundedCornerShape(22.dp),
                                color = AutoSurfaceCard,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = city.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = OnSkyPrimary
                                        )
                                        Text(
                                            text = listOfNotNull(
                                                city.region.takeIf { it.isNotBlank() },
                                                city.country.takeIf { it.isNotBlank() }
                                            ).joinToString(", "),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = OnSkySecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                if (alreadySaved) Color.White.copy(alpha = 0.12f) else AutoAccentBlueContainer,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (alreadySaved) Icons.Rounded.Check else Icons.Rounded.Add,
                                            contentDescription = if (alreadySaved) "Ajoutée" else "Ajouter",
                                            tint = if (alreadySaved) OnSkyPrimary else AutoAccentBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(savedCities, key = { it.id }) { city ->
                        val snap = snapshots[city.id]
                        val isSelected = city.id == selectedCityId
                        val palette = (snap?.condition?.skyMood ?: SkyMood.NIGHT_CLEAR).toPalette()
                        val cardShape = ExpressiveShapes.CardOuter

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(palette.topColor, palette.midColor)
                                    )
                                )
                                .clickable { onSelectCity(city) }
                                .testTag("saved_city_card_${city.id}")
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = cardShape,
                                color = Color.Black.copy(alpha = 0.18f),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.22f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = city.name,
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    fontFamily = OutfitFontFamily,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = OnSkyPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (city.isCurrentLocation) {
                                                Icon(
                                                    imageVector = Icons.Rounded.MyLocation,
                                                    contentDescription = "Position GPS",
                                                    tint = OnSkyPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = snap?.condition?.labelFr ?: city.country.ifBlank { "Chargement..." },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = OnSkySecondary,
                                            maxLines = 1
                                        )
                                        if (snap != null) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = "Max ${WeatherFormatters.formatTemp(snap.tempMaxTodayC, tempUnit)} • Min ${WeatherFormatters.formatTemp(snap.tempMinTodayC, tempUnit)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = OnSkySecondary
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (snap != null) {
                                            PixelWeatherIcon(
                                                visualType = snap.condition.visualType,
                                                modifier = Modifier.size(38.dp)
                                            )
                                            Text(
                                                text = WeatherFormatters.formatTemp(snap.currentTempC, tempUnit),
                                                style = MaterialTheme.typography.displaySmall.copy(
                                                    fontFamily = OutfitFontFamily,
                                                    fontWeight = FontWeight.Normal,
                                                    fontSize = 38.sp
                                                ),
                                                color = OnSkyPrimary
                                            )
                                        } else {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(22.dp),
                                                color = OnSkyPrimary,
                                                strokeWidth = 2.dp
                                            )
                                        }
                                        if (savedCities.size > 1) {
                                            IconButton(
                                                onClick = { onRemoveCity(city.id) },
                                                modifier = Modifier.testTag("delete_city_${city.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Supprimer cette ville",
                                                    tint = OnSkySecondary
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

@Composable
fun RadarFullScreen(
    snapshot: WeatherSnapshot,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1424), Color(0xFF0F1E33), AutoCockpitBg)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("radar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Retour",
                        tint = OnSkyPrimary
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Radar météo",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnSkyPrimary
                    )
                    Text(
                        text = snapshot.city.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSkySecondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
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
                item {
                    GlassWeatherCard(
                        containerColor = AutoSurfaceCard,
                        borderColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Risque de pluie sur 12 heures",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnSkyPrimary
                            )
                            snapshot.hourly.take(12).forEach { hour ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = hour.hourLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = OnSkySecondary,
                                        modifier = Modifier.width(52.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White.copy(alpha = 0.1f))
                                    ) {
                                        val frac = (hour.precipitationProb / 100f).coerceIn(0f, 1f)
                                        if (frac > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(frac)
                                                    .height(10.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(IconRainBlue)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${hour.precipitationProb}%",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = OutfitFontFamily),
                                        color = OnSkyPrimary,
                                        modifier = Modifier.width(40.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsOverlayScreen(
    tempUnit: TemperatureUnit,
    windUnit: WindUnit,
    onSetTempUnit: (TemperatureUnit) -> Unit,
    onSetWindUnit: (WindUnit) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(onClick = onClose)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .clickable(enabled = false, onClick = {}),
            shape = RoundedCornerShape(30.dp),
            color = Color(0xFF131D2E),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Unités & Affichage",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnSkyPrimary
                    )
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fermer",
                            tint = OnSkySecondary
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Température",
                        style = MaterialTheme.typography.titleSmall,
                        color = OnSkySecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = tempUnit == TemperatureUnit.CELSIUS,
                            onClick = { onSetTempUnit(TemperatureUnit.CELSIUS) },
                            label = { Text("Celsius (°C)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AutoAccentBlueContainer,
                                selectedLabelColor = AutoAccentBlue
                            ),
                            modifier = Modifier.testTag("unit_celsius_chip")
                        )
                        FilterChip(
                            selected = tempUnit == TemperatureUnit.FAHRENHEIT,
                            onClick = { onSetTempUnit(TemperatureUnit.FAHRENHEIT) },
                            label = { Text("Fahrenheit (°F)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AutoAccentBlueContainer,
                                selectedLabelColor = AutoAccentBlue
                            ),
                            modifier = Modifier.testTag("unit_fahrenheit_chip")
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Vitesse du vent",
                        style = MaterialTheme.typography.titleSmall,
                        color = OnSkySecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = windUnit == WindUnit.KMH,
                            onClick = { onSetWindUnit(WindUnit.KMH) },
                            label = { Text("km/h") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AutoAccentBlueContainer,
                                selectedLabelColor = AutoAccentBlue
                            ),
                            modifier = Modifier.testTag("unit_kmh_chip")
                        )
                        FilterChip(
                            selected = windUnit == WindUnit.MPH,
                            onClick = { onSetWindUnit(WindUnit.MPH) },
                            label = { Text("mph") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AutoAccentBlueContainer,
                                selectedLabelColor = AutoAccentBlue
                            ),
                            modifier = Modifier.testTag("unit_mph_chip")
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.08f),
                    shape = ExpressiveShapes.CardStandard
                ) {
                    Text(
                        text = "Météo Auto v${BuildConfig.VERSION_NAME} • Material You 2027\nCompatible Android Auto : service Car App Library dédié (catégorie Météo) et cockpit intégré.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSkySecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}
