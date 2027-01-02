package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.location.LocationHelper
import com.example.data.model.DefaultCities
import com.example.data.model.DisplayScale
import com.example.data.model.SavedCity
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeMode
import com.example.data.model.WeatherPreferences
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WindUnit
import com.example.data.remote.AppReleaseInfo
import com.example.data.remote.AppUpdateChecker
import com.example.data.remote.AppUpdateInstaller
import com.example.data.remote.InstallLaunchResult
import com.example.data.remote.UpdateCheckResult
import com.example.data.remote.UpdateDownloadState
import com.example.data.remote.UpdateNotificationHelper
import com.example.data.repository.WeatherRepository
import com.example.input.InputDebugEvent
import com.example.input.VehicleCommand
import com.example.car.WeatherCarFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class ActiveModal {
    NONE,
    CITIES,
    SETTINGS,
    CONTACT
}

enum class AutoNavTab {
    OVERVIEW,
    HOURLY,
    DAILY,
    CITIES
}

/**
 * 2D rotary / D-pad focus zones inside the unified Pixel Weather landscape / Android Auto UI.
 * - HEADER: top controls (Villes / Thème / Actualiser / Paramètres)
 * - CONTENT: hero + advisory (0), hourly forecast (1), 10-day forecast (2), bento metrics (3)
 */
enum class AutoFocusZone {
    SIDEBAR,
    HEADER,
    CONTENT
}

data class AutoFocusState(
    val zone: AutoFocusZone = AutoFocusZone.HEADER,
    val sidebarIndex: Int = 0,
    val headerIndex: Int = 0,
    val contentIndex: Int = 0
)

sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data object Checking : AppUpdateUiState
    data class UpToDate(val currentVersion: String, val latestTag: String) : AppUpdateUiState
    data class Available(val release: AppReleaseInfo) : AppUpdateUiState
    data class Error(val message: String) : AppUpdateUiState
}

data class WeatherUiState(
    val preferences: WeatherPreferences = WeatherPreferences(
        savedCities = DefaultCities.all,
        selectedCityId = DefaultCities.all.first().id,
        tempUnit = TemperatureUnit.CELSIUS,
        windUnit = WindUnit.KMH
    ),
    val snapshots: Map<String, WeatherSnapshot> = emptyMap(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLocatingGps: Boolean = false,
    val errorMessage: String? = null,
    val activeModal: ActiveModal = ActiveModal.NONE,
    val isAutoCockpitMode: Boolean = false,
    val isImmersiveFullscreen: Boolean = true,
    val selectedAutoTab: AutoNavTab = AutoNavTab.OVERVIEW,
    val autoFocus: AutoFocusState = AutoFocusState(),
    val isInputDebugEnabled: Boolean = false,
    val inputDebugLogs: List<InputDebugEvent> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<SavedCity> = emptyList(),
    val isSearching: Boolean = false,
    val statusMessage: String? = null,
    val appUpdateState: AppUpdateUiState = AppUpdateUiState.Idle,
    val updateDownloadState: UpdateDownloadState = UpdateDownloadState.Idle
) {
    val selectedCity: SavedCity
        get() = preferences.savedCities.find { it.id == preferences.selectedCityId }
            ?: preferences.savedCities.first()

    val selectedSnapshot: WeatherSnapshot?
        get() = snapshots[selectedCity.id]
}

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeatherRepository.getInstance(application)
    private val locationHelper = LocationHelper(application)
    private val updateChecker = AppUpdateChecker()
    private val updateInstaller = AppUpdateInstaller(application)
    private val updateNotificationHelper = UpdateNotificationHelper(application)

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var updateDownloadJob: Job? = null
    private var activeWeatherJob: Job? = null
    private var hasAutoCheckedUpdate: Boolean = false
    private var pendingAutoInstallFromNotification: Boolean = false

    init {
        updateNotificationHelper.ensureChannel()
        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(preferences = prefs)
                }
                if (!hasAutoCheckedUpdate) {
                    hasAutoCheckedUpdate = true
                    checkForAppUpdate(
                        prefs.githubRepo.ifBlank { AppUpdateChecker.DEFAULT_GITHUB_REPO },
                        isAutoCheck = true
                    )
                }
                val activeCity = prefs.savedCities.find { it.id == prefs.selectedCityId }
                    ?: prefs.savedCities.first()
                loadCityWeather(activeCity, forceRefresh = false)
                prefs.savedCities.filter { it.id != activeCity.id }.forEach { other ->
                    if (!_uiState.value.snapshots.containsKey(other.id)) {
                        launch {
                            runCatching { repository.fetchWeather(other, forceRefresh = false) }
                                .onSuccess { snap ->
                                    _uiState.update { s ->
                                        s.copy(snapshots = s.snapshots + (other.id to snap))
                                    }
                                }
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(WeatherCarFormatter.AUTO_REFRESH_INTERVAL_MS)
                refreshSelectedCity()
            }
        }
    }

    fun hasLocationPermission(): Boolean = locationHelper.hasLocationPermission()

    fun loadCityWeather(city: SavedCity, forceRefresh: Boolean) {
        activeWeatherJob?.cancel()
        activeWeatherJob = viewModelScope.launch {
            val hasExisting = _uiState.value.snapshots.containsKey(city.id)
            _uiState.update {
                it.copy(
                    isLoading = !hasExisting,
                    isRefreshing = hasExisting && forceRefresh,
                    errorMessage = null
                )
            }
            runCatching {
                repository.fetchWeather(city, forceRefresh = forceRefresh)
            }.onSuccess { snapshot ->
                _uiState.update { state ->
                    state.copy(
                        snapshots = state.snapshots + (city.id to snapshot),
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }
            }.onFailure {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = if (hasExisting) null else "Impossible de récupérer la météo. Vérifiez votre connexion.",
                        statusMessage = if (hasExisting) "Actualisation impossible" else null
                    )
                }
            }
        }
    }

    fun refreshSelectedCity() {
        loadCityWeather(_uiState.value.selectedCity, forceRefresh = true)
    }

    fun selectCity(city: SavedCity) {
        viewModelScope.launch {
            repository.preferencesRepository.selectCity(city.id)
            _uiState.update {
                it.copy(
                    activeModal = ActiveModal.NONE,
                    selectedAutoTab = AutoNavTab.OVERVIEW,
                    autoFocus = it.autoFocus.copy(zone = AutoFocusZone.CONTENT, contentIndex = 0)
                )
            }
            loadCityWeather(city, forceRefresh = false)
        }
    }

    fun selectNextCity() {
        val cities = _uiState.value.preferences.savedCities
        if (cities.size <= 1) return
        val idx = cities.indexOfFirst { it.id == _uiState.value.preferences.selectedCityId }
        val next = cities[(idx + 1) % cities.size]
        selectCity(next)
        _uiState.update { it.copy(statusMessage = "Ville suivante : ${next.name}") }
    }

    fun selectPreviousCity() {
        val cities = _uiState.value.preferences.savedCities
        if (cities.size <= 1) return
        val idx = cities.indexOfFirst { it.id == _uiState.value.preferences.selectedCityId }
        val prev = cities[(idx - 1 + cities.size) % cities.size]
        selectCity(prev)
        _uiState.update { it.copy(statusMessage = "Ville précédente : ${prev.name}") }
    }

    fun addCity(city: SavedCity) {
        viewModelScope.launch {
            val current = _uiState.value.preferences.savedCities
            val updated = if (current.any { it.id == city.id }) current else current + city
            repository.preferencesRepository.saveCities(updated, city.id)
            _uiState.update {
                it.copy(
                    searchQuery = "",
                    searchResults = emptyList(),
                    activeModal = ActiveModal.NONE,
                    statusMessage = "${city.name} ajoutée"
                )
            }
            loadCityWeather(city, forceRefresh = true)
        }
    }

    fun removeCity(cityId: String) {
        viewModelScope.launch {
            val current = _uiState.value.preferences.savedCities
            if (current.size <= 1) {
                _uiState.update { it.copy(statusMessage = "Conservez au moins une ville") }
                return@launch
            }
            val updated = current.filterNot { it.id == cityId }
            val newSelected = if (_uiState.value.preferences.selectedCityId == cityId) {
                updated.first().id
            } else {
                _uiState.value.preferences.selectedCityId
            }
            repository.preferencesRepository.saveCities(updated, newSelected)
        }
    }

    fun fetchCurrentGpsLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLocatingGps = true, statusMessage = null) }
            val gpsCity = locationHelper.getCurrentCity()
            if (gpsCity != null) {
                val others = _uiState.value.preferences.savedCities.filterNot { it.isCurrentLocation }
                val updated = listOf(gpsCity) + others
                repository.preferencesRepository.saveCities(updated, gpsCity.id)
                _uiState.update {
                    it.copy(
                        isLocatingGps = false,
                        activeModal = ActiveModal.NONE,
                        statusMessage = "Position GPS : ${gpsCity.name}"
                    )
                }
                loadCityWeather(gpsCity, forceRefresh = true)
            } else {
                _uiState.update {
                    it.copy(
                        isLocatingGps = false,
                        statusMessage = "Signal GPS indisponible pour le moment"
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(320)
            _uiState.update { it.copy(isSearching = true) }
            runCatching { repository.searchCities(query) }
                .onSuccess { results -> _uiState.update { it.copy(searchResults = results, isSearching = false) } }
                .onFailure { _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) } }
        }
    }

    fun setTempUnit(unit: TemperatureUnit) {
        viewModelScope.launch { repository.preferencesRepository.setTempUnit(unit) }
    }

    fun setWindUnit(unit: WindUnit) {
        viewModelScope.launch { repository.preferencesRepository.setWindUnit(unit) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.preferencesRepository.setThemeMode(mode) }
    }

    fun setDisplayScale(scale: DisplayScale) {
        viewModelScope.launch { repository.preferencesRepository.setDisplayScale(scale) }
    }

    fun setGithubRepo(repo: String) {
        viewModelScope.launch {
            repository.preferencesRepository.setGithubRepo(repo)
            _uiState.update {
                it.copy(
                    appUpdateState = AppUpdateUiState.Idle,
                    updateDownloadState = UpdateDownloadState.Idle
                )
            }
        }
    }

    fun checkForAppUpdate(repoOverride: String? = null, isAutoCheck: Boolean = false) {
        val rawRepo = (repoOverride ?: _uiState.value.preferences.githubRepo)
            .trim()
            .ifBlank { AppUpdateChecker.DEFAULT_GITHUB_REPO }
        viewModelScope.launch {
            if (repoOverride != null && repoOverride.trim() != _uiState.value.preferences.githubRepo) {
                repository.preferencesRepository.setGithubRepo(rawRepo)
            }
            if (!isAutoCheck) {
                _uiState.update { it.copy(appUpdateState = AppUpdateUiState.Checking) }
            }
            val result = updateChecker.checkLatestRelease(
                repoInput = rawRepo,
                currentVersion = BuildConfig.VERSION_NAME
            )
            when (result) {
                is UpdateCheckResult.UpToDate -> {
                    if (!isAutoCheck) {
                        _uiState.update {
                            it.copy(
                                appUpdateState = AppUpdateUiState.UpToDate(
                                    currentVersion = result.currentVersion,
                                    latestTag = result.latestTag
                                )
                            )
                        }
                    }
                }
                is UpdateCheckResult.UpdateAvailable -> {
                    val release = result.release
                    _uiState.update {
                        it.copy(appUpdateState = AppUpdateUiState.Available(release))
                    }
                    // Notify once per higher release version
                    if (release.tagName != _uiState.value.preferences.lastNotifiedUpdateTag) {
                        repository.preferencesRepository.setLastNotifiedUpdateTag(release.tagName)
                        updateNotificationHelper.showUpdateNotification(release)
                    }
                    if (pendingAutoInstallFromNotification) {
                        pendingAutoInstallFromNotification = false
                        downloadAndInstallUpdate(release)
                    }
                }
                is UpdateCheckResult.Error -> {
                    if (!isAutoCheck) {
                        _uiState.update { it.copy(appUpdateState = AppUpdateUiState.Error(result.message)) }
                    }
                }
            }
        }
    }

    fun handleUpdateNotificationIntent(autoInstall: Boolean) {
        _uiState.update { it.copy(activeModal = ActiveModal.SETTINGS) }
        val currentState = _uiState.value.appUpdateState
        if (currentState is AppUpdateUiState.Available && autoInstall) {
            downloadAndInstallUpdate(currentState.release)
        } else if (autoInstall) {
            pendingAutoInstallFromNotification = true
            checkForAppUpdate(AppUpdateChecker.DEFAULT_GITHUB_REPO, isAutoCheck = false)
        }
    }

    fun downloadAndInstallUpdate(release: AppReleaseInfo) {
        val apkUrl = release.apkDownloadUrl
        if (apkUrl.isNullOrBlank()) {
            _uiState.update {
                it.copy(updateDownloadState = UpdateDownloadState.Error("Aucun fichier APK trouvé sur cette release."))
            }
            return
        }
        updateDownloadJob?.cancel()
        updateDownloadJob = viewModelScope.launch {
            updateInstaller.downloadApk(apkUrl, release.tagName).collect { dlState ->
                _uiState.update { it.copy(updateDownloadState = dlState) }
                if (dlState is UpdateDownloadState.ReadyToInstall) {
                    triggerInstaller(dlState)
                }
            }
        }
    }

    fun retryInstallDownloadedApk() {
        val dlState = _uiState.value.updateDownloadState
        if (dlState is UpdateDownloadState.ReadyToInstall) {
            triggerInstaller(dlState)
        }
    }

    private fun triggerInstaller(state: UpdateDownloadState.ReadyToInstall) {
        when (updateInstaller.launchApkInstaller(state.apkFile)) {
            InstallLaunchResult.LAUNCHED -> {
                _uiState.update {
                    it.copy(statusMessage = "Installation de ${state.tagName} lancée…")
                }
            }
            InstallLaunchResult.NEEDS_UNKNOWN_SOURCES_PERMISSION -> {
                _uiState.update {
                    it.copy(statusMessage = "Autorisez l'installation depuis cette source puis appuyez sur Installer")
                }
            }
            InstallLaunchResult.FAILED -> {
                _uiState.update {
                    it.copy(updateDownloadState = UpdateDownloadState.Error("Impossible d'ouvrir l'installateur Android."))
                }
            }
        }
    }

    fun toggleThemeMode(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun openModal(modal: ActiveModal) {
        _uiState.update { it.copy(activeModal = modal) }
    }

    fun closeModal() {
        _uiState.update { it.copy(activeModal = ActiveModal.NONE, searchQuery = "", searchResults = emptyList()) }
    }

    fun toggleAutoCockpitMode() {
        _uiState.update {
            it.copy(
                isAutoCockpitMode = !it.isAutoCockpitMode,
                selectedAutoTab = AutoNavTab.OVERVIEW,
                autoFocus = AutoFocusState(zone = AutoFocusZone.HEADER, headerIndex = 0, contentIndex = 0),
                activeModal = ActiveModal.NONE
            )
        }
    }

    fun toggleImmersiveFullscreen() {
        _uiState.update { it.copy(isImmersiveFullscreen = !it.isImmersiveFullscreen) }
    }

    fun toggleInputDebug() {
        if (!BuildConfig.DEBUG) return
        _uiState.update { it.copy(isInputDebugEnabled = !it.isInputDebugEnabled) }
    }

    fun setAutoTab(tab: AutoNavTab) {
        val tabIdx = AutoNavTab.entries.indexOf(tab).coerceAtLeast(0)
        _uiState.update {
            it.copy(
                selectedAutoTab = tab,
                autoFocus = it.autoFocus.copy(
                    zone = AutoFocusZone.SIDEBAR,
                    sidebarIndex = tabIdx,
                    contentIndex = 0
                )
            )
        }
    }

    fun setFocusState(zone: AutoFocusZone, index: Int) {
        _uiState.update { state ->
            val updated = when (zone) {
                AutoFocusZone.SIDEBAR -> state.autoFocus.copy(zone = zone, sidebarIndex = index)
                AutoFocusZone.HEADER -> state.autoFocus.copy(zone = zone, headerIndex = index)
                AutoFocusZone.CONTENT -> state.autoFocus.copy(zone = zone, contentIndex = index)
            }
            state.copy(autoFocus = updated)
        }
    }

    fun logInputEvent(debugEvent: InputDebugEvent) {
        if (!BuildConfig.DEBUG) return
        _uiState.update { state ->
            val updated = (listOf(debugEvent) + state.inputDebugLogs).take(8)
            state.copy(inputDebugLogs = updated)
        }
    }

    /**
     * Handles normalized rotary, D-pad, ENTER/SELECT, BACK, and media commands.
     * Returns true when the event was consumed by the cockpit navigation state machine.
     */
    fun handleVehicleCommand(
        command: VehicleCommand,
        showExitButton: Boolean,
        isAutoVisible: Boolean,
        isCurrentlyDark: Boolean = _uiState.value.preferences.themeMode != ThemeMode.LIGHT
    ): Boolean {
        // Media steering-wheel buttons work globally (even in mobile or background)
        when (command) {
            VehicleCommand.MEDIA_NEXT -> {
                selectNextCity()
                return true
            }
            VehicleCommand.MEDIA_PREVIOUS -> {
                selectPreviousCity()
                return true
            }
            VehicleCommand.MEDIA_PLAY, VehicleCommand.MEDIA_PAUSE, VehicleCommand.MEDIA_PLAY_PAUSE -> {
                refreshSelectedCity()
                _uiState.update { it.copy(statusMessage = "Météo actualisée") }
                return true
            }
            else -> Unit
        }

        if (!isAutoVisible) return false

        val state = _uiState.value
        if (state.activeModal != ActiveModal.NONE) {
            if (command == VehicleCommand.BACK) {
                closeModal()
                return true
            }
            return false
        }

        val headerCount = 4 // Villes / Thème / Actualiser / Paramètres
        val contentCount = contentItemCount()

        return when (command) {
            VehicleCommand.ROTATE_CW, VehicleCommand.NAV_NEXT -> {
                cycleUnifiedFocus(delta = +1, headerCount = headerCount, contentCount = contentCount)
                true
            }
            VehicleCommand.ROTATE_CCW, VehicleCommand.NAV_PREVIOUS -> {
                cycleUnifiedFocus(delta = -1, headerCount = headerCount, contentCount = contentCount)
                true
            }
            VehicleCommand.DPAD_DOWN -> {
                when (state.autoFocus.zone) {
                    AutoFocusZone.HEADER, AutoFocusZone.SIDEBAR -> {
                        _uiState.update {
                            it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.CONTENT, contentIndex = 0))
                        }
                    }
                    AutoFocusZone.CONTENT -> {
                        val next = (state.autoFocus.contentIndex + 1).coerceAtMost(contentCount - 1)
                        _uiState.update {
                            it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.CONTENT, contentIndex = next))
                        }
                    }
                }
                true
            }
            VehicleCommand.DPAD_UP -> {
                when (state.autoFocus.zone) {
                    AutoFocusZone.CONTENT -> {
                        if (state.autoFocus.contentIndex <= 0) {
                            _uiState.update {
                                it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.HEADER, headerIndex = 0))
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    autoFocus = it.autoFocus.copy(
                                        zone = AutoFocusZone.CONTENT,
                                        contentIndex = state.autoFocus.contentIndex - 1
                                    )
                                )
                            }
                        }
                    }
                    else -> Unit
                }
                true
            }
            VehicleCommand.DPAD_RIGHT -> {
                when (state.autoFocus.zone) {
                    AutoFocusZone.HEADER, AutoFocusZone.SIDEBAR -> {
                        val next = (state.autoFocus.headerIndex + 1) % headerCount
                        _uiState.update {
                            it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.HEADER, headerIndex = next))
                        }
                    }
                    AutoFocusZone.CONTENT -> {
                        if (state.autoFocus.contentIndex == 0) {
                            _uiState.update {
                                it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.CONTENT, contentIndex = 1))
                            }
                        } else {
                            val next = (state.autoFocus.contentIndex + 1).coerceAtMost(contentCount - 1)
                            _uiState.update {
                                it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.CONTENT, contentIndex = next))
                            }
                        }
                    }
                }
                true
            }
            VehicleCommand.DPAD_LEFT -> {
                when (state.autoFocus.zone) {
                    AutoFocusZone.HEADER, AutoFocusZone.SIDEBAR -> {
                        val prev = (state.autoFocus.headerIndex - 1 + headerCount) % headerCount
                        _uiState.update {
                            it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.HEADER, headerIndex = prev))
                        }
                    }
                    AutoFocusZone.CONTENT -> {
                        if (state.autoFocus.contentIndex > 0) {
                            _uiState.update {
                                it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.CONTENT, contentIndex = 0))
                            }
                        } else {
                            _uiState.update {
                                it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.HEADER, headerIndex = 0))
                            }
                        }
                    }
                }
                true
            }
            VehicleCommand.SELECT -> {
                activateFocusedItem(isCurrentlyDark = isCurrentlyDark)
                true
            }
            VehicleCommand.BACK -> {
                when {
                    state.autoFocus.zone == AutoFocusZone.CONTENT -> {
                        _uiState.update {
                            it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.HEADER, headerIndex = 0))
                        }
                        true
                    }
                    showExitButton -> {
                        toggleAutoCockpitMode()
                        true
                    }
                    else -> false
                }
            }
            else -> false
        }
    }

    private fun contentItemCount(): Int = 4 // 0=Héro/Conseil, 1=Heures, 2=10 jours, 3=Détails

    private fun cycleUnifiedFocus(
        delta: Int,
        headerCount: Int,
        contentCount: Int
    ) {
        val total = headerCount + contentCount
        _uiState.update { state ->
            val currentLinear = when (state.autoFocus.zone) {
                AutoFocusZone.HEADER, AutoFocusZone.SIDEBAR -> state.autoFocus.headerIndex.coerceIn(0, headerCount - 1)
                AutoFocusZone.CONTENT -> headerCount + state.autoFocus.contentIndex.coerceIn(0, contentCount - 1)
            }
            val nextLinear = ((currentLinear + delta) % total + total) % total
            val updated = if (nextLinear < headerCount) {
                state.autoFocus.copy(zone = AutoFocusZone.HEADER, headerIndex = nextLinear)
            } else {
                state.autoFocus.copy(zone = AutoFocusZone.CONTENT, contentIndex = nextLinear - headerCount)
            }
            state.copy(autoFocus = updated)
        }
    }

    private fun activateFocusedItem(isCurrentlyDark: Boolean) {
        val f = _uiState.value.autoFocus
        when (f.zone) {
            AutoFocusZone.HEADER, AutoFocusZone.SIDEBAR -> {
                when (f.headerIndex) {
                    0 -> openModal(ActiveModal.SETTINGS)
                    1 -> toggleThemeMode(isCurrentlyDark)
                    2 -> refreshSelectedCity()
                    3 -> openModal(ActiveModal.SETTINGS)
                }
            }
            AutoFocusZone.CONTENT -> {
                when (f.contentIndex) {
                    0 -> openModal(ActiveModal.CITIES)
                    1 -> _uiState.update { it.copy(statusMessage = "Prévisions heure par heure") }
                    2 -> _uiState.update { it.copy(statusMessage = "Prévisions sur 10 jours") }
                    3 -> _uiState.update { it.copy(statusMessage = "Détails & qualité de l'air") }
                }
            }
        }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
