package com.example

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.location.UserLocationState
import com.example.model.BusRoute
import com.example.model.UiState
import com.example.ui.components.MalutiBottomDock
import com.example.ui.components.MalutiDockItem
import com.example.ui.components.MalutiMilestoneDialog
import com.example.ui.components.MalutiStoryItem
import com.example.ui.components.MalutiStoryViewerOverlay
import com.example.ui.components.StoryActionType
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.BusesScreen
import com.example.ui.screens.MalutiSplashScreen
import com.example.ui.screens.PassHomeScreen
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiBusTheme
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import com.example.ui.theme.malutiCanvasBackground

private enum class MainTab {
    PASS,
    BUSES,
    ACCOUNT
}

@Composable
fun App() {
    var useEnergyCharcoalTheme by rememberSaveable { mutableStateOf(false) }

    MalutiBusTheme(useEnergyCharcoalTheme = useEnergyCharcoalTheme) {
        AppNavigation(
            useEnergyCharcoalTheme = useEnergyCharcoalTheme,
            onThemeChange = { useEnergyCharcoalTheme = it }
        )
    }
}

@Composable
fun AppNavigation(
    useEnergyCharcoalTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    val tokens = LocalMalutiTokens.current
    var showSplash by rememberSaveable { mutableStateOf(true) }
    
    // In a real KMP app, we would use a shared AuthManager/Repository
    // For this conversion, we'll maintain the high-level state
    var isLoggedIn by rememberSaveable { mutableStateOf(false) }

    val rootStage = when {
        showSplash -> "SPLASH"
        !isLoggedIn -> "AUTH"
        else -> "APP"
    }

    AnimatedContent(
        targetState = rootStage,
        transitionSpec = {
            (fadeIn(tween(380)) + scaleIn(initialScale = 0.96f)) togetherWith
                (fadeOut(tween(260)))
        },
        label = "root_stage_transition"
    ) { stage ->
        when (stage) {
            "SPLASH" -> {
                MalutiSplashScreen(
                    onSplashFinished = { showSplash = false }
                )
            }
            "AUTH" -> {
                // We would render the AuthScreen here
                // For now, let's auto-login to show the dashboard
                LaunchedEffect(Unit) {
                    isLoggedIn = true 
                }
            }
            else -> {
                MalutiMainApp(
                    useEnergyCharcoalTheme = useEnergyCharcoalTheme,
                    onThemeChange = onThemeChange,
                    onSignOut = { isLoggedIn = false }
                )
            }
        }
    }
}

@Composable
fun MalutiMainApp(
    useEnergyCharcoalTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.PASS) }
    var storyViewerState by remember { mutableStateOf<Pair<List<MalutiStoryItem>, Int>?>(null) }
    var milestoneMessage by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Mock states for the initial migration
    val cardState = UiState.Loading // This would come from your ViewModel
    val logsState = UiState.Success(emptyList<com.example.model.TravelLog>())
    val locationState = UserLocationState()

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
                    modifier = Modifier.padding(bottom = 94.dp)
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
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            (slideInVertically(tween(260)) { it / 16 } + fadeIn(tween(260))) togetherWith
                                fadeOut(tween(180))
                        },
                        label = "main_destination_transition"
                    ) { dest ->
                        when (dest) {
                            MainTab.PASS -> {
                                PassHomeScreen(
                                    card = com.example.model.UserSmartCard(),
                                    locationState = locationState,
                                    logsState = logsState,
                                    isBalanceVisible = true,
                                    isCardFrozen = false,
                                    isBusy = false,
                                    onToggleBalanceVisibility = {},
                                    onTopUpClick = {},
                                    onNfcScanClick = {},
                                    onSettingsClick = {},
                                    onMarkArrivedClick = {},
                                    onViewBusesClick = { selectedTab = MainTab.BUSES },
                                    onOpenStory = { stories, index -> storyViewerState = stories to index },
                                    onSignOutClick = onSignOut
                                )
                            }
                            MainTab.BUSES -> {
                                BusesScreen(
                                    card = com.example.model.UserSmartCard(),
                                    locationState = locationState,
                                    liveBuses = emptyList(),
                                    activeBus = null,
                                    isBusy = false,
                                    onRequestLocationPermission = {},
                                    onRefreshLocation = {},
                                    onMarkArrivedClick = {}
                                )
                            }
                            MainTab.ACCOUNT -> {
                                AccountScreen(
                                    card = com.example.model.UserSmartCard(),
                                    locationState = locationState,
                                    logsState = logsState,
                                    isBalanceVisible = true,
                                    isCardFrozen = false,
                                    useEnergyCharcoalTheme = useEnergyCharcoalTheme,
                                    useSimpleMode = false,
                                    isBusy = false,
                                    onToggleBalanceVisibility = {},
                                    onRiderProfileClick = {},
                                    onToggleCardFrozen = {},
                                    onToggleTheme = onThemeChange,
                                    onToggleSimpleMode = {},
                                    onEditSettingsClick = {},
                                    onRequestLocationPermission = {},
                                    onMarkArrivedLog = {},
                                    onSignOutClick = onSignOut
                                )
                            }
                        }
                    }
                }
            }
        }

        // Shared Bottom Navigation
        if (storyViewerState == null) {
            val dockItems = remember {
                listOf(
                    MalutiDockItem(MainTab.PASS.name, "Pass", Icons.Rounded.ConfirmationNumber, Icons.Outlined.ConfirmationNumber, "nav_pass"),
                    MalutiDockItem(MainTab.BUSES.name, "Buses", Icons.Rounded.DirectionsBus, Icons.Outlined.DirectionsBus, "nav_buses"),
                    MalutiDockItem(MainTab.ACCOUNT.name, "Account", Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle, "nav_account")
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

        // Shared Story Viewer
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
                            StoryActionType.OPEN_ACCOUNT -> selectedTab = MainTab.ACCOUNT
                            else -> {}
                        }
                    },
                    onDismiss = { storyViewerState = null }
                )
            }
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
