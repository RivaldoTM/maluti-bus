package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.util.Patterns
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.model.BusRoute
import com.example.model.PendingTopUpCheckout
import com.example.model.RiderProfileDetails
import com.example.model.UserSmartCard
import com.example.payment.PaystackGateway
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.KineticIllustrationBox
import com.example.ui.components.KineticPulseBox
import com.example.ui.components.MalutiRibbonAccent
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiMotion
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import java.util.Locale

private enum class TopUpTab(val label: String) {
    ROUTE("Route"),
    TRIPS("Trips"),
    CHECKOUT("Pay")
}

@Composable
fun TopUpScreen(
    card: UserSmartCard,
    riderProfile: RiderProfileDetails = RiderProfileDetails(),
    routes: List<BusRoute>,
    isBusy: Boolean,
    isPaystackConfigured: Boolean,
    pendingCheckout: PendingTopUpCheckout?,
    onStartPaystackCheckout: (
        route: BusRoute,
        tripCount: Int,
        payerName: String,
        payerEmail: String,
        payerPhone: String
    ) -> Unit,
    onVerifyPaystackPayment: () -> Unit,
    onCancelPaystackCheckout: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    var activeTab by rememberSaveable { mutableStateOf(TopUpTab.ROUTE) }

    BackHandler {
        when {
            pendingCheckout != null -> onCancelPaystackCheckout()
            activeTab != TopUpTab.ROUTE -> {
                activeTab = if (activeTab == TopUpTab.CHECKOUT) TopUpTab.TRIPS else TopUpTab.ROUTE
            }
            else -> onBackClick()
        }
    }

    if (pendingCheckout != null) {
        PaystackCheckoutView(
            checkout = pendingCheckout,
            isBusy = isBusy,
            onCallbackDetected = onVerifyPaystackPayment,
            onManualVerifyClick = {
                haptics.confirm()
                onVerifyPaystackPayment()
            },
            onCancelClick = {
                haptics.tap()
                onCancelPaystackCheckout()
            },
            modifier = modifier
        )
        return
    }

    var selectedRouteId by rememberSaveable { mutableStateOf<String?>(null) }
    var tripCount by rememberSaveable { mutableIntStateOf(5) }
    var payerName by rememberSaveable { mutableStateOf(card.holderName) }
    var payerEmail by rememberSaveable { mutableStateOf(card.email) }
    var payerPhone by rememberSaveable { mutableStateOf(riderProfile.phoneNumber) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(card.holderName) {
        if (payerName.isBlank() || payerName == "Maluti Rider") {
            payerName = card.holderName
        }
    }
    LaunchedEffect(card.email) {
        if (payerEmail.isBlank() && card.email.isNotBlank()) {
            payerEmail = card.email
        }
    }
    LaunchedEffect(riderProfile.phoneNumber) {
        if (payerPhone.isBlank() && riderProfile.phoneNumber.isNotBlank()) {
            payerPhone = riderProfile.phoneNumber
        }
    }

    val isAutoFilledFromProfile = card.holderName.isNotBlank() &&
        card.email.isNotBlank() &&
        riderProfile.phoneNumber.isNotBlank() &&
        payerName == card.holderName &&
        payerEmail == card.email &&
        payerPhone == riderProfile.phoneNumber

    val selectedRoute = routes.firstOrNull { it.id == selectedRouteId }
    val totalZar = (selectedRoute?.fareAmount ?: 0.0) * tripCount
    val bonusPoints = tripCount * 5

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .navigationBarsPadding()
                .padding(
                    horizontal = MalutiSpacing.screenHorizontal,
                    vertical = MalutiSpacing.screenVertical
                ),
            verticalArrangement = Arrangement.spacedBy(MalutiSpacing.lg)
        ) {
            // Borderless Page Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(tokens.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onBackClick()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("topup_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = tokens.primary
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Top Up Trips",
                        style = MaterialTheme.typography.headlineMedium,
                        color = tokens.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "${card.tripsLeft} trips left • ${String.format(Locale.US, "R %.2f", card.balanceAmount)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary
                    )
                }
            }

            // Borderless Accessible Segmented Pill Tabs: Route | Trips | Pay
            Surface(
                shape = RoundedCornerShape(MalutiRadii.lg),
                color = tokens.surfaceMuted,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)
                ) {
                    TopUpTab.entries.forEach { tab ->
                        val isSelected = activeTab == tab
                        val isComplete = when (tab) {
                            TopUpTab.ROUTE -> selectedRoute != null
                            TopUpTab.TRIPS -> selectedRoute != null && tripCount >= 1
                            TopUpTab.CHECKOUT -> validateTopUpInput(
                                selectedRoute,
                                tripCount,
                                payerName,
                                payerEmail,
                                payerPhone
                            ) == null
                        }
                        val tabBg by animateColorAsState(
                            targetValue = if (isSelected) tokens.surfaceElevated else Color.Transparent,
                            animationSpec = tween(MalutiMotion.snappyMs),
                            label = "topup_tab_bg"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(MalutiRadii.md))
                                .background(tabBg)
                                .semantics {
                                    selected = isSelected
                                    stateDescription = if (isComplete) "Completed" else "Pending"
                                }
                                .clickable(role = Role.Tab) {
                                    haptics.tap()
                                    activeTab = tab
                                    validationError = null
                                }
                                .testTag("topup_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = MalutiSpacing.xs),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isComplete && !isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = tokens.emeraldText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.size(MalutiSpacing.xxs))
                                }
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) tokens.primary else tokens.textSecondary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Tab Content with Smooth Transition
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(tween(MalutiMotion.snappyMs)) togetherWith fadeOut(tween(140))
                },
                label = "topup_tab_content",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { currentTab ->
                when (currentTab) {
                    TopUpTab.ROUTE -> {
                        RouteSelectionTabContent(
                            routes = routes,
                            selectedRouteId = selectedRouteId,
                            onSelectRoute = { route ->
                                haptics.tap()
                                selectedRouteId = route.id
                                validationError = null
                            },
                            onNextClick = {
                                haptics.tap()
                                activeTab = TopUpTab.TRIPS
                            }
                        )
                    }
                    TopUpTab.TRIPS -> {
                        TripsSelectionTabContent(
                            selectedRoute = selectedRoute,
                            tripCount = tripCount,
                            totalZar = totalZar,
                            bonusPoints = bonusPoints,
                            onTripCountChange = { newCount ->
                                haptics.tap()
                                tripCount = newCount
                                validationError = null
                            },
                            onSelectRouteClick = {
                                haptics.tap()
                                activeTab = TopUpTab.ROUTE
                            },
                            onNextClick = {
                                haptics.tap()
                                activeTab = TopUpTab.CHECKOUT
                            }
                        )
                    }
                    TopUpTab.CHECKOUT -> {
                        CheckoutTabContent(
                            selectedRoute = selectedRoute,
                            tripCount = tripCount,
                            totalZar = totalZar,
                            bonusPoints = bonusPoints,
                            payerName = payerName,
                            payerEmail = payerEmail,
                            payerPhone = payerPhone,
                            isAutoFilledFromProfile = isAutoFilledFromProfile,
                            isBusy = isBusy,
                            isPaystackConfigured = isPaystackConfigured,
                            validationError = validationError,
                            onNameChange = {
                                if (it.length <= 60) {
                                    payerName = it
                                    validationError = null
                                }
                            },
                            onEmailChange = {
                                if (it.length <= 120) {
                                    payerEmail = it
                                    validationError = null
                                }
                            },
                            onPhoneChange = {
                                if (it.length <= 20) {
                                    payerPhone = it
                                    validationError = null
                                }
                            },
                            onPickRouteClick = {
                                haptics.tap()
                                activeTab = TopUpTab.ROUTE
                            },
                            onPayClick = {
                                val error = validateTopUpInput(
                                    route = selectedRoute,
                                    tripCount = tripCount,
                                    name = payerName,
                                    email = payerEmail,
                                    phone = payerPhone
                                )
                                if (error != null) {
                                    haptics.reject()
                                    validationError = error
                                } else {
                                    haptics.confirm()
                                    validationError = null
                                    onStartPaystackCheckout(
                                        selectedRoute!!,
                                        tripCount,
                                        payerName,
                                        payerEmail,
                                        payerPhone
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteSelectionTabContent(
    routes: List<BusRoute>,
    selectedRouteId: String?,
    onSelectRoute: (BusRoute) -> Unit,
    onNextClick: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val selectedRoute = routes.firstOrNull { it.id == selectedRouteId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = MalutiSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(MalutiSpacing.lg)
    ) {
        item {
            AnimatedEntrance(delayMillis = 0) {
                Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Choose Your Bus Route",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "Each corridor has a different ZAR rate per trip",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(MalutiRadii.xl),
                        color = tokens.surfaceElevated,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            KineticIllustrationBox(
                                floatAmplitudePx = 4f,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.img_topup_illustration),
                                    contentDescription = "Top up transit smart pass illustration",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(126.dp)
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = MalutiRadii.xl,
                                                topEnd = MalutiRadii.xl
                                            )
                                        )
                                )
                            }
                            MalutiRibbonAccent(modifier = Modifier.fillMaxWidth(), height = 4.dp)
                        }
                    }
                }
            }
        }

        items(routes.size) { idx ->
            val route = routes[idx]
            val isSelected = selectedRouteId == route.id
            val selectedSurfaceColor = if (tokens.isCharcoalCyan) {
                tokens.primaryContainer
            } else {
                Color(0xFFD6E9FD)
            }
            val containerBg by animateColorAsState(
                targetValue = if (isSelected) selectedSurfaceColor else tokens.surfaceElevated,
                animationSpec = tween(MalutiMotion.snappyMs),
                label = "route_card_bg"
            )
            val routeShape = RoundedCornerShape(MalutiRadii.lg)

            AnimatedEntrance(delayMillis = minOf(idx, 5) * 45) {
                Surface(
                    shape = routeShape,
                    color = containerBg,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(routeShape)
                        .semantics {
                            selected = isSelected
                        }
                        .clickable { onSelectRoute(route) }
                        .testTag("topup_route_${route.busCode}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(34.dp)
                                        .clip(CircleShape)
                                        .background(tokens.primary)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(MalutiRadii.xs))
                                    .background(if (isSelected) tokens.primary else tokens.primaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DirectionsBus,
                                        contentDescription = null,
                                        tint = if (isSelected) tokens.onPrimary else tokens.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = route.busCode,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) tokens.onPrimary else tokens.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = route.routeName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) tokens.onPrimaryContainer else tokens.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${route.stops.size} stops • ${route.departureStop} to ${route.destinationStop}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) tokens.onPrimaryContainer.copy(alpha = 0.78f) else tokens.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.size(MalutiSpacing.xs))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = String.format(Locale.US, "R %.2f", route.fareAmount),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) tokens.primary else tokens.emeraldText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "per trip",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) tokens.onPrimaryContainer.copy(alpha = 0.78f) else tokens.textSecondary
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected route",
                                    tint = tokens.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(MalutiSpacing.xxs))
            Button(
                onClick = onNextClick,
                enabled = selectedRoute != null,
                shape = RoundedCornerShape(MalutiRadii.lg),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.primary,
                    contentColor = tokens.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(52.dp)
                    .testTag("topup_next_trips_button")
            ) {
                Text(
                    text = if (selectedRoute != null) {
                        "Continue with ${selectedRoute.busCode} (${String.format(Locale.US, "R %.2f", selectedRoute.fareAmount)}/trip)"
                    } else {
                        "Select a Route to Continue"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                if (selectedRoute != null) {
                    Spacer(modifier = Modifier.size(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TripsSelectionTabContent(
    selectedRoute: BusRoute?,
    tripCount: Int,
    totalZar: Double,
    bonusPoints: Int,
    onTripCountChange: (Int) -> Unit,
    onSelectRouteClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = MalutiSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sectionGap)
    ) {
        item {
            val summaryShape = RoundedCornerShape(MalutiRadii.xl)
            Surface(
                shape = summaryShape,
                color = if (selectedRoute != null) tokens.primaryContainer else tokens.goldContainer,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(summaryShape)
                    .clickable { onSelectRouteClick() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MalutiSpacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedRoute != null) "SELECTED ROUTE" else "NO ROUTE SELECTED",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.textSecondary
                        )
                        Text(
                            text = selectedRoute?.let { "${it.busCode} • ${it.routeName}" }
                                ?: "Tap here to pick a bus route first",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selectedRoute != null) tokens.onPrimaryContainer else tokens.onGoldContainer,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (selectedRoute != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(MalutiRadii.xs))
                                .background(tokens.surfaceElevated)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = String.format(Locale.US, "R %.2f/trip", selectedRoute.fareAmount),
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                Text(
                    text = "How Many Trips?",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.textPrimary,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .semantics { heading() }
                )

                Surface(
                    shape = RoundedCornerShape(MalutiRadii.xl),
                    color = tokens.surfaceElevated,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(MalutiSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(1, 5, 10, 20, 40).forEach { count ->
                                val isSelected = tripCount == count
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onTripCountChange(count) },
                                    label = { Text("$count ${if (count == 1) "Trip" else "Trips"}") },
                                    leadingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    border = null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = tokens.surfaceMuted,
                                        labelColor = tokens.textPrimary,
                                        selectedContainerColor = tokens.emeraldContainer,
                                        selectedLabelColor = tokens.emeraldText,
                                        selectedLeadingIconColor = tokens.emeraldText
                                    ),
                                    shape = RoundedCornerShape(MalutiRadii.sm),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("trip_chip_$count")
                                )
                            }
                        }

                        HorizontalDivider(
                            color = tokens.hairlineTrack.copy(alpha = 0.7f),
                            thickness = 1.dp
                        )

                        // Flat Stepper Row inside Card (48dp touch targets)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Custom Trip Count",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.textSecondary
                                )
                                AnimatedContent(
                                    targetState = tripCount,
                                    transitionSpec = {
                                        (slideInVertically(tween(200)) { -it / 2 } + fadeIn(tween(200))) togetherWith
                                            (slideOutVertically(tween(140)) { it / 2 } + fadeOut(tween(140)))
                                    },
                                    label = "trip_count_roll"
                                ) { count ->
                                    Text(
                                        text = "$count ${if (count == 1) "trip" else "trips"} • +${count * 10} bonus pts",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tokens.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(tokens.surfaceMuted),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconButton(
                                        onClick = { if (tripCount > 1) onTripCountChange(tripCount - 1) },
                                        enabled = tripCount > 1,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(MalutiSpacing.minTouchTarget)
                                            .testTag("trips_minus_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Decrease trips",
                                            tint = tokens.primary
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(tokens.surfaceMuted),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconButton(
                                        onClick = { if (tripCount < 100) onTripCountChange(tripCount + 1) },
                                        enabled = tripCount < 100,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(MalutiSpacing.minTouchTarget)
                                            .testTag("trips_plus_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Increase trips",
                                            tint = tokens.primary
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(
                            color = tokens.hairlineTrack.copy(alpha = 0.7f),
                            thickness = 1.dp
                        )

                        // Live ZAR Fare Total Row inside Card
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (selectedRoute != null) {
                                    "${selectedRoute.busCode} (${String.format(Locale.US, "R %.2f", selectedRoute.fareAmount)} × $tripCount)"
                                } else {
                                    "Select a route first"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedRoute != null) tokens.emeraldText else tokens.textSecondary
                            )
                            AnimatedContent(
                                targetState = if (selectedRoute != null) {
                                    String.format(Locale.US, "R %.2f", totalZar)
                                } else {
                                    "R --"
                                },
                                transitionSpec = {
                                    (slideInVertically(tween(MalutiMotion.snappyMs)) { -it / 2 } + fadeIn(tween(MalutiMotion.snappyMs))) togetherWith
                                        (slideOutVertically(tween(140)) { it / 2 } + fadeOut(tween(140)))
                                },
                                label = "total_zar_display"
                            ) { displayTotal ->
                                Text(
                                    text = displayTotal,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (selectedRoute != null) tokens.emeraldText else tokens.textSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = if (selectedRoute != null) onNextClick else onSelectRouteClick,
                shape = RoundedCornerShape(MalutiRadii.lg),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.primary,
                    contentColor = tokens.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(52.dp)
                    .testTag("topup_next_checkout_button")
            ) {
                Text(
                    text = if (selectedRoute != null) {
                        "Continue to Checkout (${String.format(Locale.US, "R %.2f", totalZar)})"
                    } else {
                        "Pick a Route First"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.size(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CheckoutTabContent(
    selectedRoute: BusRoute?,
    tripCount: Int,
    totalZar: Double,
    bonusPoints: Int,
    payerName: String,
    payerEmail: String,
    payerPhone: String,
    isAutoFilledFromProfile: Boolean,
    isBusy: Boolean,
    isPaystackConfigured: Boolean,
    validationError: String?,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPickRouteClick: () -> Unit,
    onPayClick: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = MalutiSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sectionGap)
    ) {
        // Order Summary Card
        item {
            val orderShape = RoundedCornerShape(MalutiRadii.xl)
            Surface(
                shape = orderShape,
                color = if (selectedRoute != null) tokens.primaryContainer else tokens.goldContainer,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(orderShape)
                    .clickable(enabled = selectedRoute == null) { onPickRouteClick() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MalutiSpacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(MalutiRadii.sm))
                                .background(tokens.surfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ConfirmationNumber,
                                contentDescription = null,
                                tint = tokens.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = selectedRoute?.let { "${it.busCode} • $tripCount trips (+$bonusPoints pts)" }
                                    ?: "Route required",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selectedRoute != null) tokens.onPrimaryContainer else tokens.onGoldContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = selectedRoute?.routeName ?: "Tap here to choose a bus route",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = if (selectedRoute != null) String.format(Locale.US, "R %.2f", totalZar) else "R --",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (selectedRoute != null) tokens.onPrimaryContainer else tokens.onGoldContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Passenger & Billing Info: Header OUTSIDE Card + Content INSIDE Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Passenger & Billing Info (Required)",
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = if (isAutoFilledFromProfile) {
                            "Auto-filled from your Rider Profile for Paystack receipt"
                        } else {
                            "Required for Paystack ZAR receipt & smart card credit"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isAutoFilledFromProfile) tokens.emeraldText else tokens.textSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(MalutiRadii.xl),
                    color = tokens.surfaceElevated,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(MalutiSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
                    ) {
                        TextField(
                            value = payerName,
                            onValueChange = onNameChange,
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(MalutiRadii.md),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = tokens.surfaceMuted,
                                unfocusedContainerColor = tokens.surfaceMuted,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payer_name_input")
                        )

                        TextField(
                            value = payerEmail,
                            onValueChange = onEmailChange,
                            label = { Text("Email Address") },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            shape = RoundedCornerShape(MalutiRadii.md),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = tokens.surfaceMuted,
                                unfocusedContainerColor = tokens.surfaceMuted,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payer_email_input")
                        )

                        TextField(
                            value = payerPhone,
                            onValueChange = onPhoneChange,
                            label = { Text("Mobile Number") },
                            placeholder = { Text("e.g. +266 5800 0000 or 082 123 4567") },
                            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(MalutiRadii.md),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = tokens.surfaceMuted,
                                unfocusedContainerColor = tokens.surfaceMuted,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payer_phone_input")
                        )
                    }
                }
            }
        }

        // Paystack South Africa (ZAR) Checkout: Header OUTSIDE Card + Dividers INSIDE Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CreditCard,
                            contentDescription = null,
                            tint = tokens.ceruleanText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Paystack South Africa",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                            modifier = Modifier.semantics { heading() }
                        )
                    }
                    KineticPulseBox(
                        minScale = 0.96f,
                        maxScale = 1.05f
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tokens.emeraldContainer)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = tokens.emeraldText,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "ZAR Card / EFT",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.emeraldText
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(MalutiRadii.xl),
                    color = tokens.surfaceElevated,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(MalutiSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
                    ) {
                        Text(
                            text = "Secure South African Rand (R) online payment via Visa, Mastercard, or Instant EFT.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )

                        if (!isPaystackConfigured) {
                            HorizontalDivider(
                                color = tokens.hairlineTrack.copy(alpha = 0.7f),
                                thickness = 1.dp
                            )
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = tokens.goldText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Paystack Secret Key not detected. Add PAYSTACK_SECRET_KEY in the AI Studio Secrets panel to enable live ZAR payments.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.goldText
                                )
                            }
                        }

                        if (validationError != null) {
                            HorizontalDivider(
                                color = tokens.hairlineTrack.copy(alpha = 0.7f),
                                thickness = 1.dp
                            )
                            Text(
                                text = validationError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.alertRedText
                            )
                        }

                        HorizontalDivider(
                            color = tokens.hairlineTrack.copy(alpha = 0.7f),
                            thickness = 1.dp
                        )

                        Button(
                            onClick = onPayClick,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(MalutiRadii.lg),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.emeraldAccent,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .height(54.dp)
                                .testTag("paystack_pay_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.size(10.dp))
                                Text("Connecting to Paystack...")
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(MalutiSpacing.xs))
                                Text(
                                    text = if (selectedRoute != null) {
                                        String.format(Locale.US, "Pay R %.2f with Paystack", totalZar)
                                    } else {
                                        "Select Route & Pay with Paystack"
                                    },
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun validateTopUpInput(
    route: BusRoute?,
    tripCount: Int,
    name: String,
    email: String,
    phone: String
): String? {
    if (route == null) return "Please select a bus route on the Route tab first."
    if (tripCount < 1) return "Please select at least 1 trip."
    if (name.trim().length < 2) return "Please enter the passenger's full name."
    if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
        return "Please enter a valid email address for your Paystack receipt."
    }
    val digits = phone.filter { it.isDigit() }
    if (digits.length < 8 || digits.length > 15) {
        return "Please enter a valid mobile number (e.g. +266 5800 0000 or 082 123 4567)."
    }
    return null
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PaystackCheckoutView(
    checkout: PendingTopUpCheckout,
    isBusy: Boolean,
    onCallbackDetected: () -> Unit,
    onManualVerifyClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    var pageLoading by remember { mutableStateOf(true) }
    var callbackTriggered by remember(checkout.reference) { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        Surface(
            color = tokens.surfaceMuted,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MalutiSpacing.md, vertical = MalutiSpacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onCancelClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("paystack_cancel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cancel payment",
                            tint = tokens.primary
                        )
                    }
                    Column {
                        Text(
                            text = "Paystack ZAR Checkout",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "R %.2f • %s (%d trips)",
                                checkout.totalAmountZar,
                                checkout.route.busCode,
                                checkout.tripCount
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Button(
                    onClick = onManualVerifyClick,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(MalutiRadii.sm),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.surfaceElevated,
                        contentColor = tokens.primary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("paystack_verify_button")
                ) {
                    Text(if (isBusy) "Verifying..." else "Verify")
                }
            }
        }

        if (pageLoading || isBusy) {
            LinearProgressIndicator(
                color = tokens.emeraldAccent,
                modifier = Modifier.fillMaxWidth()
            )
        }

        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            pageLoading = true
                            if (url != null && url.startsWith(PaystackGateway.CALLBACK_URL) && !callbackTriggered) {
                                callbackTriggered = true
                                onCallbackDetected()
                            }
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            pageLoading = false
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val targetUrl = request?.url?.toString() ?: return false
                            if (targetUrl.startsWith(PaystackGateway.CALLBACK_URL)) {
                                if (!callbackTriggered) {
                                    callbackTriggered = true
                                    onCallbackDetected()
                                }
                                return true
                            }
                            return !PaystackGateway.isTrustedPaystackUrl(targetUrl)
                        }
                    }

                    if (PaystackGateway.isTrustedPaystackUrl(checkout.authorizationUrl)) {
                        loadUrl(checkout.authorizationUrl)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}
