package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.R
import com.example.location.UserLocationState
import com.example.model.UserSmartCard
import com.example.ui.haptics.rememberMalutiHaptics
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiMotion
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing
import kotlinx.coroutines.delay
import kotlin.math.abs

enum class StoryActionType {
    OPEN_BUSES,
    OPEN_NFC,
    OPEN_TOP_UP,
    OPEN_ACCOUNT
}

data class MalutiStoryItem(
    val id: String,
    val label: String,
    val title: String,
    val subtitle: String,
    val detail: String,
    val ctaLabel: String,
    @param:DrawableRes val imageRes: Int,
    val ringColors: List<Color>,
    val isLive: Boolean,
    val actionType: StoryActionType
)

@Composable
fun rememberMalutiStories(
    card: UserSmartCard,
    locationState: UserLocationState,
    isCardFrozen: Boolean
): List<MalutiStoryItem> {
    val tokens = LocalMalutiTokens.current
    return remember(
        card.tripsLeft,
        card.points,
        card.activeBusCode,
        locationState.stopName,
        isCardFrozen,
        tokens
    ) {
        listOf(
            MalutiStoryItem(
                id = "stop",
                label = "Your Stop",
                title = "Live Stop: ${locationState.stopName}",
                subtitle = if (locationState.hasPermission) "GPS active at your stop" else "Stop preview mode",
                detail = "Maluti Bus focuses only on the bus approaching ${locationState.stopName} so you tap in faster without route clutter.",
                ctaLabel = "View My Stop Bus",
                imageRes = R.drawable.img_bus_stop_scene,
                ringColors = listOf(tokens.emeraldAccent, tokens.ceruleanAccent, tokens.primary),
                isLive = true,
                actionType = StoryActionType.OPEN_BUSES
            ),
            MalutiStoryItem(
                id = "nfc",
                label = "NFC Guide",
                title = "1-Tap NFC Boarding",
                subtitle = if (isCardFrozen) "Card currently locked" else "Instant reader check-in",
                detail = "Hold your phone near the bus NFC validator when boarding. Route stops, departure time, and arrival ETA appear immediately.",
                ctaLabel = if (isCardFrozen) "Unlock in Account" else "Open NFC Entry",
                imageRes = R.drawable.img_story_nfc_1796330812070,
                ringColors = listOf(tokens.ceruleanAccent, tokens.primary, tokens.emeraldAccent),
                isLive = false,
                actionType = if (isCardFrozen) StoryActionType.OPEN_ACCOUNT else StoryActionType.OPEN_NFC
            ),
            MalutiStoryItem(
                id = "fares",
                label = "ZAR Fares",
                title = "Route-Based ZAR Top-Up",
                subtitle = "${card.tripsLeft} trips left on your pass",
                detail = "Pick your exact Lesotho bus corridor, choose how many trips you need, and pay securely in South African Rand (R) via Paystack.",
                ctaLabel = "Top Up Trips",
                imageRes = R.drawable.img_topup_illustration,
                ringColors = listOf(tokens.goldAccent, tokens.emeraldAccent, tokens.ceruleanAccent),
                isLive = card.tripsLeft <= 2,
                actionType = StoryActionType.OPEN_TOP_UP
            ),
            MalutiStoryItem(
                id = "safety",
                label = "Card Lock",
                title = "Security-First Smart Pass",
                subtitle = if (isCardFrozen) "Card frozen by you" else "Card active & masked",
                detail = "Card numbers and ZAR balances stay masked by default. Freeze NFC boarding or switch themes anytime in Account.",
                ctaLabel = "Security Settings",
                imageRes = R.drawable.img_story_safety_1796330811788,
                ringColors = listOf(tokens.primary, tokens.ceruleanAccent, tokens.emeraldAccent),
                isLive = isCardFrozen,
                actionType = StoryActionType.OPEN_ACCOUNT
            ),
            MalutiStoryItem(
                id = "rewards",
                label = "Rewards",
                title = "${card.points} Transit Points",
                subtitle = "+15 pts every completed arrival",
                detail = "Tap Mark Arrived at the end of every Maluti trip and collect bonus points whenever you top up trips with Paystack.",
                ctaLabel = "Top Up & Earn",
                imageRes = R.drawable.img_transit_hero,
                ringColors = listOf(tokens.goldAccent, tokens.primary, tokens.goldAccent),
                isLive = false,
                actionType = StoryActionType.OPEN_TOP_UP
            )
        )
    }
}

@Composable
fun MalutiStoriesStrip(
    stories: List<MalutiStoryItem>,
    viewedStoryIds: Set<String>,
    onStoryClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = MalutiSpacing.screenHorizontal),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        itemsIndexed(stories, key = { _, item -> item.id }) { index, story ->
            StoryCircleItem(
                story = story,
                isViewed = viewedStoryIds.contains(story.id),
                onClick = { onStoryClick(index) },
                modifier = Modifier.testTag("story_circle_$index")
            )
        }
    }
}

@Composable
private fun StoryCircleItem(
    story: MalutiStoryItem,
    isViewed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "story_press_${story.id}"
    )

    val ringSpinTransition = rememberInfiniteTransition(label = "story_ring_${story.id}")
    val rotationDeg by ringSpinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "story_ring_deg"
    )

    Column(
        modifier = modifier
            .width(74.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RoundedCornerShape(MalutiRadii.md))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = {
                    haptics.tap()
                    onClick()
                }
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier.size(68.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = if (isViewed) 2.dp.toPx() else 2.8.dp.toPx()
                if (isViewed) {
                    drawArc(
                        color = tokens.hairlineTrack,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                } else {
                    rotate(rotationDeg) {
                        drawArc(
                            brush = Brush.sweepGradient(story.ringColors),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
            }

            // Crisp ring gap + circular story photo
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(tokens.surfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(story.imageRes),
                    contentDescription = story.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                )
            }

            if (story.isLive && !isViewed) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 3.dp, bottom = 3.dp)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(tokens.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    PulsingLiveDot(color = tokens.emeraldAccent, size = 8.dp)
                }
            }
        }

        Text(
            text = story.label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isViewed) tokens.textSecondary else tokens.textPrimary,
            fontWeight = if (isViewed) FontWeight.Medium else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Full-screen image story preview extending edge-to-edge behind system status and navigation bars,
 * with top/bottom HUD controls inset cleanly inside the safe area.
 */
@Composable
fun MalutiStoryViewerOverlay(
    stories: List<MalutiStoryItem>,
    initialIndex: Int,
    onAction: (StoryActionType) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val haptics = rememberMalutiHaptics()
    val view = LocalView.current

    DisposableEffect(view, tokens.isCharcoalCyan) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevLightStatus = controller?.isAppearanceLightStatusBars
        val prevLightNav = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            if (controller != null) {
                controller.isAppearanceLightStatusBars = prevLightStatus ?: !tokens.isCharcoalCyan
                controller.isAppearanceLightNavigationBars = prevLightNav ?: !tokens.isCharcoalCyan
            }
        }
    }

    var currentIndex by remember(initialIndex) {
        mutableIntStateOf(initialIndex.coerceIn(0, (stories.size - 1).coerceAtLeast(0)))
    }
    var progress by remember(currentIndex) { mutableFloatStateOf(0f) }
    var isPaused by remember { mutableStateOf(false) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var slideDirection by remember { mutableIntStateOf(1) }

    val animatedDragOffsetX by animateFloatAsState(
        targetValue = dragOffsetX,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "story_swipe_drag_x"
    )

    LaunchedEffect(currentIndex) {
        progress = 0f
        val totalDurationMs = 4750f
        val tickMs = 30L
        while (progress < 1f) {
            delay(tickMs)
            if (!isPaused) {
                progress = (progress + tickMs / totalDurationMs).coerceAtMost(1f)
            }
        }
        if (currentIndex < stories.lastIndex) {
            slideDirection = 1
            currentIndex += 1
        } else {
            onDismiss()
        }
    }

    val story = stories[currentIndex]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Full-Screen Edge-to-Edge Story Image over status bar & navigation bar
        AnimatedContent(
            targetState = currentIndex,
            transitionSpec = {
                val dir = slideDirection
                (slideInHorizontally(tween(260)) { width -> dir * (width / 5) } + fadeIn(tween(240))) togetherWith
                    (slideOutHorizontally(tween(220)) { width -> -dir * (width / 5) } + fadeOut(tween(180)))
            },
            label = "fullscreen_story_image",
            modifier = Modifier.fillMaxSize()
        ) { targetIdx ->
            val activeStory = stories[targetIdx]
            Image(
                painter = painterResource(activeStory.imageRes),
                contentDescription = activeStory.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val zoom = 1.0f + (progress * 0.05f)
                        scaleX = zoom
                        scaleY = zoom
                        translationX = animatedDragOffsetX
                    }
            )
        }

        // Gesture layer behind top/bottom HUD controls: hold to pause, swipe to skip, tap edges
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(stories.size) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = true)
                        val downTime = System.currentTimeMillis()
                        val startPos = down.position
                        var lastPos = startPos
                        var isHorizontalDrag = false
                        isPaused = true

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: event.changes.firstOrNull()
                                    ?: break

                                if (!change.pressed) {
                                    lastPos = change.position
                                    break
                                }

                                lastPos = change.position
                                val dx = lastPos.x - startPos.x
                                val dy = lastPos.y - startPos.y

                                if (!isHorizontalDrag && abs(dx) > viewConfiguration.touchSlop && abs(dx) > abs(dy)) {
                                    isHorizontalDrag = true
                                }

                                if (isHorizontalDrag) {
                                    change.consume()
                                    dragOffsetX = (dx * 0.35f).coerceIn(-160f, 160f)
                                }
                            }
                        } finally {
                            isPaused = false
                            dragOffsetX = 0f
                        }

                        val dx = lastPos.x - startPos.x
                        val dy = lastPos.y - startPos.y
                        val elapsed = System.currentTimeMillis() - downTime
                        val swipeThresholdPx = 85f

                        when {
                            abs(dx) > swipeThresholdPx && abs(dx) > abs(dy) -> {
                                haptics.tap()
                                if (dx < 0f) {
                                    // Swiped left -> skip to next story
                                    if (currentIndex < stories.lastIndex) {
                                        slideDirection = 1
                                        currentIndex += 1
                                    } else {
                                        onDismiss()
                                    }
                                } else {
                                    // Swiped right -> skip to previous story
                                    if (currentIndex > 0) {
                                        slideDirection = -1
                                        currentIndex -= 1
                                    } else {
                                        progress = 0f
                                    }
                                }
                            }
                            dy > 180f && abs(dy) > abs(dx) -> {
                                haptics.tap()
                                onDismiss()
                            }
                            !isHorizontalDrag &&
                                abs(dx) < viewConfiguration.touchSlop &&
                                abs(dy) < viewConfiguration.touchSlop &&
                                elapsed < 260L -> {
                                if (startPos.x < size.width * 0.34f) {
                                    haptics.tap()
                                    if (currentIndex > 0) {
                                        slideDirection = -1
                                        currentIndex -= 1
                                    } else {
                                        progress = 0f
                                    }
                                } else if (startPos.x > size.width * 0.66f) {
                                    haptics.tap()
                                    if (currentIndex < stories.lastIndex) {
                                        slideDirection = 1
                                        currentIndex += 1
                                    } else {
                                        onDismiss()
                                    }
                                }
                            }
                        }
                    }
                }
        )

        // Top translucent scrim extending behind status bar for progress bars & close button contrast
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.72f),
                            Color.Black.copy(alpha = 0.28f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Bottom translucent scrim extending behind navigation bar for text & CTA button contrast
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.56f),
                            Color.Black.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        // Top HUD: Segmented Story Bars + Avatar + Close Button (safely below status bar)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = MalutiSpacing.md, vertical = MalutiSpacing.md),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                stories.forEachIndexed { idx, _ ->
                    val barFraction = when {
                        idx < currentIndex -> 1f
                        idx == currentIndex -> progress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.34f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(barFraction)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
            }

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
                    Image(
                        painter = painterResource(story.imageRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                    Column {
                        Text(
                            text = story.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPaused) "Paused" else story.subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                if (isPaused) {
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = "Story paused",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Paused",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.36f)),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onDismiss()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("story_viewer_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close story",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Bottom HUD directly over full-screen image, safely above navigation bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = MalutiSpacing.lg, vertical = MalutiSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = story.title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = story.detail,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.90f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    haptics.confirm()
                    onAction(story.actionType)
                },
                shape = RoundedCornerShape(MalutiRadii.lg),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.emeraldAccent,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(54.dp)
                    .testTag("story_cta_button")
            ) {
                Text(
                    text = story.ctaLabel,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.size(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
