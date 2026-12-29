package com.example

import android.Manifest
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.input.VehicleInputNormalizer
import com.example.input.VehicleMediaSessionManager
import com.example.ui.screens.AutoCockpitScreen
import com.example.ui.screens.CitiesManagerScreen
import com.example.ui.screens.PixelWeatherMobileScreen
import com.example.ui.screens.SettingsOverlayScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ActiveModal
import com.example.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {

    private val weatherViewModel: WeatherViewModel by viewModels()
    private lateinit var mediaSessionManager: VehicleMediaSessionManager

    private var nextEventId = 1L
    private var isAutoCockpitVisible = false
    private var showExitAutoButton = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        mediaSessionManager = VehicleMediaSessionManager(this) { command, debugEvent ->
            weatherViewModel.logInputEvent(debugEvent)
            weatherViewModel.handleVehicleCommand(
                command = command,
                showExitButton = showExitAutoButton,
                isAutoVisible = isAutoCockpitVisible
            )
        }
        mediaSessionManager.start("Météo Auto", "En direct")

        setContent {
            MyApplicationTheme {
                val uiState by weatherViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(uiState.selectedCity.name, uiState.selectedSnapshot?.condition?.labelFr) {
                    mediaSessionManager.updateMetadata(
                        uiState.selectedCity.name,
                        uiState.selectedSnapshot?.condition?.labelFr ?: "En direct"
                    )
                }

                val locationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { grants ->
                    val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                    if (granted) {
                        weatherViewModel.fetchCurrentGpsLocation()
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isAutoHeadUnitFormFactor = maxWidth >= 680.dp
                    val showAutoCockpit = isAutoHeadUnitFormFactor || uiState.isAutoCockpitMode

                    isAutoCockpitVisible = showAutoCockpit
                    showExitAutoButton = !isAutoHeadUnitFormFactor

                    Box(modifier = Modifier.fillMaxSize()) {
                        if (showAutoCockpit) {
                            AutoCockpitScreen(
                                uiState = uiState,
                                onSelectTab = weatherViewModel::setAutoTab,
                                onSelectCity = weatherViewModel::selectCity,
                                onRefresh = weatherViewModel::refreshSelectedCity,
                                onToggleDebug = weatherViewModel::toggleInputDebug,
                                onFocusZoneClick = weatherViewModel::setFocusState,
                                onExitAutoMode = weatherViewModel::toggleAutoCockpitMode,
                                showExitButton = !isAutoHeadUnitFormFactor
                            )
                        } else {
                            PixelWeatherMobileScreen(
                                uiState = uiState,
                                onOpenModal = weatherViewModel::openModal,
                                onRefresh = weatherViewModel::refreshSelectedCity,
                                onEnterAutoMode = weatherViewModel::toggleAutoCockpitMode,
                                onStatusConsumed = weatherViewModel::consumeStatusMessage
                            )
                        }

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
                                onSearchQueryChange = weatherViewModel::onSearchQueryChanged,
                                onSelectCity = weatherViewModel::selectCity,
                                onAddCity = weatherViewModel::addCity,
                                onRemoveCity = weatherViewModel::removeCity,
                                onUseGps = {
                                    if (weatherViewModel.hasLocationPermission()) {
                                        weatherViewModel.fetchCurrentGpsLocation()
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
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
                                isInputDebugEnabled = uiState.isInputDebugEnabled,
                                onSetTempUnit = weatherViewModel::setTempUnit,
                                onSetWindUnit = weatherViewModel::setWindUnit,
                                onToggleInputDebug = weatherViewModel::toggleInputDebug,
                                onClose = weatherViewModel::closeModal
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Intercepts ALL hardware keys (D-pad, ENTER/DPAD_CENTER, BACK, NAVIGATE_PREV/NEXT, media keys)
     * before child Compose nodes consume or drop them.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val (command, debugEvent) = VehicleInputNormalizer.fromKeyEvent(nextEventId++, event)
        if (event.action == KeyEvent.ACTION_DOWN) {
            weatherViewModel.logInputEvent(debugEvent)
            if (command != null && weatherViewModel.handleVehicleCommand(
                    command = command,
                    showExitButton = showExitAutoButton,
                    isAutoVisible = isAutoCockpitVisible
                )
            ) {
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    /**
     * Intercepts rotary jog dial events (Skoda Octavia Swing 3 & universal Android Auto encoders)
     * delivered as MotionEvent.ACTION_SCROLL with SOURCE_ROTARY_ENCODER / AXIS_SCROLL / AXIS_VSCROLL.
     */
    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        val (command, debugEvent) = VehicleInputNormalizer.fromMotionEvent(nextEventId++, event)
        if (event.actionMasked == MotionEvent.ACTION_SCROLL) {
            weatherViewModel.logInputEvent(debugEvent)
            if (command != null && weatherViewModel.handleVehicleCommand(
                    command = command,
                    showExitButton = showExitAutoButton,
                    isAutoVisible = isAutoCockpitVisible
                )
            ) {
                return true
            }
        }
        return super.dispatchGenericMotionEvent(event)
    }

    override fun onDestroy() {
        mediaSessionManager.release()
        super.onDestroy()
    }
}
