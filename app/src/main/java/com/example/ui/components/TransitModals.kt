package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.nfc.NfcAdapter
import android.os.Bundle
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TransitScheduleCatalog
import com.example.location.UserLocationState
import com.example.model.BusRoute
import com.example.model.UserSmartCard
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NfcScanSheet(
    card: UserSmartCard,
    currentStopName: String,
    locationBus: BusRoute,
    availableBuses: List<BusRoute>,
    isCardFrozen: Boolean,
    isBusy: Boolean,
    onBoardSuccess: (BusRoute, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    val nfcAdapter = remember(context) { NfcAdapter.getDefaultAdapter(context) }
    val isNfcAvailable = nfcAdapter != null
    val isNfcEnabled = nfcAdapter?.isEnabled == true

    val busList = remember(availableBuses, locationBus) {
        if (availableBuses.isNotEmpty()) availableBuses else listOf(locationBus)
    }
    var selectedBusId by remember(locationBus.id) { mutableStateOf(locationBus.id) }
    val selectedBus = busList.firstOrNull { it.id == selectedBusId } ?: locationBus

    var scannedTagId by remember { mutableStateOf<String?>(null) }

    DisposableEffect(activity, nfcAdapter, isNfcEnabled, isCardFrozen, selectedBus) {
        if (!isCardFrozen && activity != null && nfcAdapter != null && isNfcEnabled) {
            val callback = NfcAdapter.ReaderCallback { tag ->
                val hexId = tag.id?.joinToString("") { "%02X".format(it) } ?: "MALUTI-TAG"
                scannedTagId = hexId
                activity.runOnUiThread {
                    haptics.confirm()
                    onBoardSuccess(selectedBus, "NFC")
                }
            }
            val flags = NfcAdapter.FLAG_READER_NFC_A or
                NfcAdapter.FLAG_READER_NFC_B or
                NfcAdapter.FLAG_READER_NFC_F or
                NfcAdapter.FLAG_READER_NFC_V
            nfcAdapter.enableReaderMode(activity, callback, flags, Bundle())
            onDispose {
                try {
                    nfcAdapter.disableReaderMode(activity)
                } catch (_: Exception) {
                }
            }
        } else {
            onDispose { }
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = tokens.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = MalutiRadii.card, topEnd = MalutiRadii.card)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = MalutiSpacing.lg)
                .padding(bottom = MalutiSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
        ) {
            Text(
                text = "NFC Tap-In Entry",
                style = MaterialTheme.typography.headlineSmall,
                color = tokens.textPrimary,
                modifier = Modifier.semantics { heading() }
            )

            MalutiNfcLottie(
                isNfcEnabled = isNfcEnabled,
                isCardLocked = isCardFrozen,
                size = 112.dp
            )

            val statusHint = when {
                isCardFrozen -> "Smart card is currently locked. Unlock your card in Account to tap in."
                scannedTagId != null -> "Tag detected ($scannedTagId) — Tapping into ${selectedBus.busCode}..."
                isNfcEnabled -> stringResource(R.string.nfc_ready_hint)
                isNfcAvailable -> stringResource(R.string.nfc_disabled_hint)
                else -> stringResource(R.string.nfc_unavailable_hint)
            }
            Text(
                text = statusHint,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isCardFrozen) tokens.alertRedText else tokens.textSecondary,
                textAlign = TextAlign.Center
            )

            // Current Location & Bus Selector (Bus Name + From -> To Destination)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Choose Bus to Board",
                        style = MaterialTheme.typography.titleSmall,
                        color = tokens.textPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Place,
                            contentDescription = null,
                            tint = tokens.emeraldText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = currentStopName,
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.emeraldText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                busList.forEach { bus ->
                    val isSelected = bus.id == selectedBus.id
                    val isRecommended = bus.id == locationBus.id
                    Surface(
                        onClick = {
                            haptics.tap()
                            selectedBusId = bus.id
                        },
                        shape = RoundedCornerShape(MalutiRadii.md),
                        color = if (isSelected) tokens.emeraldContainer else tokens.surfaceMuted,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("nfc_bus_option_${bus.busCode.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(MalutiRadii.xs),
                                color = if (isSelected) tokens.emeraldAccent else tokens.primaryContainer,
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp
                            ) {
                                Text(
                                    text = bus.busCode,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) Color.White else tokens.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${bus.departureStop} → ${bus.destinationStop}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) tokens.emeraldText else tokens.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val detailText = buildString {
                                    append(bus.currentWhereabouts)
                                    append(" • ")
                                    append("Dep ${bus.departureTime}")
                                    if (isRecommended) append(" • Nearby")
                                }
                                Text(
                                    text = detailText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) tokens.emeraldText.copy(alpha = 0.85f) else tokens.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected bus",
                                    tint = tokens.emeraldText,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = "${bus.etaMinutes}m",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (isNfcAvailable && !isNfcEnabled && !isCardFrozen) {
                Button(
                    onClick = {
                        haptics.tap()
                        try {
                            context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
                        } catch (_: Exception) {
                        }
                    },
                    shape = RoundedCornerShape(MalutiRadii.md),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.primaryContainer,
                        contentColor = tokens.onPrimaryContainer
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .height(MalutiSpacing.minTouchTarget)
                ) {
                    Text("Open NFC Settings")
                }
            }

            Button(
                onClick = {
                    if (isCardFrozen || card.tripsLeft <= 0 || card.activeTripId.isNotBlank()) {
                        haptics.reject()
                    } else {
                        haptics.confirm()
                        onBoardSuccess(selectedBus, if (isNfcEnabled) "NFC" else "TAP")
                    }
                },
                enabled = !isBusy && !isCardFrozen && card.tripsLeft > 0 && card.activeTripId.isBlank(),
                shape = RoundedCornerShape(MalutiRadii.lg),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCardFrozen) tokens.alertRed else tokens.emeraldAccent,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(54.dp)
                    .testTag("tap_to_board_button")
            ) {
                Icon(
                    imageVector = if (isCardFrozen) Icons.Rounded.Lock else Icons.Rounded.DirectionsBus,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(MalutiSpacing.xs))
                Text(
                    text = when {
                        isCardFrozen -> "Card Locked — Unlock in Account"
                        card.activeTripId.isNotBlank() -> "Already aboard ${card.activeBusCode}"
                        card.tripsLeft <= 0 -> "No Trips Left — Top Up First"
                        else -> "Tap In ${selectedBus.busCode} (${selectedBus.departureStop} → ${selectedBus.destinationStop})"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RouteAlertsSheet(
    card: UserSmartCard,
    locationState: UserLocationState,
    isBusy: Boolean,
    onRequestLocationPermission: () -> Unit,
    onRefreshLocation: () -> Unit,
    onSave: (holderName: String, homeStop: String, workStop: String, alertsEnabled: Boolean) -> Unit,
    onTestAlert: (homeStop: String, workStop: String) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var holderName by remember(card.holderName) { mutableStateOf(card.holderName) }
    var homeStop by remember(card.homeStop) { mutableStateOf(card.homeStop.ifBlank { "Ha Thetsane" }) }
    var workStop by remember(card.workStop) { mutableStateOf(card.workStop.ifBlank { "Maseru Central" }) }
    var alertsEnabled by remember(card.alertsEnabled) { mutableStateOf(card.alertsEnabled) }
    var editingTarget by remember { mutableIntStateOf(0) } // 0 = Home Stop, 1 = Work Stop

    val locationDirectory = remember(locationState) {
        TransitScheduleCatalog.buildLocationDirectory(locationState)
    }

    val initialMatch = remember(locationDirectory, locationState.isGpsResolved, card.homeStop) {
        if (locationState.isGpsResolved) {
            val gpsProv = locationDirectory.first()
            gpsProv.province to gpsProv.cities.first().city
        } else {
            TransitScheduleCatalog.findLocationForStop(homeStop, locationDirectory)
        }
    }

    var selectedProvince by remember { mutableStateOf(initialMatch.first) }
    var selectedCity by remember { mutableStateOf(initialMatch.second) }

    LaunchedEffect(
        locationState.isGpsResolved,
        locationState.provinceName,
        locationState.cityName,
        locationState.stopName
    ) {
        if (locationState.isGpsResolved && locationDirectory.isNotEmpty()) {
            val firstProvince = locationDirectory.first()
            selectedProvince = firstProvince.province
            selectedCity = firstProvince.cities.firstOrNull()?.city.orEmpty()
        }
    }

    val activeProvinceData = locationDirectory.firstOrNull {
        it.province.equals(selectedProvince, ignoreCase = true)
    } ?: locationDirectory.first()

    val activeCityData = activeProvinceData.cities.firstOrNull {
        it.city.equals(selectedCity, ignoreCase = true)
    } ?: activeProvinceData.cities.first()

    val gpsAreaPlaces = remember(locationState) {
        (listOf(locationState.stopName) + locationState.gpsPlaceSuggestions)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase(Locale.ROOT) }
    }

    fun assignStopToActiveTarget(stopName: String) {
        val sanitized = stopName.trim().take(80)
        if (sanitized.isEmpty()) return
        haptics.tap()
        if (editingTarget == 0) {
            homeStop = sanitized
        } else {
            workStop = sanitized
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = tokens.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = MalutiRadii.card, topEnd = MalutiRadii.card)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = MalutiSpacing.lg)
                .padding(bottom = MalutiSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
        ) {
            Text(
                text = "Account & Route Settings",
                style = MaterialTheme.typography.headlineSmall,
                color = tokens.textPrimary,
                modifier = Modifier.semantics { heading() }
            )

            TextField(
                value = holderName,
                onValueChange = { if (it.length <= 60) holderName = it },
                label = { Text("Rider Name") },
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
                    .testTag("settings_rider_name_input")
            )

            // Real Places by Live GPS Area Location
            Surface(
                shape = RoundedCornerShape(MalutiRadii.lg),
                color = tokens.surfaceMuted,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(MalutiSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = if (locationState.isGpsResolved) tokens.emeraldAccent else tokens.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = if (locationState.isGpsResolved) {
                                        "GPS Area • ${locationState.stopName}"
                                    } else {
                                        "GPS Area Location"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = tokens.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subtitle = when {
                                    locationState.isGpsResolved -> {
                                        listOf(locationState.cityName, locationState.provinceName)
                                            .filter { it.isNotBlank() }
                                            .distinct()
                                            .joinToString(", ")
                                            .ifBlank { locationState.areaLabel }
                                    }
                                    locationState.hasPermission -> locationState.coordinateSummary
                                    else -> "Allow GPS to see real nearby places & area"
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (!locationState.hasPermission) {
                            Button(
                                onClick = {
                                    haptics.tap()
                                    onRequestLocationPermission()
                                },
                                shape = RoundedCornerShape(MalutiRadii.xs),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = tokens.primaryContainer,
                                    contentColor = tokens.onPrimaryContainer
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("enable_gps_settings_button")
                            ) {
                                Text("Enable GPS")
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    haptics.tap()
                                    onRefreshLocation()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("gps_refresh_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh GPS Location",
                                    tint = tokens.primary
                                )
                            }
                        }
                    }

                    if (locationState.isGpsResolved && gpsAreaPlaces.isNotEmpty()) {
                        HorizontalDivider(color = tokens.hairlineTrack.copy(alpha = 0.6f))
                        Text(
                            text = "Real GPS Places Nearby (tap to set ${if (editingTarget == 0) "Home" else "Work"})",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.textSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            gpsAreaPlaces.forEach { place ->
                                val isHome = homeStop.equals(place, ignoreCase = true)
                                val isWork = workStop.equals(place, ignoreCase = true)
                                val isSelectedForActive = if (editingTarget == 0) isHome else isWork
                                FilterChip(
                                    selected = isHome || isWork,
                                    onClick = { assignStopToActiveTarget(place) },
                                    label = {
                                        Text(
                                            text = when {
                                                isHome && isWork -> "$place (Home & Work)"
                                                isHome -> "$place (Home)"
                                                isWork -> "$place (Work)"
                                                else -> place
                                            }
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (isSelectedForActive) Icons.Rounded.CheckCircle else Icons.Rounded.Place,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    border = null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = tokens.surface,
                                        labelColor = tokens.textPrimary,
                                        iconColor = tokens.primary,
                                        selectedContainerColor = if (isHome && (!isWork || editingTarget == 0)) {
                                            tokens.emeraldContainer
                                        } else {
                                            tokens.goldContainer
                                        },
                                        selectedLabelColor = if (isHome && (!isWork || editingTarget == 0)) {
                                            tokens.emeraldText
                                        } else {
                                            tokens.goldText
                                        },
                                        selectedLeadingIconColor = if (isHome && (!isWork || editingTarget == 0)) {
                                            tokens.emeraldText
                                        } else {
                                            tokens.goldText
                                        }
                                    ),
                                    shape = RoundedCornerShape(MalutiRadii.sm),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }
                }
            }

            // Target selector: Home Stop vs Work Stop
            Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)) {
                Text(
                    text = "Select Stop Slot to Edit",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = {
                            haptics.tap()
                            editingTarget = 0
                            val (prov, city) = TransitScheduleCatalog.findLocationForStop(homeStop, locationDirectory)
                            selectedProvince = prov
                            selectedCity = city
                        },
                        shape = RoundedCornerShape(MalutiRadii.md),
                        color = if (editingTarget == 0) tokens.emeraldContainer else tokens.surfaceMuted,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("target_home_stop")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = if (editingTarget == 0) tokens.emeraldText else tokens.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "HOME STOP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (editingTarget == 0) tokens.emeraldText else tokens.textSecondary
                                )
                                Text(
                                    text = homeStop,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (editingTarget == 0) tokens.emeraldText else tokens.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            haptics.tap()
                            editingTarget = 1
                            val (prov, city) = TransitScheduleCatalog.findLocationForStop(workStop, locationDirectory)
                            selectedProvince = prov
                            selectedCity = city
                        },
                        shape = RoundedCornerShape(MalutiRadii.md),
                        color = if (editingTarget == 1) tokens.goldContainer else tokens.surfaceMuted,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("target_work_stop")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Work,
                                contentDescription = null,
                                tint = if (editingTarget == 1) tokens.goldText else tokens.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "WORK STOP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (editingTarget == 1) tokens.goldText else tokens.textSecondary
                                )
                                Text(
                                    text = workStop,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (editingTarget == 1) tokens.goldText else tokens.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Province -> City -> Stops provided by app
            Surface(
                shape = RoundedCornerShape(MalutiRadii.lg),
                color = tokens.surfaceMuted,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(MalutiSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
                ) {
                    // 1. Choose Province
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = tokens.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "1. Choose Province / District",
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.textPrimary
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            locationDirectory.forEach { provinceData ->
                                val selected = provinceData.province == activeProvinceData.province
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        haptics.tap()
                                        selectedProvince = provinceData.province
                                        selectedCity = provinceData.cities.firstOrNull()?.city.orEmpty()
                                    },
                                    label = { Text(provinceData.province) },
                                    leadingIcon = if (selected) {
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
                                        containerColor = tokens.surface,
                                        labelColor = tokens.textPrimary,
                                        selectedContainerColor = tokens.primaryContainer,
                                        selectedLabelColor = tokens.onPrimaryContainer,
                                        selectedLeadingIconColor = tokens.onPrimaryContainer
                                    ),
                                    shape = RoundedCornerShape(MalutiRadii.sm),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = tokens.hairlineTrack.copy(alpha = 0.6f))

                    // 2. Choose City
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationCity,
                                contentDescription = null,
                                tint = tokens.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "2. Choose City in ${activeProvinceData.province}",
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.textPrimary
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activeProvinceData.cities.forEach { cityData ->
                                val selected = cityData.city == activeCityData.city
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        haptics.tap()
                                        selectedCity = cityData.city
                                    },
                                    label = { Text(cityData.city) },
                                    leadingIcon = if (selected) {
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
                                        containerColor = tokens.surface,
                                        labelColor = tokens.textPrimary,
                                        selectedContainerColor = tokens.primaryContainer,
                                        selectedLabelColor = tokens.onPrimaryContainer,
                                        selectedLeadingIconColor = tokens.onPrimaryContainer
                                    ),
                                    shape = RoundedCornerShape(MalutiRadii.sm),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = tokens.hairlineTrack.copy(alpha = 0.6f))

                    // 3. Choose Stops Provided by App
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Place,
                                contentDescription = null,
                                tint = if (editingTarget == 0) tokens.emeraldAccent else tokens.goldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "3. Choose ${if (editingTarget == 0) "Home" else "Work"} Stop in ${activeCityData.city}",
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.textPrimary
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activeCityData.stops.forEach { stop ->
                                val isHome = homeStop.equals(stop, ignoreCase = true)
                                val isWork = workStop.equals(stop, ignoreCase = true)
                                val isActiveSelection = if (editingTarget == 0) isHome else isWork
                                FilterChip(
                                    selected = isHome || isWork,
                                    onClick = { assignStopToActiveTarget(stop) },
                                    label = {
                                        Text(
                                            text = when {
                                                isHome && isWork -> "$stop • Home & Work"
                                                isHome -> "$stop • Home"
                                                isWork -> "$stop • Work"
                                                else -> stop
                                            }
                                        )
                                    },
                                    leadingIcon = if (isActiveSelection || isHome || isWork) {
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
                                        containerColor = tokens.surface,
                                        labelColor = tokens.textPrimary,
                                        selectedContainerColor = if (isHome && (!isWork || editingTarget == 0)) {
                                            tokens.emeraldContainer
                                        } else {
                                            tokens.goldContainer
                                        },
                                        selectedLabelColor = if (isHome && (!isWork || editingTarget == 0)) {
                                            tokens.emeraldText
                                        } else {
                                            tokens.goldText
                                        },
                                        selectedLeadingIconColor = if (isHome && (!isWork || editingTarget == 0)) {
                                            tokens.emeraldText
                                        } else {
                                            tokens.goldText
                                        }
                                    ),
                                    shape = RoundedCornerShape(MalutiRadii.sm),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(MalutiRadii.lg),
                color = tokens.surfaceMuted,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(MalutiSpacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Upcoming Bus Alerts",
                            style = MaterialTheme.typography.titleSmall,
                            color = tokens.textPrimary
                        )
                        Text(
                            text = "Notify when Home or Work buses are within 10 min",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                    }
                    Switch(
                        checked = alertsEnabled,
                        onCheckedChange = {
                            haptics.tap()
                            alertsEnabled = it
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = tokens.emeraldAccent,
                            checkedBorderColor = Color.Transparent,
                            uncheckedThumbColor = if (tokens.isCharcoalCyan) Color(0xFFBAC8DF) else Color.White,
                            uncheckedTrackColor = if (tokens.isCharcoalCyan) Color(0xFF2B3548) else Color(0xFFCDE0F4),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        haptics.tap()
                        onTestAlert(homeStop, workStop)
                    },
                    shape = RoundedCornerShape(MalutiRadii.md),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.primaryContainer,
                        contentColor = tokens.onPrimaryContainer
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Test Alert")
                }

                Button(
                    onClick = {
                        haptics.confirm()
                        onSave(holderName, homeStop, workStop, alertsEnabled)
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(MalutiRadii.md),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.primary,
                        contentColor = tokens.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .minimumInteractiveComponentSize()
                        .height(50.dp)
                        .testTag("save_routes_button")
                ) {
                    Text("Save Settings")
                }
            }
        }
    }
}
