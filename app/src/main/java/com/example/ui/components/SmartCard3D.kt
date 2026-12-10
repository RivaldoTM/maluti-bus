package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.UserSmartCard
import com.example.security.SensitiveMasking
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiMotion
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import kotlin.math.abs

@Composable
fun SmartCard3D(
    card: UserSmartCard,
    currentStopName: String,
    isBalanceVisible: Boolean,
    isCardFrozen: Boolean,
    onToggleBalanceVisibility: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()

    var targetRotationY by remember { mutableFloatStateOf(0f) }
    var dragDelta by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val ambientTransition = rememberInfiniteTransition(label = "card_ambient")
    // Subtle continuous 3D gyroscopic breathing tilt when idle
    val ambientTiltY by ambientTransition.animateFloat(
        initialValue = -2.6f,
        targetValue = 2.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "card_ambient_tilt_y"
    )
    val ambientTiltX by ambientTransition.animateFloat(
        initialValue = 1.6f,
        targetValue = -1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "card_ambient_tilt_x"
    )
    val ambientSweep by ambientTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "card_sheen_sweep"
    )
    val nfcWaveAlpha by ambientTransition.animateFloat(
        initialValue = 0.52f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "card_nfc_alpha"
    )

    val animatedRotationY by animateFloatAsState(
        targetValue = targetRotationY + dragDelta + if (isDragging) 0f else ambientTiltY,
        animationSpec = if (isDragging) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = 0.60f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "smart_card_flip_y"
    )

    val subtleTiltX by animateFloatAsState(
        targetValue = if (isDragging) -5.5f else ambientTiltX,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "smart_card_tilt_x"
    )

    val scaleFeedback by animateFloatAsState(
        targetValue = if (isDragging) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "smart_card_scale"
    )

    val normalizedAngle = ((animatedRotationY % 360f) + 360f) % 360f
    val showFront = normalizedAngle < 90f || normalizedAngle > 270f

    val cardAccessibilityLabel = buildString {
        append("Maluti 3D Smart Transit Pass for ${card.holderName}. ")
        append("${card.tripsLeft} trips left. ")
        if (isBalanceVisible) {
            append("Value ${SensitiveMasking.maskZarBalance(card.balanceAmount, true)}. ")
        } else {
            append("Balance hidden for privacy. ")
        }
        if (isCardFrozen) append("Card is locked. ")
        append("Tap or swipe horizontally to flip card.")
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .testTag("smart_card_3d")
                .semantics {
                    contentDescription = cardAccessibilityLabel
                    stateDescription = if (showFront) "Showing card front" else "Showing card back"
                }
                .pointerInput(showFront) {
                    detectTapGestures(
                        onTap = {
                            haptics.cardFlip()
                            targetRotationY = if (showFront) {
                                targetRotationY + 180f
                            } else {
                                targetRotationY - 180f
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            dragDelta = 0f
                        },
                        onDragEnd = {
                            isDragging = false
                            if (abs(dragDelta) > 32f) {
                                haptics.cardFlip()
                                targetRotationY += if (dragDelta > 0f) 180f else -180f
                            }
                            dragDelta = 0f
                        },
                        onDragCancel = {
                            isDragging = false
                            dragDelta = 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragDelta = (dragDelta + dragAmount * 0.5f).coerceIn(-165f, 165f)
                        }
                    )
                }
                .graphicsLayer {
                    rotationY = animatedRotationY
                    rotationX = subtleTiltX
                    scaleX = scaleFeedback
                    scaleY = scaleFeedback
                    cameraDistance = 15f * density
                }
        ) {
            if (showFront) {
                TransitPassFront(
                    card = card,
                    currentStopName = currentStopName,
                    isBalanceVisible = isBalanceVisible,
                    isCardFrozen = isCardFrozen,
                    onToggleBalanceVisibility = {
                        haptics.tap()
                        onToggleBalanceVisibility()
                    },
                    shimmerProgress = (normalizedAngle / 360f + ambientSweep) % 1.4f,
                    nfcWaveAlpha = nfcWaveAlpha
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                ) {
                    TransitPassBack(
                        card = card,
                        isBalanceVisible = isBalanceVisible,
                        isCardFrozen = isCardFrozen,
                        shimmerProgress = (normalizedAngle / 360f + ambientSweep) % 1.4f
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
        ) {
            KineticPulseBox(minScale = 0.92f, maxScale = 1.12f, durationMs = 1100) {
                Icon(
                    imageVector = Icons.Rounded.FlipCameraAndroid,
                    contentDescription = null,
                    tint = tokens.ceruleanText,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = stringResource(R.string.card_flip_hint),
                style = MaterialTheme.typography.labelMedium,
                color = tokens.textSecondary
            )
        }
    }
}

@Composable
private fun TransitPassFront(
    card: UserSmartCard,
    currentStopName: String,
    isBalanceVisible: Boolean,
    isCardFrozen: Boolean,
    onToggleBalanceVisibility: () -> Unit,
    shimmerProgress: Float,
    nfcWaveAlpha: Float
) {
    val tokens = LocalMalutiTokens.current
    val passGradient = Brush.linearGradient(
        colors = tokens.cardGradientColors,
        start = Offset(0f, 0f),
        end = Offset(980f, 680f)
    )

    Surface(
        shape = RoundedCornerShape(MalutiRadii.card),
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(passGradient)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val peakOuter = Path().apply {
                    moveTo(w * 0.50f, h)
                    lineTo(w * 0.82f, h * 0.08f)
                    lineTo(w * 1.12f, h)
                    close()
                }
                drawPath(peakOuter, Color.White.copy(alpha = 0.07f))

                val peakLine = Path().apply {
                    moveTo(w * 0.58f, h)
                    lineTo(w * 0.82f, h * 0.22f)
                    lineTo(w * 1.04f, h)
                }
                drawPath(
                    path = peakLine,
                    color = tokens.goldAccent.copy(alpha = 0.28f),
                    style = Stroke(width = 1.5.dp.toPx())
                )

                drawArc(
                    color = Color.White.copy(alpha = 0.09f),
                    startAngle = 195f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(-w * 0.15f, h * 0.35f),
                    size = Size(w * 1.3f, h * 1.1f),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Dynamic holographic sheen sweep
                val sheenCenter = w * shimmerProgress
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        start = Offset(sheenCenter - w * 0.26f, 0f),
                        end = Offset(sheenCenter + w * 0.26f, h)
                    ),
                    size = size
                )

                val barH = 6.dp.toPx()
                drawRect(
                    color = tokens.goldAccent.copy(alpha = 0.92f),
                    topLeft = Offset(0f, h - barH),
                    size = Size(w * 0.34f, barH)
                )
                drawRect(
                    color = tokens.emeraldAccent.copy(alpha = 0.94f),
                    topLeft = Offset(w * 0.34f, h - barH),
                    size = Size(w * 0.33f, barH)
                )
                drawRect(
                    color = tokens.ceruleanAccent.copy(alpha = 0.94f),
                    topLeft = Offset(w * 0.67f, h - barH),
                    size = Size(w * 0.33f, barH)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = MalutiSpacing.lg, vertical = MalutiSpacing.md),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header: Maluti Emblem + NFC / Locked Status + 48dp Privacy Eye Toggle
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
                        KineticPulseBox(minScale = 0.97f, maxScale = 1.04f, durationMs = 1800) {
                            Surface(
                                shape = RoundedCornerShape(MalutiRadii.xs),
                                color = Color.White,
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.maluti_logo),
                                    contentDescription = "Maluti Bus Service",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(MalutiSpacing.xxs)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "MALUTI TRANSIT PASS",
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.cardOnSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Place,
                                    contentDescription = null,
                                    tint = tokens.emeraldAccent,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = currentStopName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.cardOnSurfaceMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isCardFrozen) {
                                tokens.alertRed.copy(alpha = 0.85f)
                            } else {
                                Color.White.copy(alpha = 0.16f + 0.08f * nfcWaveAlpha)
                            },
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCardFrozen) Icons.Rounded.Lock else Icons.Rounded.Contactless,
                                    contentDescription = if (isCardFrozen) "Card locked" else "NFC active",
                                    tint = Color.White.copy(alpha = if (isCardFrozen) 1f else nfcWaveAlpha),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isCardFrozen) "LOCKED" else "NFC",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleBalanceVisibility,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .testTag("card_mask_toggle_button")
                                .semantics {
                                    contentDescription = if (isBalanceVisible) {
                                        "Hide card balance and number"
                                    } else {
                                        "Reveal card balance and number"
                                    }
                                    stateDescription = if (isBalanceVisible) "Visible" else "Masked"
                                }
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isBalanceVisible) {
                                            Icons.Rounded.VisibilityOff
                                        } else {
                                            Icons.Rounded.Visibility
                                        },
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Center Hero: Trips Left + Animated Masked/Revealed ZAR Value
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)) {
                        Text(
                            text = "TRIP BALANCE",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.cardOnSurfaceMuted
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KineticPulseBox(minScale = 0.96f, maxScale = 1.07f, durationMs = 1350) {
                                Surface(
                                    shape = RoundedCornerShape(MalutiRadii.sm),
                                    color = if (isCardFrozen) {
                                        tokens.alertRed
                                    } else if (card.tripsLeft > 0) {
                                        tokens.emeraldAccent
                                    } else {
                                        tokens.goldAccent
                                    },
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp
                                ) {
                                    Box(
                                        modifier = Modifier.padding(10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isCardFrozen) {
                                                Icons.Rounded.Lock
                                            } else {
                                                Icons.Rounded.ConfirmationNumber
                                            },
                                            contentDescription = "Trips",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                            AnimatedContent(
                                targetState = card.tripsLeft,
                                transitionSpec = {
                                    (fadeIn(tween(MalutiMotion.standardMs)) + slideInVertically { -it / 2 }) togetherWith
                                        (fadeOut(tween(MalutiMotion.snappyMs)) + slideOutVertically { it / 2 })
                                },
                                label = "trips_left_counter"
                            ) { count ->
                                Text(
                                    text = "$count ${if (count == 1L) "trip" else "trips"} left",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = tokens.cardOnSurface,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(MalutiRadii.md),
                        color = Color.White.copy(alpha = 0.14f),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "VALUE",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.cardOnSurfaceMuted
                            )
                            AnimatedContent(
                                targetState = SensitiveMasking.maskZarBalance(
                                    card.balanceAmount,
                                    isBalanceVisible
                                ),
                                transitionSpec = {
                                    (fadeIn(tween(200)) + slideInVertically { it / 2 }) togetherWith
                                        (fadeOut(tween(150)) + slideOutVertically { -it / 2 })
                                },
                                label = "card_balance_roller"
                            ) { valueText ->
                                Text(
                                    text = valueText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = tokens.cardOnSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Bottom Footer: Masked Card ID + Rider Name, EXP, Points
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1.3f)) {
                        AnimatedContent(
                            targetState = SensitiveMasking.maskCardNumber(card.cardNumber, isBalanceVisible),
                            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                            label = "card_number_mask"
                        ) { maskedNum ->
                            Text(
                                text = maskedNum,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.cardOnSurfaceMuted
                            )
                        }
                        Text(
                            text = card.holderName,
                            style = MaterialTheme.typography.titleSmall,
                            color = tokens.cardOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(
                        modifier = Modifier.weight(0.6f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "VALID THRU",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.cardOnSurfaceMuted
                        )
                        Text(
                            text = card.expiryDate,
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.cardOnSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(MalutiRadii.sm),
                        color = Color.White.copy(alpha = 0.16f),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)
                        ) {
                            KineticPulseBox(minScale = 0.9f, maxScale = 1.18f, durationMs = 1100) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Points",
                                    tint = tokens.goldAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "${card.points} pts",
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.cardOnSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransitPassBack(
    card: UserSmartCard,
    isBalanceVisible: Boolean,
    isCardFrozen: Boolean,
    shimmerProgress: Float
) {
    val tokens = LocalMalutiTokens.current
    Surface(
        shape = RoundedCornerShape(MalutiRadii.card),
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors = tokens.cardBackGradientColors))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val sheenCenter = w * shimmerProgress
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        start = Offset(sheenCenter - w * 0.25f, 0f),
                        end = Offset(sheenCenter + w * 0.25f, h)
                    ),
                    size = size
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = MalutiSpacing.lg, vertical = MalutiSpacing.md),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isCardFrozen) "PASS LOCKED • SECURITY HOLD" else "COMMUTER PASS DETAILS",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.cardOnSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (isCardFrozen) {
                            tokens.alertRed.copy(alpha = 0.72f)
                        } else {
                            tokens.emeraldAccent.copy(alpha = 0.30f)
                        },
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Text(
                            text = SensitiveMasking.maskPassSuffix(card.cardNumber, isBalanceVisible),
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.cardOnSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Real ISO/IEC 15417 Code 128B Scannable Transit Pass Barcode
                Code128Barcode(
                    value = card.cardNumber,
                    displayLabel = SensitiveMasking.maskCardNumber(card.cardNumber, isBalanceVisible),
                    isLocked = isCardFrozen
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xs)
                ) {
                    BackRoutePill(
                        icon = Icons.Rounded.Home,
                        label = "HOME",
                        stop = card.homeStop.ifBlank { "Not set" },
                        accent = tokens.emeraldAccent,
                        modifier = Modifier.weight(1f)
                    )
                    BackRoutePill(
                        icon = Icons.Rounded.Work,
                        label = "WORK",
                        stop = card.workStop.ifBlank { "Not set" },
                        accent = tokens.goldAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${card.tripsLeft} trips left • ${card.points} pts",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.cardOnSurface
                    )
                    Text(
                        text = "Valid thru ${card.expiryDate}",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.cardOnSurfaceMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun BackRoutePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    stop: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    Surface(
        shape = RoundedCornerShape(MalutiRadii.sm),
        color = Color.White.copy(alpha = 0.12f),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.30f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.cardOnSurfaceMuted
                )
                Text(
                    text = stop,
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.cardOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
