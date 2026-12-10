package com.example.data

import com.example.model.BusRoute
import com.example.model.RiderProfileDetails
import com.example.model.TravelLog
import com.example.model.UserSmartCard
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseAuth
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.FirebaseFirestore
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MalutiRepository(
    private val db: FirebaseFirestore = Firebase.firestore,
    private val auth: FirebaseAuth = Firebase.auth
) {

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")
    }

    fun observeSmartCard(userId: String): Flow<UserSmartCard?> {
        val uid = requireUserId()
        if (uid != userId) throw IllegalStateException("Signed-in user mismatch.")
        
        return db.collection("users").document(uid)
            .snapshots
            .map { snapshot ->
                if (!snapshot.exists) null
                else snapshot.data<UserSmartCard>()
            }
    }

    fun observeTravelLogs(userId: String): Flow<List<TravelLog>> {
        val uid = requireUserId()
        if (uid != userId) throw IllegalStateException("Signed-in user mismatch.")
        
        return db.collection("users").document(uid).collection("travel_logs")
            .snapshots
            .map { snapshot ->
                snapshot.documents.map { it.data<TravelLog>() }
                    .sortedByDescending { it.createdAtMillis ?: 0L }
            }
    }

    fun observeRiderProfile(userId: String): Flow<RiderProfileDetails> {
        val uid = requireUserId()
        if (uid != userId) throw IllegalStateException("Signed-in user mismatch.")
        
        return db.collection("users").document(uid)
            .collection("rider_profile").document("details")
            .snapshots
            .map { snapshot ->
                if (!snapshot.exists) {
                    RiderProfileDetails(userId = uid)
                } else {
                    snapshot.data<RiderProfileDetails>()
                }
            }
    }

    suspend fun ensureSmartCardExists(
        userId: String,
        displayName: String?,
        email: String?,
        homeStop: String = "Ha Thetsane",
        workStop: String = "Maseru Central",
        alertsEnabled: Boolean = true
    ) {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        val snap = docRef.get()
        if (!snap.exists) {
            val safeName = displayName?.trim()?.take(60)?.ifBlank { "Maluti Rider" } ?: "Maluti Rider"
            val safeEmail = email?.trim()?.take(120) ?: ""
            val suffix = uid.takeLast(4).uppercase()
            
            val card = UserSmartCard(
                userId = uid,
                holderName = safeName,
                email = safeEmail,
                cardNumber = "MLT 4829 7104 $suffix",
                tripsLeft = 5,
                balanceAmount = 100.0,
                points = 50,
                homeStop = homeStop,
                workStop = workStop,
                alertsEnabled = alertsEnabled
            )
            docRef.set(card)
        }
    }

    suspend fun topUpTrips(
        userId: String,
        currentCard: UserSmartCard,
        route: BusRoute,
        tripCount: Int,
        totalAmountZar: Double,
        paymentReference: String
    ) {
        val uid = requireUserId()
        val safeTrips = tripCount.toLong()
        val bonusPoints = safeTrips * 5
        
        val userRef = db.collection("users").document(uid)
        val logRef = userRef.collection("travel_logs").document()
        val timeLabel = TransitScheduleCatalog.formatCurrentTimeLabel()

        db.batch().apply {
            update(userRef, mapOf(
                "tripsLeft" to currentCard.tripsLeft + safeTrips,
                "balanceAmount" to currentCard.balanceAmount + totalAmountZar,
                "points" to currentCard.points + bonusPoints
            ))
            set(logRef, TravelLog(
                userId = uid,
                busCode = route.busCode,
                routeName = route.routeName,
                departureStop = "Paystack ZAR",
                destinationStop = "+$tripCount Trips",
                scheduledArrival = timeLabel,
                entryMethod = "TOP_UP",
                status = "COMPLETED",
                tripsDelta = safeTrips,
                amountDelta = totalAmountZar,
                pointsEarned = bonusPoints,
                arrivedAtLabel = timeLabel,
                createdAtMillis = com.example.util.getCurrentTimeMillis()
            ))
        }.commit()
    }

    suspend fun boardBus(
        userId: String,
        currentCard: UserSmartCard,
        bus: BusRoute,
        entryMethod: String
    ) {
        val uid = requireUserId()
        if (currentCard.tripsLeft <= 0) throw IllegalStateException("No trips left")
        
        val userRef = db.collection("users").document(uid)
        val logRef = userRef.collection("travel_logs").document()

        db.batch().apply {
            set(logRef, TravelLog(
                userId = uid,
                busCode = bus.busCode,
                routeName = bus.routeName,
                departureStop = bus.departureStop,
                destinationStop = bus.destinationStop,
                scheduledArrival = bus.arrivalTime,
                entryMethod = entryMethod,
                status = "BOARDED",
                tripsDelta = -1,
                amountDelta = -bus.fareAmount,
                pointsEarned = 10,
                createdAtMillis = com.example.util.getCurrentTimeMillis()
            ))
            update(userRef, mapOf(
                "tripsLeft" to currentCard.tripsLeft - 1,
                "balanceAmount" to currentCard.balanceAmount - bus.fareAmount,
                "points" to currentCard.points + 10,
                "activeTripId" to logRef.id,
                "activeBusCode" to bus.busCode,
                "activeRouteLabel" to bus.routeName
            ))
        }.commit()
    }

    suspend fun markArrived(
        userId: String,
        currentCard: UserSmartCard,
        logIdOverride: String? = null
    ) {
        val uid = requireUserId()
        val targetLogId = logIdOverride ?: currentCard.activeTripId
        if (targetLogId.isEmpty()) return

        val userRef = db.collection("users").document(uid)
        val logRef = userRef.collection("travel_logs").document(targetLogId)
        val timeLabel = TransitScheduleCatalog.formatCurrentTimeLabel()

        db.batch().apply {
            update(logRef, mapOf(
                "status" to "ARRIVED",
                "arrivedAtLabel" to timeLabel
            ))
            update(userRef, mapOf(
                "activeTripId" to "",
                "activeBusCode" to "",
                "activeRouteLabel" to "",
                "points" to currentCard.points + 15
            ))
        }.commit()
    }

    suspend fun updateRoutePreferences(
        userId: String,
        holderName: String,
        homeStop: String,
        workStop: String,
        alertsEnabled: Boolean
    ) {
        val uid = requireUserId()
        db.collection("users").document(uid).update(mapOf(
            "holderName" to holderName,
            "homeStop" to homeStop,
            "workStop" to workStop,
            "alertsEnabled" to alertsEnabled
        ))
    }

    suspend fun saveRiderProfile(
        userId: String,
        holderName: String,
        homeStop: String,
        workStop: String,
        alertsEnabled: Boolean,
        phoneNumber: String,
        riderCategory: String,
        idNumber: String,
        emergencyContact: String
    ) {
        val uid = requireUserId()
        val userRef = db.collection("users").document(uid)
        val profileRef = userRef.collection("rider_profile").document("details")

        db.batch().apply {
            update(userRef, mapOf(
                "holderName" to holderName,
                "homeStop" to homeStop,
                "workStop" to workStop,
                "alertsEnabled" to alertsEnabled
            ))
            set(profileRef, RiderProfileDetails(
                userId = uid,
                phoneNumber = phoneNumber,
                riderCategory = riderCategory,
                idNumber = idNumber,
                emergencyContact = emergencyContact
            ))
        }.commit()
    }
}
