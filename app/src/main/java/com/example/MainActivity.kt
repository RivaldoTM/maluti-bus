package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.PendingRegistrationProfile
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.MalutiRepository
import com.example.data.TransitScheduleCatalog
import com.example.location.UserLocationResolver
import com.example.location.UserLocationState
import com.example.model.BusRoute
import com.example.model.UiState
import com.example.notifications.BusAlertNotifier
import com.example.security.SecurityPreferences
import com.example.ui.MalutiViewModel
import com.example.ui.components.MalutiBottomDock
import com.example.ui.components.MalutiDockItem
import com.example.ui.components.MalutiMilestoneDialog
import com.example.ui.components.MalutiStoryItem
import com.example.ui.components.MalutiStoryViewerOverlay
import com.example.ui.components.NfcScanSheet
import com.example.ui.components.RouteAlertsSheet
import com.example.ui.components.StoryActionType
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.BusesScreen
import com.example.ui.screens.MalutiSplashScreen
import com.example.ui.screens.PassHomeScreen
import com.example.ui.screens.RiderProfileScreen
import com.example.ui.screens.TopUpScreen
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiBusTheme
import com.example.ui.theme.MalutiMotion
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import com.example.ui.theme.malutiCanvasBackground
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var pendingTabFromNotification by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingTabFromNotification = intent?.getStringExtra(BusAlertNotifier.EXTRA_TARGET_TAB)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        BusAlertNotifier.ensureChannel(this)
        setContent {
            var useEnergyCharcoalTheme by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(useEnergyCharcoalTheme) {
                val barStyle = if (useEnergyCharcoalTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            MalutiBusTheme(useEnergyCharcoalTheme = useEnergyCharcoalTheme) {
                AppNavigation(
                    useEnergyCharcoalTheme = useEnergyCharcoalTheme,
                    onThemeChange = { useEnergyCharcoalTheme = it },
                    pendingNotificationTab = pendingTabFromNotification,
                    onConsumeNotificationTab = { pendingTabFromNotification = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(BusAlertNotifier.EXTRA_TARGET_TAB)?.let { tab ->
            pendingTabFromNotification = tab
        }
    }
}

private enum class MainTab {
    PASS,
    BUSES,
    ACCOUNT
}

@Composable
fun AppNavigation(
    useEnergyCharcoalTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    pendingNotificationTab: String?,
    onConsumeNotificationTab: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isCheckingAutoSignIn by remember { mutableStateOf(currentUser == null) }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var pendingRegistrationProfile by remember { mutableStateOf<PendingRegistrationProfile?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(showSplash) {
        if (!showSplash) {
            if (currentUser == null) {
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        currentUser = Firebase.auth.currentUser
                        isCheckingAutoSignIn = false
                    },
                    onUnauthenticated = {
                        isCheckingAutoSignIn = false
                    },
                    scope = scope
                )
            } else {
                isCheckingAutoSignIn = false
            }
        }
    }

    val user = currentUser
    val tokens = LocalMalutiTokens.current
    val rootStage = when {
        showSplash -> "SPLASH"
        isCheckingAutoSignIn && user == null -> "CHECKING"
        user == null -> "AUTH"
        else -> "APP_${user.uid}"
    }

    AnimatedContent(
        targetState = rootStage,
        transitionSpec = {
            (fadeIn(tween(380)) + scaleIn(initialScale = 0.96f)) togetherWith
                (fadeOut(tween(260)))
        },
        label = "root_stage_transition"
    ) { stage ->
        when {
            stage == "SPLASH" -> {
                MalutiSplashScreen(
                    onSplashFinished = { showSplash = false }
                )
            }
            stage == "CHECKING" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .malutiCanvasBackground(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = tokens.primary)
                }
            }
            stage == "AUTH" || user == null -> {
                AuthScreen(
                    onPrepareRegistrationProfile = { pendingRegistrationProfile = it },
                    onClearPendingProfile = { pendingRegistrationProfile = null },
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                )
            }
            else -> {
                key(user.uid) {
                    MalutiAuthenticatedApp(
                        user = user,
                        pendingRegistrationProfile = pendingRegistrationProfile,
                        useEnergyCharcoalTheme = useEnergyCharcoalTheme,
                        onThemeChange = onThemeChange,
                        pendingNotificationTab = pendingNotificationTab,
                        onConsumeNotificationTab = onConsumeNotificationTab,
                        onSignOut = {
                            pendingRegistrationProfile = null
                            signOut(credentialManager = credentialManager, scope = scope)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MalutiAuthenticatedApp(
    user: FirebaseUser,
    pendingRegistrationProfile: PendingRegistrationProfile?,
    useEnergyCharcoalTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    pendingNotificationTab: String?,
    onConsumeNotificationTab: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    val currentUserId = user.uid

    val securityPrefs = remember(context, currentUserId) {
        SecurityPreferences(context, currentUserId)
    }

    // Security-First Defaults: sensitive balances/numbers always start masked on launch
    var isBalanceVisible by remember { mutableStateOf(false) }
    var isCardFrozen by remember(currentUserId) { mutableStateOf(securityPrefs.isCardFrozen()) }
    var useSimpleMode by remember(currentUserId) { mutableStateOf(securityPrefs.isSimpleMode()) }

    LaunchedEffect(currentUserId) {
        useSimpleMode = securityPrefs.isSimpleMode()
        onThemeChange(securityPrefs.isCharcoalCyanTheme())
    }

    val viewModel: MalutiViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MalutiViewModel(
                    repository = MalutiRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = pendingRegistrationProfile?.holderName?.ifBlank { null }
                        ?: user.displayName,
                    initialEmail = user.email,
                    initialHomeStop = pendingRegistrationProfile?.homeStop ?: "Ha Thetsane",
                    initialWorkStop = pendingRegistrationProfile?.workStop ?: "Maseru Central",
                    initialAlertsEnabled = pendingRegistrationProfile?.alertsEnabled ?: true
                )
            }
        }
    )

    val cardState by viewModel.cardState.collectAsStateWithLifecycle()
    val logsState by viewModel.logsState.collectAsStateWithLifecycle()
    val riderProfile by viewModel.riderProfileState.collectAsStateWithLifecycle()
    val liveBuses by viewModel.liveBuses.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val pendingCheckout by viewModel.pendingCheckout.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.PASS) }
    var showTopUpPage by rememberSaveable { mutableStateOf(false) }
    var showRiderProfilePage by rememberSaveable { mutableStateOf(false) }
    var showNfcSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var milestoneMessage by remember { mutableStateOf<Pair<String, String>?>(null) }
    var storyViewerState by remember { mutableStateOf<Pair<List<MalutiStoryItem>, Int>?>(null) }

    LaunchedEffect(pendingNotificationTab) {
        if (pendingNotificationTab == BusAlertNotifier.TAB_BUSES) {
            showTopUpPage = false
            showRiderProfilePage = false
            showNfcSheet = false
            showSettingsSheet = false
            storyViewerState = null
            selectedTab = MainTab.BUSES
            onConsumeNotificationTab()
        }
    }

    var locationState by remember { mutableStateOf(UserLocationState()) }

    val fallbackHomeStop = (cardState as? UiState.Success)?.data?.homeStop ?: "Maseru Central"

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        scope.launch {
            locationState = UserLocationResolver.resolveCurrentStop(context, fallbackHomeStop)
        }
    }

    LaunchedEffect(fallbackHomeStop) {
        locationState = UserLocationResolver.resolveCurrentStop(context, fallbackHomeStop)
    }

    var pendingAlertBus by remember { mutableStateOf<Triple<BusRoute, String, String>?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingAlertBus
        if (granted && pending != null) {
            BusAlertNotifier.sendUpcomingBusAlert(
                context = context,
                busCode = pending.first.busCode,
                routeName = pending.first.routeName,
                targetLabel = pending.second,
                stopName = pending.third,
                etaMinutes = pending.first.etaMinutes,
                whereabouts = pending.first.currentWhereabouts,
                departureTime = pending.first.departureTime,
                arrivalTime = pending.first.arrivalTime
            )
        }
        pendingAlertBus = null
    }

    fun triggerUpcomingAlert(bus: BusRoute, label: String, stop: String) {
        if (BusAlertNotifier.hasNotificationPermission(context)) {
            BusAlertNotifier.sendUpcomingBusAlert(
                context = context,
                busCode = bus.busCode,
                routeName = bus.routeName,
                targetLabel = label,
                stopName = stop,
                etaMinutes = bus.etaMinutes,
                whereabouts = bus.currentWhereabouts,
                departureTime = bus.departureTime,
                arrivalTime = bus.arrivalTime
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingAlertBus = Triple(bus, label, stop)
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    BackHandler(
        enabled = storyViewerState != null || showTopUpPage || showRiderProfilePage || showNfcSheet || showSettingsSheet || selectedTab != MainTab.PASS
    ) {
        when {
            storyViewerState != null -> storyViewerState = null
            showTopUpPage -> {
                if (pendingCheckout != null) {
                    viewModel.cancelPaystackCheckout()
                } else {
                    showTopUpPage = false
                }
            }
            showRiderProfilePage -> showRiderProfilePage = false
            showNfcSheet -> showNfcSheet = false
            showSettingsSheet -> showSettingsSheet = false
            selectedTab != MainTab.PASS -> selectedTab = MainTab.PASS
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .malutiCanvasBackground()
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = if (showTopUpPage || showRiderProfilePage || cardState !is UiState.Success) 16.dp else 94.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(MalutiRadii.md),
                        containerColor = tokens.primary,
                        contentColor = tokens.onPrimary
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
            ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (val state = cardState) {
                    UiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = tokens.primary)
                                Text(
                                    text = "Loading your Transit Pass...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.textSecondary,
                                    modifier = Modifier.padding(top = MalutiSpacing.sm)
                                )
                            }
                        }
                    }
                    is UiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(MalutiSpacing.xl),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(MalutiRadii.xl),
                                color = tokens.alertRedContainer,
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp
                            ) {
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = tokens.alertRedText,
                                    modifier = Modifier.padding(MalutiSpacing.lg)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        val card = state.data
                        val locationBus = TransitScheduleCatalog.busForLocation(
                            locationState.stopName,
                            liveBuses
                        )
                        val activeBus = if (card.activeBusCode.isNotBlank()) {
                            liveBuses.firstOrNull { it.busCode == card.activeBusCode } ?: locationBus
                        } else {
                            null
                        }

                        val navDestinationKey = when {
                            showTopUpPage -> "TOP_UP"
                            showRiderProfilePage -> "RIDER_PROFILE"
                            else -> selectedTab.name
                        }
                        AnimatedContent(
                            targetState = navDestinationKey,
                            transitionSpec = {
                                (slideInVertically(tween(260)) { it / 16 } + fadeIn(tween(260))) togetherWith
                                    fadeOut(tween(180))
                            },
                            label = "main_destination_transition"
                        ) { dest ->
                            when (dest) {
                                "TOP_UP" -> {
                                    TopUpScreen(
                                        card = card,
                                        riderProfile = riderProfile,
                                        routes = liveBuses,
                                        isBusy = isBusy,
                                        isPaystackConfigured = viewModel.isPaystackConfigured,
                                        pendingCheckout = pendingCheckout,
                                        onStartPaystackCheckout = { route, tripCount, name, email, phone ->
                                            viewModel.startPaystackTopUp(
                                                route = route,
                                                tripCount = tripCount,
                                                payerName = name,
                                                payerEmail = email,
                                                payerPhone = phone
                                            )
                                        },
                                        onVerifyPaystackPayment = {
                                            val tripCountSnapshot = pendingCheckout?.tripCount ?: 0
                                            val amountSnapshot = pendingCheckout?.totalAmountZar ?: 0.0
                                            viewModel.verifyAndCompletePaystackTopUp {
                                                showTopUpPage = false
                                                milestoneMessage = Pair(
                                                    "Top-Up Successful!",
                                                    "+$tripCountSnapshot trips (${String.format(java.util.Locale.US, "R %.2f", amountSnapshot)}) added to your Smart Pass."
                                                )
                                            }
                                        },
                                        onCancelPaystackCheckout = {
                                            viewModel.cancelPaystackCheckout()
                                        },
                                        onBackClick = {
                                            viewModel.cancelPaystackCheckout()
                                            showTopUpPage = false
                                        }
                                    )
                                }
                                "RIDER_PROFILE" -> {
                                    RiderProfileScreen(
                                        card = card,
                                        riderProfile = riderProfile,
                                        isBusy = isBusy,
                                        onSaveProfile = { name, home, work, alerts, phone, category, idNo, emergency ->
                                            viewModel.saveRiderProfile(
                                                holderName = name,
                                                homeStop = home,
                                                workStop = work,
                                                alertsEnabled = alerts,
                                                phoneNumber = phone,
                                                riderCategory = category,
                                                idNumber = idNo,
                                                emergencyContact = emergency
                                            ) {
                                                showRiderProfilePage = false
                                            }
                                        },
                                        onBackClick = { showRiderProfilePage = false }
                                    )
                                }
                                else -> {
                                    when (MainTab.valueOf(dest)) {
                                    MainTab.PASS -> {
                                        PassHomeScreen(
                                            card = card,
                                            locationState = locationState,
                                            logsState = logsState,
                                            isBalanceVisible = isBalanceVisible,
                                            isCardFrozen = isCardFrozen,
                                            useSimpleMode = useSimpleMode,
                                            isBusy = isBusy,
                                            onToggleBalanceVisibility = {
                                                isBalanceVisible = !isBalanceVisible
                                            },
                                            onTopUpClick = { showTopUpPage = true },
                                            onNfcScanClick = { showNfcSheet = true },
                                            onSettingsClick = { selectedTab = MainTab.ACCOUNT },
                                            onMarkArrivedClick = {
                                                viewModel.markArrived()
                                                milestoneMessage = Pair(
                                                    "Trip Completed!",
                                                    "Safe arrival logged (+15 loyalty points earned)."
                                                )
                                            },
                                            onViewBusesClick = { selectedTab = MainTab.BUSES },
                                            onOpenStory = { stories, index ->
                                                storyViewerState = stories to index
                                            },
                                            onSignOutClick = onSignOut
                                        )
                                    }
                                    MainTab.BUSES -> {
                                        BusesScreen(
                                            card = card,
                                            locationState = locationState,
                                            liveBuses = liveBuses,
                                            activeBus = activeBus,
                                            useSimpleMode = useSimpleMode,
                                            isBusy = isBusy,
                                            onRequestLocationPermission = {
                                                locationPermissionLauncher.launch(
                                                    arrayOf(
                                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                                    )
                                                )
                                            },
                                            onRefreshLocation = {
                                                scope.launch {
                                                    viewModel.refreshLiveBuses()
                                                    locationState = UserLocationResolver.resolveCurrentStop(
                                                        context,
                                                        card.homeStop
                                                    )
                                                }
                                            },
                                            onMarkArrivedClick = {
                                                viewModel.markArrived()
                                                milestoneMessage = Pair(
                                                    "Trip Completed!",
                                                    "Safe arrival logged (+15 loyalty points earned)."
                                                )
                                            }
                                        )
                                    }
                                    MainTab.ACCOUNT -> {
                                        AccountScreen(
                                            card = card,
                                            riderProfile = riderProfile,
                                            locationState = locationState,
                                            logsState = logsState,
                                            isBalanceVisible = isBalanceVisible,
                                            isCardFrozen = isCardFrozen,
                                            useEnergyCharcoalTheme = useEnergyCharcoalTheme,
                                            useSimpleMode = useSimpleMode,
                                            isBusy = isBusy,
                                            onToggleBalanceVisibility = {
                                                isBalanceVisible = !isBalanceVisible
                                            },
                                            onRiderProfileClick = { showRiderProfilePage = true },
                                            onToggleCardFrozen = { frozen ->
                                                isCardFrozen = frozen
                                                securityPrefs.setCardFrozen(frozen)
                                            },
                                            onToggleTheme = { enabled ->
                                                securityPrefs.setCharcoalCyanTheme(enabled)
                                                onThemeChange(enabled)
                                            },
                                            onToggleSimpleMode = { enabled ->
                                                useSimpleMode = enabled
                                                securityPrefs.setSimpleMode(enabled)
                                            },
                                            onEditSettingsClick = { showSettingsSheet = true },
                                            onRequestLocationPermission = {
                                                locationPermissionLauncher.launch(
                                                    arrayOf(
                                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                                    )
                                                )
                                            },
                                            onMarkArrivedLog = { logId ->
                                                viewModel.markArrived(logId)
                                                milestoneMessage = Pair(
                                                    "Trip Completed!",
                                                    "Safe arrival logged (+15 loyalty points earned)."
                                                )
                                            },
                                            onSignOutClick = onSignOut
                                        )
                                    }
                                }
                                }
                            }
                        }

                        if (showNfcSheet) {
                            NfcScanSheet(
                                card = card,
                                currentStopName = locationState.stopName,
                                locationBus = locationBus,
                                availableBuses = liveBuses,
                                isCardFrozen = isCardFrozen,
                                isBusy = isBusy,
                                onBoardSuccess = { bus, method ->
                                    if (!isCardFrozen) {
                                        viewModel.boardBus(bus, method) {
                                            showNfcSheet = false
                                            selectedTab = MainTab.BUSES
                                        }
                                    }
                                },
                                onDismiss = { showNfcSheet = false }
                            )
                        }

                        if (showSettingsSheet) {
                            RouteAlertsSheet(
                                card = card,
                                locationState = locationState,
                                isBusy = isBusy,
                                onRequestLocationPermission = {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                onRefreshLocation = {
                                    scope.launch {
                                        locationState = UserLocationResolver.resolveCurrentStop(
                                            context,
                                            card.homeStop
                                        )
                                    }
                                },
                                onSave = { name, home, work, enabled ->
                                    viewModel.saveRoutePreferences(name, home, work, enabled) {
                                        showSettingsSheet = false
                                        if (enabled) {
                                            val matchBus = TransitScheduleCatalog.busForLocation(home, liveBuses)
                                            triggerUpcomingAlert(matchBus, "Home", home)
                                        }
                                    }
                                },
                                onTestAlert = { home, _ ->
                                    val matchBus = TransitScheduleCatalog.busForLocation(home, liveBuses)
                                    triggerUpcomingAlert(matchBus, "Home", home)
                                },
                                onDismiss = { showSettingsSheet = false }
                            )
                        }

                        milestoneMessage?.let { (title, subtitle) ->
                            MalutiMilestoneDialog(
                                title = title,
                                subtitle = subtitle,
                                onDismiss = { milestoneMessage = null }
                            )
                        }
                    }
                }
            }
        }
    }

        // True floating bottom navigation capsule overlaid at bottom center
        if (!showTopUpPage && !showRiderProfilePage && cardState is UiState.Success && storyViewerState == null) {
            val passLabel = stringResource(R.string.tab_pass)
            val busesLabel = stringResource(R.string.tab_buses)
            val accountLabel = stringResource(R.string.tab_account)
            val dockItems = remember(passLabel, busesLabel, accountLabel) {
                listOf(
                    MalutiDockItem(
                        id = MainTab.PASS.name,
                        label = passLabel,
                        selectedIcon = Icons.Rounded.ConfirmationNumber,
                        unselectedIcon = Icons.Outlined.ConfirmationNumber,
                        testTag = "nav_tab_pass"
                    ),
                    MalutiDockItem(
                        id = MainTab.BUSES.name,
                        label = busesLabel,
                        selectedIcon = Icons.Rounded.DirectionsBus,
                        unselectedIcon = Icons.Outlined.DirectionsBus,
                        testTag = "nav_tab_buses"
                    ),
                    MalutiDockItem(
                        id = MainTab.ACCOUNT.name,
                        label = accountLabel,
                        selectedIcon = Icons.Rounded.AccountCircle,
                        unselectedIcon = Icons.Outlined.AccountCircle,
                        testTag = "nav_tab_account"
                    )
                )
            }
            MalutiBottomDock(
                items = dockItems,
                selectedIndex = MainTab.entries.indexOf(selectedTab),
                onSelect = { index ->
                    haptics.tap()
                    selectedTab = MainTab.entries[index]
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Full-Screen Story Preview strictly bounded within status bar & navigation bar
        AnimatedVisibility(
            visible = storyViewerState != null,
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.96f),
            exit = fadeOut(tween(180))
        ) {
            storyViewerState?.let { (stories, index) ->
                MalutiStoryViewerOverlay(
                    stories = stories,
                    initialIndex = index,
                    onAction = { actionType ->
                        storyViewerState = null
                        when (actionType) {
                            StoryActionType.OPEN_BUSES -> selectedTab = MainTab.BUSES
                            StoryActionType.OPEN_NFC -> showNfcSheet = true
                            StoryActionType.OPEN_TOP_UP -> showTopUpPage = true
                            StoryActionType.OPEN_ACCOUNT -> selectedTab = MainTab.ACCOUNT
                        }
                    },
                    onDismiss = { storyViewerState = null }
                )
            }
        }
    }
}
