package com.example.location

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
