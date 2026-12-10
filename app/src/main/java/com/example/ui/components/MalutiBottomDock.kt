package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiMotion
import com.example.ui.theme.MalutiRadii
import com.example.ui.theme.MalutiSpacing

data class MalutiDockItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

/**
 * Floating capsule bottom navigation dock:
 * - Unactive items show ONLY the icon (no label, no pill highlight)
 * - Active item expands smoothly to show icon + label with its highlight strictly inside the clickable bounds
 * - Smooth top-fading backdrop scrim (white in Light mode, dark charcoal in Dark mode) + soft dock shadow
 */
@Composable
fun MalutiBottomDock(
    items: List<MalutiDockItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val safeIndex = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val dockShape = RoundedCornerShape(MalutiRadii.hero)
    val fadeBaseColor = if (tokens.isCharcoalCyan) tokens.canvas else Color.White

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.26f to fadeBaseColor.copy(alpha = 0.65f),
                    0.56f to fadeBaseColor.copy(alpha = 0.94f),
                    1.0f to fadeBaseColor
                )
            )
            .padding(top = 28.dp)
            .navigationBarsPadding()
            .padding(horizontal = MalutiSpacing.md, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = dockShape,
            color = tokens.bottomDockSurface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.shadow(
                elevation = if (tokens.isCharcoalCyan) 18.dp else 14.dp,
                shape = dockShape,
                ambientColor = if (tokens.isCharcoalCyan) {
                    Color.Black.copy(alpha = 0.78f)
                } else {
                    tokens.primary.copy(alpha = 0.20f)
                },
                spotColor = if (tokens.isCharcoalCyan) {
                    tokens.primary.copy(alpha = 0.30f)
                } else {
                    tokens.primary.copy(alpha = 0.26f)
                }
            )
        ) {
            Row(
                modifier = Modifier
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == safeIndex
                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) tokens.bottomDockActivePill else Color.Transparent,
                        animationSpec = tween(MalutiMotion.snappyMs),
                        label = "dock_pill_bg_${item.id}"
                    )
                    val tintColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            tokens.bottomDockActiveContent
                        } else {
                            tokens.bottomDockInactiveContent
                        },
                        animationSpec = tween(MalutiMotion.snappyMs),
                        label = "dock_tint_${item.id}"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.08f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "dock_icon_scale_${item.id}"
                    )
                    val horizontalPad by animateDpAsState(
                        targetValue = if (isSelected) 18.dp else 14.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "dock_pad_${item.id}"
                    )

                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .widthIn(min = 56.dp)
                            .clip(CircleShape)
                            .background(pillColor)
                            .semantics { selected = isSelected }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = androidx.compose.material3.ripple(),
                                role = Role.Tab,
                                onClick = { onSelect(index) }
                            )
                            .padding(horizontal = horizontalPad)
                            .testTag(item.testTag),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = tintColor,
                            modifier = Modifier
                                .size(if (isSelected) 22.dp else 24.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )

                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn(tween(MalutiMotion.snappyMs)) + expandHorizontally(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                expandFrom = Alignment.Start
                            ),
                            exit = fadeOut(tween(110)) + shrinkHorizontally(
                                animationSpec = tween(MalutiMotion.snappyMs),
                                shrinkTowards = Alignment.Start
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = tintColor,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
