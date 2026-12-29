package com.example.car

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarColor
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.SectionedItemList
import androidx.car.app.model.Template
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.data.model.DrivingRisk
import com.example.data.model.SavedCity
import com.example.data.model.WeatherPreferences
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WmoWeatherMapper
import com.example.data.repository.WeatherFormatters
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WeatherCarHomeScreen(carContext: CarContext) : Screen(carContext) {

    private val repository = WeatherRepository.getInstance(carContext)
    private var snapshot: WeatherSnapshot? = null
    private var prefs: WeatherPreferences? = null
    private var isLoading: Boolean = true
    private var errorMessage: String? = null

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                loadWeather(forceRefresh = false)
            }
        })
    }

    private fun loadWeather(forceRefresh: Boolean) {
        isLoading = true
        errorMessage = null
        invalidate()

        lifecycleScope.launch {
            runCatching {
                val currentPrefs = repository.preferencesFlow.first()
                prefs = currentPrefs
                val city = currentPrefs.savedCities.find { it.id == currentPrefs.selectedCityId }
                    ?: currentPrefs.savedCities.first()
                repository.fetchWeather(city, forceRefresh = forceRefresh)
            }.onSuccess { data ->
                snapshot = data
                isLoading = false
                invalidate()
            }.onFailure {
                errorMessage = "Connexion indisponible"
                isLoading = false
                invalidate()
            }
        }
    }

    override fun onGetTemplate(): Template {
        val currentPrefs = prefs
        val data = snapshot

        val actionStrip = ActionStrip.Builder()
            .addAction(
                Action.Builder()
                    .setTitle("Villes")
                    .setOnClickListener {
                        screenManager.push(WeatherCarCitiesScreen(carContext))
                    }
                    .build()
            )
            .addAction(
                Action.Builder()
                    .setTitle("Actualiser")
                    .setOnClickListener {
                        loadWeather(forceRefresh = true)
                    }
                    .build()
            )
            .build()

        val paneBuilder = Pane.Builder()

        when {
            isLoading && data == null -> {
                paneBuilder.setLoading(true)
            }
            data != null && currentPrefs != null -> {
                val temp = WeatherFormatters.formatTemp(data.currentTempC, currentPrefs.tempUnit)
                val feels = WeatherFormatters.formatTemp(data.feelsLikeC, currentPrefs.tempUnit)
                val maxT = WeatherFormatters.formatTemp(data.tempMaxTodayC, currentPrefs.tempUnit)
                val minT = WeatherFormatters.formatTemp(data.tempMinTodayC, currentPrefs.tempUnit)
                val wind = WeatherFormatters.formatWind(data.windSpeedKmh, currentPrefs.windUnit)
                val windDir = WeatherFormatters.compassDirectionFr(data.windDirectionDeg)
                val advisory = data.drivingAdvisory

                paneBuilder.addRow(
                    Row.Builder()
                        .setTitle("$temp  •  ${data.condition.labelFr}")
                        .addText("Ressenti $feels  •  Max $maxT / Min $minT")
                        .build()
                )
                paneBuilder.addRow(
                    Row.Builder()
                        .setTitle("Route : ${advisory.title}")
                        .addText(advisory.detail)
                        .build()
                )
                paneBuilder.addRow(
                    Row.Builder()
                        .setTitle("Vent $wind $windDir  •  Pluie ${data.precipitationProbNow}%")
                        .addText("Visibilité ${String.format("%.0f", data.visibilityKm)} km  •  UV ${data.uvIndex.toInt()}")
                        .build()
                )

                val buttonColor = when (advisory.risk) {
                    DrivingRisk.WARNING -> CarColor.RED
                    DrivingRisk.CAUTION -> CarColor.YELLOW
                    DrivingRisk.OPTIMAL -> CarColor.BLUE
                }

                paneBuilder.addAction(
                    Action.Builder()
                        .setTitle("Prévisions")
                        .setBackgroundColor(buttonColor)
                        .setOnClickListener {
                            screenManager.push(WeatherCarForecastScreen(carContext, data, currentPrefs))
                        }
                        .build()
                )
                paneBuilder.addAction(
                    Action.Builder()
                        .setTitle("Changer ville")
                        .setOnClickListener {
                            screenManager.push(WeatherCarCitiesScreen(carContext))
                        }
                        .build()
                )
            }
            else -> {
                paneBuilder.addRow(
                    Row.Builder()
                        .setTitle(errorMessage ?: "Météo indisponible")
                        .addText("Touchez Réessayer pour actualiser.")
                        .build()
                )
                paneBuilder.addAction(
                    Action.Builder()
                        .setTitle("Réessayer")
                        .setOnClickListener { loadWeather(forceRefresh = true) }
                        .build()
                )
            }
        }

        val title = data?.city?.name ?: "Météo Auto"
        return PaneTemplate.Builder(paneBuilder.build())
            .setTitle(title)
            .setHeaderAction(Action.APP_ICON)
            .setActionStrip(actionStrip)
            .build()
    }
}

class WeatherCarForecastScreen(
    carContext: CarContext,
    private val snapshot: WeatherSnapshot,
    private val prefs: WeatherPreferences
) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val hourlyListBuilder = ItemList.Builder()
        snapshot.hourly.take(6).forEach { hour ->
            val info = WmoWeatherMapper.map(hour.weatherCode, hour.isDay)
            val temp = WeatherFormatters.formatTemp(hour.tempC, prefs.tempUnit)
            hourlyListBuilder.addItem(
                Row.Builder()
                    .setTitle("${hour.hourLabel}  —  $temp")
                    .addText("${info.labelFr}  •  Pluie ${hour.precipitationProb}%")
                    .build()
            )
        }

        val dailyListBuilder = ItemList.Builder()
        snapshot.daily.take(5).forEach { day ->
            val info = WmoWeatherMapper.map(day.weatherCode, true)
            val maxT = WeatherFormatters.formatTemp(day.tempMaxC, prefs.tempUnit)
            val minT = WeatherFormatters.formatTemp(day.tempMinC, prefs.tempUnit)
            dailyListBuilder.addItem(
                Row.Builder()
                    .setTitle("${day.dayLabel}  —  $minT / $maxT")
                    .addText("${info.labelFr}  •  Pluie ${day.precipitationProb}%")
                    .build()
            )
        }

        return ListTemplate.Builder()
            .setTitle("Prévisions • ${snapshot.city.name}")
            .setHeaderAction(Action.BACK)
            .addSectionedList(SectionedItemList.create(hourlyListBuilder.build(), "Prochaines heures"))
            .addSectionedList(SectionedItemList.create(dailyListBuilder.build(), "Prochains jours"))
            .build()
    }
}

class WeatherCarCitiesScreen(carContext: CarContext) : Screen(carContext) {

    private val repository = WeatherRepository.getInstance(carContext)
    private var cities: List<SavedCity> = emptyList()
    private var selectedId: String = ""

    init {
        lifecycleScope.launch {
            val prefs = repository.preferencesFlow.first()
            cities = prefs.savedCities
            selectedId = prefs.selectedCityId
            invalidate()
        }
    }

    override fun onGetTemplate(): Template {
        val listBuilder = ItemList.Builder()
        cities.take(6).forEach { city ->
            val marker = if (city.id == selectedId) " (Active)" else ""
            val subtitle = listOfNotNull(
                city.region.takeIf { it.isNotBlank() },
                city.country.takeIf { it.isNotBlank() }
            ).joinToString(", ").ifBlank { "Ville enregistrée" }

            listBuilder.addItem(
                Row.Builder()
                    .setTitle("${city.name}$marker")
                    .addText(subtitle)
                    .setOnClickListener {
                        lifecycleScope.launch {
                            repository.preferencesRepository.selectCity(city.id)
                            screenManager.pop()
                        }
                    }
                    .build()
            )
        }

        return ListTemplate.Builder()
            .setTitle("Lieux enregistrés")
            .setHeaderAction(Action.BACK)
            .setSingleList(listBuilder.build())
            .build()
    }
}
