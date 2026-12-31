package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ThemeMode
import com.example.ui.screens.CitiesManagerScreen
import com.example.ui.screens.DeveloperContactScreen
import com.example.ui.screens.PixelWeatherMobileScreen
import com.example.ui.screens.SettingsOverlayScreen
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.ExpressiveBlue
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ActiveModal
import com.example.ui.viewmodel.AppUpdateUiState
import com.example.ui.viewmodel.WeatherViewModel

/**
 * Pixel insets reported by Android Auto's [androidx.car.app.SurfaceCallback.onVisibleAreaChanged]
 * so content adapts cleanly to Coolwalk Split View panes while the sky background stays full-bleed.
 */
data class CarSurfaceInsets(
    val leftPx: Int = 0,
    val topPx: Int = 0,
    val rightPx: Int = 0,
    val bottomPx: Int = 0
) {
    val hasInsets: Boolean
        get() = leftPx > 0 || topPx > 0 || rightPx > 0 || bottomPx > 0

    companion object {
        fun fromVisibleRect(
            surfaceWidth: Int,
            surfaceHeight: Int,
            visibleLeft: Int,
            visibleTop: Int,
            visibleRight: Int,
            visibleBottom: Int
        ): CarSurfaceInsets {
            if (surfaceWidth <= 0 || surfaceHeight <= 0) return CarSurfaceInsets()
            val clampedLeft = visibleLeft.coerceIn(0, surfaceWidth)
            val clampedTop = visibleTop.coerceIn(0, surfaceHeight)
            val clampedRight = visibleRight.coerceIn(clampedLeft, surfaceWidth)
            val clampedBottom = visibleBottom.coerceIn(clampedTop, surfaceHeight)
            return CarSurfaceInsets(
                leftPx = clampedLeft,
                topPx = clampedTop,
                rightPx = (surfaceWidth - clampedRight).coerceAtLeast(0),
                bottomPx = (surfaceHeight - clampedBottom).coerceAtLeast(0)
            )
        }

        /**
         * On Android Auto [androidx.car.app.navigation.model.NavigationTemplate], `visibleArea.top`
         * reserves the tall auto-hiding top ActionStrip band even when empty/hidden, leaving a huge
         * wasted sky gap on short car displays (e.g., Skoda Swing 3). Drop `topPx` while preserving
         * genuine Coolwalk side/bottom split-view margins.
         */
        fun fromCarVisibleRect(
            surfaceWidth: Int,
            surfaceHeight: Int,
            visibleLeft: Int,
            visibleTop: Int,
            visibleRight: Int,
            visibleBottom: Int
        ): CarSurfaceInsets {
            return fromVisibleRect(
                surfaceWidth = surfaceWidth,
                surfaceHeight = surfaceHeight,
                visibleLeft = visibleLeft,
                visibleTop = visibleTop,
                visibleRight = visibleRight,
                visibleBottom = visibleBottom
            ).copy(topPx = 0)
        }
    }
}

/**
 * Shared root Compose UI reused identically on both the phone ([com.example.MainActivity])
 * and Android Auto's [android.app.Presentation] Surface (full screen & Coolwalk Split View).
 */
@Composable
fun MeteoAutoRootContent(
    weatherViewModel: WeatherViewModel,
    forceLandscapeFullScreen: Boolean = false,
    isCarSplitViewHost: Boolean = false,
    carSurfaceInsets: CarSurfaceInsets = CarSurfaceInsets(),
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
        val density = LocalDensity.current
        val safeContentPadding = with(density) {
            PaddingValues(
                start = carSurfaceInsets.leftPx.toDp(),
                top = carSurfaceInsets.topPx.toDp(),
                end = carSurfaceInsets.rightPx.toDp(),
                bottom = carSurfaceInsets.bottomPx.toDp()
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isLandscapeHeadUnit = isCarSplitViewHost || forceLandscapeFullScreen || maxWidth >= 600.dp
            val isLandscapeActive = isLandscapeHeadUnit || uiState.isAutoCockpitMode

            Box(modifier = Modifier.fillMaxSize()) {
                PixelWeatherMobileScreen(
                    uiState = uiState,
                    onOpenModal = weatherViewModel::openModal,
                    onRefresh = weatherViewModel::refreshSelectedCity,
                    onToggleTheme = { weatherViewModel.toggleThemeMode(isDarkTheme) },
                    onEnterAutoMode = weatherViewModel::toggleAutoCockpitMode,
                    onStatusConsumed = weatherViewModel::consumeStatusMessage,
                    isLandscapeForced = uiState.isAutoCockpitMode,
                    showModeToggleButton = !isLandscapeHeadUnit,
                    isInputFocusActive = isLandscapeActive,
                    isCarHost = isCarSplitViewHost,
                    safeContentPadding = safeContentPadding,
                    onFocusClick = weatherViewModel::setFocusState
                )

                AnimatedVisibility(
                    visible = uiState.activeModal == ActiveModal.CITIES,
                    enter = if (isCarSplitViewHost) fadeIn() + slideInHorizontally { -it / 2 } else fadeIn(),
                    exit = if (isCarSplitViewHost) fadeOut() + slideOutHorizontally { -it / 2 } else fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (carSurfaceInsets.hasInsets) Modifier.padding(safeContentPadding)
                                else Modifier
                            )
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
                            onClose = weatherViewModel::closeModal,
                            isCarSideMenu = isCarSplitViewHost,
                            isRefreshing = uiState.isRefreshing,
                            onRefresh = weatherViewModel::refreshSelectedCity,
                            onToggleTheme = { weatherViewModel.toggleThemeMode(isDarkTheme) },
                            onOpenSettings = { weatherViewModel.openModal(ActiveModal.SETTINGS) }
                        )
                    }
                }

                AnimatedVisibility(
                    visible = uiState.activeModal == ActiveModal.SETTINGS,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (carSurfaceInsets.hasInsets) Modifier.padding(safeContentPadding)
                                else Modifier
                            )
                    ) {
                        SettingsOverlayScreen(
                            tempUnit = uiState.preferences.tempUnit,
                            windUnit = uiState.preferences.windUnit,
                            themeMode = uiState.preferences.themeMode,
                            displayScale = uiState.preferences.displayScale,
                            githubRepo = uiState.preferences.githubRepo,
                            appUpdateState = uiState.appUpdateState,
                            updateDownloadState = uiState.updateDownloadState,
                            onSetTempUnit = weatherViewModel::setTempUnit,
                            onSetWindUnit = weatherViewModel::setWindUnit,
                            onSetThemeMode = weatherViewModel::setThemeMode,
                            onSetDisplayScale = weatherViewModel::setDisplayScale,
                            onSetGithubRepo = weatherViewModel::setGithubRepo,
                            onCheckForUpdate = { repo -> weatherViewModel.checkForAppUpdate(repo, isAutoCheck = false) },
                            onDownloadAndInstallUpdate = weatherViewModel::downloadAndInstallUpdate,
                            onRetryInstallApk = weatherViewModel::retryInstallDownloadedApk,
                            onOpenContact = { weatherViewModel.openModal(ActiveModal.CONTACT) },
                            isCarHost = isCarSplitViewHost,
                            onClose = weatherViewModel::closeModal
                        )
                    }
                }

                AnimatedVisibility(
                    visible = uiState.activeModal == ActiveModal.CONTACT,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (carSurfaceInsets.hasInsets) Modifier.padding(safeContentPadding)
                                else Modifier
                            )
                    ) {
                        DeveloperContactScreen(
                            isCarHost = isCarSplitViewHost,
                            onClose = weatherViewModel::closeModal
                        )
                    }
                }

                // Discreet clickable banner shown whenever a newer GitHub Release is detected
                val availableUpdate = uiState.appUpdateState as? AppUpdateUiState.Available
                AnimatedVisibility(
                    visible = availableUpdate != null && uiState.activeModal == ActiveModal.NONE,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .then(
                            if (carSurfaceInsets.hasInsets) Modifier.padding(safeContentPadding)
                            else Modifier.navigationBarsPadding()
                        )
                        .padding(bottom = 18.dp, start = 16.dp, end = 16.dp)
                ) {
                    if (availableUpdate != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xF00B2545),
                            border = BorderStroke(1.5.dp, ExpressiveBlue),
                            modifier = Modifier
                                .clickable {
                                    weatherViewModel.handleUpdateNotificationIntent(autoInstall = false)
                                }
                                .testTag("available_update_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    tint = ExpressiveBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Mise à jour ${availableUpdate.release.tagName} disponible • Installer",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
