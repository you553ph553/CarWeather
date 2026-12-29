package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.location.LocationHelper
import com.example.data.model.DefaultCities
import com.example.data.model.SavedCity
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeMode
import com.example.data.model.WeatherPreferences
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WindUnit
import com.example.data.repository.WeatherRepository
import com.example.input.InputDebugEvent
import com.example.input.VehicleCommand
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ActiveModal {
    NONE,
    CITIES,
    SETTINGS
}

enum class AutoNavTab {
    OVERVIEW,
    HOURLY,
    DAILY,
    CITIES
}

/**
 * 2D rotary / D-pad focus zones inside the Android Auto cockpit.
 * - SIDEBAR: left navigation rail (Météo / Heures / 10 j. / Villes / Mobile)
 * - HEADER: top controls (Thème clair/sombre / Actualiser)
 * - CONTENT: active screen cards, horizontal hourly strip, 10-day rows, or city tiles
 */
enum class AutoFocusZone {
    SIDEBAR,
    HEADER,
    CONTENT
}

data class AutoFocusState(
    val zone: AutoFocusZone = AutoFocusZone.SIDEBAR,
    val sidebarIndex: Int = 0,
    val headerIndex: Int = 0,
    val contentIndex: Int = 0
)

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
    val selectedAutoTab: AutoNavTab = AutoNavTab.OVERVIEW,
    val autoFocus: AutoFocusState = AutoFocusState(),
    val isInputDebugEnabled: Boolean = false,
    val inputDebugLogs: List<InputDebugEvent> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<SavedCity> = emptyList(),
    val isSearching: Boolean = false,
    val statusMessage: String? = null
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

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(preferences = prefs)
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
    }

    fun hasLocationPermission(): Boolean = locationHelper.hasLocationPermission()

    fun loadCityWeather(city: SavedCity, forceRefresh: Boolean) {
        viewModelScope.launch {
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
                autoFocus = AutoFocusState(zone = AutoFocusZone.SIDEBAR, sidebarIndex = 0),
                activeModal = ActiveModal.NONE
            )
        }
    }

    fun toggleInputDebug() {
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
        val sidebarCount = AutoNavTab.entries.size + if (showExitButton) 1 else 0
        val headerCount = 2 // Thème clair/sombre + Actualiser
        val contentCount = contentItemCount(state)

        return when (command) {
            VehicleCommand.ROTATE_CW, VehicleCommand.NAV_NEXT -> {
                moveFocusStep(delta = +1, sidebarCount = sidebarCount, headerCount = headerCount, contentCount = contentCount)
                true
            }
            VehicleCommand.ROTATE_CCW, VehicleCommand.NAV_PREVIOUS -> {
                moveFocusStep(delta = -1, sidebarCount = sidebarCount, headerCount = headerCount, contentCount = contentCount)
                true
            }
            VehicleCommand.DPAD_DOWN -> {
                when (state.autoFocus.zone) {
                    AutoFocusZone.HEADER -> {
                        _uiState.update { it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.CONTENT, contentIndex = 0)) }
                    }
                    else -> moveFocusStep(delta = +1, sidebarCount = sidebarCount, headerCount = headerCount, contentCount = contentCount)
                }
                true
            }
            VehicleCommand.DPAD_UP -> {
                when (state.autoFocus.zone) {
                    AutoFocusZone.CONTENT -> {
                        if (state.autoFocus.contentIndex == 0) {
                            _uiState.update { it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.HEADER, headerIndex = 0)) }
                        } else {
                            moveFocusStep(delta = -1, sidebarCount = sidebarCount, headerCount = headerCount, contentCount = contentCount)
                        }
                    }
                    else -> moveFocusStep(delta = -1, sidebarCount = sidebarCount, headerCount = headerCount, contentCount = contentCount)
                }
                true
            }
            VehicleCommand.DPAD_RIGHT -> {
                when (state.autoFocus.zone) {
                    AutoFocusZone.SIDEBAR -> {
                        _uiState.update {
                            it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.CONTENT, contentIndex = 0))
                        }
                    }
                    AutoFocusZone.CONTENT -> {
                        if (contentCount > 1 && state.selectedAutoTab == AutoNavTab.HOURLY) {
                            moveFocusStep(delta = +1, sidebarCount = sidebarCount, headerCount = headerCount, contentCount = contentCount)
                        } else {
                            _uiState.update {
                                it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.HEADER, headerIndex = 0))
                            }
                        }
                    }
                    AutoFocusZone.HEADER -> {
                        moveFocusStep(delta = +1, sidebarCount = sidebarCount, headerCount = headerCount, contentCount = contentCount)
                    }
                }
                true
            }
            VehicleCommand.DPAD_LEFT -> {
                when (state.autoFocus.zone) {
                    AutoFocusZone.HEADER -> {
                        if (state.autoFocus.headerIndex > 0) {
                            moveFocusStep(delta = -1, sidebarCount = sidebarCount, headerCount = headerCount, contentCount = contentCount)
                        } else {
                            _uiState.update { it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.CONTENT)) }
                        }
                    }
                    AutoFocusZone.CONTENT -> {
                        if (state.selectedAutoTab == AutoNavTab.HOURLY && state.autoFocus.contentIndex > 0) {
                            moveFocusStep(delta = -1, sidebarCount = sidebarCount, headerCount = headerCount, contentCount = contentCount)
                        } else {
                            _uiState.update { it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.SIDEBAR)) }
                        }
                    }
                    AutoFocusZone.SIDEBAR -> Unit
                }
                true
            }
            VehicleCommand.SELECT -> {
                activateFocusedItem(showExitButton = showExitButton, isCurrentlyDark = isCurrentlyDark)
                true
            }
            VehicleCommand.BACK -> {
                when {
                    state.autoFocus.zone != AutoFocusZone.SIDEBAR -> {
                        _uiState.update { it.copy(autoFocus = it.autoFocus.copy(zone = AutoFocusZone.SIDEBAR)) }
                        true
                    }
                    state.selectedAutoTab != AutoNavTab.OVERVIEW -> {
                        setAutoTab(AutoNavTab.OVERVIEW)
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

    private fun contentItemCount(state: WeatherUiState): Int = when (state.selectedAutoTab) {
        AutoNavTab.OVERVIEW -> 4 // 4 KPI tiles (Pluie, Vent, Visibilité, Air/IQA)
        AutoNavTab.HOURLY -> state.selectedSnapshot?.hourly?.size ?: 0
        AutoNavTab.DAILY -> state.selectedSnapshot?.daily?.size ?: 0
        AutoNavTab.CITIES -> state.preferences.savedCities.size + 1 // Villes + bouton "Ajouter une ville"
    }

    private fun moveFocusStep(
        delta: Int,
        sidebarCount: Int,
        headerCount: Int,
        contentCount: Int
    ) {
        _uiState.update { state ->
            val f = state.autoFocus
            val updated = when (f.zone) {
                AutoFocusZone.SIDEBAR -> {
                    val next = ((f.sidebarIndex + delta) % sidebarCount + sidebarCount) % sidebarCount
                    f.copy(sidebarIndex = next)
                }
                AutoFocusZone.HEADER -> {
                    val next = ((f.headerIndex + delta) % headerCount + headerCount) % headerCount
                    f.copy(headerIndex = next)
                }
                AutoFocusZone.CONTENT -> {
                    if (contentCount <= 0) f
                    else {
                        val next = ((f.contentIndex + delta) % contentCount + contentCount) % contentCount
                        f.copy(contentIndex = next)
                    }
                }
            }
            state.copy(autoFocus = updated)
        }
    }

    private fun activateFocusedItem(showExitButton: Boolean, isCurrentlyDark: Boolean) {
        val state = _uiState.value
        val f = state.autoFocus
        when (f.zone) {
            AutoFocusZone.SIDEBAR -> {
                val tabs = AutoNavTab.entries
                if (f.sidebarIndex < tabs.size) {
                    val tab = tabs[f.sidebarIndex]
                    _uiState.update {
                        it.copy(
                            selectedAutoTab = tab,
                            autoFocus = it.autoFocus.copy(
                                zone = AutoFocusZone.CONTENT,
                                sidebarIndex = f.sidebarIndex,
                                contentIndex = 0
                            )
                        )
                    }
                } else if (showExitButton) {
                    toggleAutoCockpitMode()
                }
            }
            AutoFocusZone.HEADER -> {
                if (f.headerIndex == 0) toggleThemeMode(isCurrentlyDark) else refreshSelectedCity()
            }
            AutoFocusZone.CONTENT -> {
                when (state.selectedAutoTab) {
                    AutoNavTab.OVERVIEW -> {
                        // Pressing OK on KPI tile cycles to Hourly view for deeper glance
                        setAutoTab(AutoNavTab.HOURLY)
                    }
                    AutoNavTab.CITIES -> {
                        val city = state.preferences.savedCities.getOrNull(f.contentIndex)
                        if (city != null) {
                            selectCity(city)
                        } else {
                            openModal(ActiveModal.CITIES)
                        }
                    }
                    AutoNavTab.HOURLY, AutoNavTab.DAILY -> {
                        _uiState.update { it.copy(statusMessage = "Sélection validée") }
                    }
                }
            }
        }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
