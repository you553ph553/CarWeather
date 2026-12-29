package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AutoCockpitScreen
import com.example.ui.screens.CitiesManagerScreen
import com.example.ui.screens.PixelWeatherMobileScreen
import com.example.ui.screens.RadarFullScreen
import com.example.ui.screens.SettingsOverlayScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ActiveModal
import com.example.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val vm: WeatherViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()

                val locationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { grants ->
                    val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                    if (granted) {
                        vm.fetchCurrentGpsLocation()
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isAutoHeadUnitFormFactor = maxWidth >= 680.dp
                    val showAutoCockpit = isAutoHeadUnitFormFactor || uiState.isAutoCockpitMode

                    Box(modifier = Modifier.fillMaxSize()) {
                        if (showAutoCockpit) {
                            AutoCockpitScreen(
                                uiState = uiState,
                                onSelectTab = vm::setAutoTab,
                                onSelectCity = vm::selectCity,
                                onRefresh = vm::refreshSelectedCity,
                                onExitAutoMode = vm::toggleAutoCockpitMode,
                                showExitButton = !isAutoHeadUnitFormFactor
                            )
                        } else {
                            PixelWeatherMobileScreen(
                                uiState = uiState,
                                onOpenModal = vm::openModal,
                                onRefresh = vm::refreshSelectedCity,
                                onEnterAutoMode = vm::toggleAutoCockpitMode,
                                onStatusConsumed = vm::consumeStatusMessage
                            )
                        }

                        // Cities Overlay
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
                                onSearchQueryChange = vm::onSearchQueryChanged,
                                onSelectCity = vm::selectCity,
                                onAddCity = vm::addCity,
                                onRemoveCity = vm::removeCity,
                                onUseGps = {
                                    if (vm.hasLocationPermission()) {
                                        vm.fetchCurrentGpsLocation()
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                onClose = vm::closeModal
                            )
                        }

                        // Radar Overlay
                        val activeSnapshot = uiState.selectedSnapshot
                        AnimatedVisibility(
                            visible = uiState.activeModal == ActiveModal.RADAR && activeSnapshot != null,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            if (activeSnapshot != null) {
                                RadarFullScreen(
                                    snapshot = activeSnapshot,
                                    onClose = vm::closeModal
                                )
                            }
                        }

                        // Settings Overlay
                        AnimatedVisibility(
                            visible = uiState.activeModal == ActiveModal.SETTINGS,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            SettingsOverlayScreen(
                                tempUnit = uiState.preferences.tempUnit,
                                windUnit = uiState.preferences.windUnit,
                                onSetTempUnit = vm::setTempUnit,
                                onSetWindUnit = vm::setWindUnit,
                                onClose = vm::closeModal
                            )
                        }
                    }
                }
            }
        }
    }
}
