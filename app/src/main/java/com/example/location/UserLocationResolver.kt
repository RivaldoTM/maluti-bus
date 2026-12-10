package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.TransitScheduleCatalog
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class UserLocationState(
    val stopName: String = "Maseru Central",
    val areaLabel: String = "Central Bus Terminal",
    val provinceName: String = "Maseru District",
    val cityName: String = "Maseru",
    val gpsPlaceSuggestions: List<String> = emptyList(),
    val coordinateSummary: String = "Location permission needed",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isGpsResolved: Boolean = false,
    val hasPermission: Boolean = false
)

object UserLocationResolver {

    fun hasLocationPermission(context: Context): Boolean {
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

    private fun hasFineLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun resolveCurrentStop(
        context: Context,
        fallbackHomeStop: String
    ): UserLocationState {
        val permitted = hasLocationPermission(context)
        val fallbackStop = TransitScheduleCatalog.stopCoordinates.firstOrNull {
            it.name.equals(fallbackHomeStop, ignoreCase = true)
        } ?: TransitScheduleCatalog.stopCoordinates[1]

        if (!permitted) {
            return UserLocationState(
                stopName = fallbackStop.name,
                areaLabel = fallbackStop.areaLabel,
                provinceName = "Maseru District",
                cityName = "Maseru",
                gpsPlaceSuggestions = emptyList(),
                coordinateSummary = "Tap Enable Live GPS for your real place name",
                isGpsResolved = false,
                hasPermission = false
            )
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val priority = if (hasFineLocationPermission(context)) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }
        val location = fetchLastOrCurrentLocation(fusedClient, priority)
        if (location == null) {
            return UserLocationState(
                stopName = fallbackStop.name,
                areaLabel = fallbackStop.areaLabel,
                provinceName = "Maseru District",
                cityName = "Maseru",
                gpsPlaceSuggestions = emptyList(),
                coordinateSummary = "Waiting for GPS fix • Defaulting to ${fallbackStop.name}",
                isGpsResolved = false,
                hasPermission = true
            )
        }

        val lat = location.latitude
        val lon = location.longitude
        val addresses = reverseGeocodeAddresses(context, lat, lon)
        val primaryAddress = addresses.firstOrNull()

        if (primaryAddress != null) {
            val (realPlaceName, realAreaLabel) = formatRealPlaceDetails(primaryAddress)
            val province = cleanGeoField(primaryAddress.adminArea)
                ?: cleanGeoField(primaryAddress.subAdminArea)
                ?: cleanGeoField(primaryAddress.countryName)
                ?: ""
            val city = cleanGeoField(primaryAddress.locality)
                ?: cleanGeoField(primaryAddress.subAdminArea)
                ?: cleanGeoField(primaryAddress.subLocality)
                ?: province
            val nearbyPlaces = extractNearbyPlaceSuggestions(addresses, realPlaceName)

            if (realPlaceName.isNotBlank()) {
                val coordLabel = String.format(
                    Locale.US,
                    "%.4f, %.4f • Live GPS",
                    lat,
                    lon
                )
                return UserLocationState(
                    stopName = realPlaceName,
                    areaLabel = realAreaLabel.ifBlank { "Live GPS Location" },
                    provinceName = province,
                    cityName = city,
                    gpsPlaceSuggestions = nearbyPlaces,
                    coordinateSummary = coordLabel,
                    latitude = lat,
                    longitude = lon,
                    isGpsResolved = true,
                    hasPermission = true
                )
            }
        }

        val (nearest, distKm) = TransitScheduleCatalog.nearestStopForCoordinates(lat, lon)
        if (distKm <= 50.0) {
            val distLabel = if (distKm < 1.0) {
                "${(distKm * 1000).toInt()} m away"
            } else {
                String.format(Locale.US, "%.1f km away", distKm)
            }
            return UserLocationState(
                stopName = nearest.name,
                areaLabel = nearest.areaLabel,
                provinceName = "Maseru District",
                cityName = "Maseru",
                gpsPlaceSuggestions = listOf(nearest.name),
                coordinateSummary = String.format(Locale.US, "%.4f, %.4f • %s", lat, lon, distLabel),
                latitude = lat,
                longitude = lon,
                isGpsResolved = true,
                hasPermission = true
            )
        }

        return UserLocationState(
            stopName = String.format(Locale.US, "%.4f, %.4f", lat, lon),
            areaLabel = "Live GPS Coordinates",
            provinceName = "",
            cityName = "",
            gpsPlaceSuggestions = emptyList(),
            coordinateSummary = "Real-time GPS active",
            latitude = lat,
            longitude = lon,
            isGpsResolved = true,
            hasPermission = true
        )
    }

    private fun cleanGeoField(value: String?): String? {
        val trimmed = value?.trim()?.takeIf { it.isNotBlank() } ?: return null
        if (trimmed.all { it.isDigit() || it == '-' }) return null
        if (trimmed.contains('+') && !trimmed.contains(' ')) return null
        return trimmed
    }

    private fun extractNearbyPlaceSuggestions(
        addresses: List<Address>,
        primaryPlace: String
    ): List<String> {
        val collected = LinkedHashSet<String>()
        if (primaryPlace.isNotBlank()) collected.add(primaryPlace)
        for (addr in addresses) {
            listOfNotNull(
                cleanGeoField(addr.subLocality),
                cleanGeoField(addr.thoroughfare),
                cleanGeoField(addr.featureName),
                cleanGeoField(addr.locality)
            ).forEach { candidate ->
                if (collected.size < 6) {
                    collected.add(candidate.take(60))
                }
            }
        }
        return collected.toList()
    }

    private fun formatRealPlaceDetails(address: Address): Pair<String, String> {
        val subLocality = cleanGeoField(address.subLocality)
        val locality = cleanGeoField(address.locality)
        val thoroughfare = cleanGeoField(address.thoroughfare)
        val subAdmin = cleanGeoField(address.subAdminArea)
        val adminArea = cleanGeoField(address.adminArea)
        val feature = cleanGeoField(address.featureName)
        val country = cleanGeoField(address.countryName)

        val primaryPlace = subLocality
            ?: locality
            ?: thoroughfare
            ?: subAdmin
            ?: feature
            ?: adminArea
            ?: country
            ?: ""

        val streetLabel = if (thoroughfare != null && !thoroughfare.equals(primaryPlace, ignoreCase = true)) {
            val houseNum = address.subThoroughfare?.trim()?.takeIf { it.isNotBlank() }
            if (houseNum != null) "$houseNum $thoroughfare" else thoroughfare
        } else {
            null
        }

        val areaParts = listOfNotNull(
            streetLabel,
            locality?.takeIf { !it.equals(primaryPlace, ignoreCase = true) },
            adminArea?.takeIf { !it.equals(primaryPlace, ignoreCase = true) },
            country?.takeIf { !it.equals(primaryPlace, ignoreCase = true) }
        ).distinctBy { it.lowercase(Locale.ROOT) }
            .take(2)

        return primaryPlace to areaParts.joinToString(", ")
    }

    private suspend fun reverseGeocodeAddresses(
        context: Context,
        latitude: Double,
        longitude: Double
    ): List<Address> {
        if (!Geocoder.isPresent()) return emptyList()
        val geocoder = Geocoder(context, Locale.getDefault())

        return withTimeoutOrNull(4_000L) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    try {
                        geocoder.getFromLocation(
                            latitude,
                            longitude,
                            5,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    if (cont.isActive) cont.resume(addresses)
                                }

                                override fun onError(errorMessage: String?) {
                                    if (cont.isActive) cont.resume(emptyList())
                                }
                            }
                        )
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(emptyList())
                    }
                }
            } else {
                withContext(Dispatchers.IO) {
                    try {
                        @Suppress("DEPRECATION")
                        geocoder.getFromLocation(latitude, longitude, 5).orEmpty()
                    } catch (_: Exception) {
                        emptyList()
                    }
                }
            }
        }.orEmpty()
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchLastOrCurrentLocation(
        client: FusedLocationProviderClient,
        priority: Int
    ): Location? {
        val current = withTimeoutOrNull(6_000L) {
            suspendCancellableCoroutine { cont ->
                val cts = CancellationTokenSource()
                cont.invokeOnCancellation { cts.cancel() }

                client.getCurrentLocation(priority, cts.token)
                    .addOnSuccessListener { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }
        }
        if (current != null) return current

        return withTimeoutOrNull(2_000L) {
            suspendCancellableCoroutine { cont ->
                client.lastLocation
                    .addOnSuccessListener { last ->
                        if (cont.isActive) cont.resume(last)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }
        }
    }
}
