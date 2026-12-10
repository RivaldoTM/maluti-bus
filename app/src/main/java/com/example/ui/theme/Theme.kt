package com.example.ui.theme

import android.util.DisplayMetrics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

val MalutiShapes = Shapes(
    small = RoundedCornerShape(MalutiRadii.sm),
    medium = RoundedCornerShape(MalutiRadii.lg),
    large = RoundedCornerShape(MalutiRadii.xl),
    extraLarge = RoundedCornerShape(MalutiRadii.card)
)

@Composable
fun MalutiBusTheme(
    useEnergyCharcoalTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val tokens = if (useEnergyCharcoalTheme) EnergyCyanCharcoalTokens else MalutiWhiteTokens

    val colorScheme = if (tokens.isCharcoalCyan) {
        darkColorScheme(
            primary = tokens.primary,
            onPrimary = tokens.onPrimary,
            primaryContainer = tokens.primaryContainer,
            onPrimaryContainer = tokens.onPrimaryContainer,
            secondary = tokens.emeraldAccent,
            onSecondary = tokens.onPrimary,
            secondaryContainer = tokens.emeraldContainer,
            onSecondaryContainer = tokens.onEmeraldContainer,
            tertiary = tokens.goldAccent,
            onTertiary = tokens.onPrimary,
            tertiaryContainer = tokens.goldContainer,
            onTertiaryContainer = tokens.onGoldContainer,
            background = tokens.canvas,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceMuted,
            onSurfaceVariant = tokens.textSecondary,
            surfaceContainerLowest = tokens.surface,
            surfaceContainerLow = tokens.canvas,
            surfaceContainer = tokens.surfaceMuted,
            surfaceContainerHigh = tokens.surfaceElevated,
            surfaceContainerHighest = tokens.surfaceMuted,
            outline = tokens.hairlineTrack,
            outlineVariant = tokens.hairlineTrack,
            error = tokens.alertRed,
            onError = tokens.onPrimary,
            errorContainer = tokens.alertRedContainer,
            onErrorContainer = tokens.alertRedText
        )
    } else {
        lightColorScheme(
            primary = tokens.primary,
            onPrimary = tokens.onPrimary,
            primaryContainer = tokens.primaryContainer,
            onPrimaryContainer = tokens.onPrimaryContainer,
            secondary = tokens.emeraldAccent,
            onSecondary = tokens.onPrimary,
            secondaryContainer = tokens.emeraldContainer,
            onSecondaryContainer = tokens.onEmeraldContainer,
            tertiary = tokens.goldAccent,
            onTertiary = tokens.onPrimary,
            tertiaryContainer = tokens.goldContainer,
            onTertiaryContainer = tokens.onGoldContainer,
            background = tokens.canvas,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceMuted,
            onSurfaceVariant = tokens.textSecondary,
            surfaceContainerLowest = tokens.surface,
            surfaceContainerLow = tokens.canvas,
            surfaceContainer = tokens.surfaceMuted,
            surfaceContainerHigh = tokens.hairlineTrack,
            surfaceContainerHighest = tokens.surfaceMuted,
            outline = tokens.hairlineTrack,
            outlineVariant = tokens.hairlineTrack,
            error = tokens.alertRed,
            onError = tokens.onPrimary,
            errorContainer = tokens.alertRedContainer,
            onErrorContainer = tokens.alertRedText
        )
    }

    val currentDensity = LocalDensity.current
    // Keep both layout density and fontScale locked to device baseline so system font zoom
    // or display size zoom never distorts standard text or layouts.
    val stableDpi = DisplayMetrics.DENSITY_DEVICE_STABLE
    val baselineDensity = if (stableDpi > 0) stableDpi / 160f else currentDensity.density
    val lockedDensity = Density(
        density = baselineDensity,
        fontScale = 1.0f
    )

    CompositionLocalProvider(
        LocalDensity provides lockedDensity,
        LocalMalutiTokens provides tokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MalutiTypography,
            shapes = MalutiShapes,
            content = content
        )
    }
}
