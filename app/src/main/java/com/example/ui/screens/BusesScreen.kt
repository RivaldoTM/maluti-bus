package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.location.UserLocationState
import com.example.model.BusRoute
import com.example.model.BusStopSchedule
import com.example.model.UserSmartCard
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.AnimatedLiveGpsBeacon
import com.example.ui.components.KineticPulseBox
import com.example.ui.components.MalutiRibbonAccent
import com.example.ui.components.PulsingLiveDot
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiMotion
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import java.util.Locale

private enum class BusScheduleFilter(val label: String) {
    ALL("All Buses"),
    MY_ROUTINE("My Routine"),
    ARRIVING_SOON("Arriving Soon")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BusesScreen(
    card: UserSmartCard,
    locationState: UserLocationState,
    liveBuses: List<BusRoute>,
    activeBus: BusRoute?,
    useSimpleMode: Boolean = false,
    isBusy: Boolean,
    onRequestLocationPermission: () -> Unit,
    onRefreshLocation: () -> Unit,
    onMarkArrivedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()

    val isBoarded = card.activeTripId.isNotBlank() && activeBus != null
    var selectedFilter by remember { mutableStateOf(BusScheduleFilter.ALL) }
    var expandedBusId by remember(liveBuses.firstOrNull()?.id) {
        mutableStateOf(liveBuses.firstOrNull()?.id)
    }

    val routineBuses = remember(liveBuses, card.homeStop, card.workStop) {
        liveBuses.filter { bus ->
            bus.stops.any {
                it.equals(card.homeStop, ignoreCase = true) ||
                    it.equals(card.workStop, ignoreCase = true)
            } || bus.departureStop.equals(card.homeStop, ignoreCase = true) ||
                bus.destinationStop.equals(card.workStop, ignoreCase = true)
        }.ifEmpty { liveBuses }
    }

    val filteredBuses = remember(liveBuses, routineBuses, selectedFilter, useSimpleMode) {
        if (useSimpleMode) {
            routineBuses
        } else {
            when (selectedFilter) {
                BusScheduleFilter.ALL -> liveBuses
                BusScheduleFilter.MY_ROUTINE -> routineBuses
                BusScheduleFilter.ARRIVING_SOON -> liveBuses.filter { it.etaMinutes <= 7 }
                    .ifEmpty { listOfNotNull(liveBuses.minByOrNull { it.etaMinutes }) }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(
                start = MalutiSpacing.screenHorizontal,
                end = MalutiSpacing.screenHorizontal,
                top = MalutiSpacing.screenVertical,
                bottom = navBottomInset + 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sectionGap)
        ) {
            // Screen Title
            item {
                AnimatedEntrance(delayMillis = 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)) {
                        Text(
                            text = "My Buses & Routine",
                            style = MaterialTheme.typography.headlineMedium,
                            color = tokens.textPrimary,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = if (useSimpleMode) {
                                "Your commute buses, departure & arrival times"
                            } else {
                                "Real GPS place, bus routine stops, departure & arrival times"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                    }
                }
            }

            // 1. Real GPS Location Card (External Header)
            if (!useSimpleMode) {
                item {
                AnimatedEntrance(delayMillis = MalutiMotion.staggerStepMs) {
                    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your GPS Location",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.textPrimary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (locationState.isGpsResolved) tokens.emeraldContainer
                                        else tokens.primaryContainer
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (locationState.isGpsResolved) "GPS Live" else if (locationState.hasPermission) "Locating" else "GPS Off",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (locationState.isGpsResolved) tokens.emeraldText else tokens.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold
                                )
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
                                modifier = Modifier.padding(MalutiSpacing.md),
                                verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        AnimatedLiveGpsBeacon(hasPermission = locationState.hasPermission)
                                        Column {
                                            Text(
                                                text = locationState.stopName,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = tokens.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = locationState.areaLabel,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = tokens.textSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = locationState.coordinateSummary,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = tokens.ceruleanText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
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
                                            onClick = {
                                                haptics.tap()
                                                onRefreshLocation()
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("refresh_gps_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = "Refresh real GPS location",
                                                tint = tokens.primary
                                            )
                                        }
                                    }
                                }

                                if (!locationState.hasPermission) {
                                    HorizontalDivider(
                                        color = tokens.hairlineTrack.copy(alpha = 0.7f),
                                        thickness = 1.dp
                                    )
                                    Button(
                                        onClick = {
                                            haptics.tap()
                                            onRequestLocationPermission()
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
                                            .testTag("enable_location_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MyLocation,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Enable Live GPS Location")
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }

            // 2. Active Bus Ride (only when currently boarded)
            if (!useSimpleMode && isBoarded && activeBus != null) {
                item(key = "active_bus_section") {
                    AnimatedEntrance(delayMillis = MalutiMotion.staggerStepMs * 2) {
                        ActiveRideRoutineCard(
                            bus = activeBus,
                            isBusy = isBusy,
                            onMarkArrivedClick = {
                                haptics.confirm()
                                onMarkArrivedClick()
                            }
                        )
                    }
                }
            }

            // 3. My Buses Routine, Departure & Arrival Schedule
            item {
                AnimatedEntrance(delayMillis = MalutiMotion.staggerStepMs * 2) {
                    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (useSimpleMode) "My Routine" else "Bus Routine & Times",
                                style = MaterialTheme.typography.titleLarge,
                                color = tokens.textPrimary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = "${filteredBuses.size} ${if (filteredBuses.size == 1) "bus" else "buses"}",
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (!useSimpleMode) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BusScheduleFilter.entries.forEach { filter ->
                                    val selected = selectedFilter == filter
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            haptics.tap()
                                            selectedFilter = filter
                                        },
                                        label = { Text(filter.label) },
                                        border = null,
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = tokens.surfaceElevated,
                                            labelColor = tokens.textSecondary,
                                            selectedContainerColor = tokens.primary,
                                            selectedLabelColor = tokens.onPrimary
                                        ),
                                        shape = RoundedCornerShape(MalutiRadii.md),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("bus_filter_${filter.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(
                items = filteredBuses,
                key = { _, bus -> bus.id }
            ) { index, bus ->
                val isCommuteMatch = bus.stops.any {
                    it.equals(card.homeStop, ignoreCase = true) ||
                        it.equals(card.workStop, ignoreCase = true)
                }
                val isExpanded = expandedBusId == bus.id
                AnimatedEntrance(delayMillis = 80 + index * 45) {
                    BusRoutineScheduleCard(
                        bus = bus,
                        isCommuteMatch = isCommuteMatch,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            haptics.tap()
                            expandedBusId = if (isExpanded) null else bus.id
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(MalutiSpacing.sm)) }
        }
    }
}

@Composable
private fun ActiveRideRoutineCard(
    bus: BusRoute,
    isBusy: Boolean,
    onMarkArrivedClick: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(MalutiRadii.xs))
                        .background(tokens.emeraldAccent)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsBus,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = bus.busCode,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = "Active Ride",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.textPrimary,
                    modifier = Modifier.semantics { heading() }
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(tokens.emeraldContainer)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PulsingLiveDot(color = tokens.emeraldAccent, size = 7.dp)
                    Text(
                        text = bus.statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.emeraldText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(MalutiRadii.card),
            color = tokens.surfaceElevated,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("active_bus_routine_card")
        ) {
            Column(
                modifier = Modifier.padding(MalutiSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MalutiRibbonAccent(modifier = Modifier.fillMaxWidth(), height = 4.dp)

                Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)) {
                    Text(
                        text = bus.routeName,
                        style = MaterialTheme.typography.titleLarge,
                        color = tokens.textPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = tokens.emeraldText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${bus.currentWhereabouts} • Next: ${bus.nextStop}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                    }
                }

                HorizontalDivider(
                    color = tokens.hairlineTrack.copy(alpha = 0.7f),
                    thickness = 1.dp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TimeBlock(
                        label = "DEPARTURE",
                        stop = bus.departureStop,
                        time = bus.departureTime,
                        icon = Icons.Rounded.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(44.dp)
                            .background(tokens.hairlineTrack.copy(alpha = 0.7f))
                    )
                    TimeBlock(
                        label = "ARRIVAL",
                        stop = bus.destinationStop,
                        time = bus.arrivalTime,
                        icon = Icons.Rounded.Flag,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (bus.stopSchedules.isNotEmpty()) {
                    HorizontalDivider(
                        color = tokens.hairlineTrack.copy(alpha = 0.7f),
                        thickness = 1.dp
                    )
                    RoutinePlacesTimeline(stopSchedules = bus.stopSchedules)
                }

                HorizontalDivider(
                    color = tokens.hairlineTrack.copy(alpha = 0.7f),
                    thickness = 1.dp
                )

                Button(
                    onClick = onMarkArrivedClick,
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
                        .height(52.dp)
                        .testTag("mark_arrived_bus_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(MalutiSpacing.xs))
                    Text(
                        text = stringResource(R.string.action_mark_arrived),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun BusRoutineScheduleCard(
    bus: BusRoute,
    isCommuteMatch: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val cardShape = RoundedCornerShape(MalutiRadii.card)

    Surface(
        shape = cardShape,
        color = tokens.surfaceElevated,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = onToggleExpand)
            .testTag("bus_routine_card_${bus.busCode}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MalutiSpacing.md),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Bus Header Row: Bus Code, Route Name, ETA Pill & Expand Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            .clip(RoundedCornerShape(MalutiRadii.xs))
                            .background(tokens.primary)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = bus.busCode,
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = bus.routeName,
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = bus.statusText,
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.emeraldText,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (isCommuteMatch) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(tokens.goldContainer)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Your Route",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.goldText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KineticPulseBox(minScale = 0.96f, maxScale = 1.05f, durationMs = 1200) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tokens.emeraldContainer)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PulsingLiveDot(color = tokens.emeraldAccent, size = 6.dp)
                                Text(
                                    text = "${bus.etaMinutes}m",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.emeraldText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse routine times" else "Expand routine times",
                        tint = tokens.textSecondary
                    )
                }
            }

            HorizontalDivider(
                color = tokens.hairlineTrack.copy(alpha = 0.7f),
                thickness = 1.dp
            )

            // Departure & Arrival Times Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TimeBlock(
                    label = "DEPARTURE",
                    stop = bus.departureStop,
                    time = bus.departureTime,
                    icon = Icons.Rounded.Schedule,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(44.dp)
                        .background(tokens.hairlineTrack.copy(alpha = 0.7f))
                )
                TimeBlock(
                    label = "ARRIVAL",
                    stop = bus.destinationStop,
                    time = bus.arrivalTime,
                    icon = Icons.Rounded.Flag,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "${bus.currentWhereabouts} • Next stop: ${bus.nextStop}",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Expandable Routine Time Places Timeline
            AnimatedVisibility(
                visible = isExpanded && bus.stopSchedules.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(
                        color = tokens.hairlineTrack.copy(alpha = 0.7f),
                        thickness = 1.dp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ROUTINE TIME PLACES",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.textSecondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(Locale.US, "Fare R %.2f", bus.fareAmount),
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    RoutinePlacesTimeline(stopSchedules = bus.stopSchedules)
                }
            }
        }
    }
}

@Composable
private fun RoutinePlacesTimeline(stopSchedules: List<BusStopSchedule>) {
    val tokens = LocalMalutiTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        stopSchedules.forEachIndexed { idx, stop ->
            val dotColor = when {
                stop.isNext -> tokens.ceruleanAccent
                stop.isPassed -> tokens.emeraldAccent
                else -> tokens.hairlineTrack
            }
            val statusLabel = when {
                idx == 0 -> "Departed"
                idx == stopSchedules.lastIndex -> "Arrival"
                stop.isNext -> "Next stop"
                stop.isPassed -> "Passed"
                else -> "Scheduled"
            }
            val statusColor = when {
                stop.isNext -> tokens.ceruleanText
                stop.isPassed -> tokens.emeraldText
                else -> tokens.textSecondary
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        if (stop.isNext) {
                            PulsingLiveDot(color = dotColor, size = 10.dp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                        if (idx < stopSchedules.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 2.dp)
                                    .width(2.dp)
                                    .height(20.dp)
                                    .background(
                                        if (stop.isPassed) tokens.emeraldAccent.copy(alpha = 0.5f)
                                        else tokens.hairlineTrack
                                    )
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = stop.stopName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textPrimary,
                            fontWeight = if (stop.isNext || idx == 0 || idx == stopSchedules.lastIndex) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor
                        )
                    }
                }

                Text(
                    text = stop.scheduledTime,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (stop.isNext) tokens.primary else tokens.textPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun TimeBlock(
    label: String,
    stop: String,
    time: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    Column(
        modifier = modifier.padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tokens.textSecondary
        )
        Text(
            text = stop,
            style = MaterialTheme.typography.titleSmall,
            color = tokens.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tokens.ceruleanText,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = time,
                style = MaterialTheme.typography.titleSmall,
                color = tokens.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
