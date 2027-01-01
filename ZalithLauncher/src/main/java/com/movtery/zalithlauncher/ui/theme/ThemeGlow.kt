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
 * Gives every built-in theme its own animated scene instead of reusing one
 * aurora animation for every palette. Custom wallpapers remain untouched.
 */
@Composable
fun Modifier.animatedThemeGlow(themeType: ColorThemeType): Modifier {
    val scheme = MaterialTheme.colorScheme
    val primary = scheme.primary
    val secondary = scheme.secondary
    val tertiary = scheme.tertiary
    val background = scheme.background
    val isDark = background.luminance() < 0.5f

    val transition = rememberInfiniteTransition(label = "ThemeScene")
    val horizontalPhase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(19000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ThemeSceneHorizontal"
    )
    val verticalPhase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(27000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ThemeSceneVertical"
    )
    val particles = List(76) { index ->
        ThemeParticle(
            x = ((index * 37) % 101) / 100f,
            y = ((index * 61) % 97) / 97f,
            radius = 0.8f + ((index * 13) % 22) / 10f,
            speed = 0.18f + ((index * 17) % 73) / 100f,
            alpha = 0.24f + ((index * 19) % 52) / 100f,
        )
    }

    return drawBehind {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@drawBehind

        val xPhase = horizontalPhase.value * 2f * PI.toFloat()
        val yPhase = verticalPhase.value
        val darkFactor = if (isDark) 1f else 0.48f

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    primary.copy(alpha = 0.12f * darkFactor),
                    secondary.copy(alpha = 0.09f * darkFactor),
                    background.copy(alpha = if (isDark) 0.20f else 0.035f)
                ),
                endY = h
            )
        )

        fun glow(color: Color, x: Float, y: Float, radius: Float, alpha: Float) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = alpha), Color.Transparent),
                    center = Offset(w * x, h * y),
                    radius = radius
                ),
                radius = radius,
                center = Offset(w * x, h * y)
            )
        }

        fun ridge(points: List<Pair<Float, Float>>, color: Color, alpha: Float) {
            val path = Path().apply {
                moveTo(0f, h)
                points.forEach { (x, y) -> lineTo(w * x, h * y) }
                lineTo(w, h)
                close()
            }
            drawPath(path, color.copy(alpha = alpha))
        }

        fun aurora() {
            repeat(3) { band ->
                val centerY = 0.12f + band * 0.075f
                val wave = sin(xPhase + band * 1.7f) * h * 0.025f
                val path = Path().apply {
                    moveTo(-w * 0.04f, h * centerY + wave)
                    cubicTo(w * 0.20f, h * (centerY - 0.09f) - wave,
                        w * 0.54f, h * (centerY + 0.08f) + wave,
                        w * 1.04f, h * (centerY + 0.015f))
                    lineTo(w * 1.04f, h * (centerY + 0.20f))
                    cubicTo(w * 0.68f, h * (centerY + 0.17f) + wave,
                        w * 0.32f, h * (centerY + 0.29f) - wave,
                        -w * 0.04f, h * (centerY + 0.20f))
                    close()
                }
                val color = when (band) {
                    0 -> primary
                    1 -> secondary
                    else -> tertiary
                }
                drawPath(path, Brush.verticalGradient(
                    listOf(Color.Transparent, color.copy(alpha = 0.48f * darkFactor),
                        color.copy(alpha = 0.20f * darkFactor), Color.Transparent),
                    startY = h * centerY, endY = h * (centerY + 0.22f)
                ))
            }
        }

        when (themeType) {
            ColorThemeType.EMBERMIRE -> {
                glow(primary, 0.5f, 0.70f, w * 0.72f, 0.34f * darkFactor)
                // Molten horizon and branching lava fissures.
                ridge(listOf(0f to 0.72f, 0.16f to 0.67f, 0.31f to 0.76f,
                    0.49f to 0.65f, 0.67f to 0.73f, 0.84f to 0.62f, 1f to 0.70f),
                    Color(0xFF24100F), 0.88f)
                repeat(9) { i ->
                    val x = (i + 1) / 10f
                    val y = 0.76f + ((i * 17) % 16) / 100f
                    val crack = Path().apply {
                        moveTo(w * x, h * y)
                        lineTo(w * (x + 0.025f), h * (y - 0.035f))
                        lineTo(w * (x + 0.043f), h * (y - 0.052f))
                    }
                    drawPath(crack, Color(0xFFFF6B32).copy(alpha = 0.55f),
                        style = Stroke(width = 1.4.dp.toPx()))
                }
            }

            ColorThemeType.CRIMSON -> {
                // A red eclipse, layered storm clouds and drifting ash distinguish
                // Crimson from Embermire's ground-level lava scene.
                glow(Color(0xFFFF263F), 0.72f, 0.25f, w * 0.42f, 0.34f)
                drawCircle(Color(0xFFB91F38).copy(alpha = 0.72f), w * 0.105f,
                    Offset(w * 0.72f, h * 0.25f))
                drawCircle(Color(0xFFFF8A87).copy(alpha = 0.16f), w * 0.14f,
                    Offset(w * 0.72f, h * 0.25f), style = Stroke(width = 2.dp.toPx()))
                repeat(5) { i ->
                    val cloud = Path().apply {
                        val y = h * (0.38f + i * 0.075f) + sin(xPhase + i) * h * 0.018f
                        moveTo(0f, y)
                        cubicTo(w * 0.25f, y - h * 0.07f, w * 0.58f, y + h * 0.06f, w, y - h * 0.015f)
                    }
                    drawPath(cloud, Color(0xFF4A142B).copy(alpha = 0.22f + i * 0.025f),
                        style = Stroke(width = (8 + i * 3).dp.toPx()))
                }
            }

            ColorThemeType.VELVET_ROSE -> {
                glow(Color(0xFFFF83B7), 0.25f + 0.1f * sin(xPhase), 0.23f, w * 0.65f, 0.27f)
                // Soft rose petals drift diagonally.
                particles.take(34).forEachIndexed { i, p ->
                    val x = ((p.x + yPhase * 0.10f + sin(xPhase + i) * 0.012f) % 1f) * w
                    val y = ((p.y + yPhase * p.speed * 0.45f) % 1f) * h
                    drawOval(Color(0xFFFFA4C8).copy(alpha = p.alpha * 0.58f),
                        Offset(x, y), androidx.compose.ui.geometry.Size(p.radius.dp.toPx() * 2.0f,
                            p.radius.dp.toPx() * 1.1f))
                }
                ridge(listOf(0f to 0.82f, 0.2f to 0.74f, 0.38f to 0.83f,
                    0.62f to 0.72f, 0.82f to 0.80f, 1f to 0.73f), Color(0xFF281725), 0.58f)
            }

            ColorThemeType.MISTWAVE -> {
                repeat(4) { i ->
                    val y = h * (0.42f + i * 0.105f)
                    val wave = Path().apply {
                        moveTo(0f, y)
                        cubicTo(w * 0.25f, y - h * 0.06f * sin(xPhase + i),
                            w * 0.68f, y + h * 0.055f * sin(xPhase + i + 1f), w, y)
                    }
                    drawPath(wave, (if (i % 2 == 0) primary else tertiary).copy(alpha = 0.36f),
                        style = Stroke(width = (2.5f + i) .dp.toPx()))
                }
                repeat(7) { i ->
                    val x = w * ((i * 17 % 100) / 100f)
                    val y = h * (0.25f + ((i * 29 % 60) / 100f))
                    drawCircle(Color.White.copy(alpha = 0.20f),
                        2.dp.toPx() + (i % 3) * 1.dp.toPx(),
                        Offset(x, y - yPhase * h * 0.2f))
                }
                glow(tertiary, 0.48f, 0.34f, w * 0.62f, 0.22f)
            }

            ColorThemeType.GLACIER -> {
                aurora()
                ridge(listOf(0f to 0.74f, 0.19f to 0.43f, 0.30f to 0.62f,
                    0.49f to 0.35f, 0.68f to 0.64f, 0.84f to 0.40f, 1f to 0.73f),
                    Color(0xFF172C43), 0.88f)
                ridge(listOf(0f to 0.86f, 0.23f to 0.62f, 0.42f to 0.84f,
                    0.63f to 0.60f, 0.82f to 0.82f, 1f to 0.65f), Color(0xFF071724), 0.92f)
                glow(Color(0xFFBCEBFF), 0.75f, 0.24f, w * 0.38f, 0.18f)
            }

            ColorThemeType.VERDANTFIELD -> {
                glow(if (themeType == ColorThemeType.VERDANT_DAWN) Color(0xFFFFD28A) else primary,
                    0.72f, 0.20f, w * 0.52f, 0.28f)
                ridge(listOf(0f to 0.72f, 0.18f to 0.60f, 0.38f to 0.76f,
                    0.58f to 0.58f, 0.79f to 0.72f, 1f to 0.57f), Color(0xFF102D24), 0.82f)
                ridge(listOf(0f to 0.88f, 0.24f to 0.74f, 0.45f to 0.89f,
                    0.72f to 0.75f, 1f to 0.87f), Color(0xFF071B16), 0.92f)
                particles.take(28).forEach { p ->
                    val x = p.x * w
                    val y = ((p.y + yPhase * p.speed * 0.2f) % 1f) * h
                    drawCircle(Color(0xFFFFE7A3).copy(alpha = p.alpha * 0.45f),
                        p.radius.dp.toPx(), Offset(x, y))
                }
            }

            ColorThemeType.VERDANT_DAWN -> {
                // Sunrise horizon with expanding golden rays.
                val sunX = w * 0.72f
                val sunY = h * (0.43f - yPhase * 0.08f)
                drawCircle(Color(0xFFFFD58A).copy(alpha = 0.20f), w * 0.25f, Offset(sunX, sunY))
                drawCircle(Color(0xFFFFD58A).copy(alpha = 0.88f), w * 0.075f, Offset(sunX, sunY))
                repeat(9) { i ->
                    val angle = (i - 4) * 0.18f
                    drawLine(Color(0xFFFFD58A).copy(alpha = 0.12f),
                        Offset(sunX, sunY), Offset(sunX + sin(angle) * w * 0.65f, sunY - h * 0.42f),
                        1.5.dp.toPx())
                }
                ridge(listOf(0f to 0.77f, 0.2f to 0.65f, 0.43f to 0.78f,
                    0.66f to 0.62f, 0.84f to 0.76f, 1f to 0.66f), Color(0xFF18382B), 0.78f)
                ridge(listOf(0f to 0.91f, 0.25f to 0.79f, 0.48f to 0.92f,
                    0.74f to 0.78f, 1f to 0.90f), Color(0xFF0B211A), 0.92f)
            }

            ColorThemeType.URBAN_ASH -> {
                glow(tertiary, 0.78f, 0.30f, w * 0.48f, 0.20f)
                // A skyline with moving window lights and slanted rain.
                val buildingColor = Color(0xFF101A2C)
                for (i in 0..11) {
                    val bw = w * (0.045f + (i % 3) * 0.012f)
                    val x = i * w / 11.5f
                    val bh = h * (0.20f + ((i * 19) % 28) / 100f)
                    drawRect(buildingColor, Offset(x, h - bh), androidx.compose.ui.geometry.Size(bw, bh))
                    for (row in 0..3) for (col in 0..1) {
                        val wx = x + bw * (0.25f + col * 0.42f)
                        val wy = h - bh + h * (0.035f + row * 0.045f)
                        drawRect(primary.copy(alpha = 0.25f + ((i + row + col) % 3) * 0.12f),
                            Offset(wx, wy), androidx.compose.ui.geometry.Size(2.dp.toPx(), 3.dp.toPx()))
                    }
                }
                repeat(42) { i ->
                    val x = ((i * 23 % 100) / 100f) * w
                    val y = ((i * 31 / 42f + yPhase * 0.7f) % 1f) * h
                    drawLine(Color(0xFFB8D8FF).copy(alpha = 0.16f), Offset(x, y),
                        Offset(x - 5.dp.toPx(), y + 15.dp.toPx()), 1.dp.toPx())
                }
            }

            ColorThemeType.AURORA -> {
                aurora()
                ridge(listOf(0f to 0.76f, 0.18f to 0.83f, 0.35f to 0.72f,
                    0.54f to 0.87f, 0.73f to 0.66f, 0.88f to 0.80f, 1f to 0.72f),
                    Color(0xFF07151B), 0.86f)
                ridge(listOf(0f to 0.90f, 0.23f to 0.81f, 0.42f to 0.94f,
                    0.66f to 0.82f, 0.84f to 0.91f, 1f to 0.84f), Color(0xFF030B10), 0.95f)
            }

            ColorThemeType.MIDNIGHT -> {
                glow(Color(0xFF7896FF), 0.72f, 0.22f, w * 0.55f, 0.22f)
                // Star field and a softly glowing moon.
                drawCircle(Color(0xFFE4E9FF).copy(alpha = 0.86f), w * 0.055f,
                    Offset(w * 0.76f, h * 0.23f))
                drawCircle(background, w * 0.052f, Offset(w * 0.78f, h * 0.21f))
                ridge(listOf(0f to 0.78f, 0.24f to 0.67f, 0.46f to 0.81f,
                    0.68f to 0.62f, 1f to 0.77f), Color(0xFF10172C), 0.9f)
            }

            ColorThemeType.AMETHYST -> {
                glow(Color(0xFFC9A7FF), 0.50f, 0.40f, w * 0.70f, 0.25f)
                // Faceted crystal spires.
                for (i in 0..6) {
                    val x = w * (0.08f + i * 0.145f)
                    val top = h * (0.48f + (i % 3) * 0.08f)
                    val path = Path().apply {
                        moveTo(x, h * 0.96f)
                        lineTo(x - w * 0.045f, top + h * 0.10f)
                        lineTo(x + w * 0.005f, top)
                        lineTo(x + w * 0.05f, top + h * 0.12f)
                        lineTo(x + w * 0.035f, h * 0.96f)
                        close()
                    }
                    drawPath(path, (if (i % 2 == 0) primary else tertiary).copy(alpha = 0.26f))
                    drawLine(Color.White.copy(alpha = 0.20f), Offset(x + w * 0.005f, top),
                        Offset(x + w * 0.035f, h * 0.96f), 1.dp.toPx())
                }
            }

            ColorThemeType.CUSTOM -> {
                glow(primary, 0.28f, 0.30f, w * 0.66f, 0.20f)
                glow(tertiary, 0.78f, 0.58f, w * 0.48f, 0.14f)
            }

            ColorThemeType.DYNAMIC -> {
                glow(primary, 0.28f + 0.12f * sin(xPhase), 0.28f, w * 0.68f, 0.26f)
                glow(tertiary, 0.78f, 0.56f + 0.06f * sin(xPhase), w * 0.50f, 0.16f)
                aurora()
            }
        }

        // Theme-specific ambient particles. Custom and dynamic themes use a
        // restrained star/dust field so their user/system colours stay dominant.
        val particleColor = when (themeType) {
            ColorThemeType.EMBERMIRE -> Color(0xFFFFB16B)
            ColorThemeType.CRIMSON -> Color(0xFFFF8290)
            ColorThemeType.VELVET_ROSE -> Color(0xFFFFC4D9)
            ColorThemeType.MISTWAVE -> Color(0xFFB7F4FF)
            ColorThemeType.VERDANTFIELD -> Color(0xFFD7F6A5)
            ColorThemeType.VERDANT_DAWN -> Color(0xFFFFE3A5)
            ColorThemeType.AMETHYST -> Color(0xFFE9D7FF)
            else -> Color.White
        }
        when (themeType) {
            ColorThemeType.EMBERMIRE -> particles.take(42).forEachIndexed { index, p ->
                val x = (p.x + sin(xPhase + index) * 0.018f).coerceIn(0f, 1f) * w
                val y = ((p.y - yPhase * p.speed * 0.72f + 1f) % 1f) * h
                drawCircle(Color(0xFFFF9A4D).copy(alpha = p.alpha * 0.62f),
                    p.radius.dp.toPx(), Offset(x, y))
            }
            ColorThemeType.CRIMSON -> particles.take(30).forEachIndexed { index, p ->
                val x = ((p.x + yPhase * p.speed * 0.10f) % 1f) * w
                val y = ((p.y + yPhase * p.speed * 0.35f) % 1f) * h
                drawOval(Color(0xFFFF8290).copy(alpha = p.alpha * 0.42f),
                    Offset(x, y), androidx.compose.ui.geometry.Size(2.dp.toPx(), 4.dp.toPx()))
            }
            ColorThemeType.MIDNIGHT, ColorThemeType.AURORA -> particles.take(38).forEachIndexed { index, p ->
                val twinkle = (0.35f + 0.65f * sin(xPhase * 0.35f + index * 1.9f).let { kotlin.math.abs(it) })
                val x = p.x * w
                val y = p.y * h
                drawCircle(Color(0xFFE2EEFF).copy(alpha = p.alpha * twinkle * 0.52f),
                    (p.radius * 0.7f).dp.toPx(), Offset(x, y))
            }
            ColorThemeType.AMETHYST -> particles.take(20).forEachIndexed { index, p ->
                val x = (p.x + sin(xPhase * 0.45f + index) * 0.012f) * w
                val y = ((p.y - yPhase * p.speed * 0.12f + 1f) % 1f) * h
                drawCircle(Color(0xFFE9D7FF).copy(alpha = p.alpha * 0.30f),
                    (p.radius * 0.65f).dp.toPx(), Offset(x, y))
            }
            else -> Unit
        }

        // A slow moving light current gives every scene visible motion,
        // including themes whose main landmark (moon, sun or crystals) is static.
        val driftColor = when (themeType) {
            ColorThemeType.EMBERMIRE -> Color(0xFFFFA45C)
            ColorThemeType.CRIMSON -> Color(0xFFFF718A)
            ColorThemeType.VELVET_ROSE -> Color(0xFFFFB8D0)
            ColorThemeType.MISTWAVE -> Color(0xFFB5F5FF)
            ColorThemeType.GLACIER, ColorThemeType.AURORA -> Color(0xFFB9F5FF)
            ColorThemeType.VERDANTFIELD -> Color(0xFFD6F6A5)
            ColorThemeType.VERDANT_DAWN -> Color(0xFFFFD58A)
            ColorThemeType.URBAN_ASH -> Color(0xFF9CCBFF)
            ColorThemeType.MIDNIGHT -> Color(0xFFDCE6FF)
            ColorThemeType.AMETHYST -> Color(0xFFE2C5FF)
            else -> primary
        }
        repeat(18) { index ->
            val seed = particles[index]
            val travel = (xPhase / (2f * PI.toFloat()) * (0.10f + seed.speed * 0.10f))
            val x = ((seed.x + travel + 1f) % 1f) * w
            val bob = sin(xPhase * 0.55f + index * 1.31f) * h * 0.012f
            val y = (seed.y * h + bob + yPhase * h * 0.025f) % h
            val pulse = 0.55f + 0.45f * kotlin.math.abs(
                sin(xPhase * 0.42f + index * 0.83f)
            )
            drawCircle(
                color = driftColor.copy(alpha = seed.alpha * 0.22f * pulse),
                radius = (seed.radius * 0.75f).dp.toPx(),
                center = Offset(x, y)
            )
        }

        // A faint diagonal sheen travels across the scene without washing out
        // the theme artwork or foreground controls.
        val sheenX = ((horizontalPhase.value * 1.35f) - 0.18f) * w
        val sheen = Path().apply {
            moveTo(sheenX, 0f)
            lineTo(sheenX + w * 0.16f, 0f)
            lineTo(sheenX - w * 0.10f, h)
            lineTo(sheenX - w * 0.26f, h)
            close()
        }
        drawPath(
            sheen,
            Brush.horizontalGradient(
                colors = listOf(Color.Transparent, driftColor.copy(alpha = 0.035f), Color.Transparent),
                startX = sheenX - w * 0.26f,
                endX = sheenX + w * 0.16f
            )
        )

        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = if (isDark) 0.16f else 0.025f),
                    Color.Transparent,
                    Color.Black.copy(alpha = if (isDark) 0.16f else 0.025f)
                )
            )
        )
    }
}
