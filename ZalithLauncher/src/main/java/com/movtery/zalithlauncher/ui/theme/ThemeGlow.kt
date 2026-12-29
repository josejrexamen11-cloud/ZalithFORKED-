/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

private data class ThemeParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val alpha: Float,
)

/**
 * Draws a slow, theme-coloured aurora scene behind launcher content.
 * Custom launcher backgrounds continue to take precedence in MainScreen.
 */
@Composable
fun Modifier.animatedThemeGlow(): Modifier {
    val scheme = MaterialTheme.colorScheme
    val primary = scheme.primary
    val secondary = scheme.secondary
    val tertiary = scheme.tertiary
    val background = scheme.background
    val isDark = background.luminance() < 0.5f

    val transition = rememberInfiniteTransition(label = "AuroraThemeBackground")
    val auroraPhase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "AuroraPhase"
    )
    val particlePhase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ParticlePhase"
    )

    val particles = remember {
        List(68) { index ->
            ThemeParticle(
                x = ((index * 37) % 101) / 100f,
                y = ((index * 61) % 97) / 97f,
                radius = 0.8f + ((index * 13) % 22) / 10f,
                speed = 0.28f + ((index * 17) % 73) / 100f,
                alpha = 0.34f + ((index * 19) % 52) / 100f,
            )
        }
    }

    return drawBehind {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@drawBehind

        val phase = auroraPhase.value * (2f * PI.toFloat())
        val travel = particlePhase.value
        val ribbonOpacity = if (isDark) 1f else 0.48f

        // A soft colour wash gives the scene depth without replacing the selected theme.
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    primary.copy(alpha = if (isDark) 0.13f else 0.06f),
                    secondary.copy(alpha = if (isDark) 0.09f else 0.035f),
                    Color.Black.copy(alpha = if (isDark) 0.22f else 0.025f),
                ),
                startY = 0f,
                endY = height
            )
        )

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    primary.copy(alpha = if (isDark) 0.25f else 0.10f),
                    Color.Transparent
                ),
                center = Offset(width * 0.34f, height * 0.17f),
                radius = maxOf(width, height) * 0.72f
            )
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    tertiary.copy(alpha = if (isDark) 0.18f else 0.07f),
                    Color.Transparent
                ),
                center = Offset(width * 0.82f, height * 0.23f),
                radius = maxOf(width, height) * 0.58f
            )
        )

        fun drawAuroraRibbon(
            centerY: Float,
            phaseOffset: Float,
            color: Color,
            opacity: Float,
            depth: Float,
        ) {
            val y = height * centerY + sin(phase + phaseOffset) * height * 0.016f
            val ribbonDepth = height * depth
            val path = Path().apply {
                moveTo(0f, y)
                cubicTo(
                    width * 0.18f, y - height * 0.075f,
                    width * 0.38f, y + height * 0.075f,
                    width * 0.58f, y + height * 0.018f
                )
                cubicTo(
                    width * 0.78f, y - height * 0.055f,
                    width * 0.91f, y - height * 0.018f,
                    width, y + height * 0.025f
                )
                lineTo(width, y + ribbonDepth)
                cubicTo(
                    width * 0.73f, y + ribbonDepth * 0.68f,
                    width * 0.34f, y + ribbonDepth * 1.12f,
                    0f, y + ribbonDepth * 0.82f
                )
                close()
            }

            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        color.copy(alpha = opacity),
                        color.copy(alpha = opacity * 0.48f),
                        Color.Transparent
                    ),
                    startY = y - height * 0.06f,
                    endY = y + ribbonDepth
                )
            )
            drawPath(
                path = path,
                color = color.copy(alpha = opacity * 0.18f),
                style = Stroke(width = 1.15.dp.toPx())
            )
        }

        drawAuroraRibbon(
            centerY = 0.105f,
            phaseOffset = 0f,
            color = primary,
            opacity = 0.57f * ribbonOpacity,
            depth = 0.19f
        )
        drawAuroraRibbon(
            centerY = 0.175f,
            phaseOffset = 2.1f,
            color = secondary,
            opacity = 0.43f * ribbonOpacity,
            depth = 0.205f
        )
        drawAuroraRibbon(
            centerY = 0.245f,
            phaseOffset = 4.2f,
            color = tertiary,
            opacity = 0.31f * ribbonOpacity,
            depth = 0.20f
        )

        // Distant mountain ridge.
        val distantRidge = Path().apply {
            moveTo(0f, height * 0.67f)
            lineTo(width * 0.18f, height * 0.81f)
            lineTo(width * 0.35f, height * 0.72f)
            lineTo(width * 0.54f, height * 0.84f)
            lineTo(width * 0.73f, height * 0.64f)
            lineTo(width, height * 0.82f)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(
            path = distantRidge,
            brush = Brush.verticalGradient(
                colors = listOf(
                    secondary.copy(alpha = if (isDark) 0.17f else 0.07f),
                    background.copy(alpha = if (isDark) 0.45f else 0.18f)
                ),
                startY = height * 0.63f,
                endY = height
            )
        )

        // Near ridge keeps the lower portion calm and gives white particles contrast.
        val nearRidge = Path().apply {
            moveTo(0f, height * 0.76f)
            lineTo(width * 0.25f, height * 0.91f)
            lineTo(width * 0.40f, height * 0.82f)
            lineTo(width * 0.63f, height * 0.96f)
            lineTo(width * 0.84f, height * 0.77f)
            lineTo(width, height * 0.90f)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(
            path = nearRidge,
            color = Color.Black.copy(alpha = if (isDark) 0.48f else 0.10f)
        )

        // Subtle edge shading helps translucent cards and controls read as glass.
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = if (isDark) 0.20f else 0.035f),
                    Color.Transparent,
                    Color.Black.copy(alpha = if (isDark) 0.20f else 0.035f)
                )
            )
        )

        val particleOpacity = if (isDark) 0.78f else 0.34f
        particles.forEach { particle ->
            val xDrift = sin(travel * 2f * PI.toFloat() + particle.x * 9f) * width * 0.006f
            val x = (particle.x * width + xDrift).coerceIn(0f, width)
            val y = ((particle.y + travel * particle.speed) % 1f) * height
            val center = Offset(x, y)
            val radius = particle.radius.dp.toPx()

            drawCircle(
                color = Color.White.copy(alpha = particle.alpha * particleOpacity * 0.20f),
                radius = radius * 2.7f,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = particle.alpha * particleOpacity),
                radius = radius,
                center = center
            )
        }
    }
}
