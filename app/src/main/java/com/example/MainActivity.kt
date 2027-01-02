package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.remote.UpdateNotificationHelper
import com.example.input.VehicleInputNormalizer
import com.example.input.VehicleMediaSessionManager
import com.example.ui.MeteoAutoRootContent
import com.example.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {

    private val weatherViewModel: WeatherViewModel by viewModels()
    private lateinit var mediaSessionManager: VehicleMediaSessionManager

    private var nextEventId = 1L
    private var isAutoCockpitVisible = false
    private var showExitAutoButton = true
    private var currentIsDarkTheme = true
    private var keepImmersiveFullscreen = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureDisplayCutoutMode()
        applySystemBarsVisibility(keepImmersiveFullscreen)

        mediaSessionManager = VehicleMediaSessionManager(this) { command, debugEvent ->
            weatherViewModel.logInputEvent(debugEvent)
            weatherViewModel.handleVehicleCommand(
                command = command,
                showExitButton = showExitAutoButton,
                isAutoVisible = isAutoCockpitVisible,
                isCurrentlyDark = currentIsDarkTheme
            )
        }
        mediaSessionManager.start("Météo Auto", "En direct")
        handleUpdateIntent(intent)

        setContent {
            val uiState by weatherViewModel.uiState.collectAsStateWithLifecycle()

            SideEffect {
                keepImmersiveFullscreen = uiState.isImmersiveFullscreen
            }

            LaunchedEffect(uiState.isImmersiveFullscreen) {
                applySystemBarsVisibility(uiState.isImmersiveFullscreen)
            }

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { /* Gracefully continues even if notifications are denied */ }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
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
                val isLandscapeHeadUnit = maxWidth >= 600.dp
                isAutoCockpitVisible = isLandscapeHeadUnit || uiState.isAutoCockpitMode
                showExitAutoButton = !isLandscapeHeadUnit

                MeteoAutoRootContent(
                    weatherViewModel = weatherViewModel,
                    forceLandscapeFullScreen = false,
                    onRequestLocationPermission = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    onThemeChanged = { isDark ->
                        currentIsDarkTheme = isDark
                    },
                    onSelectedCityChanged = { cityName, conditionLabel ->
                        mediaSessionManager.updateMetadata(cityName, conditionLabel)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleUpdateIntent(intent)
    }

    private fun handleUpdateIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(UpdateNotificationHelper.EXTRA_OPEN_UPDATE_MODAL, false) == true) {
            val autoInstall = intent.getBooleanExtra(UpdateNotificationHelper.EXTRA_AUTO_INSTALL_UPDATE, false)
            intent.removeExtra(UpdateNotificationHelper.EXTRA_OPEN_UPDATE_MODAL)
            intent.removeExtra(UpdateNotificationHelper.EXTRA_AUTO_INSTALL_UPDATE)
            weatherViewModel.handleUpdateNotificationIntent(autoInstall = autoInstall)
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
                    isAutoVisible = isAutoCockpitVisible,
                    isCurrentlyDark = currentIsDarkTheme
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
                    isAutoVisible = isAutoCockpitVisible,
                    isCurrentlyDark = currentIsDarkTheme
                )
            ) {
                return true
            }
        }
        return super.dispatchGenericMotionEvent(event)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && keepImmersiveFullscreen) {
            applySystemBarsVisibility(immersive = true)
        }
    }

    private fun configureDisplayCutoutMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }
    }

    private fun applySystemBarsVisibility(immersive: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (immersive) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onDestroy() {
        mediaSessionManager.release()
        super.onDestroy()
    }
}
