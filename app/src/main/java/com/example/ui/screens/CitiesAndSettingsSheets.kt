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
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.data.model.ThemeMode
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WindUnit
import com.example.data.repository.WeatherFormatters
import com.example.ui.components.PixelWeatherIcon
import com.example.ui.theme.AutoAccentBlue
import com.example.ui.theme.AutoAccentBlueContainer
import com.example.ui.theme.AutoCockpitBg
import com.example.ui.theme.AutoSurfaceCard
import com.example.ui.theme.ExpressiveBlueLight
import com.example.ui.theme.ExpressiveBlueLightContainer
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OnLightPrimary
import com.example.ui.theme.OnLightSecondary
import com.example.ui.theme.OnLightTertiary
import com.example.ui.theme.OnSkyPrimary
import com.example.ui.theme.OnSkySecondary
import com.example.ui.theme.OnSkyTertiary
import com.example.ui.theme.OutfitFontFamily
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
    isInputDebugEnabled: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectCity: (SavedCity) -> Unit,
    onAddCity: (SavedCity) -> Unit,
    onRemoveCity: (String) -> Unit,
    onUseGps: () -> Unit,
    onToggleInputDebug: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val tertiaryInk = if (isDark) OnSkyTertiary else OnLightTertiary
    val accentBlue = if (isDark) AutoAccentBlue else ExpressiveBlueLight
    val accentBlueContainer = if (isDark) AutoAccentBlueContainer else ExpressiveBlueLightContainer
    val bgBrush = if (isDark) {
        Brush.verticalGradient(colors = listOf(Color(0xFF0C1524), Color(0xFF132033), AutoCockpitBg))
    } else {
        Brush.verticalGradient(colors = listOf(Color(0xFFEAF2FC), Color(0xFFF3F7FD), Color(0xFFE3ECF9)))
    }
    val surfaceRowBg = if (isDark) AutoSurfaceCard else Color.White
    val surfaceRowBorder = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0x26122A4A)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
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
                            tint = primaryInk
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Lieux enregistrés",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = primaryInk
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
                            color = accentBlue,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Utiliser ma position actuelle",
                            tint = accentBlue
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text(text = "Rechercher une ville...", color = tertiaryInk) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = secondaryInk
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Effacer",
                                tint = secondaryInk
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = if (isDark) Color(0xFF1A263A) else Color.White,
                    unfocusedContainerColor = if (isDark) Color(0xFF152032) else Color(0xF0FFFFFF),
                    focusedBorderColor = accentBlue.copy(alpha = 0.7f),
                    unfocusedBorderColor = surfaceRowBorder,
                    focusedTextColor = primaryInk,
                    unfocusedTextColor = primaryInk,
                    cursorColor = accentBlue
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
                        CircularProgressIndicator(color = accentBlue)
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
                            color = secondaryInk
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
                                color = surfaceRowBg,
                                border = BorderStroke(1.dp, surfaceRowBorder)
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
                                            color = primaryInk
                                        )
                                        Text(
                                            text = listOfNotNull(
                                                city.region.takeIf { it.isNotBlank() },
                                                city.country.takeIf { it.isNotBlank() }
                                            ).joinToString(", "),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = secondaryInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                if (alreadySaved) primaryInk.copy(alpha = 0.12f) else accentBlueContainer,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (alreadySaved) Icons.Rounded.Check else Icons.Rounded.Add,
                                            contentDescription = if (alreadySaved) "Ajoutée" else "Ajouter",
                                            tint = if (alreadySaved) primaryInk else accentBlue,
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
                        val palette = (snap?.condition?.skyMood ?: SkyMood.NIGHT_CLEAR).toPalette(isDark = true)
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
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.22f)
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
                                                modifier = Modifier.size(44.dp)
                                            )
                                            Text(
                                                text = WeatherFormatters.formatTemp(snap.currentTempC, tempUnit),
                                                style = MaterialTheme.typography.displaySmall.copy(
                                                    fontFamily = OutfitFontFamily,
                                                    fontWeight = FontWeight.Normal,
                                                    fontSize = 40.sp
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

                    // Discrete Debug switch tucked inside the Villes menu
                    item(key = "debug_entries_row") {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(ExpressiveShapes.CardStandard)
                                .clickable(onClick = onToggleInputDebug)
                                .testTag("cities_debug_row"),
                            shape = ExpressiveShapes.CardStandard,
                            color = surfaceRowBg,
                            border = BorderStroke(1.dp, surfaceRowBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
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
                                                color = if (isInputDebugEnabled) accentBlueContainer else primaryInk.copy(alpha = 0.08f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.BugReport,
                                            contentDescription = null,
                                            tint = if (isInputDebugEnabled) accentBlue else secondaryInk,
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
                                            text = "Affiche à l'écran les événements molette, DPAD et volant.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = secondaryInk
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Switch(
                                    checked = isInputDebugEnabled,
                                    onCheckedChange = { onToggleInputDebug() },
                                    modifier = Modifier.testTag("cities_debug_switch")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsOverlayScreen(
    tempUnit: TemperatureUnit,
    windUnit: WindUnit,
    themeMode: ThemeMode,
    onSetTempUnit: (TemperatureUnit) -> Unit,
    onSetWindUnit: (WindUnit) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val accentBlue = if (isDark) AutoAccentBlue else ExpressiveBlueLight
    val accentBlueContainer = if (isDark) AutoAccentBlueContainer else ExpressiveBlueLightContainer
    val sheetBg = if (isDark) Color(0xFF131D2E) else Color(0xFFF7FAFF)
    val sheetBorder = if (isDark) Color.White.copy(alpha = 0.16f) else Color(0x26122A4A)
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = accentBlueContainer,
        selectedLabelColor = accentBlue,
        labelColor = secondaryInk
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isDark) 0.65f else 0.42f))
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
            color = sheetBg,
            border = BorderStroke(1.dp, sheetBorder)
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
                        color = primaryInk
                    )
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fermer",
                            tint = secondaryInk
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Thème",
                        style = MaterialTheme.typography.titleSmall,
                        color = secondaryInk
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = themeMode == ThemeMode.DARK,
                            onClick = { onSetThemeMode(ThemeMode.DARK) },
                            label = { Text("Sombre") },
                            colors = chipColors,
                            modifier = Modifier.testTag("theme_dark_chip")
                        )
                        FilterChip(
                            selected = themeMode == ThemeMode.LIGHT,
                            onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                            label = { Text("Clair") },
                            colors = chipColors,
                            modifier = Modifier.testTag("theme_light_chip")
                        )
                        FilterChip(
                            selected = themeMode == ThemeMode.SYSTEM,
                            onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                            label = { Text("Système") },
                            colors = chipColors,
                            modifier = Modifier.testTag("theme_system_chip")
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Température",
                        style = MaterialTheme.typography.titleSmall,
                        color = secondaryInk
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = tempUnit == TemperatureUnit.CELSIUS,
                            onClick = { onSetTempUnit(TemperatureUnit.CELSIUS) },
                            label = { Text("Celsius (°C)") },
                            colors = chipColors,
                            modifier = Modifier.testTag("unit_celsius_chip")
                        )
                        FilterChip(
                            selected = tempUnit == TemperatureUnit.FAHRENHEIT,
                            onClick = { onSetTempUnit(TemperatureUnit.FAHRENHEIT) },
                            label = { Text("Fahrenheit (°F)") },
                            colors = chipColors,
                            modifier = Modifier.testTag("unit_fahrenheit_chip")
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Vitesse du vent",
                        style = MaterialTheme.typography.titleSmall,
                        color = secondaryInk
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = windUnit == WindUnit.KMH,
                            onClick = { onSetWindUnit(WindUnit.KMH) },
                            label = { Text("km/h") },
                            colors = chipColors,
                            modifier = Modifier.testTag("unit_kmh_chip")
                        )
                        FilterChip(
                            selected = windUnit == WindUnit.MPH,
                            onClick = { onSetWindUnit(WindUnit.MPH) },
                            label = { Text("mph") },
                            colors = chipColors,
                            modifier = Modifier.testTag("unit_mph_chip")
                        )
                    }
                }

                Surface(
                    color = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF1A3152).copy(alpha = 0.06f),
                    shape = ExpressiveShapes.CardStandard
                ) {
                    Text(
                        text = "Météo Auto v${BuildConfig.VERSION_NAME} • Navigation molette rotative, DPAD, volant & Car App Library. Option debug disponible dans le menu Villes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryInk,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}
