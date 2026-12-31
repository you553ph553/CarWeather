package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class WeatherVisualType {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY_DAY,
    PARTLY_CLOUDY_NIGHT,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN,
    HEAVY_RAIN,
    SNOW,
    THUNDERSTORM
}

enum class SkyMood(
    @DrawableRes val backgroundRes: Int
) {
    SUNNY_DAY(R.drawable.img_sky_sunny_day_1798541029552),
    CLOUDY_DAY(R.drawable.img_sky_cloudy_1798541028804),
    RAINY(R.drawable.img_sky_rainy_1798541030535),
    NIGHT_CLEAR(R.drawable.img_sky_night_clear_1798541030798)
}

enum class DrivingRisk {
    OPTIMAL,
    CAUTION,
    WARNING
}

data class DrivingAdvisory(
    val risk: DrivingRisk,
    val title: String,
    val detail: String
)

data class WeatherConditionInfo(
    val code: Int,
    val labelFr: String,
    val visualType: WeatherVisualType,
    val skyMood: SkyMood
)

object WmoWeatherMapper {
    fun map(code: Int, isDay: Boolean): WeatherConditionInfo {
        return when (code) {
            0 -> WeatherConditionInfo(
                code = code,
                labelFr = if (isDay) "Ensoleillé" else "Ciel dégagé",
                visualType = if (isDay) WeatherVisualType.CLEAR_DAY else WeatherVisualType.CLEAR_NIGHT,
                skyMood = if (isDay) SkyMood.SUNNY_DAY else SkyMood.NIGHT_CLEAR
            )
            1 -> WeatherConditionInfo(
                code = code,
                labelFr = if (isDay) "Majoritairement dégagé" else "Nuit claire",
                visualType = if (isDay) WeatherVisualType.CLEAR_DAY else WeatherVisualType.CLEAR_NIGHT,
                skyMood = if (isDay) SkyMood.SUNNY_DAY else SkyMood.NIGHT_CLEAR
            )
            2 -> WeatherConditionInfo(
                code = code,
                labelFr = "Partiellement nuageux",
                visualType = if (isDay) WeatherVisualType.PARTLY_CLOUDY_DAY else WeatherVisualType.PARTLY_CLOUDY_NIGHT,
                skyMood = if (isDay) SkyMood.SUNNY_DAY else SkyMood.NIGHT_CLEAR
            )
            3 -> WeatherConditionInfo(
                code = code,
                labelFr = "Couvert",
                visualType = WeatherVisualType.CLOUDY,
                skyMood = if (isDay) SkyMood.CLOUDY_DAY else SkyMood.NIGHT_CLEAR
            )
            45, 48 -> WeatherConditionInfo(
                code = code,
                labelFr = if (code == 48) "Brouillard givrant" else "Brouillard",
                visualType = WeatherVisualType.FOG,
                skyMood = SkyMood.CLOUDY_DAY
            )
            51, 53, 55, 56, 57 -> WeatherConditionInfo(
                code = code,
                labelFr = "Bruine légère",
                visualType = WeatherVisualType.DRIZZLE,
                skyMood = SkyMood.RAINY
            )
            61, 63, 66, 80, 81 -> WeatherConditionInfo(
                code = code,
                labelFr = when (code) {
                    61, 80 -> "Pluie faible"
                    66 -> "Pluie verglaçante"
                    else -> "Pluie modérée"
                },
                visualType = WeatherVisualType.RAIN,
                skyMood = SkyMood.RAINY
            )
            65, 67, 82 -> WeatherConditionInfo(
                code = code,
                labelFr = "Forte pluie",
                visualType = WeatherVisualType.HEAVY_RAIN,
                skyMood = SkyMood.RAINY
            )
            71, 73, 75, 77, 85, 86 -> WeatherConditionInfo(
                code = code,
                labelFr = when (code) {
                    71 -> "Neige légère"
                    75, 86 -> "Forte neige"
                    else -> "Chutes de neige"
                },
                visualType = WeatherVisualType.SNOW,
                skyMood = SkyMood.CLOUDY_DAY
            )
            95, 96, 99 -> WeatherConditionInfo(
                code = code,
                labelFr = if (code == 95) "Orages" else "Orages et grêle",
                visualType = WeatherVisualType.THUNDERSTORM,
                skyMood = SkyMood.RAINY
            )
            else -> WeatherConditionInfo(
                code = code,
                labelFr = "Nuageux",
                visualType = WeatherVisualType.CLOUDY,
                skyMood = if (isDay) SkyMood.CLOUDY_DAY else SkyMood.NIGHT_CLEAR
            )
        }
    }

    fun drivingAdvisory(
        weatherCode: Int,
        visibilityKm: Double,
        windKmh: Double,
        tempC: Double
    ): DrivingAdvisory {
        return when {
            weatherCode in setOf(95, 96, 99) -> DrivingAdvisory(
                risk = DrivingRisk.WARNING,
                title = "Vigilance orage sur la route",
                detail = "Allumez vos feux, réduisez la vitesse et augmentez les distances."
            )
            weatherCode in setOf(66, 67) || (tempC <= 1.0 && weatherCode in 51..86) -> DrivingAdvisory(
                risk = DrivingRisk.WARNING,
                title = "Risque de verglas / neige",
                detail = "Chaussée potentiellement glissante. Freinez en douceur."
            )
            weatherCode in setOf(45, 48) || visibilityKm < 2.0 -> DrivingAdvisory(
                risk = DrivingRisk.WARNING,
                title = "Visibilité fortement réduite",
                detail = "Brouillard signalé (${String.format("%.1f", visibilityKm)} km). Feux de brouillard conseillés."
            )
            weatherCode in setOf(61, 63, 65, 80, 81, 82) -> DrivingAdvisory(
                risk = DrivingRisk.CAUTION,
                title = "Chaussée humide",
                detail = "Prudence face à l'aquaplaning. Gardez une marge de sécurité."
            )
            windKmh >= 45.0 -> DrivingAdvisory(
                risk = DrivingRisk.CAUTION,
                title = "Rafales latérales modérées",
                detail = "Maintenez fermement le volant sur les voies dégagées et ponts."
            )
            weatherCode in setOf(51, 53, 55, 71, 73, 75, 85) -> DrivingAdvisory(
                risk = DrivingRisk.CAUTION,
                title = "Adhérence réduite",
                detail = "Essuie-glaces recommandés et conduite souple conseillée."
            )
            else -> DrivingAdvisory(
                risk = DrivingRisk.OPTIMAL,
                title = "Conditions idéales",
                detail = "Bonne visibilité (${String.format("%.0f", visibilityKm)} km) et route dégagée."
            )
        }
    }
}

enum class TemperatureUnit {
    CELSIUS,
    FAHRENHEIT
}

enum class WindUnit {
    KMH,
    MPH
}

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

enum class DisplayScale(
    val labelFr: String,
    val fontFactor: Float,
    val iconFactor: Float
) {
    NORMAL("Standard", 1.0f, 1.0f),
    LARGE("Grand", 1.15f, 1.18f),
    XLARGE("Très grand", 1.30f, 1.34f)
}

data class SavedCity(
    val id: String,
    val name: String,
    val region: String = "",
    val country: String = "",
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean = false
)

data class HourlyForecastItem(
    val isoTime: String,
    val hourLabel: String,
    val tempC: Double,
    val precipitationProb: Int,
    val precipitationMm: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val windKmh: Double,
    val uvIndex: Double
)

data class DailyForecastItem(
    val dateIso: String,
    val dayLabel: String,
    val weatherCode: Int,
    val tempMaxC: Double,
    val tempMinC: Double,
    val precipitationProb: Int,
    val precipitationSumMm: Double,
    val windMaxKmh: Double,
    val uvMax: Double,
    val sunriseIso: String,
    val sunsetIso: String
)

data class AirQualityData(
    val europeanAqi: Int,
    val pm25: Double,
    val pm10: Double,
    val ozone: Double,
    val no2: Double
) {
    val labelFr: String
        get() = when {
            europeanAqi <= 20 -> "Excellente"
            europeanAqi <= 40 -> "Bonne"
            europeanAqi <= 60 -> "Moyenne"
            europeanAqi <= 80 -> "Dégradée"
            europeanAqi <= 100 -> "Mauvaise"
            else -> "Très mauvaise"
        }

    val adviceFr: String
        get() = when {
            europeanAqi <= 40 -> "Air pur, idéal pour la ventilation naturelle."
            europeanAqi <= 60 -> "Qualité correcte pour la plupart des trajets."
            else -> "Privilégiez le recyclage d'air dans l'habitacle."
        }
}

data class WeatherSnapshot(
    val city: SavedCity,
    val currentTempC: Double,
    val feelsLikeC: Double,
    val tempMaxTodayC: Double,
    val tempMinTodayC: Double,
    val humidityPercent: Int,
    val dewPointC: Double,
    val windSpeedKmh: Double,
    val windGustsKmh: Double,
    val windDirectionDeg: Int,
    val pressureHpa: Double,
    val visibilityKm: Double,
    val cloudCoverPercent: Int,
    val precipitationMm: Double,
    val precipitationProbNow: Int,
    val uvIndex: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val sunriseIso: String,
    val sunsetIso: String,
    val localTimeIso: String,
    val timezone: String,
    val hourly: List<HourlyForecastItem>,
    val daily: List<DailyForecastItem>,
    val airQuality: AirQualityData?,
    val updatedAtMillis: Long
) {
    val condition: WeatherConditionInfo
        get() = WmoWeatherMapper.map(weatherCode, isDay)

    val drivingAdvisory: DrivingAdvisory
        get() = WmoWeatherMapper.drivingAdvisory(weatherCode, visibilityKm, windGustsKmh.coerceAtLeast(windSpeedKmh), currentTempC)
}

data class WeatherPreferences(
    val savedCities: List<SavedCity>,
    val selectedCityId: String,
    val tempUnit: TemperatureUnit,
    val windUnit: WindUnit,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val displayScale: DisplayScale = DisplayScale.NORMAL,
    val githubRepo: String = "you553ph553/CarWeather",
    val lastNotifiedUpdateTag: String = ""
)

object DefaultCities {
    val all = listOf(
        SavedCity(
            id = "paris_fr",
            name = "Paris",
            region = "Île-de-France",
            country = "France",
            latitude = 48.8566,
            longitude = 2.3522
        ),
        SavedCity(
            id = "lyon_fr",
            name = "Lyon",
            region = "Auvergne-Rhône-Alpes",
            country = "France",
            latitude = 45.7640,
            longitude = 4.8357
        ),
        SavedCity(
            id = "marseille_fr",
            name = "Marseille",
            region = "Provence-Alpes-Côte d'Azur",
            country = "France",
            latitude = 43.2965,
            longitude = 5.3698
        ),
        SavedCity(
            id = "bruxelles_be",
            name = "Bruxelles",
            region = "Région de Bruxelles-Capitale",
            country = "Belgique",
            latitude = 50.8503,
            longitude = 4.3517
        )
    )
}
