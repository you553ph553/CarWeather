package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.DefaultCities
import com.example.data.model.DisplayScale
import com.example.data.model.SavedCity
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeMode
import com.example.data.model.WeatherPreferences
import com.example.data.model.WindUnit
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.weatherDataStore: DataStore<Preferences> by preferencesDataStore(name = "meteo_auto_prefs")

class PreferencesRepository(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val cityListType = Types.newParameterizedType(List::class.java, SavedCity::class.java)
    private val cityListAdapter = moshi.adapter<List<SavedCity>>(cityListType)

    private object Keys {
        val SAVED_CITIES_JSON = stringPreferencesKey("saved_cities_json")
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val WIND_UNIT = stringPreferencesKey("wind_unit")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DISPLAY_SCALE = stringPreferencesKey("display_scale")
        val GITHUB_REPO = stringPreferencesKey("github_repo")
        val LAST_NOTIFIED_UPDATE_TAG = stringPreferencesKey("last_notified_update_tag")
    }

    val preferencesFlow: Flow<WeatherPreferences> = context.weatherDataStore.data.map { prefs ->
        val rawCities = prefs[Keys.SAVED_CITIES_JSON]
        val parsedCities = runCatching {
            if (!rawCities.isNullOrBlank()) cityListAdapter.fromJson(rawCities) else null
        }.getOrNull().takeIf { !it.isNullOrEmpty() } ?: DefaultCities.all

        val selectedId = prefs[Keys.SELECTED_CITY_ID]
            ?.takeIf { id -> parsedCities.any { it.id == id } }
            ?: parsedCities.first().id

        val tempUnit = if (prefs[Keys.TEMP_UNIT] == TemperatureUnit.FAHRENHEIT.name) {
            TemperatureUnit.FAHRENHEIT
        } else {
            TemperatureUnit.CELSIUS
        }

        val windUnit = if (prefs[Keys.WIND_UNIT] == WindUnit.MPH.name) {
            WindUnit.MPH
        } else {
            WindUnit.KMH
        }

        val themeMode = when (prefs[Keys.THEME_MODE]) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.SYSTEM.name -> ThemeMode.SYSTEM
            else -> ThemeMode.DARK
        }

        val displayScale = when (prefs[Keys.DISPLAY_SCALE]) {
            DisplayScale.LARGE.name -> DisplayScale.LARGE
            DisplayScale.XLARGE.name -> DisplayScale.XLARGE
            else -> DisplayScale.NORMAL
        }

        WeatherPreferences(
            savedCities = parsedCities,
            selectedCityId = selectedId,
            tempUnit = tempUnit,
            windUnit = windUnit,
            themeMode = themeMode,
            displayScale = displayScale,
            githubRepo = prefs[Keys.GITHUB_REPO]?.takeIf { it.isNotBlank() }
                ?: com.example.data.remote.AppUpdateChecker.DEFAULT_GITHUB_REPO,
            lastNotifiedUpdateTag = prefs[Keys.LAST_NOTIFIED_UPDATE_TAG].orEmpty()
        )
    }

    suspend fun saveCities(cities: List<SavedCity>, selectedCityId: String) {
        val json = cityListAdapter.toJson(cities)
        context.weatherDataStore.edit { prefs ->
            prefs[Keys.SAVED_CITIES_JSON] = json
            prefs[Keys.SELECTED_CITY_ID] = selectedCityId
        }
    }

    suspend fun selectCity(cityId: String) {
        context.weatherDataStore.edit { prefs ->
            prefs[Keys.SELECTED_CITY_ID] = cityId
        }
    }

    suspend fun setTempUnit(unit: TemperatureUnit) {
        context.weatherDataStore.edit { prefs ->
            prefs[Keys.TEMP_UNIT] = unit.name
        }
    }

    suspend fun setWindUnit(unit: WindUnit) {
        context.weatherDataStore.edit { prefs ->
            prefs[Keys.WIND_UNIT] = unit.name
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.weatherDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setDisplayScale(scale: DisplayScale) {
        context.weatherDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_SCALE] = scale.name
        }
    }

    suspend fun setGithubRepo(repo: String) {
        context.weatherDataStore.edit { prefs ->
            prefs[Keys.GITHUB_REPO] = repo.trim()
        }
    }

    suspend fun setLastNotifiedUpdateTag(tag: String) {
        context.weatherDataStore.edit { prefs ->
            prefs[Keys.LAST_NOTIFIED_UPDATE_TAG] = tag.trim()
        }
    }
}
