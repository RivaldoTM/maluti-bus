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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.MalutiBusTransitLottie
import com.example.ui.components.MalutiLottieAnimation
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

@Composable
fun MalutiSplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()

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
        launch { logoAlpha.animateTo(1f, tween(320)) }
        launch { logoScale.animateTo(1f, spring(Spring.DampingRatioLowBouncy)) }
        launch { logoRotationY.animateTo(0f, spring(Spring.DampingRatioMediumBouncy)) }
        launch { topChipAlpha.animateTo(1f, tween(380)) }
        launch { topChipOffsetY.animateTo(0f, tween(420)) }

        launch {
            delay(160)
            launch { titleAlpha.animateTo(1f, tween(360)) }
            launch { titleScale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy)) }
            launch { ribbonScaleX.animateTo(1f, tween(650)) }
        }

        launch {
            delay(280)
            launch { subtitleAlpha.animateTo(1f, tween(380)) }
            launch { subtitleOffsetY.animateTo(0f, tween(400)) }
            launch { bottomAlpha.animateTo(1f, tween(400)) }
            launch { bottomOffsetY.animateTo(0f, tween(440)) }
            launch { journeyProgress.animateTo(1f, tween(1750)) }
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
            .semantics { contentDescription = "Maluti Bus Service loading animation" }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                if (!finished) {
                    finished = true
                    haptics.tap()
                    onSplashFinished()
                }
            }
    ) {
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

            val orb1Y = h * 0.20f + sin(wavePhase) * 11.dp.toPx()
            drawCircle(color = tokens.goldAccent.copy(alpha = 0.15f), radius = 12.dp.toPx(), center = Offset(w * 0.16f, orb1Y))
        }

        Column(
            modifier = Modifier.fillMaxSize().widthIn(max = 460.dp).align(Alignment.Center).padding(MalutiSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = tokens.surfaceElevated.copy(alpha = 0.88f),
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
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(tokens.emeraldAccent))
                    Text(text = "SMART NFC TRANSIT", style = MaterialTheme.typography.labelMedium, color = tokens.primary, fontWeight = FontWeight.Bold)
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MalutiSpacing.md)
            ) {
                Box(modifier = Modifier.size(228.dp), contentAlignment = Alignment.Center) {
                    MalutiLottieAnimation(
                        resName = "lottie_splash_journey",
                        iterations = -1,
                        modifier = Modifier.fillMaxSize()
                    )

                    Surface(
                        shape = RoundedCornerShape(MalutiRadii.hero),
                        color = tokens.surfaceElevated,
                        modifier = Modifier
                            .size(116.dp)
                            .graphicsLayer {
                                alpha = logoAlpha.value
                                scaleX = logoScale.value
                                scaleY = logoScale.value
                                rotationY = logoRotationY.value
                                translationY = emblemFloat
                            }
                    ) {
                        // Logo would be here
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
                    Text(text = "Maluti Bus", style = MaterialTheme.typography.displaySmall, color = tokens.primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
                    MalutiRibbonAccent(modifier = Modifier.width(156.dp).graphicsLayer { scaleX = ribbonScaleX.value }, height = 6.dp)
                }
            }

            Surface(
                shape = RoundedCornerShape(MalutiRadii.xl),
                color = tokens.surfaceMuted,
                modifier = Modifier.fillMaxWidth().graphicsLayer {
                    alpha = bottomAlpha.value
                    translationY = bottomOffsetY.value
                }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = MalutiSpacing.md, vertical = MalutiSpacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MalutiBusTransitLottie(modifier = Modifier.fillMaxWidth(), height = 44.dp)
                    Canvas(modifier = Modifier.fillMaxWidth().height(6.dp)) {
                        drawRoundRect(color = tokens.hairlineTrack, cornerRadius = CornerRadius(size.height / 2f, size.height / 2f))
                        val fillW = (size.width * journeyProgress.value).coerceAtLeast(size.height)
                        drawRoundRect(brush = Brush.horizontalGradient(colors = listOf(tokens.primary, tokens.ceruleanAccent, tokens.emeraldAccent, tokens.goldAccent)), size = Size(fillW, size.height), cornerRadius = CornerRadius(size.height / 2f, size.height / 2f))
                    }
                    Text(text = "Preparing your 3D Smart Pass & live stops...", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                }
            }
        }
    }
}
