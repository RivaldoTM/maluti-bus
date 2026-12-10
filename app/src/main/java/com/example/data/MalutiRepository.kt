package com.example.data

import com.example.model.BusRoute
import com.example.model.RiderProfileDetails
import com.example.model.TravelLog
import com.example.model.UserSmartCard
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MalutiRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")
    }

    fun observeSmartCard(userId: String): Flow<UserSmartCard?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserSmartCard::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTravelLogs(userId: String): Flow<List<TravelLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/travel_logs"
        emitAll(
            db.collection("users").document(uid).collection("travel_logs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TravelLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRiderProfile(userId: String): Flow<RiderProfileDetails> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/rider_profile/details"
        emitAll(
            db.collection("users").document(uid)
                .collection("rider_profile").document("details")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        RiderProfileDetails(userId = uid)
                    } else {
                        snapshot.toObject(
                            RiderProfileDetails::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: RiderProfileDetails(userId = uid)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(RiderProfileDetails(userId = uid))
                }
        )
    }

    suspend fun ensureSmartCardExists(
        userId: String,
        displayName: String?,
        email: String?,
        homeStop: String = "Ha Thetsane",
        workStop: String = "Maseru Central",
        alertsEnabled: Boolean = true
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName?.trim()?.take(60)?.ifBlank { "Maluti Rider" } ?: "Maluti Rider"
                val safeEmail = email?.trim()?.take(120) ?: ""
                val safeHome = homeStop.trim().take(80).ifBlank { "Ha Thetsane" }
                val safeWork = workStop.trim().take(80).ifBlank { "Maseru Central" }
                val suffix = uid.filter { it.isLetterOrDigit() }.takeLast(4).uppercase().padStart(4, '7')
                val payload = mapOf(
                    "userId" to uid,
                    "holderName" to safeName,
                    "email" to safeEmail,
                    "cardNumber" to "MLT 4829 7104 $suffix",
                    "expiryDate" to "12/28",
                    "tripsLeft" to 5L,
                    "balanceAmount" to 100.0,
                    "points" to 50L,
                    "homeStop" to safeHome,
                    "workStop" to safeWork,
                    "alertsEnabled" to alertsEnabled,
                    "activeTripId" to "",
                    "activeBusCode" to "",
                    "activeRouteLabel" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun topUpTrips(
        userId: String,
        currentCard: UserSmartCard,
        route: BusRoute,
        tripCount: Int,
        totalAmountZar: Double,
        paymentReference: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val safeTrips = tripCount.coerceIn(1, 1000)
            val safeAmount = totalAmountZar.coerceIn(0.0, 100000.0)
            val bonusPoints = (safeTrips * 5L).coerceIn(5L, 10000L)

            val newTrips = (currentCard.tripsLeft + safeTrips).coerceAtMost(10000L)
            val newBalance = (currentCard.balanceAmount + safeAmount).coerceAtMost(1000000.0)
            val newPoints = (currentCard.points + bonusPoints).coerceAtMost(10000000L)

            val userRef = db.collection("users").document(uid)
            val logRef = userRef.collection("travel_logs").document()
            val timeLabel = TransitScheduleCatalog.formatCurrentTimeLabel()

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "tripsLeft" to newTrips,
                    "balanceAmount" to newBalance,
                    "points" to newPoints,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "busCode" to route.busCode.take(24),
                    "routeName" to "${route.busCode} • ${route.routeName}".take(100),
                    "departureStop" to "Paystack ZAR • ${paymentReference.take(30)}".take(80),
                    "destinationStop" to "+$safeTrips Trips Added".take(80),
                    "scheduledArrival" to timeLabel,
                    "entryMethod" to "TOP_UP",
                    "status" to "COMPLETED",
                    "tripsDelta" to safeTrips.toLong(),
                    "amountDelta" to safeAmount,
                    "pointsEarned" to bonusPoints,
                    "arrivedAtLabel" to timeLabel,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun boardBus(
        userId: String,
        currentCard: UserSmartCard,
        bus: BusRoute,
        entryMethod: String
    ): Result<String> {
        val path = "users/$userId/travel_logs"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            if (currentCard.tripsLeft <= 0L) {
                return Result.failure(IllegalStateException("No trips remaining. Please top up your smart card first."))
            }
            if (currentCard.activeTripId.isNotBlank()) {
                return Result.failure(
                    IllegalStateException("You are currently aboard ${currentCard.activeBusCode}. Mark arrived before boarding another bus.")
                )
            }
            val safeEntry = if (entryMethod == "NFC") "NFC" else "TAP"
            val newTrips = (currentCard.tripsLeft - 1L).coerceAtLeast(0L)
            val newBalance = (currentCard.balanceAmount - bus.fareAmount).coerceAtLeast(0.0)
            val newPoints = (currentCard.points + 10L).coerceAtMost(10000000L)

            val userRef = db.collection("users").document(uid)
            val logRef = userRef.collection("travel_logs").document()

            val batch = db.batch()
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "busCode" to bus.busCode.take(24),
                    "routeName" to bus.routeName.take(100),
                    "departureStop" to bus.departureStop.take(80),
                    "destinationStop" to bus.destinationStop.take(80),
                    "scheduledArrival" to bus.arrivalTime.take(32),
                    "entryMethod" to safeEntry,
                    "status" to "BOARDED",
                    "tripsDelta" to -1L,
                    "amountDelta" to -bus.fareAmount,
                    "pointsEarned" to 10L,
                    "arrivedAtLabel" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "tripsLeft" to newTrips,
                    "balanceAmount" to newBalance,
                    "points" to newPoints,
                    "activeTripId" to logRef.id,
                    "activeBusCode" to bus.busCode.take(24),
                    "activeRouteLabel" to bus.routeName.take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(logRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markArrived(
        userId: String,
        currentCard: UserSmartCard,
        logIdOverride: String? = null
    ): Result<Unit> {
        val targetLogId = logIdOverride?.takeIf { it.isNotBlank() } ?: currentCard.activeTripId
        val path = "users/$userId/travel_logs/$targetLogId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            require(targetLogId.isNotBlank()) { "No active boarded trip found." }

            val userRef = db.collection("users").document(uid)
            val logRef = userRef.collection("travel_logs").document(targetLogId)
            val arrivedLabel = TransitScheduleCatalog.formatCurrentTimeLabel()

            val batch = db.batch()
            batch.update(
                logRef,
                mapOf(
                    "status" to "ARRIVED",
                    "pointsEarned" to 25L,
                    "arrivedAtLabel" to arrivedLabel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "points" to (currentCard.points + 15L).coerceAtMost(10000000L),
                    "activeTripId" to "",
                    "activeBusCode" to "",
                    "activeRouteLabel" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoutePreferences(
        userId: String,
        holderName: String,
        homeStop: String,
        workStop: String,
        alertsEnabled: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val safeName = holderName.trim().take(60).ifBlank { "Maluti Rider" }
            val safeHome = homeStop.trim().take(80)
            val safeWork = workStop.trim().take(80)

            db.collection("users").document(uid).update(
                mapOf(
                    "holderName" to safeName,
                    "homeStop" to safeHome,
                    "workStop" to safeWork,
                    "alertsEnabled" to alertsEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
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
    ): Result<Unit> {
        val path = "users/$userId/rider_profile/details"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val safeName = holderName.trim().take(60).ifBlank { "Maluti Rider" }
            val safeHome = homeStop.trim().take(80)
            val safeWork = workStop.trim().take(80)
            val safePhone = phoneNumber.trim().take(32)
            val safeCategory = if (riderCategory in listOf("Commuter", "Student", "Senior", "Corporate")) {
                riderCategory
            } else {
                "Commuter"
            }
            val safeId = idNumber.trim().take(40)
            val safeEmergency = emergencyContact.trim().take(80)

            val userRef = db.collection("users").document(uid)
            val profileRef = userRef.collection("rider_profile").document("details")

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "holderName" to safeName,
                    "homeStop" to safeHome,
                    "workStop" to safeWork,
                    "alertsEnabled" to alertsEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                profileRef,
                mapOf(
                    "userId" to uid,
                    "phoneNumber" to safePhone,
                    "riderCategory" to safeCategory,
                    "idNumber" to safeId,
                    "emergencyContact" to safeEmergency,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
