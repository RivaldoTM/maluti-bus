package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiMotion
import com.example.ui.theme.MalutiSpacing
import kotlinx.coroutines.delay

/**
 * Staggered spring-bouncy reveal (fade + upward slide + subtle pop scale).
 */
@Composable
fun AnimatedEntrance(
    delayMillis: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(MalutiMotion.standardMs + 40, easing = FastOutSlowInEasing)) +
            slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { it / 5 }
            ) +
            scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        modifier = modifier
    ) {
        content()
    }
}

/**
 * Wraps hero artwork/illustrations with gentle breathing float + diagonal shimmer sweep.
 */
@Composable
fun KineticIllustrationBox(
    modifier: Modifier = Modifier,
    floatAmplitudePx: Float = 5f,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "kinetic_illustration")
    val floatY by transition.animateFloat(
        initialValue = -floatAmplitudePx,
        targetValue = floatAmplitudePx,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "illustration_float_y"
    )
    val sheenX by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "illustration_sheen_x"
    )

    Box(
        modifier = modifier.graphicsLayer {
            translationY = floatY
        }
    ) {
        content()
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val cx = w * sheenX
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    start = Offset(cx - w * 0.22f, 0f),
                    end = Offset(cx + w * 0.22f, h)
                ),
                size = size
            )
        }
    }
}

/**
 * Pulsing live beacon dot for active buses, GPS, and NFC telemetry.
 */
@Composable
fun PulsingLiveDot(
    color: Color,
    size: Dp = 10.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "live_dot")
    val wave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "live_dot_wave"
    )
    Box(
        modifier = modifier.size(size * 2.2f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseR = (size.toPx() / 2f)
            drawCircle(
                color = color.copy(alpha = (1f - wave) * 0.42f),
                radius = baseR * (1f + 1.25f * wave),
                center = c
            )
            drawCircle(
                color = color,
                radius = baseR,
                center = c
            )
        }
    }
}

/**
 * Subtle idle breathing/bobbing animation wrapper for action icons and status chips.
 */
@Composable
fun KineticPulseBox(
    modifier: Modifier = Modifier,
    minScale: Float = 0.95f,
    maxScale: Float = 1.06f,
    durationMs: Int = 1300,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "kinetic_pulse")
    val pulse by transition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    Box(
        modifier = modifier.graphicsLayer {
            scaleX = pulse
            scaleY = pulse
        },
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Four-band Maluti emblem accent bar with animated luminous sweep.
 */
@Composable
fun MalutiRibbonAccent(
    modifier: Modifier = Modifier,
    height: Dp = 5.dp
) {
    val tokens = LocalMalutiTokens.current
    val transition = rememberInfiniteTransition(label = "ribbon_sweep")
    val sheenFrac by transition.animateFloat(
        initialValue = -0.25f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ribbon_sheen_frac"
    )

    Box(
        modifier = modifier
            .height(height)
            .clip(CircleShape)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(MalutiSpacing.xxs)
        ) {
            Box(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxSize()
                    .background(tokens.primary)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .background(tokens.ceruleanAccent)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .background(tokens.emeraldAccent)
            )
            Box(
                modifier = Modifier
                    .weight(0.8f)
                    .fillMaxSize()
                    .background(tokens.goldAccent)
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * sheenFrac
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.55f),
                        Color.Transparent
                    ),
                    startX = cx - size.width * 0.18f,
                    endX = cx + size.width * 0.18f
                ),
                size = size
            )
        }
    }
}

/**
 * Animated live GPS beacon icon for current stop status.
 */
@Composable
fun AnimatedLiveGpsBeacon(
    hasPermission: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val transition = rememberInfiniteTransition(label = "gps_beacon")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gps_pulse"
    )
    val iconScale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gps_icon_scale"
    )
    val accentBg = if (hasPermission) tokens.emeraldAccent else tokens.goldAccent
    val accentIcon = if (hasPermission) tokens.emeraldText else tokens.goldText

    Box(
        modifier = modifier
            .size(46.dp)
            .semantics {
                contentDescription = if (hasPermission) "Live GPS active" else "Location permission needed"
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = (size.minDimension / 2f) * (0.50f + 0.50f * pulse)
            drawCircle(
                color = accentBg.copy(alpha = (1f - pulse) * 0.30f),
                radius = r,
                center = c
            )
        }
        Surface(
            shape = CircleShape,
            color = accentBg.copy(alpha = 0.18f),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier
                .size(38.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    tint = accentIcon,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Custom Canvas animated route progress tracker with stop nodes and gliding bus indicator.
 */
@Composable
fun AnimatedBusProgressTrack(
    stopCount: Int,
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val clampedProgress = progressFraction.coerceIn(0.06f, 0.96f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "bus_track_progress"
    )

    val transition = rememberInfiniteTransition(label = "bus_node_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bus_node_scale"
    )

    val safeStops = stopCount.coerceIn(2, 8)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .semantics {
                contentDescription = "Route progress ${(clampedProgress * 100).toInt()} percent"
            }
    ) {
        val horizontalPad = 14.dp.toPx()
        val trackY = size.height / 2f
        val trackWidth = (size.width - horizontalPad * 2f).coerceAtLeast(1f)
        val trackHeight = 6.dp.toPx()

        drawRoundRect(
            color = tokens.hairlineTrack,
            topLeft = Offset(horizontalPad, trackY - trackHeight / 2f),
            size = Size(trackWidth, trackHeight),
            cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
        )

        val activeW = trackWidth * animatedProgress
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(tokens.primary, tokens.ceruleanAccent, tokens.emeraldAccent),
                startX = horizontalPad,
                endX = horizontalPad + activeW
            ),
            topLeft = Offset(horizontalPad, trackY - trackHeight / 2f),
            size = Size(activeW, trackHeight),
            cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
        )

        for (i in 0 until safeStops) {
            val frac = i.toFloat() / (safeStops - 1).toFloat()
            val x = horizontalPad + trackWidth * frac
            val passed = frac <= animatedProgress
            drawCircle(
                color = if (passed) tokens.emeraldAccent else tokens.surfaceElevated,
                radius = 5.dp.toPx(),
                center = Offset(x, trackY)
            )
            drawCircle(
                color = if (passed) tokens.emeraldAccent else tokens.primary.copy(alpha = 0.35f),
                radius = 5.dp.toPx(),
                center = Offset(x, trackY),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        val busX = horizontalPad + activeW
        drawCircle(
            color = tokens.emeraldAccent.copy(alpha = 0.25f),
            radius = 11.dp.toPx() * pulse,
            center = Offset(busX, trackY)
        )
        drawCircle(
            color = tokens.primary,
            radius = 9.dp.toPx(),
            center = Offset(busX, trackY)
        )
        drawCircle(
            color = tokens.onPrimary,
            radius = 3.5.dp.toPx(),
            center = Offset(busX, trackY)
        )
    }
}

/**
 * Animated dotted commuter route connector used in Home <-> Work route settings.
 */
@Composable
fun AnimatedHomeWorkConnector(
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val transition = rememberInfiniteTransition(label = "commute_connector")
    val shuttleFrac by transition.animateFloat(
        initialValue = 0.10f,
        targetValue = 0.90f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shuttle_x"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = 16.dp.toPx()
            val y = size.height / 2f
            val w = (size.width - pad * 2f).coerceAtLeast(1f)
            drawLine(
                color = tokens.ceruleanAccent.copy(alpha = 0.38f),
                start = Offset(pad, y),
                end = Offset(pad + w, y),
                strokeWidth = 2.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = tokens.emeraldAccent,
                radius = 4.5.dp.toPx(),
                center = Offset(pad, y)
            )
            drawCircle(
                color = tokens.ceruleanAccent,
                radius = 4.5.dp.toPx(),
                center = Offset(pad + w, y)
            )
            val markerX = pad + w * shuttleFrac
            drawCircle(
                color = tokens.goldAccent.copy(alpha = 0.25f),
                radius = 10.dp.toPx(),
                center = Offset(markerX, y)
            )
            drawCircle(
                color = tokens.goldAccent,
                radius = 6.dp.toPx(),
                center = Offset(markerX, y)
            )
        }
        Icon(
            imageVector = Icons.Rounded.DirectionsBus,
            contentDescription = null,
            tint = tokens.primary.copy(alpha = 0.25f),
            modifier = Modifier.size(16.dp)
        )
    }
}
