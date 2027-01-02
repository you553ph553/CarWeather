package com.example.car

import android.content.Context
import android.text.SpannableString
import android.text.Spanned
import androidx.annotation.DrawableRes
import androidx.car.app.annotations.RequiresCarApi
import androidx.car.app.model.Action
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarText
import androidx.car.app.model.ForegroundCarColorSpan
import androidx.car.app.model.GridItem
import androidx.car.app.model.GridTemplate
import androidx.car.app.model.Header
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Tab
import androidx.car.app.model.TabContents
import androidx.car.app.model.TabTemplate
import androidx.car.app.model.Template
import com.example.R
import com.example.data.model.DrivingAdvisory
import com.example.data.model.DrivingRisk
import com.example.data.model.SavedCity
import com.example.data.model.WeatherPreferences
import com.example.data.model.WeatherSnapshot
import com.example.data.repository.WeatherFormatters

enum class CarWeatherTab(
    val contentId: String,
    val title: String,
    @DrawableRes val iconRes: Int
) {
    NOW("tab_now", "Maintenant", R.drawable.ic_car_weather_sunny),
    HOURLY("tab_hourly", "Heures", R.drawable.ic_car_tab_hourly),
    DAILY("tab_daily", "Jours", R.drawable.ic_car_tab_daily),
    CITIES("tab_cities", "Villes", R.drawable.ic_car_tab_cities);

    companion object {
        fun fromContentId(id: String): CarWeatherTab {
            return entries.firstOrNull { it.contentId == id } ?: NOW
        }
    }
}

data class CarWeatherUiModel(
    val activeTab: CarWeatherTab = CarWeatherTab.NOW,
    val preferences: WeatherPreferences,
    val selectedSnapshot: WeatherSnapshot? = null,
    val citySnapshots: Map<String, WeatherSnapshot> = emptyMap(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val gridItemLimit: Int = WeatherCarFormatter.MAX_ITEMS,
    val listItemLimit: Int = WeatherCarFormatter.MAX_ITEMS
)

data class CarWeatherCallbacks(
    val onTabSelected: (CarWeatherTab) -> Unit = {},
    val onOpenTabMenu: () -> Unit = {},
    val onRetry: () -> Unit = {},
    val onOpenAlertDetail: (DrivingAdvisory) -> Unit = {},
    val onSelectCity: (SavedCity) -> Unit = {},
    val onOpenCitySearch: () -> Unit = {}
)

/**
 * Builds 100% native Android for Cars App Library templates without any Compose rendering:
 * - [TabTemplate] (API >= 6) with 4 icon tabs: Maintenant, Heures, Jours, Villes
 * - Clean standalone fallback ([GridTemplate] / [ListTemplate]) for API < 6 hosts
 * - Zero manual refresh button in headers or action strips; only "Réessayer" on the error screen
 */
object WeatherCarTemplateBuilder {

    fun buildRootTemplate(
        context: Context,
        model: CarWeatherUiModel,
        supportsTabs: Boolean,
        callbacks: CarWeatherCallbacks
    ): Template {
        return when {
            model.selectedSnapshot == null && model.isLoading -> buildLoadingTemplate()
            model.selectedSnapshot == null -> buildErrorTemplate(
                context = context,
                message = model.errorMessage ?: "Météo indisponible.",
                onRetry = callbacks.onRetry
            )
            supportsTabs -> buildTabbedTemplate(context, model, callbacks)
            else -> buildContentTemplate(
                context = context,
                model = model,
                callbacks = callbacks,
                embeddedInTabs = false
            )
        }
    }

    fun buildLoadingTemplate(): MessageTemplate {
        return MessageTemplate.Builder("Chargement météo…")
            .setLoading(true)
            .setHeaderAction(Action.APP_ICON)
            .build()
    }

    fun buildErrorTemplate(
        context: Context,
        message: String,
        onRetry: () -> Unit
    ): MessageTemplate {
        val retryAction = Action.Builder()
            .setTitle("Réessayer")
            .setOnClickListener { onRetry() }
            .build()

        return MessageTemplate.Builder(message.ifBlank { "Météo indisponible." })
            .setTitle("Météo Auto")
            .setIcon(WeatherCarFormatter.icon(context, R.drawable.ic_car_warning, CarColor.YELLOW))
            .setHeaderAction(Action.APP_ICON)
            .addAction(retryAction)
            .build()
    }

    fun buildAlertDetailTemplate(
        context: Context,
        cityName: String,
        advisory: DrivingAdvisory
    ): MessageTemplate {
        val color = if (advisory.risk == DrivingRisk.WARNING) CarColor.RED else CarColor.YELLOW
        return MessageTemplate.Builder(advisory.detail)
            .setTitle("$cityName · ${advisory.title}")
            .setIcon(WeatherCarFormatter.icon(context, R.drawable.ic_car_warning, color))
            .setHeaderAction(Action.BACK)
            .build()
    }

    fun buildTabFallbackMenuTemplate(
        context: Context,
        activeTab: CarWeatherTab,
        listItemLimit: Int,
        onSelectTab: (CarWeatherTab) -> Unit
    ): ListTemplate {
        val maxItems = listItemLimit.coerceIn(1, WeatherCarFormatter.MAX_ITEMS)
        val listBuilder = ItemList.Builder()
        CarWeatherTab.entries.take(maxItems).forEach { tab ->
            val label = if (tab == activeTab) "✓ ${tab.title}" else tab.title
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(label)
                    .setImage(WeatherCarFormatter.icon(context, tab.iconRes), Row.IMAGE_TYPE_SMALL)
                    .setOnClickListener { onSelectTab(tab) }
                    .build()
            )
        }
        val header = Header.Builder()
            .setTitle("Navigation")
            .setStartHeaderAction(Action.BACK)
            .build()

        return ListTemplate.Builder()
            .setHeader(header)
            .setSingleList(listBuilder.build())
            .build()
    }

    @RequiresCarApi(6)
    private fun buildTabbedTemplate(
        context: Context,
        model: CarWeatherUiModel,
        callbacks: CarWeatherCallbacks
    ): TabTemplate {
        val contentTemplate = buildContentTemplate(
            context = context,
            model = model,
            callbacks = callbacks,
            embeddedInTabs = true
        )

        val builder = TabTemplate.Builder(object : TabTemplate.TabCallback {
            override fun onTabSelected(tabContentId: String) {
                callbacks.onTabSelected(CarWeatherTab.fromContentId(tabContentId))
            }
        }).setHeaderAction(Action.APP_ICON)

        CarWeatherTab.entries.forEach { tab ->
            builder.addTab(
                Tab.Builder()
                    .setTitle(tab.title)
                    .setIcon(WeatherCarFormatter.icon(context, tab.iconRes))
                    .setContentId(tab.contentId)
                    .build()
            )
        }

        return builder
            .setActiveTabContentId(model.activeTab.contentId)
            .setTabContents(TabContents.Builder(contentTemplate).build())
            .build()
    }

    private fun buildContentTemplate(
        context: Context,
        model: CarWeatherUiModel,
        callbacks: CarWeatherCallbacks,
        embeddedInTabs: Boolean
    ): Template {
        val snapshot = requireNotNull(model.selectedSnapshot)
        return when (model.activeTab) {
            CarWeatherTab.NOW -> buildNowGridTemplate(
                context = context,
                snapshot = snapshot,
                preferences = model.preferences,
                gridItemLimit = model.gridItemLimit,
                embeddedInTabs = embeddedInTabs,
                callbacks = callbacks
            )
            CarWeatherTab.HOURLY -> buildHourlyListTemplate(
                context = context,
                snapshot = snapshot,
                preferences = model.preferences,
                listItemLimit = model.listItemLimit,
                embeddedInTabs = embeddedInTabs,
                callbacks = callbacks
            )
            CarWeatherTab.DAILY -> buildDailyListTemplate(
                context = context,
                snapshot = snapshot,
                preferences = model.preferences,
                listItemLimit = model.listItemLimit,
                embeddedInTabs = embeddedInTabs,
                callbacks = callbacks
            )
            CarWeatherTab.CITIES -> buildCitiesListTemplate(
                context = context,
                model = model,
                embeddedInTabs = embeddedInTabs,
                callbacks = callbacks
            )
        }
    }

    internal fun buildNowGridTemplate(
        context: Context,
        snapshot: WeatherSnapshot,
        preferences: WeatherPreferences,
        gridItemLimit: Int,
        embeddedInTabs: Boolean,
        callbacks: CarWeatherCallbacks
    ): GridTemplate {
        val tempUnit = preferences.tempUnit
        val windUnit = preferences.windUnit
        val advisory = snapshot.drivingAdvisory
        val alertShort = WeatherCarFormatter.shortAlertFr(advisory)
        val hasAlert = alertShort != null

        val primaryTitle = WeatherCarFormatter.formatPrimaryTileTitle(snapshot, tempUnit)
        val primaryText = if (hasAlert) {
            val alertText = "⚠ $alertShort"
            val colored = SpannableString(alertText)
            val tint = if (advisory.risk == DrivingRisk.WARNING) CarColor.RED else CarColor.YELLOW
            colored.setSpan(
                ForegroundCarColorSpan.create(tint),
                0,
                alertText.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            CarText.create(colored)
        } else {
            CarText.create(WeatherCarFormatter.shortConditionFr(snapshot.weatherCode, snapshot.isDay))
        }

        val primaryIconTint = when {
            advisory.risk == DrivingRisk.WARNING -> CarColor.RED
            advisory.risk == DrivingRisk.CAUTION -> CarColor.YELLOW
            else -> CarColor.DEFAULT
        }

        val tiles = listOf(
            GridItem.Builder()
                .setTitle(primaryTitle)
                .setText(primaryText)
                .setImage(
                    WeatherCarFormatter.icon(
                        context = context,
                        resId = if (hasAlert) R.drawable.ic_car_warning else WeatherCarFormatter.weatherIconRes(snapshot.weatherCode, snapshot.isDay),
                        tint = primaryIconTint
                    ),
                    GridItem.IMAGE_TYPE_ICON
                )
                .setOnClickListener {
                    if (hasAlert) {
                        callbacks.onOpenAlertDetail(advisory)
                    } else {
                        callbacks.onTabSelected(CarWeatherTab.HOURLY)
                    }
                }
                .build(),
            GridItem.Builder()
                .setTitle(WeatherFormatters.formatTemp(snapshot.feelsLikeC, tempUnit))
                .setText("Ressenti")
                .setImage(
                    WeatherCarFormatter.icon(context, R.drawable.ic_car_thermostat),
                    GridItem.IMAGE_TYPE_ICON
                )
                .setOnClickListener { callbacks.onTabSelected(CarWeatherTab.HOURLY) }
                .build(),
            GridItem.Builder()
                .setTitle("${snapshot.precipitationProbNow} %")
                .setText("Pluie")
                .setImage(
                    WeatherCarFormatter.icon(context, R.drawable.ic_car_rain_drop),
                    GridItem.IMAGE_TYPE_ICON
                )
                .setOnClickListener { callbacks.onTabSelected(CarWeatherTab.HOURLY) }
                .build(),
            GridItem.Builder()
                .setTitle(WeatherFormatters.formatWind(snapshot.windSpeedKmh, windUnit))
                .setText("Vent ${WeatherFormatters.compassDirectionFr(snapshot.windDirectionDeg)}")
                .setImage(
                    WeatherCarFormatter.icon(context, R.drawable.ic_car_wind),
                    GridItem.IMAGE_TYPE_ICON
                )
                .setOnClickListener { callbacks.onTabSelected(CarWeatherTab.HOURLY) }
                .build(),
            GridItem.Builder()
                .setTitle(WeatherCarFormatter.formatVisibility(snapshot.visibilityKm, windUnit))
                .setText("Visibilité")
                .setImage(
                    WeatherCarFormatter.icon(context, R.drawable.ic_car_visibility),
                    GridItem.IMAGE_TYPE_ICON
                )
                .setOnClickListener {
                    if (hasAlert) callbacks.onOpenAlertDetail(advisory)
                }
                .build(),
            GridItem.Builder()
                .setTitle(snapshot.airQuality?.europeanAqi?.toString() ?: "—")
                .setText(WeatherCarFormatter.shortAqiLabelFr(snapshot.airQuality))
                .setImage(
                    WeatherCarFormatter.icon(context, R.drawable.ic_car_air_quality),
                    GridItem.IMAGE_TYPE_ICON
                )
                .setOnClickListener { callbacks.onTabSelected(CarWeatherTab.DAILY) }
                .build()
        )

        val maxTiles = gridItemLimit.coerceIn(1, WeatherCarFormatter.MAX_ITEMS)
        val itemList = ItemList.Builder().apply {
            tiles.take(maxTiles).forEach { addItem(it) }
        }.build()

        val headerBuilder = Header.Builder()
            .setTitle(WeatherCarFormatter.formatNowGridTitle(snapshot))
        if (!embeddedInTabs) {
            headerBuilder
                .setStartHeaderAction(Action.APP_ICON)
                .addEndHeaderAction(buildFallbackMenuAction(context, callbacks.onOpenTabMenu))
        }

        return GridTemplate.Builder()
            .setHeader(headerBuilder.build())
            .setSingleList(itemList)
            .build()
    }

    internal fun buildHourlyListTemplate(
        context: Context,
        snapshot: WeatherSnapshot,
        preferences: WeatherPreferences,
        listItemLimit: Int,
        embeddedInTabs: Boolean,
        callbacks: CarWeatherCallbacks
    ): ListTemplate {
        val maxItems = listItemLimit.coerceIn(1, WeatherCarFormatter.MAX_ITEMS)
        val listBuilder = ItemList.Builder()
            .setNoItemsMessage("Aucune prévision.")

        snapshot.hourly.take(maxItems).forEach { item ->
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(WeatherCarFormatter.formatHourlyLine(item, preferences.tempUnit))
                    .setImage(
                        WeatherCarFormatter.icon(
                            context,
                            WeatherCarFormatter.weatherIconRes(item.weatherCode, item.isDay)
                        ),
                        Row.IMAGE_TYPE_SMALL
                    )
                    .build()
            )
        }

        val headerBuilder = Header.Builder()
            .setTitle("${snapshot.city.name} · Heures")
        if (!embeddedInTabs) {
            headerBuilder
                .setStartHeaderAction(Action.APP_ICON)
                .addEndHeaderAction(buildFallbackMenuAction(context, callbacks.onOpenTabMenu))
        }

        return ListTemplate.Builder()
            .setHeader(headerBuilder.build())
            .setSingleList(listBuilder.build())
            .build()
    }

    internal fun buildDailyListTemplate(
        context: Context,
        snapshot: WeatherSnapshot,
        preferences: WeatherPreferences,
        listItemLimit: Int,
        embeddedInTabs: Boolean,
        callbacks: CarWeatherCallbacks
    ): ListTemplate {
        val maxItems = listItemLimit.coerceIn(1, WeatherCarFormatter.MAX_ITEMS)
        val listBuilder = ItemList.Builder()
            .setNoItemsMessage("Aucune prévision.")

        snapshot.daily.take(maxItems).forEach { item ->
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(WeatherCarFormatter.formatDailyLine(item, preferences.tempUnit))
                    .setImage(
                        WeatherCarFormatter.icon(
                            context,
                            WeatherCarFormatter.weatherIconRes(item.weatherCode, isDay = true)
                        ),
                        Row.IMAGE_TYPE_SMALL
                    )
                    .build()
            )
        }

        val headerBuilder = Header.Builder()
            .setTitle("${snapshot.city.name} · Jours")
        if (!embeddedInTabs) {
            headerBuilder
                .setStartHeaderAction(Action.APP_ICON)
                .addEndHeaderAction(buildFallbackMenuAction(context, callbacks.onOpenTabMenu))
        }

        return ListTemplate.Builder()
            .setHeader(headerBuilder.build())
            .setSingleList(listBuilder.build())
            .build()
    }

    internal fun buildCitiesListTemplate(
        context: Context,
        model: CarWeatherUiModel,
        embeddedInTabs: Boolean,
        callbacks: CarWeatherCallbacks
    ): ListTemplate {
        val maxItems = model.listItemLimit.coerceIn(1, WeatherCarFormatter.MAX_ITEMS)
        val includeSearchRow = maxItems > 1
        val maxCities = if (includeSearchRow) maxItems - 1 else maxItems

        val listBuilder = ItemList.Builder()
            .setNoItemsMessage("Aucune ville.")

        model.preferences.savedCities.take(maxCities).forEach { city ->
            val isSelected = city.id == model.preferences.selectedCityId
            val snapshot = model.citySnapshots[city.id]
            val iconRes = if (snapshot != null) {
                WeatherCarFormatter.weatherIconRes(snapshot.weatherCode, snapshot.isDay)
            } else {
                R.drawable.ic_car_tab_cities
            }
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(
                        WeatherCarFormatter.formatCityLine(
                            city = city,
                            snapshot = snapshot,
                            isSelected = isSelected,
                            tempUnit = model.preferences.tempUnit
                        )
                    )
                    .setImage(WeatherCarFormatter.icon(context, iconRes), Row.IMAGE_TYPE_SMALL)
                    .setOnClickListener { callbacks.onSelectCity(city) }
                    .build()
            )
        }

        if (includeSearchRow) {
            listBuilder.addItem(
                Row.Builder()
                    .setTitle("Rechercher une ville")
                    .setImage(
                        WeatherCarFormatter.icon(context, R.drawable.ic_car_search),
                        Row.IMAGE_TYPE_SMALL
                    )
                    .setOnClickListener { callbacks.onOpenCitySearch() }
                    .build()
            )
        }

        val headerBuilder = Header.Builder()
            .setTitle("Villes")
        if (!embeddedInTabs) {
            headerBuilder
                .setStartHeaderAction(Action.APP_ICON)
                .addEndHeaderAction(buildFallbackMenuAction(context, callbacks.onOpenTabMenu))
        }

        return ListTemplate.Builder()
            .setHeader(headerBuilder.build())
            .setSingleList(listBuilder.build())
            .build()
    }

    private fun buildFallbackMenuAction(context: Context, onClick: () -> Unit): Action {
        return Action.Builder()
            .setIcon(WeatherCarFormatter.icon(context, R.drawable.ic_car_menu))
            .setOnClickListener { onClick() }
            .build()
    }
}
