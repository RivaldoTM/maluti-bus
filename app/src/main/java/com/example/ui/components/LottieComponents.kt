package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing

/**
 * 60fps Lottie NFC sonar vector animation layered with an accessible status core.
 */
@Composable
fun MalutiNfcLottie(
    isNfcEnabled: Boolean,
    isCardLocked: Boolean = false,
    size: Dp = 132.dp,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lottie_nfc_tap))
    val coreColor = when {
        isCardLocked -> tokens.alertRed
        isNfcEnabled -> tokens.emeraldAccent
        else -> tokens.primary
    }
    val statusDescription = when {
        isCardLocked -> "Smart card locked. Unlock card in Account to tap in."
        isNfcEnabled -> "NFC antenna ready. Hold phone near bus reader."
        else -> "NFC is off. Tap the button below to check in."
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = statusDescription },
        contentAlignment = Alignment.Center
    ) {
        if (!isCardLocked) {
            LottieAnimation(
                composition = composition,
                iterations = LottieConstants.IterateForever,
                isPlaying = true,
                modifier = Modifier.fillMaxSize()
            )
        }
        Surface(
            shape = CircleShape,
            color = coreColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.size(size * 0.44f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isCardLocked) Icons.Rounded.Lock else Icons.Rounded.Contactless,
                    contentDescription = null,
                    tint = tokens.onPrimary,
                    modifier = Modifier.size(size * 0.23f)
                )
            }
        }
    }
}

/**
 * Smooth 60fps Lottie bus transit indicator used inside active ride cards.
 */
@Composable
fun MalutiBusTransitLottie(
    modifier: Modifier = Modifier,
    height: Dp = 44.dp
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lottie_bus_transit))
    LottieAnimation(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true,
        modifier = modifier
            .height(height)
            .semantics { contentDescription = "Live bus in transit animation" }
    )
}

/**
 * Borderless milestone celebration dialog featuring 60fps Lottie checkmark
 * paired directly with OS-level [android.view.HapticFeedbackConstants.CONFIRM].
 */
@Composable
fun MalutiMilestoneDialog(
    title: String,
    subtitle: String,
    onDismiss: () -> Unit
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lottie_success_milestone))
    var showCheck by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        haptics.confirm()
        showCheck = true
    }

    val checkScale by animateFloatAsState(
        targetValue = if (showCheck) 1f else 0.35f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "milestone_check_scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(MalutiRadii.card),
            color = tokens.surface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("milestone_celebration_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MalutiSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .semantics { contentDescription = "Success checkmark celebration" },
                    contentAlignment = Alignment.Center
                ) {
                    LottieAnimation(
                        composition = composition,
                        iterations = 1,
                        isPlaying = true,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = CircleShape,
                        color = tokens.emeraldAccent,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .size(66.dp)
                            .graphicsLayer {
                                scaleX = checkScale
                                scaleY = checkScale
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = tokens.textPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() }
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = tokens.textSecondary,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = {
                        haptics.tap()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(MalutiRadii.md),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.primary,
                        contentColor = tokens.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(MalutiSpacing.minTouchTarget)
                        .testTag("milestone_done_button")
                ) {
                    Text(
                        text = "Continue",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
