package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.location.UserLocationState
import com.example.model.TravelLog
import com.example.model.UiState
import com.example.model.UserSmartCard
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.KineticIllustrationBox
import com.example.ui.components.KineticPulseBox
import com.example.ui.components.MalutiRibbonAccent
import com.example.ui.components.MalutiStoriesStrip
import com.example.ui.components.MalutiStoryItem
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.SmartCard3D
import com.example.ui.components.rememberMalutiStories
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiMotion
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PassHomeScreen(
    card: UserSmartCard,
    locationState: UserLocationState,
    logsState: UiState<List<TravelLog>>,
    isBalanceVisible: Boolean,
    isCardFrozen: Boolean,
    useSimpleMode: Boolean = false,
    isBusy: Boolean,
    onToggleBalanceVisibility: () -> Unit,
    onTopUpClick: () -> Unit,
    onNfcScanClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onMarkArrivedClick: () -> Unit,
    onViewBusesClick: () -> Unit,
    onOpenStory: (List<MalutiStoryItem>, Int) -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    val stories = rememberMalutiStories(
        card = card,
        locationState = locationState,
        isCardFrozen = isCardFrozen
    )
    var viewedStoryIds by remember { mutableStateOf(emptySet<String>()) }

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
                top = MalutiSpacing.screenVertical,
                bottom = navBottomInset + 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sectionGap)
        ) {
            // Editorial Screen Header (outside any card)
            item {
                AnimatedEntrance(
                    delayMillis = 0,
                    modifier = Modifier.padding(horizontal = MalutiSpacing.screenHorizontal)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.sm),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(MalutiRadii.md))
                                    .background(tokens.surfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.maluti_logo),
                                    contentDescription = "Maluti Bus Service",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Dumela, ${card.holderName.substringBefore(" ")}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = tokens.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.semantics { heading() }
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = tokens.emeraldText,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Near ${locationState.stopName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = tokens.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tokens.surfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = {
                                    haptics.tap()
                                    onSignOutClick()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = stringResource(R.string.sign_out),
                                    tint = tokens.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Circular Stories Strip directly above Smart Card
            item {
                AnimatedEntrance(delayMillis = 30) {
                    MalutiStoriesStrip(
                        stories = stories,
                        viewedStoryIds = viewedStoryIds,
                        onStoryClick = { index ->
                            val tapped = stories.getOrNull(index)
                            if (tapped != null) {
                                viewedStoryIds = viewedStoryIds + tapped.id
                                onOpenStory(stories, index)
                            }
                        }
                    )
                }
            }

            // 3D Flippable Smart Pass Card
            item {
                AnimatedEntrance(
                    delayMillis = MalutiMotion.staggerStepMs,
                    modifier = Modifier.padding(horizontal = MalutiSpacing.screenHorizontal)
                ) {
                    SmartCard3D(
                        card = card,
                        currentStopName = locationState.stopName,
                        isBalanceVisible = isBalanceVisible,
                        isCardFrozen = isCardFrozen,
                        onToggleBalanceVisibility = onToggleBalanceVisibility
                    )
                }
            }

            // Card Freeze Notice Banner (only inserted when locked so no phantom gap exists)
            if (!useSimpleMode && isCardFrozen) {
                item(key = "card_frozen_banner") {
                    AnimatedEntrance(
                        delayMillis = 0,
                        modifier = Modifier.padding(horizontal = MalutiSpacing.screenHorizontal)
                    ) {
                        val bannerShape = RoundedCornerShape(MalutiRadii.lg)
                        Surface(
                            shape = bannerShape,
                            color = tokens.alertRedContainer,
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(bannerShape)
                                .clickable {
                                    haptics.tap()
                                    onSettingsClick()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(MalutiSpacing.md),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Smart Card Locked",
                                    tint = tokens.alertRedText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Your NFC pass is locked for safety. Tap here to unlock it in Account.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.alertRedText,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Active Bus Ride (only inserted when boarded so SmartCard -> QuickActions has a clean single gap)
            if (!useSimpleMode && card.activeTripId.isNotBlank()) {
                item(key = "active_bus_ride") {
                    AnimatedEntrance(
                        delayMillis = 0,
                        modifier = Modifier.padding(horizontal = MalutiSpacing.screenHorizontal)
                    ) {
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
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PulsingLiveDot(color = tokens.emeraldAccent, size = 8.dp)
                                Text(
                                    text = "Active Bus Ride",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = tokens.textPrimary,
                                    modifier = Modifier.semantics { heading() }
                                )
                            }
                            Text(
                                text = "On Board ${card.activeBusCode}",
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.emeraldText,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(MalutiRadii.card),
                            color = tokens.surfaceElevated,
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 186.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 186.dp)
                            ) {
                                // Right-aligned bus illustration faded cleanly on the left
                                Box(modifier = Modifier.matchParentSize()) {
                                    Image(
                                        painter = painterResource(R.drawable.img_transit_hero),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        alignment = Alignment.Center,
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .fillMaxWidth(0.66f)
                                            .fillMaxHeight()
                                            .graphicsLayer {
                                                compositingStrategy = CompositingStrategy.Offscreen
                                            }
                                            .drawWithContent {
                                                drawContent()
                                                drawRect(
                                                    brush = Brush.horizontalGradient(
                                                        0.0f to Color.Transparent,
                                                        0.44f to Color.Black.copy(alpha = 0.88f),
                                                        1.0f to Color.Black
                                                    ),
                                                    blendMode = BlendMode.DstIn
                                                )
                                            }
                                    )
                                    if (tokens.isCharcoalCyan) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .fillMaxWidth(0.66f)
                                                .fillMaxHeight()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        0.0f to tokens.surfaceElevated,
                                                        0.45f to tokens.surfaceElevated.copy(alpha = 0.50f),
                                                        1.0f to tokens.surfaceElevated.copy(alpha = 0.16f)
                                                    )
                                                )
                                        )
                                    }
                                }

                                // Left-aligned texts and Mark Arrived button
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .fillMaxWidth(0.60f)
                                        .padding(MalutiSpacing.lg),
                                    verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = tokens.emeraldContainer,
                                        tonalElevation = 0.dp,
                                        shadowElevation = 0.dp
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DirectionsBus,
                                                contentDescription = null,
                                                tint = tokens.emeraldText,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Active Ride • ${card.activeBusCode}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = tokens.emeraldText,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Text(
                                        text = card.activeRouteLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = tokens.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = "En route • Safe arrival logs +15 pts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Button(
                                        onClick = {
                                            haptics.confirm()
                                            onMarkArrivedClick()
                                        },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(MalutiRadii.md),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = tokens.emeraldAccent,
                                            contentColor = Color.White
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .height(MalutiSpacing.minTouchTarget)
                                            .testTag("mark_arrived_home_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            text = stringResource(R.string.action_mark_arrived),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                        }
                    }
                }
            }

            // Quick Actions: External Header + 3 Flat Action Cards
            item {
                AnimatedEntrance(
                    delayMillis = MalutiMotion.staggerStepMs * 2,
                    modifier = Modifier.padding(horizontal = MalutiSpacing.screenHorizontal)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                        Text(
                            text = "Quick Actions",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .semantics { heading() }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionCard(
                                icon = Icons.Rounded.Payments,
                                title = stringResource(R.string.action_top_up),
                                subtitle = "${card.tripsLeft} left",
                                accent = tokens.onPrimaryContainer,
                                iconContainer = tokens.primaryContainer,
                                onClick = {
                                    haptics.tap()
                                    onTopUpClick()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_top_up_button")
                            )
                            QuickActionCard(
                                icon = if (isCardFrozen) Icons.Rounded.Lock else Icons.Rounded.Contactless,
                                title = stringResource(R.string.action_nfc_scan),
                                subtitle = if (isCardFrozen) "Card locked" else locationState.stopName,
                                accent = if (isCardFrozen) tokens.alertRedText else tokens.emeraldText,
                                iconContainer = if (isCardFrozen) tokens.alertRedContainer else tokens.emeraldContainer,
                                onClick = {
                                    if (isCardFrozen) haptics.reject() else haptics.tap()
                                    onNfcScanClick()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_nfc_button")
                            )
                            QuickActionCard(
                                icon = Icons.Rounded.Settings,
                                title = stringResource(R.string.action_my_alerts),
                                subtitle = "Account",
                                accent = tokens.goldText,
                                iconContainer = tokens.goldContainer,
                                onClick = {
                                    haptics.tap()
                                    onSettingsClick()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_alerts_button")
                            )
                        }
                    }
                }
            }

            // Recents: Header OUTSIDE Card + Single Card with Internal Dividers
            if (!useSimpleMode) {
            item {
                AnimatedEntrance(
                    delayMillis = MalutiMotion.staggerStepMs * 3,
                    modifier = Modifier.padding(horizontal = MalutiSpacing.screenHorizontal)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)) {
                                Text(
                                    text = "Recents",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = tokens.textPrimary,
                                    modifier = Modifier.semantics { heading() }
                                )
                                MalutiRibbonAccent(
                                    modifier = Modifier.width(64.dp),
                                    height = 3.dp
                                )
                            }
                            TextButton(
                                onClick = {
                                    haptics.tap()
                                    onViewBusesClick()
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("My Bus", color = tokens.primary)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(MalutiRadii.card),
                            color = tokens.surfaceElevated,
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            when (logsState) {
                                UiState.Loading -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = MalutiSpacing.xl),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = tokens.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                is UiState.Error -> {
                                    Text(
                                        text = logsState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = tokens.alertRedText,
                                        modifier = Modifier.padding(MalutiSpacing.md)
                                    )
                                }
                                is UiState.Success -> {
                                    val recentLogs = logsState.data.take(5)
                                    if (recentLogs.isEmpty()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(MalutiSpacing.lg),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            KineticIllustrationBox(floatAmplitudePx = 4f) {
                                                Image(
                                                    painter = painterResource(R.drawable.img_empty_recents),
                                                    contentDescription = "No recent rides illustration",
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier
                                                        .fillMaxWidth(0.72f)
                                                        .height(128.dp)
                                                )
                                            }
                                            Text(
                                                text = "No recent rides yet",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = tokens.textPrimary
                                            )
                                            Text(
                                                text = "Tap into your local bus with NFC or top up trips to see recents here.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = tokens.textSecondary,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    } else {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            recentLogs.forEachIndexed { idx, log ->
                                                AnimatedEntrance(delayMillis = 160 + idx * 50) {
                                                    RecentActivityRow(log = log)
                                                }
                                                if (idx < recentLogs.lastIndex) {
                                                    HorizontalDivider(
                                                        color = tokens.hairlineTrack.copy(alpha = 0.7f),
                                                        thickness = 1.dp,
                                                        modifier = Modifier.padding(horizontal = MalutiSpacing.md)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }

            item { Spacer(modifier = Modifier.height(MalutiSpacing.sm)) }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    iconContainer: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "quick_action_press"
    )

    val cardShape = RoundedCornerShape(MalutiRadii.xl)
    Surface(
        shape = cardShape,
        color = tokens.surfaceElevated,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
        ) {
            KineticPulseBox(minScale = 0.95f, maxScale = 1.06f, durationMs = 1400) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(MalutiRadii.sm))
                        .background(iconContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RecentActivityRow(log: TravelLog) {
    val tokens = LocalMalutiTokens.current
    val isTopUp = log.entryMethod == "TOP_UP"
    val isBoarded = log.status == "BOARDED"

    val accentBar = when {
        isTopUp -> tokens.goldAccent
        isBoarded -> tokens.ceruleanAccent
        else -> tokens.emeraldAccent
    }
    val accentText = when {
        isTopUp -> tokens.goldText
        isBoarded -> tokens.ceruleanText
        else -> tokens.emeraldText
    }
    val container = when {
        isTopUp -> tokens.goldContainer
        isBoarded -> tokens.primaryContainer
        else -> tokens.emeraldContainer
    }
    val icon = when {
        isTopUp -> Icons.Rounded.Payments
        log.entryMethod == "NFC" -> Icons.Rounded.Contactless
        else -> Icons.Rounded.DirectionsBus
    }
    val timeLabel = log.createdAt?.toDate()?.let {
        SimpleDateFormat("MMM d, hh:mm a", Locale.getDefault()).format(it)
    } ?: "Just now"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MalutiSpacing.md, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(34.dp)
                    .clip(CircleShape)
                    .background(accentBar)
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(MalutiRadii.xs))
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = log.entryMethod,
                    tint = accentText,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isTopUp) log.routeName else "${log.busCode} • ${log.routeName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$timeLabel • ${log.status}",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        val deltaText = if (log.tripsDelta > 0) "+${log.tripsDelta} trips" else "${log.tripsDelta} trip"
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(container)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = deltaText,
                style = MaterialTheme.typography.labelMedium,
                color = accentText,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
