package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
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
    val activeRouteLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TravelLog(
    @DocumentId val id: String = "",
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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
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

data class PendingTopUpCheckout(
    val route: BusRoute,
    val tripCount: Int,
    val totalAmountZar: Double,
    val payerName: String,
    val payerEmail: String,
    val payerPhone: String,
    val reference: String,
    val authorizationUrl: String
)

@Keep
@IgnoreExtraProperties
data class RiderProfileDetails(
    val userId: String = "",
    val phoneNumber: String = "",
    val riderCategory: String = "Commuter",
    val idNumber: String = "",
    val emergencyContact: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

