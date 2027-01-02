package com.example

import android.content.Context
import androidx.car.app.model.Action
import androidx.car.app.model.GridItem
import androidx.car.app.model.GridTemplate
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.TabTemplate
import androidx.test.core.app.ApplicationProvider
import com.example.car.CarWeatherCallbacks
import com.example.car.CarWeatherTab
import com.example.car.CarWeatherUiModel
import com.example.car.WeatherCarFormatter
import com.example.car.WeatherCarTemplateBuilder
import com.example.data.model.AirQualityData
import com.example.data.model.DailyForecastItem
import com.example.data.model.DefaultCities
import com.example.data.model.HourlyForecastItem
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherPreferences
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WindUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WeatherCarTemplateTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    private fun sampleSnapshot(
        weatherCode: Int = 0,
        visibilityKm: Double = 10.0,
        windSpeedKmh: Double = 12.0,
        currentTempC: Double = 18.0
    ): WeatherSnapshot {
        val city = DefaultCities.all.first()
        val hourly = (0 until 10).map { i ->
            HourlyForecastItem(
                isoTime = "2027-01-02T${(14 + i).toString().padStart(2, '0')}:00",
                hourLabel = "${(14 + i).toString().padStart(2, '0')}:00",
                tempC = 18.0 - i,
                precipitationProb = if (i == 0) 20 else i * 5,
                precipitationMm = 0.0,
                weatherCode = weatherCode,
                isDay = true,
                windKmh = windSpeedKmh,
                uvIndex = 2.0
            )
        }
        val daily = listOf("Auj.", "Dim", "Lun", "Mar", "Mer", "Jeu", "Ven", "Sam").mapIndexed { i, lbl ->
            DailyForecastItem(
                dateIso = "2027-01-0${i + 2}",
                dayLabel = lbl,
                weatherCode = weatherCode,
                tempMaxC = 19.0 + i,
                tempMinC = 12.0,
                precipitationProb = 10 + i * 5,
                precipitationSumMm = 0.0,
                windMaxKmh = windSpeedKmh,
                uvMax = 3.0,
                sunriseIso = "2027-01-02T08:30",
                sunsetIso = "2027-01-02T17:15"
            )
        }
        return WeatherSnapshot(
            city = city,
            currentTempC = currentTempC,
            feelsLikeC = 17.0,
            tempMaxTodayC = 19.0,
            tempMinTodayC = 12.0,
            humidityPercent = 55,
            dewPointC = 9.0,
            windSpeedKmh = windSpeedKmh,
            windGustsKmh = windSpeedKmh + 4.0,
            windDirectionDeg = 315,
            pressureHpa = 1018.0,
            visibilityKm = visibilityKm,
            cloudCoverPercent = 10,
            precipitationMm = 0.0,
            precipitationProbNow = 20,
            uvIndex = 2.0,
            weatherCode = weatherCode,
            isDay = true,
            sunriseIso = "2027-01-02T08:30",
            sunsetIso = "2027-01-02T17:15",
            localTimeIso = "2027-01-02T14:00",
            timezone = "Europe/Paris",
            hourly = hourly,
            daily = daily,
            airQuality = AirQualityData(europeanAqi = 28, pm25 = 6.0, pm10 = 12.0, ozone = 48.0, no2 = 14.0),
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    private fun samplePrefs(
        tempUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
        windUnit: WindUnit = WindUnit.KMH
    ): WeatherPreferences = WeatherPreferences(
        savedCities = DefaultCities.all,
        selectedCityId = DefaultCities.all.first().id,
        tempUnit = tempUnit,
        windUnit = windUnit
    )

    @Test
    fun `tabTemplate exposes four icon tabs with no refresh button`() {
        val model = CarWeatherUiModel(
            activeTab = CarWeatherTab.NOW,
            preferences = samplePrefs(),
            selectedSnapshot = sampleSnapshot(),
            isLoading = false
        )
        val template = WeatherCarTemplateBuilder.buildRootTemplate(
            context = context,
            model = model,
            supportsTabs = true,
            callbacks = CarWeatherCallbacks()
        ) as TabTemplate

        assertEquals(Action.APP_ICON, template.headerAction)
        assertEquals(4, template.tabs.size)
        assertEquals(
            listOf("Maintenant", "Heures", "Jours", "Villes"),
            template.tabs.map { it.title.toString() }
        )
        assertEquals("tab_now", template.activeTabContentId)
        assertTrue(template.tabContents?.template is GridTemplate)
    }

    @Test
    fun `now gridTemplate shows six tiles max, city title, and hides alert when optimal`() {
        val snap = sampleSnapshot(weatherCode = 0, visibilityKm = 10.0, windSpeedKmh = 12.0)
        val grid = WeatherCarTemplateBuilder.buildNowGridTemplate(
            context = context,
            snapshot = snap,
            preferences = samplePrefs(),
            gridItemLimit = 12,
            embeddedInTabs = false,
            callbacks = CarWeatherCallbacks()
        )

        assertEquals("Paris", grid.header?.title?.toString())
        val items = grid.singleList?.items.orEmpty().filterIsInstance<GridItem>()
        assertEquals(6, items.size)
        assertEquals("Paris · 18°", items[0].title?.toString())
        assertEquals("Ensoleillé", items[0].text?.toString())
        assertFalse(items[0].text?.toString().orEmpty().contains("⚠"))
        assertEquals("17°", items[1].title?.toString())
        assertEquals("Ressenti", items[1].text?.toString())
        assertEquals("20 %", items[2].title?.toString())
        assertEquals("Pluie", items[2].text?.toString())
        assertEquals("12 km/h", items[3].title?.toString())
        assertEquals("10 km", items[4].title?.toString())
        assertEquals("28", items[5].title?.toString())
        assertEquals("Bonne", items[5].text?.toString())
    }

    @Test
    fun `now gridTemplate shows driving alert only when risk is non-optimal and respects host limit`() {
        val stormSnap = sampleSnapshot(weatherCode = 95, visibilityKm = 1.5, windSpeedKmh = 60.0)
        val grid = WeatherCarTemplateBuilder.buildNowGridTemplate(
            context = context,
            snapshot = stormSnap,
            preferences = samplePrefs(windUnit = WindUnit.MPH),
            gridItemLimit = 4,
            embeddedInTabs = false,
            callbacks = CarWeatherCallbacks()
        )

        assertTrue(grid.header?.title?.toString().orEmpty().contains("⚠ Orage"))
        val items = grid.singleList?.items.orEmpty().filterIsInstance<GridItem>()
        assertEquals(4, items.size)
        assertTrue(items[0].text?.toString().orEmpty().contains("⚠ Orage"))
        assertTrue(items[3].title?.toString().orEmpty().endsWith("mph"))
    }

    @Test
    fun `hourly and daily listTemplates use single line per row and max 6 items`() {
        val snap = sampleSnapshot()
        val hourlyList = WeatherCarTemplateBuilder.buildHourlyListTemplate(
            context = context,
            snapshot = snap,
            preferences = samplePrefs(),
            listItemLimit = 10,
            embeddedInTabs = true,
            callbacks = CarWeatherCallbacks()
        )
        val hourlyRows = hourlyList.singleList?.items.orEmpty().filterIsInstance<Row>()
        assertEquals(6, hourlyRows.size)
        assertEquals("14:00 · 18° · Pluie 20 %", hourlyRows[0].title?.toString())
        assertTrue(hourlyRows.all { it.texts.isEmpty() })

        val dailyList = WeatherCarTemplateBuilder.buildDailyListTemplate(
            context = context,
            snapshot = snap,
            preferences = samplePrefs(),
            listItemLimit = 5,
            embeddedInTabs = true,
            callbacks = CarWeatherCallbacks()
        )
        val dailyRows = dailyList.singleList?.items.orEmpty().filterIsInstance<Row>()
        assertEquals(5, dailyRows.size)
        assertEquals("Auj. · 12°/19° · Pluie 10 %", dailyRows[0].title?.toString())
        assertTrue(dailyRows.all { it.texts.isEmpty() })
    }

    @Test
    fun `cities listTemplate includes search row and respects max 6 items`() {
        val snap = sampleSnapshot()
        val model = CarWeatherUiModel(
            activeTab = CarWeatherTab.CITIES,
            preferences = samplePrefs(),
            selectedSnapshot = snap,
            citySnapshots = mapOf(snap.city.id to snap),
            isLoading = false,
            listItemLimit = 6
        )
        val list = WeatherCarTemplateBuilder.buildCitiesListTemplate(
            context = context,
            model = model,
            embeddedInTabs = true,
            callbacks = CarWeatherCallbacks()
        )
        val rows = list.singleList?.items.orEmpty().filterIsInstance<Row>()
        assertEquals(5, rows.size) // 4 default cities + 1 search row
        assertEquals("✓ Paris · 18°", rows[0].title?.toString())
        assertEquals("Rechercher une ville", rows.last().title?.toString())
        assertTrue(rows.all { it.texts.isEmpty() })
    }

    @Test
    fun `loading template has no actions and error template has only retry`() {
        val loading = WeatherCarTemplateBuilder.buildRootTemplate(
            context = context,
            model = CarWeatherUiModel(preferences = samplePrefs(), selectedSnapshot = null, isLoading = true),
            supportsTabs = true,
            callbacks = CarWeatherCallbacks()
        ) as MessageTemplate
        assertTrue(loading.isLoading)
        assertTrue(loading.actions.isEmpty())

        val error = WeatherCarTemplateBuilder.buildRootTemplate(
            context = context,
            model = CarWeatherUiModel(
                preferences = samplePrefs(),
                selectedSnapshot = null,
                isLoading = false,
                errorMessage = "Connexion indisponible."
            ),
            supportsTabs = true,
            callbacks = CarWeatherCallbacks()
        ) as MessageTemplate
        assertEquals(1, error.actions.size)
        assertEquals("Réessayer", error.actions[0].title?.toString())
    }

    @Test
    fun `fallback mode without TabTemplate returns GridTemplate with menu action and 15 min interval`() {
        val template = WeatherCarTemplateBuilder.buildRootTemplate(
            context = context,
            model = CarWeatherUiModel(
                activeTab = CarWeatherTab.NOW,
                preferences = samplePrefs(),
                selectedSnapshot = sampleSnapshot(),
                isLoading = false
            ),
            supportsTabs = false,
            callbacks = CarWeatherCallbacks()
        )
        assertTrue(template is GridTemplate)
        val grid = template as GridTemplate
        assertEquals("Paris", grid.header?.title?.toString())
        assertEquals(1, grid.header?.endHeaderActions?.size)
        assertEquals(15L * 60L * 1000L, WeatherCarFormatter.AUTO_REFRESH_INTERVAL_MS)
        assertEquals("6 mi", WeatherCarFormatter.formatVisibility(10.0, WindUnit.MPH))
        assertEquals("10 km", WeatherCarFormatter.formatVisibility(10.0, WindUnit.KMH))

        val menu = WeatherCarTemplateBuilder.buildTabFallbackMenuTemplate(
            context = context,
            activeTab = CarWeatherTab.NOW,
            listItemLimit = 6,
            onSelectTab = {}
        ) as ListTemplate
        assertEquals(4, menu.singleList?.items.orEmpty().size)
    }
}
