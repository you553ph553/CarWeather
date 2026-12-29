package com.example.car

import android.content.Intent
import androidx.activity.OnBackPressedCallback
import androidx.car.app.CarContext
import androidx.car.app.CarToast
import androidx.car.app.Screen
import androidx.car.app.constraints.ConstraintManager
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarColor
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.ParkedOnlyOnClickListener
import androidx.car.app.model.Row
import androidx.car.app.model.SectionedItemList
import androidx.car.app.model.Template
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.MainActivity
import com.example.data.model.DrivingRisk
import com.example.data.model.SavedCity
import com.example.data.model.WeatherPreferences
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WmoWeatherMapper
import com.example.data.repository.WeatherFormatters
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Primary Android Auto screen using [PaneTemplate] so every control (ActionStrip + Pane actions)
 * is natively navigable with rotary controllers (Skoda Swing 3, MMI, iDrive) and D-pad nudges.
 */
class WeatherCarHomeScreen(carContext: CarContext) : Screen(carContext) {

    private val repository = WeatherRepository.getInstance(carContext)
    private var snapshot: WeatherSnapshot? = null
    private var prefs: WeatherPreferences? = null
    private var isLoading: Boolean = true
    private var errorMessage: String? = null

    init {
        // Explicit back-press callback for consistent physical BACK button behavior
        carContext.onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (screenManager.stackSize > 1) {
                        screenManager.pop()
                    } else {
                        isEnabled = false
                        carContext.onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )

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

        // Short labels keep rotary focus order clear and readable at a glance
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
            .addAction(
                Action.Builder()
                    .setTitle("Mobile")
                    // ParkedOnlyOnClickListener enforces driving-safety rules when opening the phone app
                    .setOnClickListener(
                        ParkedOnlyOnClickListener.create {
                            val launch = Intent(carContext, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            carContext.startActivity(launch)
                            CarToast.makeText(carContext, "Ouverture sur téléphone", CarToast.LENGTH_SHORT).show()
                        }
                    )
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

                // Keep Pane rows concise and non-nested (max 4 rows, safe for CarUxRestrictions)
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
                        .addText("Validez Réessayer pour actualiser.")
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

/**
 * Rotary-safe forecast screen respecting [ConstraintManager.CONTENT_LIMIT_TYPE_LIST] limits.
 */
class WeatherCarForecastScreen(
    carContext: CarContext,
    private val snapshot: WeatherSnapshot,
    private val prefs: WeatherPreferences
) : Screen(carContext) {

    init {
        carContext.onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    screenManager.pop()
                }
            }
        )
    }

    override fun onGetTemplate(): Template {
        val listLimit = runCatching {
            carContext.getCarService(ConstraintManager::class.java)
                .getContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_LIST)
        }.getOrDefault(6).coerceAtLeast(4)

        val hourlyCount = (listLimit / 2).coerceIn(3, 6)
        val dailyCount = (listLimit - hourlyCount).coerceIn(2, 5)

        val hourlyListBuilder = ItemList.Builder()
        snapshot.hourly.take(hourlyCount).forEach { hour ->
            val info = WmoWeatherMapper.map(hour.weatherCode, hour.isDay)
            val temp = WeatherFormatters.formatTemp(hour.tempC, prefs.tempUnit)
            hourlyListBuilder.addItem(
                Row.Builder()
                    .setTitle("${hour.hourLabel}  —  $temp")
                    .addText("${info.labelFr}  •  Pluie ${hour.precipitationProb}%")
                    .setOnClickListener {
                        CarToast.makeText(
                            carContext,
                            "${hour.hourLabel} : $temp (${info.labelFr})",
                            CarToast.LENGTH_SHORT
                        ).show()
                    }
                    .build()
            )
        }

        val dailyListBuilder = ItemList.Builder()
        snapshot.daily.take(dailyCount).forEach { day ->
            val info = WmoWeatherMapper.map(day.weatherCode, true)
            val maxT = WeatherFormatters.formatTemp(day.tempMaxC, prefs.tempUnit)
            val minT = WeatherFormatters.formatTemp(day.tempMinC, prefs.tempUnit)
            dailyListBuilder.addItem(
                Row.Builder()
                    .setTitle("${day.dayLabel}  —  $minT / $maxT")
                    .addText("${info.labelFr}  •  Pluie ${day.precipitationProb}%")
                    .setOnClickListener {
                        CarToast.makeText(
                            carContext,
                            "${day.dayLabel} : $minT / $maxT",
                            CarToast.LENGTH_SHORT
                        ).show()
                    }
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

/**
 * Rotary-navigable city selector screen. Single rotation step moves between rows; press selects.
 */
class WeatherCarCitiesScreen(carContext: CarContext) : Screen(carContext) {

    private val repository = WeatherRepository.getInstance(carContext)
    private var cities: List<SavedCity> = emptyList()
    private var selectedId: String = ""

    init {
        carContext.onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    screenManager.pop()
                }
            }
        )

        lifecycleScope.launch {
            val prefs = repository.preferencesFlow.first()
            cities = prefs.savedCities
            selectedId = prefs.selectedCityId
            invalidate()
        }
    }

    override fun onGetTemplate(): Template {
        val maxItems = runCatching {
            carContext.getCarService(ConstraintManager::class.java)
                .getContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_LIST)
        }.getOrDefault(6).coerceAtMost(6)

        val listBuilder = ItemList.Builder()
        cities.take(maxItems).forEach { city ->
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
