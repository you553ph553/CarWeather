package com.example.data.repository

import android.content.Context
import com.example.data.local.PreferencesRepository
import com.example.data.model.AirQualityData
import com.example.data.model.DailyForecastItem
import com.example.data.model.HourlyForecastItem
import com.example.data.model.SavedCity
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherPreferences
import com.example.data.model.WeatherSnapshot
import com.example.data.model.WindUnit
import com.example.data.remote.OpenMeteoAirQualityApi
import com.example.data.remote.OpenMeteoForecastApi
import com.example.data.remote.OpenMeteoGeocodingApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class WeatherRepository(context: Context) {

    val preferencesRepository = PreferencesRepository(context.applicationContext)

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val forecastApi: OpenMeteoForecastApi = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoForecastApi::class.java)

    private val airQualityApi: OpenMeteoAirQualityApi = Retrofit.Builder()
        .baseUrl("https://air-quality-api.open-meteo.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoAirQualityApi::class.java)

    private val geocodingApi: OpenMeteoGeocodingApi = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoGeocodingApi::class.java)

    private val cache = ConcurrentHashMap<String, WeatherSnapshot>()

    val preferencesFlow: Flow<WeatherPreferences>
        get() = preferencesRepository.preferencesFlow

    fun getCachedSnapshot(cityId: String): WeatherSnapshot? = cache[cityId]

    suspend fun fetchWeather(city: SavedCity, forceRefresh: Boolean = false): WeatherSnapshot =
        withContext(Dispatchers.IO) {
            val cached = cache[city.id]
            val isFresh = cached != null && (System.currentTimeMillis() - cached.updatedAtMillis) < 10 * 60 * 1000L
            if (!forceRefresh && isFresh) {
                return@withContext cached
            }

            coroutineScope {
                val forecastDeferred = async {
                    forecastApi.getForecast(city.latitude, city.longitude)
                }
                val aqiDeferred = async {
                    runCatching { airQualityApi.getAirQuality(city.latitude, city.longitude) }.getOrNull()
                }

                val forecast = forecastDeferred.await()
                val aqiDto = aqiDeferred.await()?.current

                val current = forecast.current
                val hourlyDto = forecast.hourly
                val dailyDto = forecast.daily

                val currentIso = current?.time.orEmpty()
                val currentHourPrefix = currentIso.take(13)

                var startIndex = hourlyDto?.time?.indexOfFirst { it.startsWith(currentHourPrefix) } ?: 0
                if (startIndex < 0) startIndex = 0

                val hourlyList = mutableListOf<HourlyForecastItem>()
                val hourlyTimes = hourlyDto?.time.orEmpty()
                val endIdx = (startIndex + 24).coerceAtMost(hourlyTimes.size)
                for (i in startIndex until endIdx) {
                    val iso = hourlyTimes[i]
                    val label = if (i == startIndex) "Maint." else iso.substringAfter('T').take(5)
                    hourlyList.add(
                        HourlyForecastItem(
                            isoTime = iso,
                            hourLabel = label,
                            tempC = hourlyDto?.temperature2m?.getOrNull(i) ?: (current?.temperature2m ?: 0.0),
                            precipitationProb = hourlyDto?.precipitationProbability?.getOrNull(i) ?: 0,
                            precipitationMm = hourlyDto?.precipitation?.getOrNull(i) ?: 0.0,
                            weatherCode = hourlyDto?.weatherCode?.getOrNull(i) ?: (current?.weatherCode ?: 0),
                            isDay = (hourlyDto?.isDay?.getOrNull(i) ?: current?.isDay ?: 1) == 1,
                            windKmh = hourlyDto?.windSpeed10m?.getOrNull(i) ?: (current?.windSpeed10m ?: 0.0),
                            uvIndex = hourlyDto?.uvIndex?.getOrNull(i) ?: 0.0
                        )
                    )
                }

                val dailyList = mutableListOf<DailyForecastItem>()
                val dailyTimes = dailyDto?.time.orEmpty()
                for (i in dailyTimes.indices) {
                    val dateIso = dailyTimes[i]
                    dailyList.add(
                        DailyForecastItem(
                            dateIso = dateIso,
                            dayLabel = if (i == 0) "Auj." else formatShortDayFr(dateIso),
                            weatherCode = dailyDto?.weatherCode?.getOrNull(i) ?: 0,
                            tempMaxC = dailyDto?.temperature2mMax?.getOrNull(i) ?: 0.0,
                            tempMinC = dailyDto?.temperature2mMin?.getOrNull(i) ?: 0.0,
                            precipitationProb = dailyDto?.precipitationProbabilityMax?.getOrNull(i) ?: 0,
                            precipitationSumMm = dailyDto?.precipitationSum?.getOrNull(i) ?: 0.0,
                            windMaxKmh = dailyDto?.windSpeed10mMax?.getOrNull(i) ?: 0.0,
                            uvMax = dailyDto?.uvIndexMax?.getOrNull(i) ?: 0.0,
                            sunriseIso = dailyDto?.sunrise?.getOrNull(i).orEmpty(),
                            sunsetIso = dailyDto?.sunset?.getOrNull(i).orEmpty()
                        )
                    )
                }

                val currentVisibilityMeters = hourlyDto?.visibility?.getOrNull(startIndex) ?: 10_000.0
                val currentDewPoint = hourlyDto?.dewPoint2m?.getOrNull(startIndex) ?: (current?.temperature2m ?: 0.0) - 4.0
                val currentUv = hourlyDto?.uvIndex?.getOrNull(startIndex) ?: 0.0
                val currentPrecipProb = hourlyDto?.precipitationProbability?.getOrNull(startIndex) ?: 0

                val today = dailyList.firstOrNull()
                val snapshot = WeatherSnapshot(
                    city = city,
                    currentTempC = current?.temperature2m ?: 0.0,
                    feelsLikeC = current?.apparentTemperature ?: current?.temperature2m ?: 0.0,
                    tempMaxTodayC = today?.tempMaxC ?: (current?.temperature2m ?: 0.0),
                    tempMinTodayC = today?.tempMinC ?: (current?.temperature2m ?: 0.0),
                    humidityPercent = current?.relativeHumidity2m ?: 50,
                    dewPointC = currentDewPoint,
                    windSpeedKmh = current?.windSpeed10m ?: 0.0,
                    windGustsKmh = current?.windGusts10m ?: current?.windSpeed10m ?: 0.0,
                    windDirectionDeg = current?.windDirection10m ?: 0,
                    pressureHpa = current?.surfacePressure ?: 1013.0,
                    visibilityKm = (currentVisibilityMeters / 1000.0).coerceAtLeast(0.1),
                    cloudCoverPercent = current?.cloudCover ?: 0,
                    precipitationMm = current?.precipitation ?: 0.0,
                    precipitationProbNow = currentPrecipProb,
                    uvIndex = currentUv,
                    weatherCode = current?.weatherCode ?: 0,
                    isDay = (current?.isDay ?: 1) == 1,
                    sunriseIso = today?.sunriseIso.orEmpty(),
                    sunsetIso = today?.sunsetIso.orEmpty(),
                    localTimeIso = currentIso,
                    timezone = forecast.timezone ?: "Europe/Paris",
                    hourly = hourlyList,
                    daily = dailyList,
                    airQuality = aqiDto?.europeanAqi?.let { aqi ->
                        AirQualityData(
                            europeanAqi = aqi,
                            pm25 = aqiDto.pm25 ?: 0.0,
                            pm10 = aqiDto.pm10 ?: 0.0,
                            ozone = aqiDto.ozone ?: 0.0,
                            no2 = aqiDto.nitrogenDioxide ?: 0.0
                        )
                    },
                    updatedAtMillis = System.currentTimeMillis()
                )

                cache[city.id] = snapshot
                snapshot
            }
        }

    suspend fun searchCities(query: String): List<SavedCity> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        val response = geocodingApi.searchCities(query = trimmed)
        response.results.orEmpty().map { dto ->
            SavedCity(
                id = "city_${dto.id ?: "${dto.latitude}_${dto.longitude}"}",
                name = dto.name,
                region = dto.admin1.orEmpty(),
                country = dto.country.orEmpty(),
                latitude = dto.latitude,
                longitude = dto.longitude
            )
        }
    }

    private fun formatShortDayFr(dateIso: String): String {
        return runCatching {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(dateIso) ?: return dateIso
            val fmt = SimpleDateFormat("EEE", Locale.FRENCH)
            fmt.format(date).replaceFirstChar { it.uppercaseChar() }.replace(".", "")
        }.getOrDefault(dateIso.takeLast(2))
    }

    companion object {
        @Volatile
        private var instance: WeatherRepository? = null

        fun getInstance(context: Context): WeatherRepository {
            return instance ?: synchronized(this) {
                instance ?: WeatherRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}

object WeatherFormatters {
    fun formatTemp(tempC: Double, unit: TemperatureUnit, includeSymbol: Boolean = true): String {
        val value = if (unit == TemperatureUnit.FAHRENHEIT) {
            tempC * 9.0 / 5.0 + 32.0
        } else {
            tempC
        }
        val rounded = value.roundToInt()
        return if (includeSymbol) "$rounded°" else rounded.toString()
    }

    fun formatWind(windKmh: Double, unit: WindUnit): String {
        return if (unit == WindUnit.MPH) {
            "${(windKmh * 0.621371).roundToInt()} mph"
        } else {
            "${windKmh.roundToInt()} km/h"
        }
    }

    fun compassDirectionFr(degrees: Int): String {
        val dirs = listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")
        val normalized = ((degrees % 360) + 360) % 360
        return dirs[((normalized + 22) / 45) % 8]
    }

    fun formatTimeOnly(iso: String): String {
        return if (iso.contains('T')) iso.substringAfter('T').take(5) else "--:--"
    }

    fun uvLabelFr(uv: Double): String {
        return when {
            uv < 3 -> "Faible"
            uv < 6 -> "Modéré"
            uv < 8 -> "Élevé"
            uv < 11 -> "Très élevé"
            else -> "Extrême"
        }
    }
}
