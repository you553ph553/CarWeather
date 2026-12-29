package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.model.SavedCity
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

class LocationHelper(private val context: Context) {

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentCity(): SavedCity? {
        if (!hasLocationPermission()) return null

        val client = LocationServices.getFusedLocationProviderClient(context)
        val location = withTimeoutOrNull(7_000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                val cts = CancellationTokenSource()
                cont.invokeOnCancellation { cts.cancel() }
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            if (cont.isActive) cont.resume(loc)
                        } else {
                            client.lastLocation
                                .addOnSuccessListener { last ->
                                    if (cont.isActive) cont.resume(last)
                                }
                                .addOnFailureListener {
                                    if (cont.isActive) cont.resume(null)
                                }
                        }
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }
        } ?: return null

        val cityName = resolveCityName(location.latitude, location.longitude)
        return SavedCity(
            id = "current_gps",
            name = cityName.first,
            region = cityName.second,
            country = cityName.third,
            latitude = location.latitude,
            longitude = location.longitude,
            isCurrentLocation = true
        )
    }

    @Suppress("DEPRECATION")
    private suspend fun resolveCityName(lat: Double, lon: Double): Triple<String, String, String> {
        return withContext(Dispatchers.IO) {
            runCatching {
                val geocoder = Geocoder(context, Locale.FRENCH)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lon, 1) { addresses ->
                            val addr = addresses.firstOrNull()
                            val name = addr?.locality ?: addr?.subAdminArea ?: "Ma position"
                            val region = addr?.adminArea.orEmpty()
                            val country = addr?.countryName.orEmpty()
                            if (cont.isActive) cont.resume(Triple(name, region, country))
                        }
                    }
                } else {
                    val addr = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                    Triple(
                        addr?.locality ?: addr?.subAdminArea ?: "Ma position",
                        addr?.adminArea.orEmpty(),
                        addr?.countryName.orEmpty()
                    )
                }
            }.getOrDefault(Triple("Ma position", "", ""))
        }
    }
}
