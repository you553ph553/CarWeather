package com.example.car

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.constraints.ConstraintManager
import androidx.car.app.model.Action
import androidx.car.app.model.ItemList
import androidx.car.app.model.Row
import androidx.car.app.model.SearchTemplate
import androidx.car.app.model.Template
import androidx.car.app.versioning.CarAppApiLevels
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.R
import com.example.data.model.DefaultCities
import com.example.data.model.DrivingAdvisory
import com.example.data.model.SavedCity
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherPreferences
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WindUnit
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Primary native Android Auto screen built exclusively with official Android for Cars App Library
 * templates ([androidx.car.app.model.TabTemplate] on API 6+, standalone fallback on API 5).
 *
 * Automatically refreshes:
 * - On open / resume
 * - On city change
 * - Every 15 minutes
 *
 * Keeps no manual refresh button in the header or action strip. Only the error screen offers "Réessayer".
 */
class WeatherCarHomeScreen(carContext: CarContext) : Screen(carContext) {

    private val repository = WeatherRepository.getInstance(carContext.applicationContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var activeTab: CarWeatherTab = CarWeatherTab.NOW
    private var preferences: WeatherPreferences = WeatherPreferences(
        savedCities = DefaultCities.all,
        selectedCityId = DefaultCities.all.first().id,
        tempUnit = TemperatureUnit.CELSIUS,
        windUnit = WindUnit.KMH
    )
    private val snapshots = mutableMapOf<String, WeatherSnapshot>()
    private var isLoading: Boolean = true
    private var errorMessage: String? = null
    private var lastSelectedCityKey: String? = null
    private var hasOpenedFetch: Boolean = false

    private var preferencesJob: Job? = null
    private var autoRefreshJob: Job? = null
    private var fetchActiveJob: Job? = null

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                startObservers()
            }

            override fun onStop(owner: LifecycleOwner) {
                stopObservers()
            }

            override fun onDestroy(owner: LifecycleOwner) {
                stopObservers()
                scope.cancel()
            }
        })
    }

    private fun startObservers() {
        if (preferencesJob?.isActive != true) {
            preferencesJob = scope.launch {
                repository.preferencesFlow.collect { prefs ->
                    val previousTemp = preferences.tempUnit
                    val previousWind = preferences.windUnit
                    preferences = prefs

                    val activeCity = activeCity()
                    val cityKey = "${activeCity.id}:${activeCity.latitude}:${activeCity.longitude}"
                    val cityChanged = cityKey != lastSelectedCityKey

                    // Prime in-memory cache immediately if available
                    prefs.savedCities.forEach { city ->
                        if (!snapshots.containsKey(city.id)) {
                            repository.getCachedSnapshot(city.id)?.let { snapshots[city.id] = it }
                        }
                    }

                    if (cityChanged || !hasOpenedFetch) {
                        lastSelectedCityKey = cityKey
                        hasOpenedFetch = true
                        fetchWeatherFor(activeCity, forceRefresh = true)
                    } else if (previousTemp != prefs.tempUnit || previousWind != prefs.windUnit) {
                        invalidate()
                    } else {
                        invalidate()
                    }

                    loadMissingOtherCitySnapshots(prefs.savedCities, activeCity.id)
                }
            }
        }

        if (autoRefreshJob?.isActive != true) {
            autoRefreshJob = scope.launch {
                while (isActive) {
                    delay(WeatherCarFormatter.AUTO_REFRESH_INTERVAL_MS)
                    fetchWeatherFor(activeCity(), forceRefresh = true)
                }
            }
        }
    }

    private fun stopObservers() {
        preferencesJob?.cancel()
        preferencesJob = null
        autoRefreshJob?.cancel()
        autoRefreshJob = null
        fetchActiveJob?.cancel()
        fetchActiveJob = null
    }

    private fun activeCity(): SavedCity {
        return preferences.savedCities.find { it.id == preferences.selectedCityId }
            ?: preferences.savedCities.first()
    }

    private fun fetchWeatherFor(city: SavedCity, forceRefresh: Boolean) {
        fetchActiveJob?.cancel()
        val hasSnapshot = snapshots.containsKey(city.id)
        if (!hasSnapshot) {
            isLoading = true
            errorMessage = null
            invalidate()
        }

        fetchActiveJob = scope.launch {
            val result = runCatching {
                repository.fetchWeather(city, forceRefresh = forceRefresh)
            }
            if (city.id != activeCity().id) return@launch

            result.onSuccess { snap ->
                snapshots[city.id] = snap
                isLoading = false
                errorMessage = null
                invalidate()
            }.onFailure {
                isLoading = false
                if (!snapshots.containsKey(city.id)) {
                    errorMessage = "Connexion indisponible."
                }
                invalidate()
            }
        }
    }

    private fun loadMissingOtherCitySnapshots(cities: List<SavedCity>, activeCityId: String) {
        cities.filter { it.id != activeCityId }.take(WeatherCarFormatter.MAX_ITEMS).forEach { city ->
            if (!snapshots.containsKey(city.id)) {
                scope.launch {
                    runCatching { repository.fetchWeather(city, forceRefresh = false) }
                        .onSuccess { snap ->
                            snapshots[city.id] = snap
                            if (activeTab == CarWeatherTab.CITIES) {
                                invalidate()
                            }
                        }
                }
            }
        }
    }

    private fun queryContentLimit(type: Int): Int {
        return runCatching {
            carContext.getCarService(ConstraintManager::class.java).getContentLimit(type)
        }.getOrDefault(WeatherCarFormatter.MAX_ITEMS)
            .coerceIn(1, WeatherCarFormatter.MAX_ITEMS)
    }

    override fun onGetTemplate(): Template {
        val supportsTabs = runCatching {
            carContext.carAppApiLevel >= CarAppApiLevels.LEVEL_6
        }.getOrDefault(false)

        val currentCity = activeCity()
        val model = CarWeatherUiModel(
            activeTab = activeTab,
            preferences = preferences,
            selectedSnapshot = snapshots[currentCity.id],
            citySnapshots = snapshots.toMap(),
            isLoading = isLoading,
            errorMessage = errorMessage,
            gridItemLimit = queryContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_GRID),
            listItemLimit = queryContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_LIST)
        )

        val callbacks = CarWeatherCallbacks(
            onTabSelected = { tab ->
                if (activeTab != tab) {
                    activeTab = tab
                    invalidate()
                }
            },
            onOpenTabMenu = {
                screenManager.push(
                    WeatherTabFallbackMenuScreen(
                        carContext = carContext,
                        activeTab = activeTab,
                        listItemLimit = model.listItemLimit,
                        onSelectTab = { tab ->
                            activeTab = tab
                            screenManager.pop()
                            invalidate()
                        }
                    )
                )
            },
            onRetry = {
                fetchWeatherFor(activeCity(), forceRefresh = true)
            },
            onOpenAlertDetail = { advisory ->
                screenManager.push(
                    WeatherAlertDetailScreen(
                        carContext = carContext,
                        cityName = currentCity.name,
                        advisory = advisory
                    )
                )
            },
            onSelectCity = { city ->
                activeTab = CarWeatherTab.NOW
                scope.launch {
                    repository.preferencesRepository.selectCity(city.id)
                }
                invalidate()
            },
            onOpenCitySearch = {
                screenManager.push(
                    WeatherCitySearchScreen(
                        carContext = carContext,
                        listItemLimit = model.listItemLimit,
                        onCityPicked = { city ->
                            activeTab = CarWeatherTab.NOW
                            scope.launch {
                                val current = preferences.savedCities
                                val updated = if (current.any { it.id == city.id }) current else current + city
                                repository.preferencesRepository.saveCities(updated, city.id)
                            }
                            screenManager.pop()
                            invalidate()
                        }
                    )
                )
            }
        )

        return WeatherCarTemplateBuilder.buildRootTemplate(
            context = carContext,
            model = model,
            supportsTabs = supportsTabs,
            callbacks = callbacks
        )
    }
}

/**
 * Fallback navigation switcher shown only on hosts with Car App API level < 6 (no [androidx.car.app.model.TabTemplate]).
 */
class WeatherTabFallbackMenuScreen(
    carContext: CarContext,
    private val activeTab: CarWeatherTab,
    private val listItemLimit: Int,
    private val onSelectTab: (CarWeatherTab) -> Unit
) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        return WeatherCarTemplateBuilder.buildTabFallbackMenuTemplate(
            context = carContext,
            activeTab = activeTab,
            listItemLimit = listItemLimit,
            onSelectTab = onSelectTab
        )
    }
}

/**
 * Driving alert detail screen opened only when the user taps an active warning/caution advisory.
 */
class WeatherAlertDetailScreen(
    carContext: CarContext,
    private val cityName: String,
    private val advisory: DrivingAdvisory
) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        return WeatherCarTemplateBuilder.buildAlertDetailTemplate(
            context = carContext,
            cityName = cityName,
            advisory = advisory
        )
    }
}

/**
 * Native [SearchTemplate] for finding and selecting a city on Android Auto.
 */
class WeatherCitySearchScreen(
    carContext: CarContext,
    private val listItemLimit: Int,
    private val onCityPicked: (SavedCity) -> Unit
) : Screen(carContext) {

    private val repository = WeatherRepository.getInstance(carContext.applicationContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var results: List<SavedCity> = emptyList()
    private var isSearching: Boolean = false
    private var searchJob: Job? = null

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                searchJob?.cancel()
                scope.cancel()
            }
        })
    }

    private fun runSearch(query: String, immediate: Boolean = false) {
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            results = emptyList()
            isSearching = false
            invalidate()
            return
        }
        searchJob = scope.launch {
            if (!immediate) delay(300L)
            isSearching = true
            invalidate()
            results = runCatching { repository.searchCities(trimmed) }.getOrDefault(emptyList())
            isSearching = false
            invalidate()
        }
    }

    override fun onGetTemplate(): Template {
        val builder = SearchTemplate.Builder(object : SearchTemplate.SearchCallback {
            override fun onSearchTextChanged(searchText: String) {
                runSearch(searchText, immediate = false)
            }

            override fun onSearchSubmitted(searchText: String) {
                runSearch(searchText, immediate = true)
            }
        })
            .setHeaderAction(Action.BACK)
            .setSearchHint("Rechercher une ville")

        if (isSearching) {
            builder.setLoading(true)
        } else {
            val maxItems = listItemLimit.coerceIn(1, WeatherCarFormatter.MAX_ITEMS)
            val listBuilder = ItemList.Builder()
                .setNoItemsMessage("Aucun résultat.")
            results.take(maxItems).forEach { city ->
                val shortTitle = if (city.country.isNotBlank()) {
                    "${city.name} · ${city.country}"
                } else {
                    city.name
                }
                listBuilder.addItem(
                    Row.Builder()
                        .setTitle(shortTitle)
                        .setImage(
                            WeatherCarFormatter.icon(carContext, R.drawable.ic_car_tab_cities),
                            Row.IMAGE_TYPE_SMALL
                        )
                        .setOnClickListener { onCityPicked(city) }
                        .build()
                )
            }
            builder.setItemList(listBuilder.build())
        }

        return builder.build()
    }
}
