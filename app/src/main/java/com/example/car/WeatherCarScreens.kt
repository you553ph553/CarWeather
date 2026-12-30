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
import androidx.car.app.model.CarIcon
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.ParkedOnlyOnClickListener
import androidx.car.app.model.Row
import androidx.car.app.model.SectionedItemList
import androidx.car.app.model.Template
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.MainActivity
import com.example.R
import com.example.data.model.DefaultCities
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
 *
 * Strictly complies with Car App Library ActionStrip constraints:
 * max 2 actions total, max 1 action with a custom text title (additional actions are icon-only).
 */
class WeatherCarHomeScreen(carContext: CarContext) : Screen(carContext) {

    private val repository = WeatherRepository.getInstance(carContext)
    private var snapshot: WeatherSnapshot? = null
    private var prefs: WeatherPreferences? = null
    private var isLoading: Boolean = true
    private var errorMessage: String? = null

    init {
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
                    ?: currentPrefs.savedCities.firstOrNull()
                    ?: DefaultCities.all.first()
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
        return try {
            buildHomeTemplate()
        } catch (t: Throwable) {
            PaneTemplate.Builder(
                Pane.Builder()
                    .addRow(
                        Row.Builder()
                            .setTitle("Météo Auto")
                            .addText("Réessayer dans un instant.")
                            .build()
                    )
                    .addAction(
                        Action.Builder()
                            .setTitle("Réessayer")
                            .setOnClickListener { loadWeather(forceRefresh = true) }
                            .build()
                    )
                    .build()
            )
                .setTitle("Météo Auto")
                .setHeaderAction(Action.APP_ICON)
                .build()
        }
    }

    private fun buildHomeTemplate(): Template {
        val currentPrefs = prefs
        val data = snapshot

        val refreshIcon = runCatching {
            CarIcon.Builder(IconCompat.createWithResource(carContext, R.drawable.ic_car_refresh))
                .setTint(CarColor.DEFAULT)
                .build()
        }.getOrNull()

        // Strictly max 2 actions, max 1 with a custom text title (ACTIONS_CONSTRAINTS_SIMPLE)
        val actionStripBuilder = ActionStrip.Builder()
        if (refreshIcon != null) {
            actionStripBuilder.addAction(
                Action.Builder()
                    .setIcon(refreshIcon)
                    .setOnClickListener {
                        loadWeather(forceRefresh = true)
                    }
                    .build()
            )
        }
        actionStripBuilder.addAction(
            Action.Builder()
                .setTitle("Mobile")
                .setOnClickListener(
                    ParkedOnlyOnClickListener.create {
                        runCatching {
                            val launch = Intent(carContext, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            carContext.startActivity(launch)
                            CarToast.makeText(carContext, "Ouverture sur téléphone", CarToast.LENGTH_SHORT).show()
                        }
                    }
                )
                .build()
        )
        val actionStrip = actionStripBuilder.build()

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
        }.getOrDefault(6).coerceAtLeast(2)

        val hourlyCount = (listLimit / 2).coerceIn(1, 6)
        val dailyCount = (listLimit - hourlyCount).coerceIn(1, 5)

        val hourlyItems = snapshot.hourly.take(hourlyCount)
        val dailyItems = snapshot.daily.take(dailyCount)

        val templateBuilder = ListTemplate.Builder()
            .setTitle("Prévisions • ${snapshot.city.name}")
            .setHeaderAction(Action.BACK)

        if (hourlyItems.isNotEmpty()) {
            val hourlyListBuilder = ItemList.Builder()
            hourlyItems.forEach { hour ->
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
            templateBuilder.addSectionedList(
                SectionedItemList.create(hourlyListBuilder.build(), "Prochaines heures")
            )
        }

        if (dailyItems.isNotEmpty()) {
            val dailyListBuilder = ItemList.Builder()
            dailyItems.forEach { day ->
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
            templateBuilder.addSectionedList(
                SectionedItemList.create(dailyListBuilder.build(), "Prochains jours")
            )
        }

        if (hourlyItems.isEmpty() && dailyItems.isEmpty()) {
            templateBuilder.setSingleList(
                ItemList.Builder()
                    .addItem(
                        Row.Builder()
                            .setTitle("Aucune prévision disponible")
                            .addText("Revenez en arrière pour actualiser.")
                            .build()
                    )
                    .build()
            )
        }

        return templateBuilder.build()
    }
}

/**
 * Rotary-navigable city selector screen. Single rotation step moves between rows; press selects.
 */
class WeatherCarCitiesScreen(carContext: CarContext) : Screen(carContext) {

    private val repository = WeatherRepository.getInstance(carContext)
    private var cities: List<SavedCity> = emptyList()
    private var selectedId: String = ""
    private var isLoading: Boolean = true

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
            runCatching {
                val prefs = repository.preferencesFlow.first()
                cities = prefs.savedCities
                selectedId = prefs.selectedCityId
            }
            isLoading = false
            invalidate()
        }
    }

    override fun onGetTemplate(): Template {
        val builder = ListTemplate.Builder()
            .setTitle("Lieux enregistrés")
            .setHeaderAction(Action.BACK)

        if (isLoading) {
            return builder.setLoading(true).build()
        }

        val maxItems = runCatching {
            carContext.getCarService(ConstraintManager::class.java)
                .getContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_LIST)
        }.getOrDefault(6).coerceIn(1, 6)

        val listBuilder = ItemList.Builder()
        if (cities.isEmpty()) {
            listBuilder.addItem(
                Row.Builder()
                    .setTitle("Aucune ville enregistrée")
                    .addText("Ajoutez des villes depuis l'application mobile.")
                    .build()
            )
        } else {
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
                                runCatching {
                                    repository.preferencesRepository.selectCity(city.id)
                                }
                                screenManager.pop()
                            }
                        }
                        .build()
                )
            }
        }

        return builder
            .setSingleList(listBuilder.build())
            .build()
    }
}
