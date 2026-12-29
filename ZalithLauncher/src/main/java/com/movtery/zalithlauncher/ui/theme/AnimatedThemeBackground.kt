/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.random.Random

private data class SnowParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val alpha: Float,
)

/**
 * Full-screen animated scenery, drawn behind launcher content.
 *
 * The palette follows the active Material theme, so the same scene adapts to
 * every colour theme instead of hard-coding the aurora's green palette.
 */
@Composable
fun AnimatedThemeBackground(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "ScenicTheme")

    val auroraDrift by transition.animateFloat(
        initialValue = -0.08f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "AuroraDrift",
    )
    val auroraPulse by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "AuroraPulse",
    )
    val snowPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "SnowFall",
    )

    val particles = remember {
        val random = Random(7419)
        List(72) {
            SnowParticle(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = 1.2f + random.nextFloat() * 3.1f,
                speed = 0.45f + random.nextFloat() * 1.25f,
                alpha = 0.24f + random.nextFloat() * 0.48f,
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val base = colors.background
        val primary = colors.primary
        val secondary = colors.secondary
        val tertiary = colors.tertiary

        drawRect(
            brush = Brush.verticalGradient(
                0f to base.copy(alpha = 0.96f),
                0.52f to base,
                1f to base.copy(alpha = 0.98f),
                endY = height,
            ),
        )

        // Three broad, overlapping aurora curtains move slowly across the sky.
        drawAuroraCurtain(
            top = height * (0.10f + auroraDrift),
            bottom = height * 0.47f,
            offset = auroraDrift,
            color = primary,
            secondary = secondary,
            alpha = 0.66f * auroraPulse,
        )
        drawAuroraCurtain(
            top = height * (0.17f - auroraDrift * 0.55f),
            bottom = height * 0.55f,
            offset = -auroraDrift * 0.72f,
            color = secondary,
            secondary = tertiary,
            alpha = 0.36f * auroraPulse,
        )
        drawAuroraCurtain(
            top = height * (0.05f + auroraDrift * 0.4f),
            bottom = height * 0.34f,
            offset = auroraDrift * 1.35f,
            color = tertiary,
            secondary = primary,
            alpha = 0.23f * auroraPulse,
        )

        // Distant ridge and foreground mountain silhouettes.
        val distantRidge = Path().apply {
            moveTo(0f, height * 0.67f)
            lineTo(width * 0.20f, height * 0.77f)
            lineTo(width * 0.36f, height * 0.70f)
            lineTo(width * 0.53f, height * 0.79f)
            lineTo(width * 0.72f, height * 0.65f)
            lineTo(width, height * 0.74f)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(distantRidge, base.copy(alpha = 0.72f))

        val foreground = Path().apply {
            moveTo(0f, height * 0.82f)
            lineTo(width * 0.22f, height * 0.91f)
            lineTo(width * 0.43f, height * 0.84f)
            lineTo(width * 0.63f, height * 0.94f)
            lineTo(width * 0.82f, height * 0.83f)
            lineTo(width, height * 0.89f)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(
            path = foreground,
            brush = Brush.verticalGradient(
                listOf(base.copy(alpha = 0.82f), base, base),
                startY = height * 0.80f,
                endY = height,
            ),
        )

        // Snowfall is deterministic, lightweight, and moves only while this
        // screen is composed; lifecycle-aware animation is handled by Compose.
        particles.forEach { particle ->
            val y = ((particle.y + snowPhase * particle.speed) % 1f) * height
            val sway = kotlin.math.sin((snowPhase * 6.28318f) + particle.y * 9f) * 5f
            drawCircle(
                color = Color.White.copy(alpha = particle.alpha),
                radius = particle.radius,
                center = Offset(particle.x * width + sway, y),
            )
        }
    }
}

private fun DrawScope.drawAuroraCurtain(
    top: Float,
    bottom: Float,
    offset: Float,
    color: Color,
    secondary: Color,
    alpha: Float,
) {
    val width = size.width
    val height = size.height
    val shift = width * offset
    val curtain = Path().apply {
        moveTo(-width * 0.12f + shift, top + height * 0.10f)
        cubicTo(
            width * 0.16f + shift, top - height * 0.12f,
            width * 0.31f + shift, top + height * 0.04f,
            width * 0.48f + shift, top + height * 0.02f,
        )
        cubicTo(
            width * 0.68f + shift, top - height * 0.02f,
            width * 0.78f + shift, top + height * 0.17f,
            width * 1.12f + shift, top + height * 0.08f,
        )
        lineTo(width * 1.12f + shift, bottom)
        cubicTo(
            width * 0.78f + shift, bottom - height * 0.10f,
            width * 0.60f + shift, bottom + height * 0.04f,
            width * 0.42f + shift, bottom - height * 0.01f,
        )
        cubicTo(
            width * 0.20f + shift, bottom - height * 0.07f,
            width * 0.10f + shift, bottom + height * 0.03f,
            -width * 0.12f + shift, bottom - height * 0.02f,
        )
        close()
    }

    drawPath(
        path = curtain,
        brush = Brush.verticalGradient(
            colors = listOf(
                color.copy(alpha = alpha * 0.10f),
                color.copy(alpha = alpha),
                secondary.copy(alpha = alpha * 0.60f),
                Color.Transparent,
            ),
            startY = top,
            endY = bottom,
        ),
    )
}
