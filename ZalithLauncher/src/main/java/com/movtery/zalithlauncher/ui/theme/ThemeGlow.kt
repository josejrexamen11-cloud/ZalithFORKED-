package com.movtery.zalithlauncher.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private const val GlowAlpha = 0.45f

/**
 * 在内容背后绘制缓慢流动的主题色光晕。动画值只在绘制阶段读取，不触发重组
 */
@Composable
fun Modifier.animatedThemeGlow(): Modifier {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val transition = rememberInfiniteTransition(label = "ThemeGlow")
    val phaseX = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Reverse),
        label = "ThemeGlowX"
    )
    val phaseY = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Reverse),
        label = "ThemeGlowY"
    )

    return this.drawBehind {
        val radius = size.maxDimension * 0.55f

        fun glow(color: Color, center: Offset) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = GlowAlpha), Color.Transparent),
                    center = center,
                    radius = radius
                )
            )
        }

        glow(primary, Offset(size.width * phaseX.value, size.height * phaseY.value))
        glow(tertiary, Offset(size.width * (1f - phaseX.value), size.height * (1f - phaseY.value)))
    }
}
