package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import com.example.ui.components.MalutiBusTransitLottie
import com.example.ui.components.MalutiRibbonAccent
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import com.example.ui.theme.malutiCanvasBackground
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Silky-smooth 60fps Lottie + Spring + Canvas animated splash screen for Maluti Bus.
 * Uses fixed layout slots animated strictly on GPU transforms/alpha so elements never jump.
 */
@Composable
fun MalutiSplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()

    val splashComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_splash_journey)
    )

    // Fixed-slot GPU animation drivers (no layout reflow / no jumping)
    val topChipAlpha = remember { Animatable(0f) }
    val topChipOffsetY = remember { Animatable(-24f) }

    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.55f) }
    val logoRotationY = remember { Animatable(-28f) }

    val titleAlpha = remember { Animatable(0f) }
    val titleScale = remember { Animatable(0.88f) }
    val ribbonScaleX = remember { Animatable(0.05f) }

    val subtitleAlpha = remember { Animatable(0f) }
    val subtitleOffsetY = remember { Animatable(18f) }

    val bottomAlpha = remember { Animatable(0f) }
    val bottomOffsetY = remember { Animatable(32f) }
    val journeyProgress = remember { Animatable(0f) }

    var finished by remember { mutableStateOf(false) }

    val ambient = rememberInfiniteTransition(label = "splash_ambient")
    val wavePhase by ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_wave_phase"
    )
    val orbitSpin by ambient.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_orbit_spin"
    )
    val emblemFloat by ambient.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_emblem_float"
    )
    val badgePulse by ambient.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_badge_pulse"
    )

    LaunchedEffect(Unit) {
        haptics.tap()

        // 0ms: Medallion pops in with smooth 3D spring + top badge glides in
        launch {
            logoAlpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            logoRotationY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            topChipAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        }
        launch {
            topChipOffsetY.animateTo(0f, tween(420, easing = FastOutSlowInEasing))
        }

        // 160ms: Title + Ribbon sweep smoothly on GPU scaleX (zero layout reflow)
        launch {
            delay(160)
            launch { titleAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing)) }
            launch {
                titleScale.animateTo(
                    1f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                ribbonScaleX.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
            }
        }

        // 280ms: Subtitle + bottom Lottie coach card glide smoothly upward
        launch {
            delay(280)
            launch { subtitleAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
            launch { subtitleOffsetY.animateTo(0f, tween(400, easing = FastOutSlowInEasing)) }
            launch { bottomAlpha.animateTo(1f, tween(400, easing = FastOutSlowInEasing)) }
            launch { bottomOffsetY.animateTo(0f, tween(440, easing = FastOutSlowInEasing)) }
            launch {
                journeyProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(1750, easing = FastOutSlowInEasing)
                )
            }
        }

        delay(2200)
        if (!finished) {
            finished = true
            haptics.confirm()
            onSplashFinished()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .malutiCanvasBackground()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("maluti_splash_screen")
            .semantics {
                contentDescription = "Maluti Bus Service loading animation"
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!finished) {
                    finished = true
                    haptics.tap()
                    onSplashFinished()
                }
            }
    ) {
        // Animated Mokorotlo horizon waves & floating brand orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val wavePath = Path().apply {
                moveTo(0f, h * 0.77f)
                var x = 0f
                while (x <= w) {
                    val y = h * 0.77f + sin((x / w) * 2.4f * PI.toFloat() + wavePhase) * 14.dp.toPx()
                    lineTo(x, y)
                    x += 16f
                }
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wavePath, tokens.primary.copy(alpha = 0.045f))

            val wavePath2 = Path().apply {
                moveTo(0f, h * 0.84f)
                var x = 0f
                while (x <= w) {
                    val y = h * 0.84f + sin((x / w) * 3.0f * PI.toFloat() - wavePhase) * 10.dp.toPx()
                    lineTo(x, y)
                    x += 16f
                }
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wavePath2, tokens.emeraldAccent.copy(alpha = 0.055f))

            val peak = Path().apply {
                moveTo(w * 0.14f, h * 0.56f)
                lineTo(w * 0.50f, h * 0.18f)
                lineTo(w * 0.86f, h * 0.56f)
            }
            drawPath(
                path = peak,
                color = tokens.ceruleanAccent.copy(alpha = 0.08f),
                style = Stroke(width = 2.dp.toPx())
            )

            val orb1Y = h * 0.20f + sin(wavePhase) * 11.dp.toPx()
            val orb2Y = h * 0.28f - sin(wavePhase * 1.15f) * 13.dp.toPx()
            val orb3Y = h * 0.65f + sin(wavePhase * 0.85f) * 9.dp.toPx()
            drawCircle(
                color = tokens.goldAccent.copy(alpha = 0.15f),
                radius = 12.dp.toPx(),
                center = Offset(w * 0.16f, orb1Y)
            )
            drawCircle(
                color = tokens.emeraldAccent.copy(alpha = 0.14f),
                radius = 16.dp.toPx(),
                center = Offset(w * 0.85f, orb2Y)
            )
            drawCircle(
                color = tokens.ceruleanAccent.copy(alpha = 0.13f),
                radius = 10.dp.toPx(),
                center = Offset(w * 0.82f, orb3Y)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .align(Alignment.Center)
                .padding(horizontal = MalutiSpacing.xl, vertical = MalutiSpacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Fixed-slot Top Live Brand Chip
            Surface(
                shape = CircleShape,
                color = tokens.surfaceElevated.copy(alpha = 0.88f),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier.graphicsLayer {
                    alpha = topChipAlpha.value
                    translationY = topChipOffsetY.value
                    scaleX = badgePulse
                    scaleY = badgePulse
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(tokens.emeraldAccent)
                    )
                    Text(
                        text = "SMART NFC TRANSIT",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Fixed-slot Centerpiece: Instant Canvas Orbital Halo + 60fps Lottie Rings + 3D Spring Medallion
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
            ) {
                Box(
                    modifier = Modifier.size(228.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Immediate frame-0 Canvas halo so there is zero blank flash before Lottie parses
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    tokens.surfaceElevated.copy(alpha = 0.85f),
                                    tokens.ceruleanAccent.copy(alpha = 0.10f),
                                    tokens.canvas.copy(alpha = 0f)
                                ),
                                center = center,
                                radius = size.minDimension * 0.50f
                            ),
                            radius = size.minDimension * 0.50f,
                            center = center
                        )
                        rotate(degrees = orbitSpin, pivot = center) {
                            drawArc(
                                color = tokens.ceruleanAccent.copy(alpha = 0.22f),
                                startAngle = 0f,
                                sweepAngle = 110f,
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx()),
                                topLeft = Offset(size.width * 0.12f, size.height * 0.12f),
                                size = Size(size.width * 0.76f, size.height * 0.76f)
                            )
                        }
                    }

                    LottieAnimation(
                        composition = splashComposition,
                        iterations = LottieConstants.IterateForever,
                        isPlaying = true,
                        modifier = Modifier.fillMaxSize()
                    )

                    Surface(
                        shape = RoundedCornerShape(MalutiRadii.hero),
                        color = tokens.surfaceElevated,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .size(116.dp)
                            .graphicsLayer {
                                alpha = logoAlpha.value
                                scaleX = logoScale.value
                                scaleY = logoScale.value
                                rotationY = logoRotationY.value
                                translationY = emblemFloat
                                cameraDistance = 12f * density
                            }
                    ) {
                        Image(
                            painter = painterResource(R.drawable.maluti_logo),
                            contentDescription = "Maluti Bus Service Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(MalutiSpacing.sm)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xs),
                    modifier = Modifier.graphicsLayer {
                        alpha = titleAlpha.value
                        scaleX = titleScale.value
                        scaleY = titleScale.value
                    }
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = tokens.primary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() }
                    )
                    MalutiRibbonAccent(
                        modifier = Modifier
                            .width(156.dp)
                            .graphicsLayer {
                                scaleX = ribbonScaleX.value
                            },
                        height = 6.dp
                    )
                }

                Text(
                    text = "Ride Smarter Across Lesotho",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.emeraldText,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        alpha = subtitleAlpha.value
                        translationY = subtitleOffsetY.value
                    }
                )
            }

            // Fixed-slot Bottom Animated Lottie Coach & Smooth Route Progress Bar
            Surface(
                shape = RoundedCornerShape(MalutiRadii.xl),
                color = tokens.surfaceMuted,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = bottomAlpha.value
                        translationY = bottomOffsetY.value
                    }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = MalutiSpacing.md, vertical = MalutiSpacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MalutiBusTransitLottie(
                        modifier = Modifier.fillMaxWidth(),
                        height = 44.dp
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    ) {
                        drawRoundRect(
                            color = tokens.hairlineTrack,
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                        )
                        val fillW = (size.width * journeyProgress.value).coerceAtLeast(size.height)
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    tokens.primary,
                                    tokens.ceruleanAccent,
                                    tokens.emeraldAccent,
                                    tokens.goldAccent
                                )
                            ),
                            size = Size(fillW, size.height),
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Preparing your 3D Smart Pass & live stops...",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.textSecondary
                    )
                }
            }
        }
    }
}
