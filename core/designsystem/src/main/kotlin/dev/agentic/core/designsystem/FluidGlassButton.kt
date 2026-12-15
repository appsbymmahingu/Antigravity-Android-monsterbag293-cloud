/*
 * Fluid glass button, switch, and card primitives inspired by
 * https://github.com/bilalgursen/liquid-glass (MIT License).
 * Provides spring-squish press physics, specular rim gradients,
 * and translucent tinted/clear glass surfaces for Jetpack Compose controls.
 */
package dev.agentic.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalLiquidGlassEnabled = compositionLocalOf { false }

enum class FluidGlassMaterial {
    Clear,
    Tinted
}

@Composable
fun FluidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    material: FluidGlassMaterial = FluidGlassMaterial.Clear,
    tintColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = if (material == FluidGlassMaterial.Tinted) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    },
    shape: Shape = RoundedCornerShape(999.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scaleX by animateFloatAsState(
        targetValue = if (pressed) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = 0.46f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "fluidGlassScaleX"
    )
    val scaleY by animateFloatAsState(
        targetValue = if (pressed) 0.945f else 1f,
        animationSpec = spring(
            dampingRatio = 0.46f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "fluidGlassScaleY"
    )
    val highlightAlpha by animateFloatAsState(
        targetValue = if (pressed) 0.52f else 0.28f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "fluidGlassHighlight"
    )

    val fillBrush = when (material) {
        FluidGlassMaterial.Tinted -> Brush.verticalGradient(
            colors = listOf(
                tintColor.copy(alpha = if (enabled) 0.96f else 0.45f),
                tintColor.copy(alpha = if (enabled) 0.74f else 0.35f)
            )
        )
        FluidGlassMaterial.Clear -> Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (enabled) 0.16f else 0.05f),
                Color.White.copy(alpha = if (enabled) 0.06f else 0.02f)
            )
        )
    }

    val specularRim = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = highlightAlpha),
            Color.White.copy(alpha = 0.09f),
            Color.White.copy(alpha = highlightAlpha * 0.75f)
        )
    )

    Surface(
        shape = shape,
        color = Color.Transparent,
        shadowElevation = if (material == FluidGlassMaterial.Tinted && enabled) 6.dp else 0.dp,
        border = BorderStroke(1.dp, specularRim),
        modifier = modifier
            .graphicsLayer {
                this.scaleX = scaleX
                this.scaleY = scaleY
            }
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .background(fillBrush)
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(
                LocalContentColor provides contentColor.copy(alpha = if (enabled) 1f else 0.5f)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}

@Composable
fun FluidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    fallbackColor: Color = MaterialTheme.colorScheme.surface,
    fallbackBorder: BorderStroke = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
    forceGlass: Boolean = false,
    content: @Composable () -> Unit
) {
    val isGlass = forceGlass || LocalLiquidGlassEnabled.current
    if (!isGlass) {
        Surface(
            modifier = modifier,
            shape = shape,
            color = fallbackColor,
            border = fallbackBorder,
            content = content
        )
    } else {
        val glassFill = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.12f),
                Color.White.copy(alpha = 0.05f),
                Color.White.copy(alpha = 0.08f)
            )
        )
        val glassRim = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.09f),
                Color.White.copy(alpha = 0.22f)
            )
        )
        Surface(
            modifier = modifier,
            shape = shape,
            color = fallbackColor.copy(alpha = 0.62f),
            tonalElevation = 8.dp,
            shadowElevation = 12.dp,
            border = BorderStroke(1.dp, glassRim)
        ) {
            Box(modifier = Modifier.background(glassFill)) {
                content()
            }
        }
    }
}

@Composable
fun FluidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    forceGlass: Boolean = false
) {
    val isGlass = forceGlass || LocalLiquidGlassEnabled.current
    if (!isGlass) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = Color(0xFF9AA0A6),
                uncheckedTrackColor = Color(0xFF272727)
            )
        )
        return
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val trackColor by animateColorAsState(
        targetValue = if (checked) accentColor.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.14f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassSwitchTrack"
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (pressed) 29.dp else 23.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "glassSwitchThumbWidth"
    )
    val thumbOffsetX by animateDpAsState(
        targetValue = if (checked) (49.dp - thumbWidth) else 3.dp,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow),
        label = "glassSwitchThumbX"
    )

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.45f),
            Color.White.copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.30f)
        )
    )

    Box(
        modifier = modifier
            .width(52.dp)
            .height(29.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .border(1.dp, rimBrush, RoundedCornerShape(999.dp))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffsetX)
                .width(thumbWidth)
                .height(23.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.98f),
                            Color.White.copy(alpha = 0.84f)
                        )
                    )
                )
                .border(0.75.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
        )
    }
}
