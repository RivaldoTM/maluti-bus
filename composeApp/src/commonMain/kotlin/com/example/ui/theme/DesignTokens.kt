package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object MalutiSpacing {
    val xxs: Dp = 4.dp
    val xs: Dp = 8.dp
    val sm: Dp = 12.dp
    val md: Dp = 16.dp
    val lg: Dp = 20.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
    val sectionGap: Dp = 28.dp
    val headerToCard: Dp = 12.dp
    val screenHorizontal: Dp = 18.dp
    val screenVertical: Dp = 16.dp
    val minTouchTarget: Dp = 48.dp
}

object MalutiRadii {
    val xs: Dp = 12.dp
    val sm: Dp = 14.dp
    val md: Dp = 18.dp
    val lg: Dp = 22.dp
    val xl: Dp = 26.dp
    val card: Dp = 28.dp
    val hero: Dp = 30.dp
}

object MalutiMotion {
    const val snappyMs: Int = 180
    const val standardMs: Int = 240
    const val slowMs: Int = 360
    const val staggerStepMs: Int = 50
}

@Immutable
data class MalutiColorTokens(
    val isCharcoalCyan: Boolean,
    val canvas: Color,
    val canvasGradientColors: List<Color>,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceMuted: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val emeraldAccent: Color,
    val emeraldText: Color,
    val emeraldContainer: Color,
    val onEmeraldContainer: Color,
    val ceruleanAccent: Color,
    val ceruleanText: Color,
    val ceruleanContainer: Color,
    val goldAccent: Color,
    val goldText: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val alertRed: Color,
    val alertRedText: Color,
    val alertRedContainer: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val hairlineTrack: Color,
    val cardGradientColors: List<Color>,
    val cardBackGradientColors: List<Color>,
    val cardOnSurface: Color,
    val cardOnSurfaceMuted: Color,
    val bottomDockSurface: Color,
    val bottomDockActivePill: Color,
    val bottomDockActiveContent: Color,
    val bottomDockInactiveContent: Color
)

// Pure White Mode with WCAG AA+ (>= 4.5:1) accessible foreground colors
val MalutiWhiteTokens = MalutiColorTokens(
    isCharcoalCyan = false,
    canvas = CanvasLight,
    canvasGradientColors = listOf(
        CanvasBlueTopLight,
        CanvasBlueMid1Light,
        CanvasBlueMid2Light,
        CanvasBlueMid3Light,
        CanvasBlueMid4Light,
        CanvasLight
    ),
    surface = CardSurfaceLight,
    surfaceElevated = CardSurfaceLight,
    surfaceMuted = CardSurfaceMutedLight,
    primary = MalutiNavy,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = MalutiNavyContainer,
    onPrimaryContainer = MalutiOnNavyContainer,
    emeraldAccent = MalutiEmerald,
    emeraldText = MalutiEmeraldDeep, // > 6.3:1 on white & > 5.5:1 on emeraldContainer
    emeraldContainer = MalutiEmeraldContainer,
    onEmeraldContainer = MalutiOnEmeraldContainer,
    ceruleanAccent = MalutiCerulean,
    ceruleanText = Color(0xFF0E5896), // > 6.8:1 on white
    ceruleanContainer = MalutiCeruleanContainer,
    goldAccent = MalutiGold,
    goldText = MalutiOnGoldContainer, // > 7.5:1 on white & goldContainer
    goldContainer = MalutiGoldContainer,
    onGoldContainer = MalutiOnGoldContainer,
    alertRed = StatusAlertRed,
    alertRedText = Color(0xFFA62626), // > 6.4:1 on white & redContainer
    alertRedContainer = StatusAlertRedContainer,
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight, // > 5.8:1 on white
    hairlineTrack = HairlineLight,
    cardGradientColors = listOf(MalutiNavyDeep, MalutiNavy, MalutiCerulean),
    cardBackGradientColors = listOf(Color(0xFF0E1D42), MalutiNavy, Color(0xFF0A4D52)),
    cardOnSurface = Color(0xFFFFFFFF),
    cardOnSurfaceMuted = Color(0xFFDDE7F7),
    bottomDockSurface = BottomDockBlueLight,
    bottomDockActivePill = Color(0xFFFFFFFF),
    bottomDockActiveContent = MalutiNavy,
    bottomDockInactiveContent = Color(0xFF28426B)
)

// Energy Cyan & Charcoal Black Design Token Preset (WCAG AA+ contrast preserved)
val EnergyCyanCharcoalTokens = MalutiColorTokens(
    isCharcoalCyan = true,
    canvas = Color(0xFF11141B),
    canvasGradientColors = listOf(
        Color(0xFF0C121B),
        Color(0xFF0F1520),
        Color(0xFF11141B),
        Color(0xFF131822)
    ),
    surface = Color(0xFF191E28),
    surfaceElevated = Color(0xFF212836),
    surfaceMuted = Color(0xFF1E2430),
    primary = Color(0xFF00E5FF), // Energy Cyan
    onPrimary = Color(0xFF041D22),
    primaryContainer = Color(0xFF10333E),
    onPrimaryContainer = Color(0xFF8FF3FF),
    emeraldAccent = Color(0xFF18C98D),
    emeraldText = Color(0xFF54F0B9), // > 8:1 on charcoal
    emeraldContainer = Color(0xFF103429),
    onEmeraldContainer = Color(0xFF9DF7D6),
    ceruleanAccent = Color(0xFF32C5FF),
    ceruleanText = Color(0xFF7BE4FF),
    ceruleanContainer = Color(0xFF132D42),
    goldAccent = Color(0xFFF0B44C),
    goldText = Color(0xFFFFD07A),
    goldContainer = Color(0xFF352812),
    onGoldContainer = Color(0xFFFFDF9E),
    alertRed = Color(0xFFFF5F6D),
    alertRedText = Color(0xFFFF8F98),
    alertRedContainer = Color(0xFF3D1920),
    textPrimary = Color(0xFFF3F6FC),
    textSecondary = Color(0xFFB3C0D4),
    hairlineTrack = Color(0xFF2F384A),
    cardGradientColors = listOf(Color(0xFF0B0F17), Color(0xFF122334), Color(0xFF006B78)),
    cardBackGradientColors = listOf(Color(0xFF090D14), Color(0xFF152230), Color(0xFF0B3F4A)),
    cardOnSurface = Color(0xFFFFFFFF),
    cardOnSurfaceMuted = Color(0xFFCDE9EE),
    bottomDockSurface = Color(0xFF1B2330),
    bottomDockActivePill = Color(0xFF10333E),
    bottomDockActiveContent = Color(0xFF8FF3FF),
    bottomDockInactiveContent = Color(0xFFB3C0D4)
)

val LocalMalutiTokens = staticCompositionLocalOf { MalutiWhiteTokens }

@Composable
fun Modifier.malutiCanvasBackground(): Modifier {
    val tokens = LocalMalutiTokens.current
    val baseAlpha = if (tokens.isCharcoalCyan) 0.075f else 0.055f
    val accentAlpha = if (tokens.isCharcoalCyan) 0.065f else 0.048f

    return this
        .background(brush = Brush.verticalGradient(colors = tokens.canvasGradientColors))
        .drawBehind {
            val w = size.width
            val h = size.height

            // 1. Upper-right static Mokorotlo conical crest + finial ring + center medallion matching the Maluti logo
            val coneApexX = w * 0.86f
            val coneApexY = h * 0.05f
            val coneBottomY = h * 0.25f
            val coneHalfBase = w * 0.28f

            val mokorotloCone = Path().apply {
                moveTo(coneApexX, coneApexY)
                lineTo(coneApexX + coneHalfBase, coneBottomY)
                lineTo(coneApexX - coneHalfBase, coneBottomY)
                close()
            }
            drawPath(
                path = mokorotloCone,
                color = tokens.ceruleanAccent.copy(alpha = accentAlpha)
            )

            // Top circular finial ring above the cone apex (from Maluti logo)
            val finialCenter = Offset(coneApexX, coneApexY - w * 0.028f)
            drawCircle(
                color = tokens.primary.copy(alpha = baseAlpha),
                radius = w * 0.036f,
                center = finialCenter,
                style = Stroke(width = w * 0.016f)
            )

            // Medallion circle inside the upper Mokorotlo crest
            val upperMedallionCenter = Offset(coneApexX, coneApexY + (coneBottomY - coneApexY) * 0.56f)
            drawCircle(
                color = tokens.primary.copy(alpha = baseAlpha * 1.15f),
                radius = w * 0.092f,
                center = upperMedallionCenter,
                style = Stroke(width = w * 0.015f)
            )
            drawCircle(
                color = tokens.emeraldAccent.copy(alpha = accentAlpha * 0.85f),
                radius = w * 0.064f,
                center = upperMedallionCenter
            )

            // Sweeping twin horizon arcs beneath the upper Mokorotlo (from Maluti logo base)
            drawArc(
                color = tokens.primary.copy(alpha = baseAlpha),
                startAngle = 202f,
                sweepAngle = 136f,
                useCenter = false,
                topLeft = Offset(coneApexX - w * 0.36f, coneBottomY - h * 0.015f),
                size = Size(w * 0.72f, h * 0.09f),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            // 2. Mid-left static tri-band arcs echoing the blue/emerald/gold stripes of the logo
            val midLeftArcColors = listOf(
                tokens.ceruleanAccent.copy(alpha = accentAlpha),
                tokens.emeraldAccent.copy(alpha = accentAlpha),
                tokens.goldAccent.copy(alpha = accentAlpha * 0.9f)
            )
            midLeftArcColors.forEachIndexed { idx, stripeColor ->
                val bandY = h * (0.45f + idx * 0.018f)
                val bandPath = Path().apply {
                    moveTo(-w * 0.08f, bandY + h * 0.025f)
                    quadraticTo(w * 0.14f, bandY - h * 0.02f, w * 0.38f, bandY + h * 0.015f)
                }
                drawPath(
                    path = bandPath,
                    color = stripeColor,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 3. Lower subtle Mokorotlo silhouette & wide medallion circle near the lower canvas
            val lowerCenterX = w * 0.18f
            val lowerBaseY = h * 0.92f
            val lowerPeakY = h * 0.73f
            val lowerPeak = Path().apply {
                moveTo(lowerCenterX, lowerPeakY)
                lineTo(lowerCenterX + w * 0.27f, lowerBaseY)
                lineTo(lowerCenterX - w * 0.27f, lowerBaseY)
                close()
            }
            drawPath(
                path = lowerPeak,
                color = tokens.primary.copy(alpha = accentAlpha * 0.85f)
            )
            drawCircle(
                color = tokens.ceruleanAccent.copy(alpha = baseAlpha),
                radius = w * 0.082f,
                center = Offset(lowerCenterX, lowerPeakY + (lowerBaseY - lowerPeakY) * 0.58f),
                style = Stroke(width = w * 0.014f)
            )
            drawArc(
                color = tokens.emeraldAccent.copy(alpha = accentAlpha),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.34f, h * 0.80f),
                size = Size(w * 0.86f, h * 0.12f),
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
}
