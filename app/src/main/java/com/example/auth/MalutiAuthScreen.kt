package com.example.auth

import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.KineticIllustrationBox
import com.example.ui.components.KineticPulseBox
import com.example.ui.components.MalutiRibbonAccent
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import com.example.ui.theme.malutiCanvasBackground
import kotlinx.coroutines.launch

private enum class AuthDestination {
    SIGN_IN,
    FORGOT_PASSWORD,
    REGISTER
}

@Composable
fun AuthScreen(
    onPrepareRegistrationProfile: (PendingRegistrationProfile) -> Unit,
    onClearPendingProfile: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    var destination by rememberSaveable { mutableStateOf(AuthDestination.SIGN_IN) }
    var sharedEmail by rememberSaveable { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .malutiCanvasBackground()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 480.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MalutiSpacing.lg, vertical = MalutiSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
        ) {
            AnimatedContent(
                targetState = destination,
                transitionSpec = {
                    (slideInVertically(tween(240)) { it / 16 } + fadeIn(tween(240))) togetherWith
                        fadeOut(tween(180))
                },
                label = "auth_destination_transition"
            ) { dest ->
                when (dest) {
                    AuthDestination.SIGN_IN -> {
                        SignInDestinationView(
                            email = sharedEmail,
                            onEmailChange = { sharedEmail = it },
                            onAuthSuccess = onAuthSuccess,
                            onOpenForgotPassword = {
                                destination = AuthDestination.FORGOT_PASSWORD
                            },
                            onOpenRegister = {
                                destination = AuthDestination.REGISTER
                            }
                        )
                    }

                    AuthDestination.FORGOT_PASSWORD -> {
                        ForgotPasswordDestinationView(
                            initialEmail = sharedEmail,
                            onEmailSynced = { sharedEmail = it },
                            onBackToSignIn = {
                                destination = AuthDestination.SIGN_IN
                            }
                        )
                    }

                    AuthDestination.REGISTER -> {
                        RegistrationWizardView(
                            initialEmail = sharedEmail,
                            onPrepareRegistrationProfile = onPrepareRegistrationProfile,
                            onClearPendingProfile = onClearPendingProfile,
                            onAuthSuccess = onAuthSuccess,
                            onSwitchToSignIn = { typedEmail ->
                                sharedEmail = typedEmail
                                destination = AuthDestination.SIGN_IN
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SignInDestinationView(
    email: String,
    onEmailChange: (String) -> Unit,
    onAuthSuccess: () -> Unit,
    onOpenForgotPassword: () -> Unit,
    onOpenRegister: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isEmailLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun submitEmailSignIn() {
        focusManager.clearFocus()
        val trimmed = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            haptics.reject()
            errorMessage = "Enter a valid email address."
            return
        }
        if (password.isEmpty()) {
            haptics.reject()
            errorMessage = "Enter your password to sign in."
            return
        }
        haptics.tap()
        errorMessage = null
        isEmailLoading = true
        scope.launch {
            val result = signInWithEmail(trimmed, password)
            isEmailLoading = false
            result.onSuccess {
                haptics.confirm()
                onAuthSuccess()
            }.onFailure { err ->
                haptics.reject()
                errorMessage = err.message ?: "Unable to sign in."
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
    ) {
        // Brand Hero Illustration + Floating Brand Pill
        AnimatedEntrance(delayMillis = 0) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter
            ) {
                KineticIllustrationBox(
                    floatAmplitudePx = 5f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 26.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(MalutiRadii.hero),
                        color = tokens.surfaceElevated,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_transit_hero),
                            contentDescription = "Maluti Bus Service transit illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                        )
                    }
                }

                KineticPulseBox(minScale = 0.98f, maxScale = 1.03f, durationMs = 1800) {
                    Surface(
                        shape = RoundedCornerShape(MalutiRadii.lg),
                        color = tokens.surfaceMuted,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier.padding(horizontal = MalutiSpacing.xl)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(MalutiRadii.xs),
                                color = tokens.surfaceElevated,
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.maluti_logo),
                                    contentDescription = "Maluti Bus Service logo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(MalutiSpacing.xxs)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = tokens.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.brand_subtitle),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.emeraldText
                                )
                            }
                        }
                    }
                }
            }
        }

        MalutiRibbonAccent(
            modifier = Modifier.fillMaxWidth(0.42f),
            height = 4.dp
        )

        // Sign In / Register Switcher Pill outside or cleanly top of form
        AuthModeTogglePill(
            isRegisterSelected = false,
            onSelectSignIn = {},
            onSelectRegister = {
                haptics.tap()
                onOpenRegister()
            }
        )

        // Main Sign-In Card (Email/Password OR Google Sign-In)
        AnimatedEntrance(delayMillis = 70) {
            Surface(
                shape = RoundedCornerShape(MalutiRadii.hero),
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
                        text = stringResource(R.string.sign_in_headline),
                        style = MaterialTheme.typography.headlineSmall,
                        color = tokens.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "Sign in with your email and password or continue with Google.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary
                    )

                    TextField(
                        value = email,
                        onValueChange = {
                            onEmailChange(it)
                            errorMessage = null
                        },
                        label = { Text("Email Address") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                tint = tokens.primary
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
                            .testTag("login_email_input")
                    )

                    TextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMessage = null
                        },
                        label = { Text("Password") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = tokens.primary
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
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
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitEmailSignIn() }),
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
                            .testTag("login_password_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                haptics.tap()
                                onOpenForgotPassword()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("forgot_password_button")
                        ) {
                            Text(
                                text = stringResource(R.string.forgot_password_link),
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    errorMessage?.let { msg ->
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
                    }

                    Button(
                        onClick = { submitEmailSignIn() },
                        enabled = !isEmailLoading,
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
                            .testTag("email_sign_in_button")
                    ) {
                        if (isEmailLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = tokens.onPrimary,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.sign_in_with_email),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(
                            color = tokens.hairlineTrack,
                            thickness = 1.dp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "or",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.textSecondary
                        )
                        HorizontalDivider(
                            color = tokens.hairlineTrack,
                            thickness = 1.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    GoogleSignInButton(
                        containerColor = if (tokens.isCharcoalCyan) tokens.surfaceMuted else tokens.primaryContainer,
                        contentColor = if (tokens.isCharcoalCyan) tokens.textPrimary else tokens.onPrimaryContainer,
                        onAuthSuccess = {
                            errorMessage = null
                            onAuthSuccess()
                        },
                        onAuthError = { msg -> errorMessage = msg }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "New to Maluti Bus?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                        TextButton(
                            onClick = {
                                haptics.tap()
                                onOpenRegister()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_register_link")
                        ) {
                            Text(
                                text = "Register Account",
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthModeTogglePill(
    isRegisterSelected: Boolean,
    onSelectSignIn: () -> Unit,
    onSelectRegister: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val pillShape = RoundedCornerShape(MalutiRadii.lg)

    Surface(
        shape = pillShape,
        color = tokens.surfaceMuted,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AuthToggleSegment(
                label = stringResource(R.string.tab_sign_in),
                selected = !isRegisterSelected,
                onClick = onSelectSignIn,
                modifier = Modifier
                    .weight(1f)
                    .testTag("auth_mode_sign_in")
            )
            AuthToggleSegment(
                label = stringResource(R.string.tab_register),
                selected = isRegisterSelected,
                onClick = onSelectRegister,
                modifier = Modifier
                    .weight(1f)
                    .testTag("auth_mode_register")
            )
        }
    }
}

@Composable
private fun AuthToggleSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val bg by animateColorAsState(
        targetValue = if (selected) tokens.surfaceElevated else Color.Transparent,
        animationSpec = tween(180),
        label = "auth_toggle_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) tokens.primary else tokens.textSecondary,
        animationSpec = tween(180),
        label = "auth_toggle_text"
    )
    val segmentShape = RoundedCornerShape(MalutiRadii.md)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(44.dp)
            .clip(segmentShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = textColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun ForgotPasswordDestinationView(
    initialEmail: String,
    onEmailSynced: (String) -> Unit,
    onBackToSignIn: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var isLoading by remember { mutableStateOf(false) }
    var resetSentTo by rememberSaveable { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = !isLoading) {
        onEmailSynced(email)
        onBackToSignIn()
    }

    fun submitReset() {
        focusManager.clearFocus()
        val trimmed = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            haptics.reject()
            errorMessage = "Please enter a valid email address."
            return
        }
        haptics.tap()
        errorMessage = null
        isLoading = true
        scope.launch {
            val res = sendPasswordReset(trimmed)
            isLoading = false
            res.onSuccess {
                haptics.confirm()
                onEmailSynced(trimmed)
                resetSentTo = trimmed
            }.onFailure { err ->
                haptics.reject()
                errorMessage = err.message ?: "Unable to send password reset email."
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                        if (!isLoading) {
                            haptics.tap()
                            onEmailSynced(email)
                            onBackToSignIn()
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("forgot_password_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Sign In",
                        tint = tokens.textPrimary
                    )
                }
            }
            Column {
                Text(
                    text = stringResource(R.string.forgot_password_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = tokens.textPrimary,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "Recover access to your Maluti Smart Pass",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textSecondary
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(MalutiRadii.hero),
            color = tokens.surfaceElevated,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(MalutiSpacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
            ) {
                KineticPulseBox(minScale = 0.96f, maxScale = 1.04f, durationMs = 1700) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                if (resetSentTo != null) tokens.emeraldContainer else tokens.primaryContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (resetSentTo != null) Icons.Rounded.MarkEmailRead else Icons.Rounded.LockReset,
                            contentDescription = null,
                            tint = if (resetSentTo != null) tokens.emeraldText else tokens.onPrimaryContainer,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                val sentEmail = resetSentTo
                if (sentEmail != null) {
                    Text(
                        text = "Check Your Inbox",
                        style = MaterialTheme.typography.titleLarge,
                        color = tokens.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "We sent a password reset link to $sentEmail. Follow the link in your email to set a new password, then return here to sign in.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = {
                            haptics.tap()
                            onBackToSignIn()
                        },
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
                            .testTag("reset_back_to_sign_in_button")
                    ) {
                        Text(
                            text = "Back to Sign In",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    TextButton(
                        onClick = { submitReset() },
                        enabled = !isLoading,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = "Resend Reset Link",
                            color = tokens.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Text(
                        text = "Forgot Your Password?",
                        style = MaterialTheme.typography.titleLarge,
                        color = tokens.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Enter the email address registered with your Maluti Bus account and we'll email you a secure reset link.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary,
                        textAlign = TextAlign.Center
                    )

                    TextField(
                        value = email,
                        onValueChange = {
                            email = it
                            errorMessage = null
                        },
                        label = { Text("Account Email") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                tint = tokens.primary
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitReset() }),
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
                            .testTag("forgot_password_email_input")
                    )

                    errorMessage?.let { msg ->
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
                    }

                    Button(
                        onClick = { submitReset() },
                        enabled = !isLoading,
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
                            .testTag("send_reset_link_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = tokens.onPrimary,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.send_reset_link),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
