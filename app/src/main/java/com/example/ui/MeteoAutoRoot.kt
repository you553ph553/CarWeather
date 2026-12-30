package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ThemeMode
import com.example.ui.screens.CitiesManagerScreen
import com.example.ui.screens.PixelWeatherMobileScreen
import com.example.ui.screens.SettingsOverlayScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ActiveModal
import com.example.ui.viewmodel.WeatherViewModel

/**
 * Shared root Compose UI reused identically on both the phone ([com.example.MainActivity])
 * and Android Auto's full-screen landscape [android.app.Presentation] Surface.
 */
@Composable
fun MeteoAutoRootContent(
    weatherViewModel: WeatherViewModel,
    forceLandscapeFullScreen: Boolean = false,
    onRequestLocationPermission: () -> Unit = {},
    onThemeChanged: (Boolean) -> Unit = {},
    onSelectedCityChanged: (cityName: String, conditionLabel: String) -> Unit = { _, _ -> }
) {
    val uiState by weatherViewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (uiState.preferences.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }

    LaunchedEffect(isDarkTheme) {
        onThemeChanged(isDarkTheme)
    }

    LaunchedEffect(uiState.selectedCity.name, uiState.selectedSnapshot?.condition?.labelFr) {
        onSelectedCityChanged(
            uiState.selectedCity.name,
            uiState.selectedSnapshot?.condition?.labelFr ?: "En direct"
        )
    }

    MyApplicationTheme(
        isDarkTheme = isDarkTheme,
        displayScale = uiState.preferences.displayScale
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isLandscapeHeadUnit = forceLandscapeFullScreen || maxWidth >= 600.dp
            val isLandscapeActive = isLandscapeHeadUnit || uiState.isAutoCockpitMode

            Box(modifier = Modifier.fillMaxSize()) {
                PixelWeatherMobileScreen(
                    uiState = uiState,
                    onOpenModal = weatherViewModel::openModal,
                    onRefresh = weatherViewModel::refreshSelectedCity,
                    onToggleTheme = { weatherViewModel.toggleThemeMode(isDarkTheme) },
                    onEnterAutoMode = weatherViewModel::toggleAutoCockpitMode,
                    onStatusConsumed = weatherViewModel::consumeStatusMessage,
                    isLandscapeForced = forceLandscapeFullScreen || uiState.isAutoCockpitMode,
                    showModeToggleButton = !isLandscapeHeadUnit,
                    isInputFocusActive = isLandscapeActive,
                    onFocusClick = weatherViewModel::setFocusState
                )

                AnimatedVisibility(
                    visible = uiState.activeModal == ActiveModal.CITIES,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    CitiesManagerScreen(
                        savedCities = uiState.preferences.savedCities,
                        selectedCityId = uiState.preferences.selectedCityId,
                        snapshots = uiState.snapshots,
                        tempUnit = uiState.preferences.tempUnit,
                        searchQuery = uiState.searchQuery,
                        searchResults = uiState.searchResults,
                        isSearching = uiState.isSearching,
                        isLocatingGps = uiState.isLocatingGps,
                        isInputDebugEnabled = uiState.isInputDebugEnabled,
                        onSearchQueryChange = weatherViewModel::onSearchQueryChanged,
                        onSelectCity = weatherViewModel::selectCity,
                        onAddCity = weatherViewModel::addCity,
                        onRemoveCity = weatherViewModel::removeCity,
                        onUseGps = {
                            if (weatherViewModel.hasLocationPermission()) {
                                weatherViewModel.fetchCurrentGpsLocation()
                            } else {
                                onRequestLocationPermission()
                            }
                        },
                        onToggleInputDebug = weatherViewModel::toggleInputDebug,
                        onClose = weatherViewModel::closeModal
                    )
                }

                AnimatedVisibility(
                    visible = uiState.activeModal == ActiveModal.SETTINGS,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    SettingsOverlayScreen(
                        tempUnit = uiState.preferences.tempUnit,
                        windUnit = uiState.preferences.windUnit,
                        themeMode = uiState.preferences.themeMode,
                        displayScale = uiState.preferences.displayScale,
                        onSetTempUnit = weatherViewModel::setTempUnit,
                        onSetWindUnit = weatherViewModel::setWindUnit,
                        onSetThemeMode = weatherViewModel::setThemeMode,
                        onSetDisplayScale = weatherViewModel::setDisplayScale,
                        onClose = weatherViewModel::closeModal
                    )
                }
            }
        }
    }
}
