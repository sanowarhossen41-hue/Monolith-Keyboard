package com.monolith.keyboard

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun MonolithLogo(modifier: Modifier = Modifier, ink: Color = LogoInk, animate: Boolean = true) {
    val context = LocalContext.current
    val motion = animate && remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    val board = remember { PathParser().parsePathString(BOARD).toPath().apply { fillType = PathFillType.EvenOdd } }
    val accent = remember { PathParser().parsePathString(ACCENT_BAR).toPath() }

    val intro = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(motion) {
        if (motion) intro.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow))
    }
    val t = if (motion) {
        rememberInfiniteTransition(label = "logo").animateFloat(
            initialValue = 0f, targetValue = LOOP_MS,
            animationSpec = infiniteRepeatable(tween(LOOP_MS.toInt(), easing = LinearEasing), RepeatMode.Restart),
            label = "t",
        ).value
    } else 0f

    Canvas(modifier) {
        val unit = size.minDimension / 32f
        val wave = sin(2 * PI * t / LOOP_MS).toFloat()
        scale(intro.value, pivot = center) {
            translate((size.width - 32 * unit) / 2, (size.height - 32 * unit) / 2) {
                scale(unit, pivot = Offset.Zero) {
                    translate(top = if (motion) -0.35f * wave else 0f) {
                        drawPath(board, ink)
                        if (motion) TAPS.forEach { (x, y, w, h, k) ->
                            val a = tapAlpha(t, k.toInt())
                            if (a > 0f) drawRoundRect(LogoAccent.copy(alpha = a), Offset(x, y), Size(w, h), CornerRadius(0.7f))
                        }
                        scale(if (motion) accentPulse(t) else 1f, pivot = Offset(16f, 18.3f)) {
                            drawPath(accent, LogoAccent)
                        }
                    }
                }
            }
        }
    }
}

val LogoInk = Color(0xFFF4F7FC)
val LogoTile = Color(0xFF141720)
val LogoAccent = Color(0xFF4F9CF9)

private const val LOOP_MS = 2400f

private fun tapAlpha(t: Float, k: Int): Float {
    val p = ((t - k * 240f) % 2000f + 2000f) % 2000f / 2000f
    return when {
        p < 0.05f -> p / 0.05f * 0.75f
        p < 0.16f -> (0.16f - p) / 0.11f * 0.75f
        else -> 0f
    }
}

private fun accentPulse(t: Float): Float {
    val p = (t - 1650f) / 500f
    return when {
        p < 0f || p > 1f -> 1f
        p < 0.3f -> 1f - 0.28f * (p / 0.3f)
        p < 0.6f -> 0.72f + 0.36f * ((p - 0.3f) / 0.3f)
        else -> 1.08f - 0.08f * ((p - 0.6f) / 0.4f)
    }
}

private const val BOARD = "M6.5 8H25.5A4.5 4.5 0 0 1 30 12.5V21.5A4.5 4.5 0 0 1 25.5 26H6.5A4.5 4.5 0 0 1 2 21.5V12.5A4.5 4.5 0 0 1 6.5 8ZM6.2 11.4H8.6A0.9 0.9 0 0 1 9.5 12.3V14.1A0.9 0.9 0 0 1 8.6 15H6.2A0.9 0.9 0 0 1 5.3 14.1V12.3A0.9 0.9 0 0 1 6.2 11.4ZM11.6 11.4H14A0.9 0.9 0 0 1 14.9 12.3V14.1A0.9 0.9 0 0 1 14 15H11.6A0.9 0.9 0 0 1 10.7 14.1V12.3A0.9 0.9 0 0 1 11.6 11.4ZM18 11.4H20.4A0.9 0.9 0 0 1 21.3 12.3V14.1A0.9 0.9 0 0 1 20.4 15H18A0.9 0.9 0 0 1 17.1 14.1V12.3A0.9 0.9 0 0 1 18 11.4ZM23.4 11.4H25.8A0.9 0.9 0 0 1 26.7 12.3V14.1A0.9 0.9 0 0 1 25.8 15H23.4A0.9 0.9 0 0 1 22.5 14.1V12.3A0.9 0.9 0 0 1 23.4 11.4ZM6.2 16.5H9.4A0.9 0.9 0 0 1 10.3 17.4V19.2A0.9 0.9 0 0 1 9.4 20.1H6.2A0.9 0.9 0 0 1 5.3 19.2V17.4A0.9 0.9 0 0 1 6.2 16.5ZM22.6 16.5H25.8A0.9 0.9 0 0 1 26.7 17.4V19.2A0.9 0.9 0 0 1 25.8 20.1H22.6A0.9 0.9 0 0 1 21.7 19.2V17.4A0.9 0.9 0 0 1 22.6 16.5ZM10.4 21.5H21.6A1.1 1.1 0 0 1 22.7 22.6V22.9A1.1 1.1 0 0 1 21.6 24H10.4A1.1 1.1 0 0 1 9.3 22.9V22.6A1.1 1.1 0 0 1 10.4 21.5ZM12.4 16.5H19.6A1 1 0 0 1 20.6 17.5V19.1A1 1 0 0 1 19.6 20.1H12.4A1 1 0 0 1 11.4 19.1V17.5A1 1 0 0 1 12.4 16.5Z"
private const val ACCENT_BAR = "M12.6 16.8H19.4A0.8 0.8 0 0 1 20.2 17.6V19.0A0.8 0.8 0 0 1 19.4 19.8H12.6A0.8 0.8 0 0 1 11.8 19.0V17.6A0.8 0.8 0 0 1 12.6 16.8Z"

private val TAPS = listOf(
    floatArrayOf(5.6f, 11.7f, 3.6f, 3.0f, 0f),
    floatArrayOf(11.0f, 11.7f, 3.6f, 3.0f, 2f),
    floatArrayOf(17.4f, 11.7f, 3.6f, 3.0f, 1f),
    floatArrayOf(22.8f, 11.7f, 3.6f, 3.0f, 3f),
    floatArrayOf(5.6f, 16.8f, 4.4f, 3.0f, 4f),
    floatArrayOf(22.0f, 16.8f, 4.4f, 3.0f, 5f),
)
