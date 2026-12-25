package com.obinot.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/**
 * Onda de grabación de Obinot: cinco cápsulas que respiran con el volumen.
 *
 * El gradiente primary→tertiary→primary se desplaza combinando un ciclo pasivo
 * (~4 s) con el volumen animado (spring). Render con `drawWithCache`: el brush
 * y las métricas se calculan una vez por tamaño; el draw por frame no asigna
 * objetos y solo lee los estados animados (sin recomponer).
 */
@Composable
fun AudioWaveform(
    amplitude: Float,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val boostedAmplitude = (amplitude * 2.5f).coerceIn(0f, 1f)

    val animatedAmplitude = remember { Animatable(0f) }
    LaunchedEffect(boostedAmplitude) {
        animatedAmplitude.animateTo(
            boostedAmplitude,
            spring(stiffness = Spring.StiffnessMedium)
        )
    }

    val reduceMotion = LocalReduceMotion.current
    val infinite = rememberInfiniteTransition(label = "waveform_passive")
    val passivePhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveform_passive_phase"
    )
    val weights = remember { floatArrayOf(0.5f, 0.9f, 1.0f, 0.8f, 0.6f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp)
            .drawWithCache {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val barWidth = 36.dp.toPx()
                val gap = 12.dp.toPx()
                val baseHeight = 16.dp.toPx()
                val totalWaveWidth = (5 * barWidth) + (4 * gap)
                val startX = (canvasWidth - totalWaveWidth) / 2f
                val gradient = Brush.linearGradient(
                    colors = listOf(primary, tertiary, primary),
                    start = Offset(-canvasWidth * 0.62f, 0f),
                    end = Offset(canvasWidth * 1.62f, 0f)
                )
                onDrawBehind {
                    val amp = animatedAmplitude.value
                    val passivePhase = if (reduceMotion) 0.5f else passivePhaseState.value
                    val centerY = canvasHeight / 2f
                    val shift = (passivePhase - 0.5f) * canvasWidth * 0.4f + amp * canvasWidth * 0.35f
                    translate(left = shift) {
                        for (i in 0 until 5) {
                            val x = startX + (i * (barWidth + gap))
                            val variation = if (amp > 0.05f) {
                                (sin(i * 1.5f + amp * 10f) * 0.15f) + 0.85f
                            } else 1f
                            val dynamicHeight = if (amp > 0f) {
                                baseHeight + (amp * (canvasHeight - baseHeight) * weights[i] * variation)
                            } else baseHeight
                            val finalHeight = dynamicHeight.coerceIn(baseHeight, canvasHeight)
                            drawRoundRect(
                                brush = gradient,
                                topLeft = Offset(x - shift, centerY - finalHeight / 2f),
                                size = Size(barWidth, finalHeight),
                                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                            )
                        }
                    }
                }
            }
    )
}
