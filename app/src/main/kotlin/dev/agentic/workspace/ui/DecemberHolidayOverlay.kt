package dev.agentic.workspace.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.util.Calendar
import kotlin.math.sin
import kotlin.random.Random

private data class SnowflakeSeed(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val swayAmpDp: Float,
    val phase: Float,
    val alpha: Float
)

private data class GiftSeed(
    val xFrac: Float,
    val widthDp: Float,
    val heightDp: Float,
    val boxColor: Color,
    val ribbonColor: Color
)

/**
 * Animated snowfall and subtle bottom presents for Setup Wizard and Loading screens.
 * Automatically active from Dec 1 through Dec 31, and automatically disabled starting Jan 1.
 */
fun isDecemberHolidaySeason(): Boolean {
    return Calendar.getInstance().get(Calendar.MONTH) == Calendar.DECEMBER
}

@Composable
fun DecemberHolidayOverlay(modifier: Modifier = Modifier.fillMaxSize()) {
    val isDecember = remember { isDecemberHolidaySeason() }
    if (!isDecember) return

    val flakes = remember {
        val rng = Random(20261225)
        List(36) {
            SnowflakeSeed(
                xFrac = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.65f + rng.nextFloat() * 0.85f,
                radiusDp = 1.4f + rng.nextFloat() * 2.4f,
                swayAmpDp = 6f + rng.nextFloat() * 14f,
                phase = rng.nextFloat() * 6.283f,
                alpha = 0.25f + rng.nextFloat() * 0.55f
            )
        }
    }

    val gifts = remember {
        listOf(
            GiftSeed(0.10f, 26f, 22f, Color(0xFFD93025), Color(0xFFFDE293)),
            GiftSeed(0.17f, 20f, 17f, Color(0xFF1E8E3E), Color(0xFFFFFFFF)),
            GiftSeed(0.81f, 22f, 18f, Color(0xFF4285F4), Color(0xFFFDE293)),
            GiftSeed(0.88f, 28f, 24f, Color(0xFFB3261E), Color(0xFFA8DAB5))
        )
    }

    val transition = rememberInfiniteTransition(label = "decHoliday")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snowFall"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Falling snowflakes
        for (f in flakes) {
            val yFrac = (f.yOffset + progress * f.speed) % 1f
            val y = yFrac * (h + 24.dp.toPx()) - 12.dp.toPx()
            val sway = sin((progress * 6.283f * 2f + f.phase).toDouble()).toFloat() * f.swayAmpDp.dp.toPx()
            val x = (f.xFrac * w + sway).coerceIn(0f, w)
            drawCircle(
                color = Color.White.copy(alpha = f.alpha),
                radius = f.radiusDp.dp.toPx(),
                center = Offset(x, y)
            )
        }

        // Subtle snowy ground drift + presents at bottom
        val groundH = 10.dp.toPx()
        drawRect(
            color = Color.White.copy(alpha = 0.08f),
            topLeft = Offset(0f, h - groundH),
            size = Size(w, groundH)
        )
        for (gift in gifts) {
            val gw = gift.widthDp.dp.toPx()
            val gh = gift.heightDp.dp.toPx()
            val gx = (gift.xFrac * w - gw / 2f).coerceIn(8.dp.toPx(), w - gw - 8.dp.toPx())
            val gy = h - groundH * 0.65f - gh
            // Box
            drawRoundRect(
                color = gift.boxColor.copy(alpha = 0.85f),
                topLeft = Offset(gx, gy),
                size = Size(gw, gh),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            // Vertical ribbon
            val rw = gw * 0.18f
            drawRect(
                color = gift.ribbonColor.copy(alpha = 0.9f),
                topLeft = Offset(gx + (gw - rw) / 2f, gy),
                size = Size(rw, gh)
            )
            // Horizontal ribbon
            drawRect(
                color = gift.ribbonColor.copy(alpha = 0.9f),
                topLeft = Offset(gx, gy + (gh - rw) / 2f),
                size = Size(gw, rw)
            )
            // Bow loops
            val bowR = rw * 0.7f
            drawCircle(
                color = gift.ribbonColor.copy(alpha = 0.9f),
                radius = bowR,
                center = Offset(gx + gw / 2f - bowR * 0.9f, gy - bowR * 0.4f)
            )
            drawCircle(
                color = gift.ribbonColor.copy(alpha = 0.9f),
                radius = bowR,
                center = Offset(gx + gw / 2f + bowR * 0.9f, gy - bowR * 0.4f)
            )
        }
    }
}
