package com.example.auth

import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TransitScheduleCatalog
import com.example.ui.components.MalutiRibbonAccent
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import kotlinx.coroutines.launch

@Composable
fun RegistrationWizardView(
    initialEmail: String,
    onPrepareRegistrationProfile: (PendingRegistrationProfile) -> Unit,
    onClearPendingProfile: () -> Unit,
    onAuthSuccess: () -> Unit,
    onSwitchToSignIn: (prefillEmail: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmVisible by rememberSaveable { mutableStateOf(false) }

    var fullName by rememberSaveable { mutableStateOf("") }
    var homeStop by rememberSaveable { mutableStateOf("Ha Thetsane") }
    var workStop by rememberSaveable { mutableStateOf("Maseru Central") }
    var alertsEnabled by rememberSaveable { mutableStateOf(true) }
    var detailsConfirmed by rememberSaveable { mutableStateOf(false) }

    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = !isSubmitting) {
        if (currentStep > 0) {
            errorMessage = null
            currentStep--
        } else {
            onSwitchToSignIn(email)
        }
    }

    val isEmailValid = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val hasMinLength = password.length >= 8
    val hasLetterAndDigit = password.any { it.isLetter() } && password.any { it.isDigit() }
    val passwordsMatch = password.isNotEmpty() && password == confirmPassword
    val isStep1Valid = isEmailValid && hasMinLength && hasLetterAndDigit && passwordsMatch
    val isStep2Valid = fullName.trim().length >= 2

    val stepTitles = listOf("Account", "Profile", "Activate")

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
    ) {
        // Editorial Top Bar outside the card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
            ) {
                Surface(
                    shape = CircleShape,
                    color = tokens.surfaceElevated,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    IconButton(
                        onClick = {
                            if (!isSubmitting) {
                                haptics.tap()
                                errorMessage = null
                                if (currentStep > 0) currentStep-- else onSwitchToSignIn(email)
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("register_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = tokens.textPrimary
                        )
                    }
                }
                Column {
                    Text(
                        text = stringResource(R.string.create_account_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = tokens.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = when (currentStep) {
                            0 -> "Step 1: Set your login credentials"
                            1 -> "Step 2: Personalize your Smart Pass"
                            else -> "Step 3: Review & activate pass"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(tokens.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${currentStep + 1} / 3",
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Process Stepper Indicator
        MalutiProcessStepper(
            steps = stepTitles,
            currentStep = currentStep
        )

        // Main Card Surface (single card, no nested card clutter)
        Surface(
            shape = RoundedCornerShape(MalutiRadii.hero),
            color = tokens.surfaceElevated,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(MalutiSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        (slideInHorizontally(tween(240)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(180)) { if (forward) -it / 6 else it / 6 } + fadeOut(tween(160)))
                    },
                    label = "register_step_content"
                ) { step ->
                    when (step) {
                        0 -> RegistrationStepCredentials(
                            email = email,
                            onEmailChange = {
                                email = it
                                errorMessage = null
                            },
                            password = password,
                            onPasswordChange = {
                                password = it
                                errorMessage = null
                            },
                            confirmPassword = confirmPassword,
                            onConfirmPasswordChange = {
                                confirmPassword = it
                                errorMessage = null
                            },
                            passwordVisible = passwordVisible,
                            onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                            confirmVisible = confirmVisible,
                            onToggleConfirmVisible = { confirmVisible = !confirmVisible },
                            isEmailValid = isEmailValid,
                            hasMinLength = hasMinLength,
                            hasLetterAndDigit = hasLetterAndDigit,
                            passwordsMatch = passwordsMatch,
                            onNext = {
                                focusManager.clearFocus()
                                haptics.tap()
                                if (isStep1Valid) {
                                    errorMessage = null
                                    currentStep = 1
                                } else {
                                    haptics.reject()
                                    errorMessage = when {
                                        !isEmailValid -> "Enter a valid email address."
                                        !hasMinLength || !hasLetterAndDigit -> "Password must be 8+ characters with at least one letter and one number."
                                        else -> "Passwords do not match."
                                    }
                                }
                            }
                        )

                        1 -> RegistrationStepProfile(
                            fullName = fullName,
                            onFullNameChange = {
                                if (it.length <= 60) fullName = it
                                errorMessage = null
                            },
                            homeStop = homeStop,
                            onSelectHomeStop = { homeStop = it },
                            workStop = workStop,
                            onSelectWorkStop = { workStop = it },
                            alertsEnabled = alertsEnabled,
                            onToggleAlerts = { alertsEnabled = it }
                        )

                        else -> RegistrationStepReview(
                            holderName = fullName.trim(),
                            email = email.trim(),
                            homeStop = homeStop,
                            workStop = workStop,
                            alertsEnabled = alertsEnabled,
                            detailsConfirmed = detailsConfirmed,
                            onToggleConfirmed = {
                                detailsConfirmed = it
                                errorMessage = null
                            }
                        )
                    }
                }

                errorMessage?.let { msg ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(MalutiRadii.md))
                                .background(tokens.alertRedContainer)
                                .padding(MalutiSpacing.sm)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.alertRedText
                            )
                        }
                        if (msg.contains("already exists", ignoreCase = true)) {
                            TextButton(
                                onClick = { onSwitchToSignIn(email) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "Sign in with this email instead",
                                    color = tokens.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = tokens.hairlineTrack.copy(alpha = 0.7f),
                    thickness = 1.dp
                )

                // Step Navigation Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            haptics.tap()
                            errorMessage = null
                            if (currentStep > 0) currentStep-- else onSwitchToSignIn(email)
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(MalutiRadii.lg),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.surfaceMuted,
                            contentColor = tokens.textPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .minimumInteractiveComponentSize()
                            .height(52.dp)
                            .testTag("register_step_prev_button")
                    ) {
                        Text(
                            text = if (currentStep == 0) "Sign In" else "Back",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    when (currentStep) {
                        0 -> {
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    if (isStep1Valid) {
                                        haptics.tap()
                                        errorMessage = null
                                        currentStep = 1
                                    } else {
                                        haptics.reject()
                                        errorMessage = when {
                                            !isEmailValid -> "Enter a valid email address to continue."
                                            !hasMinLength || !hasLetterAndDigit -> "Password must be at least 8 characters and include a letter and a number."
                                            else -> "Confirm password must match."
                                        }
                                    }
                                },
                                enabled = isStep1Valid,
                                shape = RoundedCornerShape(MalutiRadii.lg),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = tokens.primary,
                                    contentColor = tokens.onPrimary
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .minimumInteractiveComponentSize()
                                    .height(52.dp)
                                    .testTag("register_next_step_1")
                            ) {
                                Text(
                                    text = "Next: Profile",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        1 -> {
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    if (isStep2Valid) {
                                        haptics.tap()
                                        errorMessage = null
                                        currentStep = 2
                                    } else {
                                        haptics.reject()
                                        errorMessage = "Please enter your full name (at least 2 characters)."
                                    }
                                },
                                enabled = isStep2Valid,
                                shape = RoundedCornerShape(MalutiRadii.lg),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = tokens.primary,
                                    contentColor = tokens.onPrimary
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .minimumInteractiveComponentSize()
                                    .height(52.dp)
                                    .testTag("register_next_step_2")
                            ) {
                                Text(
                                    text = "Next: Review",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        else -> {
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    if (!detailsConfirmed) {
                                        haptics.reject()
                                        errorMessage = "Please confirm your rider details before creating your account."
                                        return@Button
                                    }
                                    haptics.tap()
                                    errorMessage = null
                                    isSubmitting = true
                                    onPrepareRegistrationProfile(
                                        PendingRegistrationProfile(
                                            holderName = fullName.trim(),
                                            homeStop = homeStop,
                                            workStop = workStop,
                                            alertsEnabled = alertsEnabled
                                        )
                                    )
                                    scope.launch {
                                        val result = registerNewAccount(
                                            email = email,
                                            password = password,
                                            fullName = fullName
                                        )
                                        isSubmitting = false
                                        result.onSuccess {
                                            haptics.confirm()
                                            onAuthSuccess()
                                        }.onFailure { err ->
                                            onClearPendingProfile()
                                            haptics.reject()
                                            errorMessage = err.message ?: "Could not create account."
                                        }
                                    }
                                },
                                enabled = !isSubmitting && detailsConfirmed,
                                shape = RoundedCornerShape(MalutiRadii.lg),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = tokens.emeraldAccent,
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                                modifier = Modifier
                                    .weight(1.5f)
                                    .minimumInteractiveComponentSize()
                                    .height(52.dp)
                                    .testTag("register_submit_button")
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Create Account",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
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

@Composable
private fun MalutiProcessStepper(
    steps: List<String>,
    currentStep: Int
) {
    val tokens = LocalMalutiTokens.current
    Surface(
        shape = RoundedCornerShape(MalutiRadii.lg),
        color = tokens.surfaceElevated,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MalutiSpacing.md, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, title ->
                val isCompleted = index < currentStep
                val isActive = index == currentStep

                val circleBg by animateColorAsState(
                    targetValue = when {
                        isCompleted -> tokens.emeraldAccent
                        isActive -> tokens.primary
                        else -> tokens.surfaceMuted
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "step_circle_bg_$index"
                )
                val circleContent = when {
                    isCompleted -> Color.White
                    isActive -> tokens.onPrimary
                    else -> tokens.textSecondary
                }
                val labelColor by animateColorAsState(
                    targetValue = when {
                        isCompleted -> tokens.emeraldText
                        isActive -> tokens.textPrimary
                        else -> tokens.textSecondary
                    },
                    label = "step_label_$index"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(circleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "$title completed",
                                tint = circleContent,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = circleContent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                        fontWeight = if (isActive || isCompleted) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }

                if (index < steps.lastIndex) {
                    val connectorProgress by animateFloatAsState(
                        targetValue = if (index < currentStep) 1f else 0f,
                        animationSpec = tween(280),
                        label = "step_line_$index"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .padding(bottom = 16.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(tokens.hairlineTrack)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(connectorProgress)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(tokens.emeraldAccent)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RegistrationStepCredentials(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    confirmVisible: Boolean,
    onToggleConfirmVisible: () -> Unit,
    isEmailValid: Boolean,
    hasMinLength: Boolean,
    hasLetterAndDigit: Boolean,
    passwordsMatch: Boolean,
    onNext: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)) {
        Text(
            text = "Account Credentials",
            style = MaterialTheme.typography.titleMedium,
            color = tokens.textPrimary
        )

        TextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email Address") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Email,
                    contentDescription = null,
                    tint = if (isEmailValid) tokens.emeraldText else tokens.textSecondary
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(MalutiRadii.md),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = tokens.surfaceMuted,
                unfocusedContainerColor = tokens.surfaceMuted,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = tokens.textPrimary,
                unfocusedTextColor = tokens.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_email_input")
        )

        TextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Create Password") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (hasMinLength && hasLetterAndDigit) tokens.emeraldText else tokens.textSecondary
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = onTogglePasswordVisible,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = tokens.textSecondary
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(MalutiRadii.md),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = tokens.surfaceMuted,
                unfocusedContainerColor = tokens.surfaceMuted,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = tokens.textPrimary,
                unfocusedTextColor = tokens.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_password_input")
        )

        TextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = { Text("Confirm Password") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (passwordsMatch) tokens.emeraldText else tokens.textSecondary
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = onToggleConfirmVisible,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (confirmVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (confirmVisible) "Hide confirm password" else "Show confirm password",
                        tint = tokens.textSecondary
                    )
                }
            },
            visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onNext() }),
            shape = RoundedCornerShape(MalutiRadii.md),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = tokens.surfaceMuted,
                unfocusedContainerColor = tokens.surfaceMuted,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = tokens.textPrimary,
                unfocusedTextColor = tokens.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_confirm_password_input")
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(MalutiRadii.md))
                .background(tokens.surfaceMuted)
                .padding(horizontal = MalutiSpacing.md, vertical = MalutiSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PasswordRequirementRow(met = hasMinLength, label = "At least 8 characters")
            PasswordRequirementRow(met = hasLetterAndDigit, label = "Includes letters and a number")
            PasswordRequirementRow(met = passwordsMatch, label = "Passwords match")
        }
    }
}

@Composable
private fun PasswordRequirementRow(
    met: Boolean,
    label: String
) {
    val tokens = LocalMalutiTokens.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (met) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (met) tokens.emeraldText else tokens.textSecondary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (met) tokens.emeraldText else tokens.textSecondary
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RegistrationStepProfile(
    fullName: String,
    onFullNameChange: (String) -> Unit,
    homeStop: String,
    onSelectHomeStop: (String) -> Unit,
    workStop: String,
    onSelectWorkStop: (String) -> Unit,
    alertsEnabled: Boolean,
    onToggleAlerts: (Boolean) -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()

    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)) {
        Text(
            text = "Rider Name & Daily Stops",
            style = MaterialTheme.typography.titleMedium,
            color = tokens.textPrimary
        )

        TextField(
            value = fullName,
            onValueChange = onFullNameChange,
            label = { Text("Full Name (printed on Smart Pass)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = tokens.primary
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            shape = RoundedCornerShape(MalutiRadii.md),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = tokens.surfaceMuted,
                unfocusedContainerColor = tokens.surfaceMuted,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = tokens.textPrimary,
                unfocusedTextColor = tokens.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_name_input")
        )

        Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)) {
            Text(
                text = "Home Stop",
                style = MaterialTheme.typography.titleSmall,
                color = tokens.textPrimary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TransitScheduleCatalog.allStops.forEach { stop ->
                    val selected = homeStop == stop
                    FilterChip(
                        selected = selected,
                        onClick = {
                            haptics.tap()
                            onSelectHomeStop(stop)
                        },
                        label = { Text(stop) },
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
                            labelColor = tokens.textPrimary,
                            selectedContainerColor = tokens.emeraldContainer,
                            selectedLabelColor = tokens.emeraldText,
                            selectedLeadingIconColor = tokens.emeraldText
                        ),
                        shape = RoundedCornerShape(MalutiRadii.sm),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)) {
            Text(
                text = "Work / Campus Stop",
                style = MaterialTheme.typography.titleSmall,
                color = tokens.textPrimary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TransitScheduleCatalog.allStops.forEach { stop ->
                    val selected = workStop == stop
                    FilterChip(
                        selected = selected,
                        onClick = {
                            haptics.tap()
                            onSelectWorkStop(stop)
                        },
                        label = { Text(stop) },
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
                            labelColor = tokens.textPrimary,
                            selectedContainerColor = tokens.goldContainer,
                            selectedLabelColor = tokens.goldText,
                            selectedLeadingIconColor = tokens.goldText
                        ),
                        shape = RoundedCornerShape(MalutiRadii.sm),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(MalutiRadii.md))
                .background(tokens.surfaceMuted)
                .padding(horizontal = MalutiSpacing.md, vertical = MalutiSpacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = tokens.goldText,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Upcoming Bus Alerts",
                        style = MaterialTheme.typography.titleSmall,
                        color = tokens.textPrimary
                    )
                    Text(
                        text = "Notify before buses reach your stop",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.textSecondary
                    )
                }
            }
            Switch(
                checked = alertsEnabled,
                onCheckedChange = {
                    haptics.tap()
                    onToggleAlerts(it)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = tokens.emeraldAccent,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = tokens.hairlineTrack,
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
private fun RegistrationStepReview(
    holderName: String,
    email: String,
    homeStop: String,
    workStop: String,
    alertsEnabled: Boolean,
    detailsConfirmed: Boolean,
    onToggleConfirmed: (Boolean) -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()

    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)) {
        Text(
            text = "Preview Your Smart Pass",
            style = MaterialTheme.typography.titleMedium,
            color = tokens.textPrimary
        )

        // Gradient Smart Pass Preview Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(MalutiRadii.lg))
                .background(Brush.linearGradient(colors = tokens.cardGradientColors))
                .padding(MalutiSpacing.md)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MALUTI SMART PASS",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.cardOnSurfaceMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Rounded.Contactless,
                        contentDescription = null,
                        tint = tokens.cardOnSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = holderName.ifBlank { "Maluti Rider" },
                    style = MaterialTheme.typography.titleLarge,
                    color = tokens.cardOnSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                MalutiRibbonAccent(modifier = Modifier.fillMaxWidth(0.35f), height = 3.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$homeStop ↔ $workStop",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.cardOnSurfaceMuted,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "5 Starter Trips",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.cardOnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Flat Detail Rows separated by HorizontalDivider
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(MalutiRadii.md))
                .background(tokens.surfaceMuted)
                .padding(horizontal = MalutiSpacing.md, vertical = MalutiSpacing.xs)
        ) {
            ReviewSummaryRow(label = "Email", value = email)
            HorizontalDivider(color = tokens.hairlineTrack.copy(alpha = 0.7f), thickness = 1.dp)
            ReviewSummaryRow(label = "Welcome Bonus", value = "5 trips • R 100.00 • 50 pts")
            HorizontalDivider(color = tokens.hairlineTrack.copy(alpha = 0.7f), thickness = 1.dp)
            ReviewSummaryRow(
                label = "Route Alerts",
                value = if (alertsEnabled) "Enabled ($homeStop)" else "Muted"
            )
        }

        val confirmShape = RoundedCornerShape(MalutiRadii.md)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(confirmShape)
                .clickable {
                    haptics.tap()
                    onToggleConfirmed(!detailsConfirmed)
                }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = detailsConfirmed,
                onCheckedChange = {
                    haptics.tap()
                    onToggleConfirmed(it)
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = tokens.emeraldAccent,
                    checkmarkColor = Color.White,
                    uncheckedColor = tokens.textSecondary
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("register_confirm_checkbox")
            )
            Text(
                text = "Confirm my rider details to activate my Maluti Bus account and NFC pass.",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ReviewSummaryRow(
    label: String,
    value: String
) {
    val tokens = LocalMalutiTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = tokens.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = tokens.textPrimary,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
