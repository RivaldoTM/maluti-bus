package com.example.data

import com.example.location.UserLocationState
import com.example.model.BusRoute
import com.example.model.BusStopSchedule
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class TransitStopCoord(
    val name: String,
    val lat: Double,
    val lon: Double,
    val areaLabel: String
)

data class CityStopsData(
    val city: String,
    val stops: List<String>
)

data class ProvinceLocationData(
    val province: String,
    val cities: List<CityStopsData>
)

object TransitScheduleCatalog {

    val stopCoordinates: List<TransitStopCoord> = listOf(
        TransitStopCoord("Ha Thetsane", -29.3422, 27.4660, "Thetsane Industrial & Residential"),
        TransitStopCoord("Maseru Central", -29.3167, 27.4833, "Central Bus Terminal"),
        TransitStopCoord("Pioneer Mall", -29.3189, 27.4754, "Pioneer Road Corridor"),
        TransitStopCoord("Kingsway Hub", -29.3145, 27.4801, "Kingsway Avenue"),
        TransitStopCoord("Cathedral Circle", -29.3198, 27.4932, "Cathedral Area"),
        TransitStopCoord("Mazenod", -29.4095, 27.5621, "Mazenod & Moshoeshoe Rd"),
        TransitStopCoord("Roma Campus", -29.4494, 27.7235, "Roma Valley"),
        TransitStopCoord("Teyateyaneng", -29.1472, 27.7489, "Berea District"),
        TransitStopCoord("Maputsoe", -28.8866, 27.8992, "Leribe Corridor")
    )

    val allStops: List<String> = stopCoordinates.map { it.name }

    val provinceDirectory: List<ProvinceLocationData> = listOf(
        ProvinceLocationData(
            province = "Maseru District",
            cities = listOf(
                CityStopsData(
                    city = "Maseru",
                    stops = listOf(
                        "Ha Thetsane",
                        "Maseru Central",
                        "Pioneer Mall",
                        "Kingsway Hub",
                        "Cathedral Circle",
                        "Industrial Gate",
                        "Ha Abia",
                        "Maseru Bridge",
                        "Khubetsoana"
                    )
                ),
                CityStopsData(
                    city = "Mazenod",
                    stops = listOf("Mazenod", "Moshoeshoe I Airport", "Ha Sekamaneng", "Nyakosoba Jct")
                ),
                CityStopsData(
                    city = "Roma",
                    stops = listOf("Roma Campus", "St. Joseph's Hospital", "Ha Mafefooane")
                )
            )
        ),
        ProvinceLocationData(
            province = "Berea District",
            cities = listOf(
                CityStopsData(
                    city = "Teyateyaneng",
                    stops = listOf("Teyateyaneng", "Berea Plateau", "TY Bus Rank", "Blue Mountain")
                ),
                CityStopsData(
                    city = "Mapoteng",
                    stops = listOf("Mapoteng", "Mapoteng Hospital", "Mamathe")
                )
            )
        ),
        ProvinceLocationData(
            province = "Leribe District",
            cities = listOf(
                CityStopsData(
                    city = "Maputsoe",
                    stops = listOf("Maputsoe", "Maputsoe Border Gate", "Ficksburg Bridge")
                ),
                CityStopsData(
                    city = "Hlotse",
                    stops = listOf("Hlotse", "Leribe Terminal", "Tsifa-Li-Mali")
                )
            )
        ),
        ProvinceLocationData(
            province = "Mafeteng District",
            cities = listOf(
                CityStopsData(
                    city = "Mafeteng",
                    stops = listOf("Mafeteng", "Mafeteng Central", "Van Rooyen's Gate")
                )
            )
        ),
        ProvinceLocationData(
            province = "Free State",
            cities = listOf(
                CityStopsData(
                    city = "Bloemfontein",
                    stops = listOf("Central Park Terminal", "Hoffman Square", "Loch Logan", "Mimosa Mall")
                ),
                CityStopsData(
                    city = "Ladybrand",
                    stops = listOf("Ladybrand Rank", "Maseru Border Post", "Oos Street")
                )
            )
        ),
        ProvinceLocationData(
            province = "Gauteng",
            cities = listOf(
                CityStopsData(
                    city = "Johannesburg",
                    stops = listOf("Park Station", "Sandton Gautrain", "Noord Street Rank", "Rosebank")
                ),
                CityStopsData(
                    city = "Pretoria",
                    stops = listOf("Bosman Station", "Hatfield", "Menlyn Main", "Pretoria CBD")
                )
            )
        ),
        ProvinceLocationData(
            province = "Western Cape",
            cities = listOf(
                CityStopsData(
                    city = "Cape Town",
                    stops = listOf("Cape Town Civic Centre", "Bellville Terminal", "Century City", "Claremont")
                )
            )
        )
    )

    fun buildLocationDirectory(locationState: UserLocationState): List<ProvinceLocationData> {
        val rawProvince = locationState.provinceName.trim()
        val gpsCity = locationState.cityName.trim().ifBlank { rawProvince.ifBlank { "Local Area" } }
        val gpsProvince = rawProvince.ifBlank { locationState.cityName.trim().ifBlank { "Current GPS Area" } }
        val gpsStops = (listOf(locationState.stopName) + locationState.gpsPlaceSuggestions)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase(Locale.ROOT) }

        if (!locationState.isGpsResolved || gpsStops.isEmpty()) {
            return provinceDirectory
        }

        val matchingProvinceIndex = provinceDirectory.indexOfFirst { entry ->
            entry.province.equals(gpsProvince, ignoreCase = true) ||
                entry.province.contains(gpsProvince, ignoreCase = true) ||
                gpsProvince.contains(entry.province, ignoreCase = true)
        }

        if (matchingProvinceIndex < 0) {
            val gpsProvinceEntry = ProvinceLocationData(
                province = gpsProvince,
                cities = listOf(CityStopsData(city = gpsCity.ifBlank { "Local Area" }, stops = gpsStops))
            )
            return listOf(gpsProvinceEntry) + provinceDirectory
        }

        val existingProvince = provinceDirectory[matchingProvinceIndex]
        val matchingCityIndex = existingProvince.cities.indexOfFirst { cityData ->
            cityData.city.equals(gpsCity, ignoreCase = true) ||
                cityData.city.contains(gpsCity, ignoreCase = true)
        }

        val mergedCities = if (matchingCityIndex >= 0) {
            val targetCity = existingProvince.cities[matchingCityIndex]
            val combinedStops = (gpsStops + targetCity.stops)
                .distinctBy { it.lowercase(Locale.ROOT) }
            val updatedCity = targetCity.copy(stops = combinedStops)
            listOf(updatedCity) + existingProvince.cities.filterIndexed { idx, _ -> idx != matchingCityIndex }
        } else {
            listOf(CityStopsData(city = gpsCity, stops = gpsStops)) + existingProvince.cities
        }

        val prioritizedProvince = existingProvince.copy(cities = mergedCities)
        return listOf(prioritizedProvince) + provinceDirectory.filterIndexed { idx, _ -> idx != matchingProvinceIndex }
    }

    fun findLocationForStop(
        stopName: String,
        directory: List<ProvinceLocationData>
    ): Pair<String, String> {
        val trimmed = stopName.trim()
        if (trimmed.isNotBlank()) {
            for (prov in directory) {
                for (cityData in prov.cities) {
                    if (cityData.stops.any { it.equals(trimmed, ignoreCase = true) }) {
                        return prov.province to cityData.city
                    }
                }
            }
        }
        val firstProv = directory.firstOrNull()
        val firstCity = firstProv?.cities?.firstOrNull()
        return (firstProv?.province ?: "Maseru District") to (firstCity?.city ?: "Maseru")
    }

    private data class RouteTemplate(
        val id: String,
        val busCode: String,
        val routeName: String,
        val departureStop: String,
        val destinationStop: String,
        val stops: List<String>,
        val offsetMinutes: Int,
        val durationMinutes: Int,
        val fareAmountZar: Double
    )

    // Each route has its own distinct per-trip rate in ZAR (R)
    private val templates = listOf(
        RouteTemplate(
            id = "route_m01",
            busCode = "M-01",
            routeName = "Ha Thetsane ↔ Maseru Central",
            departureStop = "Ha Thetsane",
            destinationStop = "Maseru Central",
            stops = listOf("Ha Thetsane", "Industrial Gate", "Pioneer Mall", "Kingsway Hub", "Maseru Central"),
            offsetMinutes = 4,
            durationMinutes = 28,
            fareAmountZar = 18.0
        ),
        RouteTemplate(
            id = "route_m02",
            busCode = "M-02",
            routeName = "Mazenod ↔ Pioneer Mall",
            departureStop = "Mazenod",
            destinationStop = "Pioneer Mall",
            stops = listOf("Mazenod", "Ha Abia", "Cathedral Circle", "Maseru Central", "Pioneer Mall"),
            offsetMinutes = 9,
            durationMinutes = 34,
            fareAmountZar = 22.0
        ),
        RouteTemplate(
            id = "route_m03",
            busCode = "M-03",
            routeName = "Maseru Central ↔ Roma Campus",
            departureStop = "Maseru Central",
            destinationStop = "Roma Campus",
            stops = listOf("Maseru Central", "Cathedral Circle", "Mazenod", "Nyakosoba Jct", "Roma Campus"),
            offsetMinutes = 14,
            durationMinutes = 48,
            fareAmountZar = 28.0
        ),
        RouteTemplate(
            id = "route_m04",
            busCode = "M-04",
            routeName = "Kingsway Hub ↔ Teyateyaneng",
            departureStop = "Kingsway Hub",
            destinationStop = "Teyateyaneng",
            stops = listOf("Kingsway Hub", "Maseru Bridge", "Khubetsoana", "Berea Plateau", "Teyateyaneng"),
            offsetMinutes = 6,
            durationMinutes = 42,
            fareAmountZar = 32.0
        ),
        RouteTemplate(
            id = "route_m05",
            busCode = "M-05",
            routeName = "Pioneer Mall ↔ Maputsoe",
            departureStop = "Pioneer Mall",
            destinationStop = "Maputsoe",
            stops = listOf("Pioneer Mall", "Maseru Central", "Teyateyaneng", "Hlotse", "Maputsoe"),
            offsetMinutes = 18,
            durationMinutes = 70,
            fareAmountZar = 45.0
        )
    )

    fun computeLiveBuses(nowMillis: Long = System.currentTimeMillis()): List<BusRoute> {
        val timeFmt = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val secondsInCycle = ((nowMillis / 1000L) % 600L).toFloat()

        return templates.mapIndexed { index, tpl ->
            val cycleProgress = ((secondsInCycle / 600f) + index * 0.19f) % 1.0f
            val stopIndex = (cycleProgress * (tpl.stops.size - 1)).toInt()
                .coerceIn(0, tpl.stops.lastIndex)
            val nextIndex = (stopIndex + 1).coerceAtMost(tpl.stops.lastIndex)

            val eta = ((1f - cycleProgress) * 14f).toInt().coerceIn(2, 18)
            val depCal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.MINUTE, -(tpl.offsetMinutes))
            }
            val arrCal = Calendar.getInstance().apply {
                timeInMillis = depCal.timeInMillis
                add(Calendar.MINUTE, tpl.durationMinutes)
            }

            val status = when {
                eta <= 4 -> "Arriving Soon"
                cycleProgress < 0.2f -> "Departed Terminal"
                cycleProgress > 0.8f -> "Approaching Dest"
                else -> "On Schedule"
            }

            val maxStep = (tpl.stops.size - 1).coerceAtLeast(1)
            val stopSchedules = tpl.stops.mapIndexed { sIdx, sName ->
                val stepMinutes = ((tpl.durationMinutes.toFloat() * sIdx) / maxStep).roundToInt()
                val stopCal = Calendar.getInstance().apply {
                    timeInMillis = depCal.timeInMillis
                    add(Calendar.MINUTE, stepMinutes)
                }
                BusStopSchedule(
                    stopName = sName,
                    scheduledTime = timeFmt.format(stopCal.time),
                    isPassed = sIdx <= stopIndex,
                    isNext = sIdx == nextIndex && sIdx > stopIndex
                )
            }

            BusRoute(
                id = tpl.id,
                busCode = tpl.busCode,
                routeName = tpl.routeName,
                departureStop = tpl.departureStop,
                destinationStop = tpl.destinationStop,
                currentWhereabouts = "Passing ${tpl.stops[stopIndex]}",
                nextStop = tpl.stops[nextIndex],
                departureTime = timeFmt.format(depCal.time),
                arrivalTime = timeFmt.format(arrCal.time),
                etaMinutes = eta,
                progressFraction = cycleProgress.coerceIn(0.08f, 0.96f),
                stops = tpl.stops,
                statusText = status,
                fareAmount = tpl.fareAmountZar,
                stopSchedules = stopSchedules
            )
        }
    }

    fun busForLocation(stopName: String, buses: List<BusRoute>): BusRoute {
        return buses.firstOrNull { bus ->
            bus.departureStop.equals(stopName, ignoreCase = true) ||
                bus.destinationStop.equals(stopName, ignoreCase = true) ||
                bus.stops.any { it.equals(stopName, ignoreCase = true) }
        } ?: buses.first()
    }

    fun nearestStopForCoordinates(lat: Double, lon: Double): Pair<TransitStopCoord, Double> {
        var best = stopCoordinates.first()
        var bestDistKm = Double.MAX_VALUE
        for (stop in stopCoordinates) {
            val d = haversineKm(lat, lon, stop.lat, stop.lon)
            if (d < bestDistKm) {
                bestDistKm = d
                best = stop
            }
        }
        return best to bestDistKm
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }

    fun formatCurrentTimeLabel(nowMillis: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(nowMillis)
    }
}
