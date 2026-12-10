package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MalutiRepository
import com.example.data.TransitScheduleCatalog
import com.example.model.BusRoute
import com.example.model.PendingTopUpCheckout
import com.example.model.RiderProfileDetails
import com.example.model.TravelLog
import com.example.model.UiState
import com.example.model.UserSmartCard
import com.example.payment.PaystackGateway
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToLong

class MalutiViewModel(
    private val repository: MalutiRepository,
    private val currentUserId: String,
    private val initialDisplayName: String?,
    private val initialEmail: String?,
    private val initialHomeStop: String = "Ha Thetsane",
    private val initialWorkStop: String = "Maseru Central",
    private val initialAlertsEnabled: Boolean = true,
    private val paystackGateway: PaystackGateway = PaystackGateway()
) : ViewModel() {

    val isPaystackConfigured: Boolean
        get() = paystackGateway.isConfigured()

    val cardState: StateFlow<UiState<UserSmartCard>> = repository.observeSmartCard(currentUserId)
        .map<UserSmartCard?, UiState<UserSmartCard>> { card ->
            if (card != null) UiState.Success(card) else UiState.Loading
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing smart card", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load Smart Card"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val logsState: StateFlow<UiState<List<TravelLog>>> = repository.observeTravelLogs(currentUserId)
        .map<List<TravelLog>, UiState<List<TravelLog>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing travel logs", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load Travel Logs"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val riderProfileState: StateFlow<RiderProfileDetails> = repository.observeRiderProfile(currentUserId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = RiderProfileDetails(userId = currentUserId)
        )

    private val _liveBuses = MutableStateFlow(TransitScheduleCatalog.computeLiveBuses())
    val liveBuses: StateFlow<List<BusRoute>> = _liveBuses.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _pendingCheckout = MutableStateFlow<PendingTopUpCheckout?>(null)
    val pendingCheckout: StateFlow<PendingTopUpCheckout?> = _pendingCheckout.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            val res = repository.ensureSmartCardExists(
                userId = currentUserId,
                displayName = initialDisplayName,
                email = initialEmail,
                homeStop = initialHomeStop,
                workStop = initialWorkStop,
                alertsEnabled = initialAlertsEnabled
            )
            res.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Unable to initialize Smart Card")
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(15_000L)
                _liveBuses.value = TransitScheduleCatalog.computeLiveBuses()
            }
        }
    }

    fun refreshLiveBuses() {
        _liveBuses.value = TransitScheduleCatalog.computeLiveBuses()
    }

    fun startPaystackTopUp(
        route: BusRoute,
        tripCount: Int,
        payerName: String,
        payerEmail: String,
        payerPhone: String
    ) {
        val safeTrips = tripCount.coerceIn(1, 100)
        val totalZar = route.fareAmount * safeTrips
        viewModelScope.launch {
            _isBusy.value = true
            val result = paystackGateway.initializeZarCheckout(
                email = payerEmail,
                fullName = payerName,
                phone = payerPhone,
                busCode = route.busCode,
                routeName = route.routeName,
                tripCount = safeTrips,
                totalAmountZar = totalZar
            )
            _isBusy.value = false
            result.onSuccess { initData ->
                _pendingCheckout.value = PendingTopUpCheckout(
                    route = route,
                    tripCount = safeTrips,
                    totalAmountZar = totalZar,
                    payerName = payerName.trim(),
                    payerEmail = payerEmail.trim(),
                    payerPhone = payerPhone.trim(),
                    reference = initData.reference,
                    authorizationUrl = initData.authorization_url
                )
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Unable to initialize Paystack checkout")
            }
        }
    }

    fun verifyAndCompletePaystackTopUp(onSuccess: () -> Unit = {}) {
        val pending = _pendingCheckout.value ?: return
        val card = (cardState.value as? UiState.Success)?.data ?: return
        val expectedCents = (pending.totalAmountZar * 100.0).roundToLong()

        viewModelScope.launch {
            _isBusy.value = true
            val verifyRes = paystackGateway.verifyZarPayment(
                reference = pending.reference,
                expectedAmountCents = expectedCents
            )
            verifyRes.onSuccess {
                val creditRes = repository.topUpTrips(
                    userId = currentUserId,
                    currentCard = card,
                    route = pending.route,
                    tripCount = pending.tripCount,
                    totalAmountZar = pending.totalAmountZar,
                    paymentReference = pending.reference
                )
                _isBusy.value = false
                creditRes.onSuccess {
                    _pendingCheckout.value = null
                    val formatted = String.format(Locale.US, "R %.2f", pending.totalAmountZar)
                    _snackbarEvents.tryEmit(
                        "Payment verified ($formatted) • +${pending.tripCount} trips added"
                    )
                    onSuccess()
                }.onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Payment verified, but failed to credit trips")
                }
            }.onFailure { err ->
                _isBusy.value = false
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Payment not yet verified with Paystack")
            }
        }
    }

    fun cancelPaystackCheckout() {
        _pendingCheckout.value = null
    }

    fun boardBus(bus: BusRoute, entryMethod: String, onSuccess: () -> Unit = {}) {
        val card = (cardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.boardBus(currentUserId, card, bus, entryMethod)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("Boarded ${bus.busCode} via $entryMethod • 1 trip used")
                onSuccess()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not board bus")
            }
        }
    }

    fun markArrived(logIdOverride: String? = null) {
        val card = (cardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.markArrived(currentUserId, card, logIdOverride)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("Marked Arrived • +15 loyalty points earned!")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not mark arrived")
            }
        }
    }

    fun saveRoutePreferences(
        holderName: String,
        homeStop: String,
        workStop: String,
        alertsEnabled: Boolean,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateRoutePreferences(
                userId = currentUserId,
                holderName = holderName,
                homeStop = homeStop,
                workStop = workStop,
                alertsEnabled = alertsEnabled
            )
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("Home & Work route alerts saved")
                onComplete()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to save preferences")
            }
        }
    }

    fun saveRiderProfile(
        holderName: String,
        homeStop: String,
        workStop: String,
        alertsEnabled: Boolean,
        phoneNumber: String,
        riderCategory: String,
        idNumber: String,
        emergencyContact: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveRiderProfile(
                userId = currentUserId,
                holderName = holderName,
                homeStop = homeStop,
                workStop = workStop,
                alertsEnabled = alertsEnabled,
                phoneNumber = phoneNumber,
                riderCategory = riderCategory,
                idNumber = idNumber,
                emergencyContact = emergencyContact
            )
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("Rider profile saved")
                onComplete()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to save rider profile")
            }
        }
    }

    private companion object {
        const val TAG = "MalutiVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
