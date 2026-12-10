package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TransitScheduleCatalog
import com.example.model.RiderProfileDetails
import com.example.model.UserSmartCard
import com.example.security.SensitiveMasking
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.MalutiRibbonAccent
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiMotion
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing

private val RiderCategories = listOf("Commuter", "Student", "Senior", "Corporate")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RiderProfileScreen(
    card: UserSmartCard,
    riderProfile: RiderProfileDetails,
    isBusy: Boolean,
    onSaveProfile: (
        holderName: String,
        homeStop: String,
        workStop: String,
        alertsEnabled: Boolean,
        phoneNumber: String,
        riderCategory: String,
        idNumber: String,
        emergencyContact: String
    ) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()

    BackHandler(enabled = !isBusy) {
        onBackClick()
    }

    var holderName by remember(card.holderName) { mutableStateOf(card.holderName) }
    var phoneNumber by remember(riderProfile.phoneNumber) { mutableStateOf(riderProfile.phoneNumber) }
    var riderCategory by remember(riderProfile.riderCategory) {
        mutableStateOf(
            riderProfile.riderCategory.takeIf { it in RiderCategories } ?: "Commuter"
        )
    }
    var idNumber by remember(riderProfile.idNumber) { mutableStateOf(riderProfile.idNumber) }
    var emergencyContact by remember(riderProfile.emergencyContact) {
        mutableStateOf(riderProfile.emergencyContact)
    }
    var homeStop by remember(card.homeStop) { mutableStateOf(card.homeStop) }
    var workStop by remember(card.workStop) { mutableStateOf(card.workStop) }
    var nameError by remember { mutableStateOf<String?>(null) }

    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = tokens.surfaceMuted,
        unfocusedContainerColor = tokens.surfaceMuted,
        disabledContainerColor = tokens.surfaceMuted,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        focusedTextColor = tokens.textPrimary,
        unfocusedTextColor = tokens.textPrimary,
        focusedLeadingIconColor = tokens.primary,
        unfocusedLeadingIconColor = tokens.textSecondary,
        focusedLabelColor = tokens.primary,
        unfocusedLabelColor = tokens.textSecondary,
        cursorColor = tokens.primary
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(
                start = MalutiSpacing.screenHorizontal,
                end = MalutiSpacing.screenHorizontal,
                top = MalutiSpacing.screenVertical,
                bottom = navBottomInset + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sectionGap)
        ) {
            // Top App Bar / Editorial Header
            item {
                AnimatedEntrance(delayMillis = 0) {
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
                                enabled = !isBusy,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("rider_profile_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to Account & Settings",
                                    tint = tokens.textPrimary
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Rider Profile",
                                style = MaterialTheme.typography.headlineSmall,
                                color = tokens.textPrimary,
                                modifier = Modifier.semantics { heading() }
                            )
                            MalutiRibbonAccent(
                                modifier = Modifier.width(64.dp),
                                height = 3.dp
                            )
                            Text(
                                text = "Update your personal details, category & commute stops",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textSecondary
                            )
                        }
                    }
                }
            }

            // Linked Smart Card Identity Summary
            item {
                AnimatedEntrance(delayMillis = MalutiMotion.staggerStepMs) {
                    Surface(
                        shape = RoundedCornerShape(MalutiRadii.card),
                        color = tokens.surfaceElevated,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(MalutiSpacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(tokens.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = tokens.primary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = holderName.ifBlank { card.holderName },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = tokens.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Email,
                                        contentDescription = null,
                                        tint = tokens.textSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = card.email.ifBlank { "Google Account" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(tokens.emeraldContainer)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = SensitiveMasking.maskPassSuffix(card.cardNumber, isVisible = false),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.emeraldText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Personal & Contact Form
            item {
                AnimatedEntrance(delayMillis = MalutiMotion.staggerStepMs * 2) {
                    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                        Text(
                            text = "Personal Details",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .semantics { heading() }
                        )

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
                                TextField(
                                    value = holderName,
                                    onValueChange = {
                                        holderName = it.take(60)
                                        if (nameError != null && it.isNotBlank()) {
                                            nameError = null
                                        }
                                    },
                                    label = { Text("Full Name on Smart Card") },
                                    placeholder = { Text("Enter your full name") },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Rounded.Person, contentDescription = null)
                                    },
                                    isError = nameError != null,
                                    supportingText = nameError?.let { msg -> { Text(msg) } },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words
                                    ),
                                    shape = RoundedCornerShape(MalutiRadii.md),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("profile_name_input")
                                )

                                TextField(
                                    value = phoneNumber,
                                    onValueChange = { phoneNumber = it.take(32) },
                                    label = { Text("Mobile Number") },
                                    placeholder = { Text("+266 5800 0000") },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Rounded.Phone, contentDescription = null)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    shape = RoundedCornerShape(MalutiRadii.md),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("profile_phone_input")
                                )

                                TextField(
                                    value = idNumber,
                                    onValueChange = { idNumber = it.take(40) },
                                    label = { Text("National ID / Student Number (Optional)") },
                                    placeholder = { Text("e.g. 052104892 or STU-2026") },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Rounded.Badge, contentDescription = null)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(MalutiRadii.md),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("profile_id_input")
                                )

                                TextField(
                                    value = emergencyContact,
                                    onValueChange = { emergencyContact = it.take(80) },
                                    label = { Text("Emergency Contact (Name & Phone)") },
                                    placeholder = { Text("e.g. Lineo M. • +266 5912 3456") },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Rounded.ContactPhone, contentDescription = null)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words
                                    ),
                                    shape = RoundedCornerShape(MalutiRadii.md),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("profile_emergency_input")
                                )
                            }
                        }
                    }
                }
            }

            // Rider Category Selector
            item {
                AnimatedEntrance(delayMillis = MalutiMotion.staggerStepMs * 3) {
                    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                        Text(
                            text = "Rider Category",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .semantics { heading() }
                        )

                        Surface(
                            shape = RoundedCornerShape(MalutiRadii.card),
                            color = tokens.surfaceElevated,
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(MalutiSpacing.lg),
                                verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
                            ) {
                                Text(
                                    text = "Select how you use Maluti Bus passes",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    RiderCategories.forEach { category ->
                                        val selected = riderCategory == category
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                haptics.tap()
                                                riderCategory = category
                                            },
                                            label = { Text(category) },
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
                                                containerColor = tokens.surfaceMuted,
                                                labelColor = tokens.textSecondary,
                                                selectedContainerColor = tokens.primary,
                                                selectedLabelColor = tokens.onPrimary,
                                                selectedLeadingIconColor = tokens.onPrimary
                                            ),
                                            shape = RoundedCornerShape(MalutiRadii.md),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("profile_category_${category.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Home & Work Commute Stops
            item {
                AnimatedEntrance(delayMillis = MalutiMotion.staggerStepMs * 4) {
                    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.headerToCard)) {
                        Text(
                            text = "Default Commute Stops",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .semantics { heading() }
                        )

                        Surface(
                            shape = RoundedCornerShape(MalutiRadii.card),
                            color = tokens.surfaceElevated,
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val stopOptions = remember(card.homeStop, card.workStop) {
                                (listOf(card.homeStop, card.workStop) + TransitScheduleCatalog.allStops)
                                    .filter { it.isNotBlank() }
                                    .distinct()
                            }
                            Column(
                                modifier = Modifier.padding(MalutiSpacing.lg),
                                verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Home,
                                        contentDescription = null,
                                        tint = tokens.emeraldText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Home Stop: $homeStop",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tokens.textPrimary
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    stopOptions.forEach { stop ->
                                        val selected = homeStop.equals(stop, ignoreCase = true)
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                haptics.tap()
                                                homeStop = stop
                                            },
                                            label = { Text(stop) },
                                            border = null,
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = tokens.surfaceMuted,
                                                labelColor = tokens.textSecondary,
                                                selectedContainerColor = tokens.emeraldContainer,
                                                selectedLabelColor = tokens.emeraldText
                                            ),
                                            shape = RoundedCornerShape(MalutiRadii.md),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    color = tokens.hairlineTrack.copy(alpha = 0.7f),
                                    thickness = 1.dp
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Work,
                                        contentDescription = null,
                                        tint = tokens.goldText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Work Stop: $workStop",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tokens.textPrimary
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    stopOptions.forEach { stop ->
                                        val selected = workStop.equals(stop, ignoreCase = true)
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                haptics.tap()
                                                workStop = stop
                                            },
                                            label = { Text(stop) },
                                            border = null,
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = tokens.surfaceMuted,
                                                labelColor = tokens.textSecondary,
                                                selectedContainerColor = tokens.goldContainer,
                                                selectedLabelColor = tokens.goldText
                                            ),
                                            shape = RoundedCornerShape(MalutiRadii.md),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Save Button
            item {
                AnimatedEntrance(delayMillis = MalutiMotion.staggerStepMs * 5) {
                    Button(
                        onClick = {
                            val cleanName = holderName.trim()
                            if (cleanName.isBlank()) {
                                haptics.reject()
                                nameError = "Please enter your full name"
                            } else {
                                haptics.confirm()
                                onSaveProfile(
                                    cleanName,
                                    homeStop,
                                    workStop,
                                    card.alertsEnabled,
                                    phoneNumber.trim(),
                                    riderCategory,
                                    idNumber.trim(),
                                    emergencyContact.trim()
                                )
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(MalutiRadii.lg),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.primary,
                            contentColor = tokens.onPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .height(54.dp)
                            .testTag("save_rider_profile_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = tokens.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Saving Profile...")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Save Rider Profile",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
