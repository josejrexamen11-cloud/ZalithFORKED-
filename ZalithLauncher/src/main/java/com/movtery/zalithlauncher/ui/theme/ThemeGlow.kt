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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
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
import androidx.compose.ui.graphics.luminance
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ThemeParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val drift: Float,
    val phase: Float,
    val alpha: Float,
)

/**
 * Draws a theme-coloured animated landscape behind launcher content.
 * The animation is draw-only, so moving particles and aurora bands do not
 * continuously recompose the screen.
 */
@Composable
fun Modifier.animatedThemeBackdrop(): Modifier {
    val scheme = MaterialTheme.colorScheme
    val primary = scheme.primary
    val secondary = scheme.secondary
    val tertiary = scheme.tertiary
    val background = scheme.background

    val transition = rememberInfiniteTransition(label = "ThemeBackdrop")
    val driftX = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(18000, easing = LinearEasing),
            RepeatMode.Reverse
        ),
        label = "ThemeBackdropX"
    )
    val driftY = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(24000, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "ThemeBackdropY"
    )

    val particles = remember(primary, tertiary) {
        val random = Random(0x4A71A)
        List(72) {
            ThemeParticle(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = 0.9f + random.nextFloat() * 2.5f,
                speed = 0.12f + random.nextFloat() * 0.42f,
                drift = 0.004f + random.nextFloat() * 0.018f,
                phase = random.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.18f + random.nextFloat() * 0.38f,
            )
        }
    }

    return this.drawBehind {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@drawBehind

        val dark = background.luminance() < 0.5f
        val auroraAlpha = if (dark) 0.34f else 0.15f
        val progressX = driftX.value
        val progressY = driftY.value

        // A deep base keeps the translucent interface legible while letting
        // each selected palette tint the atmosphere.
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    background,
                    background.copy(alpha = 0.96f),
                    background,
                ),
                startY = 0f,
                endY = height,
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primary.copy(alpha = if (dark) 0.27f else 0.12f),
                    Color.Transparent,
                ),
                center = Offset(width * (0.22f + progressX * 0.48f), height * 0.22f),
                radius = size.maxDimension * 0.8f,
            ),
            radius = size.maxDimension * 0.8f,
            center = Offset(width * (0.22f + progressX * 0.48f), height * 0.22f),
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    tertiary.copy(alpha = if (dark) 0.20f else 0.09f),
                    Color.Transparent,
                ),
                center = Offset(width * (0.84f - progressX * 0.42f), height * 0.34f),
                radius = size.maxDimension * 0.68f,
            ),
            radius = size.maxDimension * 0.68f,
            center = Offset(width * (0.84f - progressX * 0.42f), height * 0.34f),
        )

        // Three wide, slowly shifting ribbons recreate the layered aurora
        // effect. Their colours come from the currently selected theme.
        for (band in 0..2) {
            val bandTop = height * (0.12f + band * 0.085f)
            val sway = sin(progressX * 2f * PI + band * 0.9f).toFloat()
            val bend = cos(progressY * 2f * PI + band * 1.15f).toFloat()
            val path = Path().apply {
                moveTo(-width * 0.08f, bandTop + sway * height * 0.025f)
                cubicTo(
                    width * 0.20f,
                    bandTop - height * 0.065f + bend * height * 0.025f,
                    width * 0.54f,
                    bandTop + height * 0.095f + sway * height * 0.035f,
                    width * 1.08f,
                    bandTop + height * 0.015f + bend * height * 0.02f,
                )
                lineTo(width * 1.08f, bandTop + height * 0.20f)
                cubicTo(
                    width * 0.74f,
                    bandTop + height * 0.16f + sway * height * 0.025f,
                    width * 0.34f,
                    bandTop + height * 0.285f + bend * height * 0.02f,
                    -width * 0.08f,
                    bandTop + height * 0.20f,
                )
                close()
            }

            val strength = auroraAlpha * (1f - band * 0.19f)
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        primary.copy(alpha = strength * 0.62f),
                        secondary.copy(alpha = strength),
                        tertiary.copy(alpha = strength * 0.72f),
                        Color.Transparent,
                    ),
                    startY = bandTop,
                    endY = bandTop + height * 0.22f,
                ),
            )
        }

        // Distant ridge and foreground mountain silhouettes.
        val distantRidge = Path().apply {
            moveTo(0f, height * 0.76f)
            lineTo(width * 0.19f, height * 0.83f)
            lineTo(width * 0.34f, height * 0.79f)
            lineTo(width * 0.52f, height * 0.88f)
            lineTo(width * 0.72f, height * 0.69f)
            lineTo(width * 0.86f, height * 0.81f)
            lineTo(width, height * 0.75f)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(
            path = distantRidge,
            color = Color(0xFF07151B).copy(alpha = if (dark) 0.60f else 0.20f),
        )

        val foregroundRidge = Path().apply {
            moveTo(0f, height * 0.88f)
            lineTo(width * 0.16f, height * 0.82f)
            lineTo(width * 0.31f, height * 0.91f)
            lineTo(width * 0.48f, height * 0.84f)
            lineTo(width * 0.64f, height * 0.94f)
            lineTo(width * 0.83f, height * 0.85f)
            lineTo(width, height * 0.90f)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(
            path = foregroundRidge,
            color = Color(0xFF041016).copy(alpha = if (dark) 0.78f else 0.30f),
        )

        // Snow-like motes (or stars in darker palettes) drift at varied speeds.
        particles.forEach { particle ->
            val y = (particle.y + progressY * particle.speed) % 1f
            val x = (
                particle.x + sin(particle.phase + progressX * 2f * PI).toFloat() * particle.drift
            ).coerceIn(0f, 1f)
            val pulse = 0.58f + 0.42f * sin(particle.phase + progressX * 2f * PI).toFloat().let {
                (it + 1f) / 2f
            }
            drawCircle(
                color = Color.White.copy(alpha = particle.alpha * pulse),
                radius = particle.radius * (if (dark) 1f else 0.72f),
                center = Offset(x * width, y * height),
            )
        }
    }
}
