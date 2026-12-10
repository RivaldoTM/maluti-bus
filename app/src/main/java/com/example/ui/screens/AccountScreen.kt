package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.location.UserLocationState
import com.example.model.RiderProfileDetails
import com.example.model.TravelLog
import com.example.model.UiState
import com.example.model.UserSmartCard
import com.example.security.SensitiveMasking
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.AnimatedLiveGpsBeacon
import com.example.ui.components.KineticIllustrationBox
import com.example.ui.components.MalutiRibbonAccent
import com.example.ui.components.PulsingLiveDot
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiMotion
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AccountScreen(
    card: UserSmartCard,
    riderProfile: RiderProfileDetails = RiderProfileDetails(),
    locationState: UserLocationState,
    logsState: UiState<List<TravelLog>>,
    isBalanceVisible: Boolean,
    isCardFrozen: Boolean,
    useEnergyCharcoalTheme: Boolean,
    useSimpleMode: Boolean,
    isBusy: Boolean,
    onToggleBalanceVisibility: () -> Unit,
    onRiderProfileClick: () -> Unit,
    onToggleCardFrozen: (Boolean) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onToggleSimpleMode: (Boolean) -> Unit,
    onEditSettingsClick: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onMarkArrivedLog: (String) -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()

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
            item {
                AnimatedEntrance(delayMillis = 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)) {
                        Text(
                            text = "Account & Settings",
                            style = MaterialTheme.typography.headlineMedium,
                            color = tokens.textPrimary,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "Rider profile, card security, commute stops & travel logs",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                    }
                }
            }

            // 1. Rider Profile: External Header + Single Card with Internal Divider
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
                                text = "Rider Profile",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.textPrimary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = "Tap to edit profile",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        val profileCardShape = RoundedCornerShape(MalutiRadii.card)
                        Surface(
                            shape = profileCardShape,
                            color = tokens.surfaceElevated,
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(profileCardShape)
                                .clickable {
                                    haptics.tap()
                                    onRiderProfileClick()
                                }
                                .testTag("rider_profile_card")
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val w = size.width
                                    val h = size.height
                                    val mountain = Path().apply {
                                        moveTo(w * 0.56f, h)
                                        lineTo(w * 0.85f, h * 0.08f)
                                        lineTo(w * 1.05f, h)
                                        close()
                                    }
                                    drawPath(mountain, tokens.primary.copy(alpha = 0.05f))
                                }

                                Column(
                                    modifier = Modifier.padding(MalutiSpacing.lg),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(tokens.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Person,
                                                contentDescription = "Rider Profile",
                                                tint = tokens.primary,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = card.holderName,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = tokens.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = card.email.ifBlank { "Google Account" },
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = tokens.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val subtitleMeta = listOfNotNull(
                                                riderProfile.riderCategory.takeIf { it.isNotBlank() },
                                                riderProfile.phoneNumber.takeIf { it.isNotBlank() }
                                            ).joinToString(" • ")
                                            if (subtitleMeta.isNotBlank()) {
                                                Text(
                                                    text = subtitleMeta,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = tokens.ceruleanText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                haptics.tap()
                                                onToggleBalanceVisibility()
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("account_mask_toggle_button")
                                                .semantics {
                                                    contentDescription = if (isBalanceVisible) {
                                                        "Hide account balance"
                                                    } else {
                                                        "Reveal account balance"
                                                    }
                                                }
                                        ) {
                                            Icon(
                                                imageVector = if (isBalanceVisible) {
                                                    Icons.Rounded.VisibilityOff
                                                } else {
                                                    Icons.Rounded.Visibility
                                                },
                                                contentDescription = null,
                                                tint = tokens.primary
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = "Open Rider Profile page",
                                            tint = tokens.textSecondary
                                        )
                                    }

                                    HorizontalDivider(
                                        color = tokens.hairlineTrack.copy(alpha = 0.7f),
                                        thickness = 1.dp
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        StatColumn(
                                            label = "TRIPS LEFT",
                                            value = "${card.tripsLeft}",
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatColumn(
                                            label = "BALANCE",
                                            value = SensitiveMasking.maskZarBalance(
                                                card.balanceAmount,
                                                isBalanceVisible
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatColumn(
                                            label = "POINTS",
                                            value = "${card.points}",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Security & Appearance: External Header + Single Card with Internal Dividers
            item {
                AnimatedEntrance(delayMillis = MalutiMotion.staggerStepMs * 2) {
                    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = tokens.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Security & Appearance",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.textPrimary,
                                modifier = Modifier.semantics { heading() }
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(MalutiRadii.card),
                            color = tokens.surfaceElevated,
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = MalutiSpacing.lg, vertical = MalutiSpacing.md),
                                verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
                            ) {
                                // Card Freeze / Lock Toggle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = if (isCardFrozen) tokens.alertRedText else tokens.emeraldText
                                        )
                                        Column {
                                            Text(
                                                text = if (isCardFrozen) "Smart Card Locked" else "Smart Card Active",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = tokens.textPrimary
                                            )
                                            Text(
                                                text = if (isCardFrozen) {
                                                    "NFC tap-ins are paused for safety"
                                                } else {
                                                    "Freeze card anytime to block NFC entry"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = tokens.textSecondary
                                            )
                                        }
                                    }
                                    val switchOffTrack = if (tokens.isCharcoalCyan) {
                                        Color(0xFF2B3548)
                                    } else {
                                        Color(0xFFCDE0F4)
                                    }
                                    val switchOffThumb = if (tokens.isCharcoalCyan) {
                                        Color(0xFFBAC8DF)
                                    } else {
                                        Color(0xFFFFFFFF)
                                    }
                                    Switch(
                                        checked = isCardFrozen,
                                        onCheckedChange = { frozen ->
                                            haptics.lockToggle()
                                            onToggleCardFrozen(frozen)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = tokens.alertRed,
                                            checkedBorderColor = Color.Transparent,
                                            uncheckedThumbColor = switchOffThumb,
                                            uncheckedTrackColor = switchOffTrack,
                                            uncheckedBorderColor = Color.Transparent
                                        ),
                                        modifier = Modifier.testTag("freeze_card_switch")
                                    )
                                }

                                HorizontalDivider(
                                    color = tokens.hairlineTrack.copy(alpha = 0.7f),
                                    thickness = 1.dp
                                )

                                // Theme Preset Switch (White Mode <-> Energy Cyan Charcoal)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Palette,
                                            contentDescription = null,
                                            tint = tokens.ceruleanText
                                        )
                                        Column {
                                            Text(
                                                text = "Energy Cyan & Charcoal Theme",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = tokens.textPrimary
                                            )
                                            Text(
                                                text = if (useEnergyCharcoalTheme) {
                                                    "Using Energy Cyan & Charcoal tokens"
                                                } else {
                                                    "Using Sky Blue White Maluti tokens"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = tokens.textSecondary
                                            )
                                        }
                                    }
                                    val themeOffTrack = if (tokens.isCharcoalCyan) {
                                        Color(0xFF2B3548)
                                    } else {
                                        Color(0xFFCDE0F4)
                                    }
                                    val themeOffThumb = if (tokens.isCharcoalCyan) {
                                        Color(0xFFBAC8DF)
                                    } else {
                                        Color(0xFFFFFFFF)
                                    }
                                    Switch(
                                        checked = useEnergyCharcoalTheme,
                                        onCheckedChange = { enabled ->
                                            haptics.tap()
                                            onToggleTheme(enabled)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = tokens.onPrimary,
                                            checkedTrackColor = tokens.primary,
                                            checkedBorderColor = Color.Transparent,
                                            uncheckedThumbColor = themeOffThumb,
                                            uncheckedTrackColor = themeOffTrack,
                                            uncheckedBorderColor = Color.Transparent
                                        ),
                                        modifier = Modifier.testTag("theme_token_switch")
                                    )
                                }

                                HorizontalDivider(
                                    color = tokens.hairlineTrack.copy(alpha = 0.7f),
                                    thickness = 1.dp
                                )

                                // Simple Mode Appearance Switch (On / Off)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Layers,
                                            contentDescription = null,
                                            tint = tokens.emeraldText
                                        )
                                        Column {
                                            Text(
                                                text = "Simple Mode Appearance",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = tokens.textPrimary
                                            )
                                            Text(
                                                text = if (useSimpleMode) {
                                                    "On — minimal Smart Card, Stories, Quick Actions & Routine"
                                                } else {
                                                    "Off — full dashboard, GPS & transit settings"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = tokens.textSecondary
                                            )
                                        }
                                    }
                                    val simpleOffTrack = if (tokens.isCharcoalCyan) {
                                        Color(0xFF2B3548)
                                    } else {
                                        Color(0xFFCDE0F4)
                                    }
                                    val simpleOffThumb = if (tokens.isCharcoalCyan) {
                                        Color(0xFFBAC8DF)
                                    } else {
                                        Color(0xFFFFFFFF)
                                    }
                                    Switch(
                                        checked = useSimpleMode,
                                        onCheckedChange = { enabled ->
                                            haptics.tap()
                                            onToggleSimpleMode(enabled)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = tokens.onPrimary,
                                            checkedTrackColor = tokens.primary,
                                            checkedBorderColor = Color.Transparent,
                                            uncheckedThumbColor = simpleOffThumb,
                                            uncheckedTrackColor = simpleOffTrack,
                                            uncheckedBorderColor = Color.Transparent
                                        ),
                                        modifier = Modifier.testTag("simple_mode_switch")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Transit Settings: External Header + Single Card with Internal Dividers
            if (!useSimpleMode) {
            item {
                AnimatedEntrance(delayMillis = MalutiMotion.staggerStepMs * 3) {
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
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = null,
                                    tint = tokens.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Transit Settings",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = tokens.textPrimary,
                                    modifier = Modifier.semantics { heading() }
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (card.alertsEnabled) tokens.emeraldContainer
                                        else tokens.surfaceElevated
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = if (card.alertsEnabled) tokens.emeraldText else tokens.textSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (card.alertsEnabled) "Alerts ON" else "Alerts OFF",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (card.alertsEnabled) tokens.emeraldText else tokens.textSecondary
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(MalutiRadii.card),
                            color = tokens.surfaceElevated,
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(MalutiSpacing.lg),
                                verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Home,
                                            contentDescription = "Home",
                                            tint = tokens.emeraldText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "HOME",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = tokens.textSecondary
                                            )
                                            Text(
                                                text = card.homeStop.ifBlank { "Not set" },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = tokens.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Work,
                                            contentDescription = "Work",
                                            tint = tokens.ceruleanText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "WORK",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = tokens.textSecondary
                                            )
                                            Text(
                                                text = card.workStop.ifBlank { "Not set" },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = tokens.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    color = tokens.hairlineTrack.copy(alpha = 0.7f),
                                    thickness = 1.dp
                                )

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
                                        AnimatedLiveGpsBeacon(hasPermission = locationState.hasPermission)
                                        Column {
                                            Text(
                                                text = "GPS Location • ${locationState.stopName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = tokens.textPrimary
                                            )
                                            val gpsAreaSubtitle = when {
                                                locationState.isGpsResolved -> {
                                                    listOf(locationState.cityName, locationState.provinceName)
                                                        .filter { it.isNotBlank() }
                                                        .distinct()
                                                        .joinToString(", ")
                                                        .ifBlank { locationState.areaLabel }
                                                }
                                                locationState.hasPermission -> "Live GPS enabled"
                                                else -> "Permission needed"
                                            }
                                            Text(
                                                text = gpsAreaSubtitle,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = tokens.textSecondary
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
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text("Enable")
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    color = tokens.hairlineTrack.copy(alpha = 0.7f),
                                    thickness = 1.dp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            haptics.tap()
                                            onEditSettingsClick()
                                        },
                                        shape = RoundedCornerShape(MalutiRadii.md),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = tokens.primary,
                                            contentColor = tokens.onPrimary
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .minimumInteractiveComponentSize()
                                            .height(MalutiSpacing.minTouchTarget)
                                            .testTag("edit_routes_button")
                                    ) {
                                        Text("Edit Settings & Alerts")
                                    }

                                    Button(
                                        onClick = {
                                            haptics.tap()
                                            onSignOutClick()
                                        },
                                        shape = RoundedCornerShape(MalutiRadii.md),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = tokens.alertRedContainer,
                                            contentColor = tokens.alertRedText
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(MalutiSpacing.minTouchTarget)
                                            .testTag("account_sign_out_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                                            contentDescription = null,
                                            tint = tokens.alertRedText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            text = stringResource(R.string.sign_out),
                                            color = tokens.alertRedText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }

            // 4. Travel History: External Header + Single Card with Internal Dividers
            item {
                Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Travel History",
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.textPrimary,
                            modifier = Modifier.semantics { heading() }
                        )
                        MalutiRibbonAccent(
                            modifier = Modifier.width(72.dp),
                            height = 3.dp
                        )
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
                                    .padding(MalutiSpacing.xl),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = tokens.primary)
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
                            val logs = logsState.data
                            if (logs.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(MalutiSpacing.lg),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    KineticIllustrationBox(
                                        floatAmplitudePx = 4f,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Image(
                                            painter = painterResource(R.drawable.img_empty_recents),
                                            contentDescription = "No travel history illustration",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(132.dp)
                                                .padding(8.dp)
                                        )
                                    }
                                    Text(
                                        text = "Your completed rides and Paystack ZAR top-ups will appear here.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = tokens.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    logs.forEachIndexed { idx, log ->
                                        AnimatedEntrance(delayMillis = minOf(idx, 5) * 45) {
                                            AccountTravelLogRow(
                                                log = log,
                                                isBusy = isBusy,
                                                onMarkArrived = {
                                                    haptics.confirm()
                                                    onMarkArrivedLog(log.id)
                                                }
                                            )
                                        }
                                        if (idx < logs.lastIndex) {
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

            item { Spacer(modifier = Modifier.height(MalutiSpacing.sm)) }
        }
    }
}

@Composable
private fun StatColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    Column(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tokens.textSecondary
        )
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                (slideInVertically(tween(220)) { -it / 2 } + fadeIn(tween(220))) togetherWith
                    (slideOutVertically(tween(160)) { it / 2 } + fadeOut(tween(160)))
            },
            label = "stat_box_value"
        ) { animatedValue ->
            Text(
                text = animatedValue,
                style = MaterialTheme.typography.titleMedium,
                color = tokens.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AccountTravelLogRow(
    log: TravelLog,
    isBusy: Boolean,
    onMarkArrived: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val isTopUp = log.entryMethod == "TOP_UP"
    val isBoarded = log.status == "BOARDED"

    val badgeColor = when {
        isTopUp -> tokens.goldText
        isBoarded -> tokens.ceruleanText
        else -> tokens.emeraldText
    }
    val badgeBg = when {
        isTopUp -> tokens.goldContainer
        isBoarded -> tokens.primaryContainer
        else -> tokens.emeraldContainer
    }
    val icon = when {
        isTopUp -> Icons.Rounded.Payments
        log.entryMethod == "NFC" -> Icons.Rounded.Contactless
        else -> Icons.Rounded.DirectionsBus
    }
    val dateLabel = log.createdAt?.toDate()?.let {
        SimpleDateFormat("MMM d • hh:mm a", Locale.getDefault()).format(it)
    } ?: "Just now"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MalutiSpacing.md),
        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(MalutiRadii.sm))
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = log.entryMethod,
                        tint = badgeColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column {
                    Text(
                        text = if (isTopUp) log.routeName else "${log.busCode} • ${log.routeName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = tokens.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${log.departureStop} → ${log.destinationStop}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badgeBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isBoarded) {
                        PulsingLiveDot(color = badgeColor, size = 7.dp)
                    }
                    Text(
                        text = log.status,
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = buildString {
                    append(dateLabel)
                    if (log.arrivedAtLabel.isNotBlank() && !isTopUp) {
                        append(" • Arrived ${log.arrivedAtLabel}")
                    }
                },
                style = MaterialTheme.typography.labelMedium,
                color = tokens.textSecondary
            )

            val tripText = if (log.tripsDelta > 0) "+${log.tripsDelta} trips" else "${log.tripsDelta} trip"
            Text(
                text = "$tripText • +${log.pointsEarned} pts",
                style = MaterialTheme.typography.labelMedium,
                color = if (log.tripsDelta > 0) tokens.emeraldText else tokens.primary,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (isBoarded) {
            Button(
                onClick = onMarkArrived,
                enabled = !isBusy,
                shape = RoundedCornerShape(MalutiRadii.md),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.emeraldAccent,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(MalutiSpacing.minTouchTarget)
                    .testTag("mark_arrived_log_${log.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(stringResource(R.string.action_mark_arrived))
            }
        }
    }
}
