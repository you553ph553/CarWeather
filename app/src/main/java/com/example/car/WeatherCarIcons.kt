package com.example.car

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarIcon
import androidx.core.graphics.drawable.IconCompat
import com.example.R
import com.example.data.model.AirQualityData
import com.example.data.model.DailyForecastItem
import com.example.data.model.DrivingAdvisory
import com.example.data.model.DrivingRisk
import com.example.data.model.HourlyForecastItem
import com.example.data.model.SavedCity
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WeatherVisualType
import com.example.data.model.WindUnit
import com.example.data.model.WmoWeatherMapper
import com.example.data.repository.WeatherFormatters
import kotlin.math.roundToInt

/**
 * Pure icon resolver, short French labels, and single-line formatters for the native
 * Android for Cars App Library UI. Keeps every string concise, scannable, and free of duplicates.
 */
object WeatherCarFormatter {

    const val MAX_ITEMS = 6
    const val AUTO_REFRESH_INTERVAL_MS = 15L * 60L * 1000L

    @DrawableRes
    fun weatherIconRes(weatherCode: Int, isDay: Boolean): Int {
        return when (WmoWeatherMapper.map(weatherCode, isDay).visualType) {
            WeatherVisualType.CLEAR_DAY -> R.drawable.ic_car_weather_sunny
            WeatherVisualType.CLEAR_NIGHT -> R.drawable.ic_car_weather_night
            WeatherVisualType.PARTLY_CLOUDY_DAY,
            WeatherVisualType.PARTLY_CLOUDY_NIGHT -> R.drawable.ic_car_weather_partly_cloudy
            WeatherVisualType.CLOUDY -> R.drawable.ic_car_weather_cloudy
            WeatherVisualType.FOG -> R.drawable.ic_car_weather_fog
            WeatherVisualType.DRIZZLE,
            WeatherVisualType.RAIN,
            WeatherVisualType.HEAVY_RAIN -> R.drawable.ic_car_weather_rain
            WeatherVisualType.SNOW -> R.drawable.ic_car_weather_snow
            WeatherVisualType.THUNDERSTORM -> R.drawable.ic_car_weather_storm
        }
    }

    fun shortConditionFr(weatherCode: Int, isDay: Boolean): String {
        return when (weatherCode) {
            0 -> if (isDay) "Ensoleillé" else "Dégagé"
            1 -> if (isDay) "Dégagé" else "Nuit claire"
            2 -> "Peu nuageux"
            3 -> "Couvert"
            45, 48 -> "Brouillard"
            51, 53, 55, 56, 57 -> "Bruine"
            61, 80 -> "Pluie faible"
            63, 66, 81 -> "Pluie"
            65, 67, 82 -> "Forte pluie"
            71 -> "Neige faible"
            73, 75, 77, 85, 86 -> "Neige"
            95, 96, 99 -> "Orage"
            else -> "Nuageux"
        }
    }

    fun shortAlertFr(advisory: DrivingAdvisory): String? {
        if (advisory.risk == DrivingRisk.OPTIMAL) return null
        return when {
            advisory.title.contains("orage", ignoreCase = true) -> "Orage"
            advisory.title.contains("verglas", ignoreCase = true) -> "Verglas"
            advisory.title.contains("visibilité", ignoreCase = true) -> "Brouillard"
            advisory.title.contains("humide", ignoreCase = true) -> "Pluie"
            advisory.title.contains("rafales", ignoreCase = true) -> "Vent fort"
            advisory.title.contains("adhérence", ignoreCase = true) -> "Glissant"
            else -> "Prudence"
        }
    }

    fun shortAqiLabelFr(aqi: AirQualityData?): String {
        if (aqi == null) return "Air"
        return when {
            aqi.europeanAqi <= 20 -> "Excellente"
            aqi.europeanAqi <= 40 -> "Bonne"
            aqi.europeanAqi <= 60 -> "Moyenne"
            aqi.europeanAqi <= 80 -> "Dégradée"
            else -> "Mauvaise"
        }
    }

    fun formatVisibility(visibilityKm: Double, windUnit: WindUnit): String {
        return if (windUnit == WindUnit.MPH) {
            "${(visibilityKm * 0.621371).roundToInt()} mi"
        } else {
            "${visibilityKm.roundToInt()} km"
        }
    }

    fun formatNowGridTitle(snapshot: WeatherSnapshot): String {
        val alert = shortAlertFr(snapshot.drivingAdvisory)
        return if (alert != null) {
            "${snapshot.city.name} · ⚠ $alert"
        } else {
            snapshot.city.name
        }
    }

    fun formatPrimaryTileTitle(snapshot: WeatherSnapshot, tempUnit: TemperatureUnit): String {
        val temp = WeatherFormatters.formatTemp(snapshot.currentTempC, tempUnit)
        return "${snapshot.city.name} · $temp"
    }

    fun formatPrimaryTileSubtitle(snapshot: WeatherSnapshot): String {
        val alert = shortAlertFr(snapshot.drivingAdvisory)
        return if (alert != null) {
            "⚠ $alert"
        } else {
            shortConditionFr(snapshot.weatherCode, snapshot.isDay)
        }
    }

    /**
     * Single-line hourly row format, e.g. "14:00 · 18° · Pluie 20 %".
     */
    fun formatHourlyLine(item: HourlyForecastItem, tempUnit: TemperatureUnit): String {
        val temp = WeatherFormatters.formatTemp(item.tempC, tempUnit)
        return "${item.hourLabel} · $temp · Pluie ${item.precipitationProb} %"
    }

    /**
     * Single-line daily row format, e.g. "Mar · 12°/19° · Pluie 10 %".
     */
    fun formatDailyLine(item: DailyForecastItem, tempUnit: TemperatureUnit): String {
        val min = WeatherFormatters.formatTemp(item.tempMinC, tempUnit)
        val max = WeatherFormatters.formatTemp(item.tempMaxC, tempUnit)
        return "${item.dayLabel} · $min/$max · Pluie ${item.precipitationProb} %"
    }

    /**
     * Single-line saved city row format, e.g. "✓ Paris · 18°" or "Lyon".
     */
    fun formatCityLine(
        city: SavedCity,
        snapshot: WeatherSnapshot?,
        isSelected: Boolean,
        tempUnit: TemperatureUnit
    ): String {
        val prefix = if (isSelected) "✓ " else ""
        return if (snapshot != null) {
            val temp = WeatherFormatters.formatTemp(snapshot.currentTempC, tempUnit)
            "$prefix${city.name} · $temp"
        } else {
            "$prefix${city.name}"
        }
    }

    fun icon(
        context: Context,
        @DrawableRes resId: Int,
        tint: CarColor = CarColor.DEFAULT
    ): CarIcon {
        val compat = IconCompat.createWithResource(context, resId)
        return CarIcon.Builder(compat)
            .setTint(tint)
            .build()
    }
}
