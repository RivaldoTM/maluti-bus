package com.example.model

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class UserSmartCard(
    val userId: String = "",
    val holderName: String = "Maluti Rider",
    val email: String = "",
    val cardNumber: String = "MLT 4829 7104 3392",
    val expiryDate: String = "12/28",
    val tripsLeft: Long = 0L,
    val balanceAmount: Double = 0.0,
    val points: Long = 0L,
    val homeStop: String = "Ha Thetsane",
    val workStop: String = "Maseru Central",
    val alertsEnabled: Boolean = true,
    val activeTripId: String = "",
    val activeBusCode: String = "",
    val activeRouteLabel: String = ""
)

data class TravelLog(
    val id: String = "",
    val userId: String = "",
    val busCode: String = "",
    val routeName: String = "",
    val departureStop: String = "",
    val destinationStop: String = "",
    val scheduledArrival: String = "",
    val entryMethod: String = "NFC",
    val status: String = "BOARDED",
    val tripsDelta: Long = -1L,
    val amountDelta: Double = 0.0,
    val pointsEarned: Long = 0L,
    val arrivedAtLabel: String = "",
    val createdAtMillis: Long? = null
)

data class BusStopSchedule(
    val stopName: String,
    val scheduledTime: String,
    val isPassed: Boolean,
    val isNext: Boolean
)

data class BusRoute(
    val id: String,
    val busCode: String,
    val routeName: String,
    val departureStop: String,
    val destinationStop: String,
    val currentWhereabouts: String,
    val nextStop: String,
    val departureTime: String,
    val arrivalTime: String,
    val etaMinutes: Int,
    val progressFraction: Float,
    val stops: List<String>,
    val statusText: String,
    val fareAmount: Double,
    val stopSchedules: List<BusStopSchedule> = emptyList()
)

data class RiderProfileDetails(
    val userId: String = "",
    val phoneNumber: String = "",
    val riderCategory: String = "Commuter",
    val idNumber: String = "",
    val emergencyContact: String = ""
)
