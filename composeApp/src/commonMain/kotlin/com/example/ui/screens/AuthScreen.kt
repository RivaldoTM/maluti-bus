package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.auth.GoogleSignInButton
import com.example.auth.PendingRegistrationProfile
import com.example.auth.rememberAuthManager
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
import maluti_bus.composeapp.generated.resources.Res
import maluti_bus.composeapp.generated.resources.img_transit_hero
import maluti_bus.composeapp.generated.resources.maluti_logo
import org.jetbrains.compose.resources.painterResource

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
            .malutiCanvasBackground(),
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
                        // RegistrationWizard component would be used here
                        Text("Registration Flow (To be implemented)")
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
    val authManager = rememberAuthManager()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun submitEmailSignIn() {
        focusManager.clearFocus()
        if (email.isBlank() || password.isBlank()) {
            haptics.reject()
            errorMessage = "Please enter both email and password."
            return
        }
        isLoading = true
        errorMessage = null
        scope.launch {
            authManager.signInWithEmail(email, password)
                .onSuccess {
                    haptics.confirm()
                    onAuthSuccess()
                }
                .onFailure {
                    haptics.reject()
                    errorMessage = it.message ?: "Authentication failed."
                    isLoading = false
                }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
    ) {
        AnimatedEntrance(delayMillis = 0) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter
            ) {
                KineticIllustrationBox(
                    floatAmplitudePx = 5f,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 26.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(MalutiRadii.hero),
                        color = tokens.surfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.img_transit_hero),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(152.dp)
                        )
                    }
                }

                KineticPulseBox(minScale = 0.98f, maxScale = 1.03f, durationMs = 1800) {
                    Surface(
                        shape = RoundedCornerShape(MalutiRadii.lg),
                        color = tokens.surfaceMuted,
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
                                modifier = Modifier.size(40.dp)
                            ) {
                                Image(
                                    painter = painterResource(Res.drawable.maluti_logo),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize().padding(4.dp)
                                )
                            }
                            Column {
                                Text(text = "Maluti Bus", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary, fontWeight = FontWeight.Bold)
                                Text(text = "Transit Companion", style = MaterialTheme.typography.labelMedium, color = tokens.emeraldText)
                            }
                        }
                    }
                }
            }
        }

        AuthModeTogglePill(
            isRegisterSelected = false,
            onSelectSignIn = {},
            onSelectRegister = { onOpenRegister() }
        )

        AnimatedEntrance(delayMillis = 70) {
            Surface(
                shape = RoundedCornerShape(MalutiRadii.hero),
                color = tokens.surfaceElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(MalutiSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(MalutiSpacing.sm)
                ) {
                    Text(text = "Ride Smarter Across Lesotho", style = MaterialTheme.typography.headlineSmall, color = tokens.textPrimary)
                    
                    TextField(
                        value = email,
                        onValueChange = { onEmailChange(it); errorMessage = null },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Rounded.Email, null, tint = tokens.primary) },
                        singleLine = true,
                        shape = RoundedCornerShape(MalutiRadii.md),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = tokens.surfaceMuted,
                            unfocusedContainerColor = tokens.surfaceMuted,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    TextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = tokens.primary) },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null)
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(MalutiRadii.md),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = tokens.surfaceMuted,
                            unfocusedContainerColor = tokens.surfaceMuted,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorMessage?.let { msg ->
                        Text(text = msg, color = tokens.alertRedText, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = { submitEmailSignIn() },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(MalutiRadii.lg),
                        colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.onPrimary),
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = tokens.onPrimary)
                        } else {
                            Text("Sign in with Email", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    GoogleSignInButton(
                        containerColor = tokens.primaryContainer,
                        contentColor = tokens.onPrimaryContainer,
                        onAuthSuccess = onAuthSuccess,
                        onAuthError = { errorMessage = it }
                    )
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
    Surface(
        shape = RoundedCornerShape(MalutiRadii.lg),
        color = tokens.surfaceMuted,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            val signInBg = if (!isRegisterSelected) tokens.surfaceElevated else Color.Transparent
            val regBg = if (isRegisterSelected) tokens.surfaceElevated else Color.Transparent
            
            Box(modifier = Modifier.weight(1f).height(40.dp).clip(CircleShape).background(signInBg).clickable { onSelectSignIn() }, contentAlignment = Alignment.Center) {
                Text("Sign In", fontWeight = FontWeight.Bold, color = if (!isRegisterSelected) tokens.primary else tokens.textSecondary)
            }
            Box(modifier = Modifier.weight(1f).height(40.dp).clip(CircleShape).background(regBg).clickable { onSelectRegister() }, contentAlignment = Alignment.Center) {
                Text("Register", fontWeight = FontWeight.Bold, color = if (isRegisterSelected) tokens.primary else tokens.textSecondary)
            }
        }
    }
}

@Composable
private fun ForgotPasswordDestinationView(
    initialEmail: String,
    onEmailSynced: (String) -> Unit,
    onBackToSignIn: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val authManager = rememberAuthManager()
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf(initialEmail) }
    var resetSent by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)) {
        IconButton(onClick = onBackToSignIn) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = tokens.textPrimary)
        }
        
        Surface(shape = RoundedCornerShape(MalutiRadii.hero), color = tokens.surfaceElevated, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(MalutiSpacing.lg), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)) {
                Icon(if (resetSent) Icons.Rounded.MarkEmailRead else Icons.Rounded.LockReset, null, tint = tokens.primary, modifier = Modifier.size(64.dp))
                
                if (resetSent) {
                    Text("Check your email for reset instructions.", textAlign = TextAlign.Center)
                    Button(onClick = onBackToSignIn, modifier = Modifier.fillMaxWidth()) { Text("Back to Sign In") }
                } else {
                    TextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        scope.launch {
                            authManager.sendPasswordReset(email).onSuccess { resetSent = true }
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Send Reset Link") }
                }
            }
        }
    }
}
