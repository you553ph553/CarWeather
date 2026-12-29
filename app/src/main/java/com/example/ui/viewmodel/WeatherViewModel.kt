package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.location.LocationHelper
import com.example.data.model.DefaultCities
import com.example.data.model.SavedCity
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherPreferences
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WindUnit
import com.example.data.repository.WeatherRepository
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
    SETTINGS,
    RADAR
}

enum class AutoNavTab {
    OVERVIEW,
    HOURLY,
    DAILY,
    RADAR,
    CITIES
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
    val selectedAutoTab: AutoNavTab = AutoNavTab.OVERVIEW,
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
                // Warm cache for other saved cities quietly so city switching feels instantaneous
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
                    selectedAutoTab = AutoNavTab.OVERVIEW
                )
            }
            loadCityWeather(city, forceRefresh = false)
        }
    }

    fun addCity(city: SavedCity) {
        viewModelScope.launch {
            val current = _uiState.value.preferences.savedCities
            val updated = if (current.any { it.id == city.id }) {
                current
            } else {
                current + city
            }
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
            runCatching {
                repository.searchCities(query)
            }.onSuccess { results ->
                _uiState.update { it.copy(searchResults = results, isSearching = false) }
            }.onFailure {
                _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            }
        }
    }

    fun setTempUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            repository.preferencesRepository.setTempUnit(unit)
        }
    }

    fun setWindUnit(unit: WindUnit) {
        viewModelScope.launch {
            repository.preferencesRepository.setWindUnit(unit)
        }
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
                activeModal = ActiveModal.NONE
            )
        }
    }

    fun setAutoTab(tab: AutoNavTab) {
        _uiState.update { it.copy(selectedAutoTab = tab) }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
