package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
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
import com.example.data.model.DisplayScale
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
import com.example.ui.theme.ExpressiveSunAmber
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OnLightPrimary
import com.example.ui.theme.OnLightSecondary
import com.example.ui.theme.OnLightTertiary
import com.example.ui.theme.OnSkyPrimary
import com.example.ui.theme.OnSkySecondary
import com.example.ui.theme.OnSkyTertiary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ScallopedCookieShape
import com.example.ui.theme.StatusOptimal
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.toPalette
import com.example.data.remote.AppReleaseInfo
import com.example.data.remote.UpdateDownloadState
import com.example.ui.viewmodel.AppUpdateUiState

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
    onClose: () -> Unit,
    isCarSideMenu: Boolean = false,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onToggleTheme: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    BackHandler(onBack = onClose)

    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val tertiaryInk = if (isDark) OnSkyTertiary else OnLightTertiary
    val accentBlue = if (isDark) AutoAccentBlue else ExpressiveBlueLight
    val accentBlueContainer = if (isDark) AutoAccentBlueContainer else ExpressiveBlueLightContainer
    val bgBrush = if (isDark) {
        Brush.verticalGradient(colors = listOf(Color(0xFF0A1426), Color(0xFF11203B), Color(0xFF070D1A)))
    } else {
        Brush.verticalGradient(colors = listOf(Color(0xFFEAF2FF), Color(0xFFF4F8FF), Color(0xFFE2ECFC)))
    }
    val surfaceRowBg = if (isDark) Color(0xFF182846) else Color(0xFFFFFFFF)
    val surfaceRowBorder = if (isDark) Color(0xFF2E4366) else Color(0xFFD3E1F5)

    val drawerContent: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isCarSideMenu) {
                        Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    } else {
                        Modifier
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp)
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = if (isCarSideMenu) 4.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("cities_back_button")
                    ) {
                        Icon(
                            imageVector = if (isCarSideMenu) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isCarSideMenu) "Fermer le menu" else "Retour",
                            tint = primaryInk
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isCarSideMenu) "Menu & Lieux" else "Lieux enregistrés",
                        style = (if (isCarSideMenu) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium).copy(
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

            if (isCarSideMenu) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Refresh quick action
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(ExpressiveShapes.CardStandard)
                            .clickable(onClick = onRefresh)
                            .testTag("car_menu_refresh_button"),
                        shape = ExpressiveShapes.CardStandard,
                        color = surfaceRowBg,
                        border = BorderStroke(1.dp, surfaceRowBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = accentBlue,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Actualiser la météo",
                                    tint = primaryInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "Actualiser",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = primaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Theme quick action
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(ExpressiveShapes.CardStandard)
                            .clickable(onClick = onToggleTheme)
                            .testTag("car_menu_theme_button"),
                        shape = ExpressiveShapes.CardStandard,
                        color = surfaceRowBg,
                        border = BorderStroke(1.dp, surfaceRowBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDark) "Passer en mode clair" else "Passer en mode sombre",
                                tint = if (isDark) ExpressiveSunAmber else ExpressiveBlueLight,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isDark) "Clair" else "Sombre",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = primaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Settings (gear / nut icon) quick action
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(ExpressiveShapes.CardStandard)
                            .clickable(onClick = onOpenSettings)
                            .testTag("car_menu_settings_button"),
                        shape = ExpressiveShapes.CardStandard,
                        color = accentBlueContainer,
                        border = BorderStroke(1.dp, accentBlue.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Ouvrir les réglages",
                                tint = accentBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Réglages",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = accentBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
                    unfocusedContainerColor = if (isDark) Color(0xFF152032) else Color.White,
                    focusedBorderColor = accentBlue,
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
                                                if (alreadySaved) (if (isDark) Color(0xFF243758) else Color(0xFFE6EEF9)) else accentBlueContainer,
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
                                                color = if (isInputDebugEnabled) accentBlueContainer else (if (isDark) Color(0xFF243758) else Color(0xFFE6EEF9)),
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

    if (isCarSideMenu) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.48f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .background(bgBrush)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                drawerContent()
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(surfaceRowBorder)
                )
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
        ) {
            drawerContent()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsOverlayScreen(
    tempUnit: TemperatureUnit,
    windUnit: WindUnit,
    themeMode: ThemeMode,
    displayScale: DisplayScale,
    githubRepo: String = "",
    appUpdateState: AppUpdateUiState = AppUpdateUiState.Idle,
    updateDownloadState: UpdateDownloadState = UpdateDownloadState.Idle,
    onSetTempUnit: (TemperatureUnit) -> Unit,
    onSetWindUnit: (WindUnit) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDisplayScale: (DisplayScale) -> Unit,
    onSetGithubRepo: (String) -> Unit = {},
    onCheckForUpdate: (String?) -> Unit = {},
    onDownloadAndInstallUpdate: (AppReleaseInfo) -> Unit = {},
    onRetryInstallApk: () -> Unit = {},
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current

    val isDark = LocalIsDarkTheme.current
    val primaryInk = if (isDark) OnSkyPrimary else OnLightPrimary
    val secondaryInk = if (isDark) OnSkySecondary else OnLightSecondary
    val accentBlue = if (isDark) AutoAccentBlue else ExpressiveBlueLight
    val accentBlueContainer = if (isDark) AutoAccentBlueContainer else ExpressiveBlueLightContainer
    val sheetBg = if (isDark) Color(0xFF0F1B30) else Color(0xFFF4F8FF)
    val sheetBorder = if (isDark) Color(0xFF2B3E5E) else Color(0xFFD0DFF2)
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = accentBlueContainer,
        selectedLabelColor = accentBlue,
        labelColor = secondaryInk,
        containerColor = if (isDark) Color(0xFF1A2944) else Color(0xFFE6EEF9)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isDark) 0.48f else 0.26f))
            .clickable(onClick = onClose)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .clickable(enabled = false, onClick = {}),
            shape = RoundedCornerShape(32.dp),
            color = sheetBg,
            border = BorderStroke(1.2.dp, sheetBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(
                                    accentBlue.copy(alpha = if (isDark) 0.22f else 0.14f),
                                    ScallopedCookieShape(lobes = 8, innerRadiusRatio = 0.86f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FormatSize,
                                contentDescription = null,
                                tint = accentBlue,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = "Taille polices & icônes (écrans voiture)",
                            style = MaterialTheme.typography.titleSmall,
                            color = secondaryInk
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DisplayScale.entries.forEach { scale ->
                            val tag = when (scale) {
                                DisplayScale.NORMAL -> "scale_normal_chip"
                                DisplayScale.LARGE -> "scale_large_chip"
                                DisplayScale.XLARGE -> "scale_xlarge_chip"
                            }
                            FilterChip(
                                selected = displayScale == scale,
                                onClick = { onSetDisplayScale(scale) },
                                label = { Text(scale.labelFr) },
                                shape = ExpressiveShapes.Pill,
                                colors = chipColors,
                                modifier = Modifier.testTag(tag)
                            )
                        }
                    }
                    Text(
                        text = "Aperçu : 19° • Ensoleillé (×${String.format("%.2f", displayScale.fontFactor)})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = accentBlue
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Thème",
                        style = MaterialTheme.typography.titleSmall,
                        color = secondaryInk
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = themeMode == ThemeMode.DARK,
                            onClick = { onSetThemeMode(ThemeMode.DARK) },
                            label = { Text("Sombre") },
                            shape = ExpressiveShapes.Pill,
                            colors = chipColors,
                            modifier = Modifier.testTag("theme_dark_chip")
                        )
                        FilterChip(
                            selected = themeMode == ThemeMode.LIGHT,
                            onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                            label = { Text("Clair") },
                            shape = ExpressiveShapes.Pill,
                            colors = chipColors,
                            modifier = Modifier.testTag("theme_light_chip")
                        )
                        FilterChip(
                            selected = themeMode == ThemeMode.SYSTEM,
                            onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                            label = { Text("Système") },
                            shape = ExpressiveShapes.Pill,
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
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = tempUnit == TemperatureUnit.CELSIUS,
                            onClick = { onSetTempUnit(TemperatureUnit.CELSIUS) },
                            label = { Text("Celsius (°C)") },
                            shape = ExpressiveShapes.Pill,
                            colors = chipColors,
                            modifier = Modifier.testTag("unit_celsius_chip")
                        )
                        FilterChip(
                            selected = tempUnit == TemperatureUnit.FAHRENHEIT,
                            onClick = { onSetTempUnit(TemperatureUnit.FAHRENHEIT) },
                            label = { Text("Fahrenheit (°F)") },
                            shape = ExpressiveShapes.Pill,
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
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = windUnit == WindUnit.KMH,
                            onClick = { onSetWindUnit(WindUnit.KMH) },
                            label = { Text("km/h") },
                            shape = ExpressiveShapes.Pill,
                            colors = chipColors,
                            modifier = Modifier.testTag("unit_kmh_chip")
                        )
                        FilterChip(
                            selected = windUnit == WindUnit.MPH,
                            onClick = { onSetWindUnit(WindUnit.MPH) },
                            label = { Text("mph") },
                            shape = ExpressiveShapes.Pill,
                            colors = chipColors,
                            modifier = Modifier.testTag("unit_mph_chip")
                        )
                    }
                }

                Surface(
                    color = if (isDark) Color(0xFF172640) else Color(0xFFE8F0FC),
                    border = BorderStroke(1.dp, sheetBorder),
                    shape = ExpressiveShapes.CardStandard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = accentBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Mises à jour de l'application",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = primaryInk
                                )
                                Text(
                                    text = "Version installée : v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = secondaryInk
                                )
                            }
                        }

                        Button(
                            onClick = { onCheckForUpdate(null) },
                            enabled = appUpdateState !is AppUpdateUiState.Checking,
                            shape = ExpressiveShapes.Pill,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentBlue,
                                contentColor = if (isDark) Color(0xFF062552) else Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("check_update_button")
                        ) {
                            if (appUpdateState is AppUpdateUiState.Checking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = if (isDark) Color(0xFF062552) else Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Vérification…")
                            } else {
                                Text("Vérifier les mises à jour")
                            }
                        }

                        when (appUpdateState) {
                            is AppUpdateUiState.UpToDate -> {
                                Text(
                                    text = "À jour (${appUpdateState.latestTag}).",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isDark) StatusOptimal else Color(0xFF0B6E43)
                                )
                            }
                            is AppUpdateUiState.Available -> {
                                val release = appUpdateState.release
                                Surface(
                                    color = if (isDark) Color(0xFF10243E) else Color.White,
                                    border = BorderStroke(1.dp, accentBlue),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Nouvelle version disponible : ${release.tagName}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = accentBlue
                                        )
                                        if (release.releaseNotes.isNotBlank()) {
                                            Text(
                                                text = release.releaseNotes,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = secondaryInk,
                                                maxLines = 4,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        when (updateDownloadState) {
                                            is UpdateDownloadState.Downloading -> {
                                                val mbDone = updateDownloadState.downloadedBytes / (1024f * 1024f)
                                                val mbTotal = updateDownloadState.totalBytes / (1024f * 1024f)
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    if (updateDownloadState.totalBytes > 0L) {
                                                        LinearProgressIndicator(
                                                            progress = { updateDownloadState.progressPercent / 100f },
                                                            modifier = Modifier.fillMaxWidth(),
                                                            color = accentBlue
                                                        )
                                                        Text(
                                                            text = "Téléchargement : ${updateDownloadState.progressPercent}% (${String.format("%.1f", mbDone)} / ${String.format("%.1f", mbTotal)} Mo)",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = secondaryInk
                                                        )
                                                    } else {
                                                        LinearProgressIndicator(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            color = accentBlue
                                                        )
                                                        Text(
                                                            text = "Téléchargement en cours… (${String.format("%.1f", mbDone)} Mo)",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = secondaryInk
                                                        )
                                                    }
                                                }
                                            }
                                            is UpdateDownloadState.ReadyToInstall -> {
                                                Button(
                                                    onClick = onRetryInstallApk,
                                                    shape = ExpressiveShapes.Pill,
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (isDark) StatusOptimal else Color(0xFF0B6E43),
                                                        contentColor = if (isDark) Color(0xFF042616) else Color.White
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("install_apk_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.InstallMobile,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text("Installer ${updateDownloadState.tagName} maintenant")
                                                }
                                            }
                                            is UpdateDownloadState.Error -> {
                                                Text(
                                                    text = updateDownloadState.message,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (isDark) StatusWarning else Color(0xFFB3261E)
                                                )
                                                Button(
                                                    onClick = { onDownloadAndInstallUpdate(release) },
                                                    shape = ExpressiveShapes.Pill,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("download_update_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Download,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text("Réessayer le téléchargement")
                                                }
                                            }
                                            UpdateDownloadState.Idle -> {
                                                if (release.apkDownloadUrl != null) {
                                                    Button(
                                                        onClick = { onDownloadAndInstallUpdate(release) },
                                                        shape = ExpressiveShapes.Pill,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("download_update_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Download,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(Modifier.width(8.dp))
                                                        Text("Télécharger & installer ${release.tagName}")
                                                    }
                                                } else {
                                                    Button(
                                                        onClick = {
                                                            val target = release.preferredOpenUrl
                                                            if (target.isNotBlank()) {
                                                                runCatching {
                                                                    context.startActivity(
                                                                        Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
                                                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                                        }
                                                                    )
                                                                }
                                                            }
                                                        },
                                                        shape = ExpressiveShapes.Pill,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("download_update_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.OpenInBrowser,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(Modifier.width(8.dp))
                                                        Text("Ouvrir la release ${release.tagName}")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            is AppUpdateUiState.Error -> {
                                Text(
                                    text = appUpdateState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isDark) StatusWarning else Color(0xFFB3261E)
                                )
                            }
                            else -> {
                                Text(
                                    text = "Mises à jour directes depuis GitHub (you553ph553/CarWeather) — installation sans désinstaller.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = secondaryInk
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
