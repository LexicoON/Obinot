package com.obinot.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Estado de la tarea; cada fase tiene su propia animación pasiva. */
enum class LoadPhase { COMPRESSING, TRANSCRIBING, PROCESSING, CHATTING }

/**
 * Familia visual única de Obinot para estados de carga / pensamiento.
 *
 * Mismo lenguaje en las cuatro fases: trazos gruesos con extremos redondeados,
 * geometría circular, colores del tema (primary/secondary/tertiary) y un timing
 * continuo. Sin spinners Material genéricos.
 *
 *  - COMPRESSING: anillos que se contraen hacia el núcleo (se "aprieta" el audio).
 *  - TRANSCRIBING: barras cápsula que respiran con la transcripción.
 *  - PROCESSING: núcleo con halo + tres chispas orbitando con estela (IA pensando).
 *  - CHATTING: tres puntos en cascada (chat / escritura).
 *
 * Un único InfiniteTransition por instancia y un Canvas sin allocations por frame.
 * Con [LocalReduceMotion] activo, cada fase muestra un fotograma estático legible.
 */
@Composable
fun PhaseLoader(
    phase: LoadPhase,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color? = null
) {
    val reduceMotion = LocalReduceMotion.current
    val t = rememberInfiniteTransition(label = "phase_loader")
    val animatedP by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(
                when (phase) {
                    LoadPhase.COMPRESSING -> 1400
                    LoadPhase.TRANSCRIBING -> 1000
                    LoadPhase.PROCESSING -> 2400
                    LoadPhase.CHATTING -> 900
                },
                easing = LinearEasing
            ),
            RepeatMode.Restart
        ),
        label = "phase_p"
    )
    val p = if (reduceMotion) {
        when (phase) {
            LoadPhase.COMPRESSING -> 0.55f
            LoadPhase.TRANSCRIBING -> 0.50f
            LoadPhase.PROCESSING -> 0.12f
            LoadPhase.CHATTING -> 0.50f
        }
    } else animatedP

    val scheme = MaterialTheme.colorScheme
    // Si se pasa tint, la animación queda monocroma (útil sobre botones/colores propios).
    val primary = tint ?: scheme.primary
    val secondary = tint ?: scheme.secondary
    val tertiary = tint ?: scheme.tertiary

    Canvas(modifier = modifier.size(size)) {
        val c = center
        val r = this.size.minDimension / 2f
        when (phase) {
            LoadPhase.COMPRESSING -> {
                val stroke = r * 0.10f
                for (i in 0 until 3) {
                    val q = (p + i / 3f) % 1f
                    val radius = r * (1f - q * 0.92f)
                    drawCircle(
                        color = (if (i == 1) secondary else primary).copy(alpha = 0.14f + 0.66f * q),
                        radius = radius,
                        center = c,
                        style = Stroke(width = stroke)
                    )
                }
                drawCircle(primary, radius = r * 0.13f, center = c)
            }
            LoadPhase.TRANSCRIBING -> {
                val bars = 5
                val slot = this.size.width / (bars * 2f)
                val w = slot * 1.15f
                val top = c.y
                for (i in 0 until bars) {
                    val wave = sin(2f * PI.toFloat() * (p + i * 0.17f))
                    val h = this.size.height * (0.28f + 0.62f * (0.5f + 0.5f * wave))
                    val x = slot * (2 * i + 0.5f)
                    drawRoundRect(
                        color = if (i % 2 == 0) primary else tertiary,
                        topLeft = Offset(x, top - h / 2f),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(w / 2f, w / 2f)
                    )
                }
            }
            LoadPhase.PROCESSING -> {
                val breathe = 0.88f + 0.12f * sin(2f * PI.toFloat() * p)
                // Halo del núcleo
                drawCircle(secondary.copy(alpha = 0.16f), radius = r * 0.38f * breathe, center = c)
                drawCircle(
                    color = primary.copy(alpha = 0.30f),
                    radius = r * 0.24f * breathe,
                    center = c,
                    style = Stroke(width = r * 0.075f)
                )
                drawCircle(primary.copy(alpha = 0.9f), radius = r * 0.085f, center = c)
                // Tres chispas orbitando con estela (misma familia que los sparkles ambientales)
                val orbit = r * 0.74f * breathe
                for (i in 0 until 3) {
                    val baseAngle = 2f * PI.toFloat() * (p + i / 3f)
                    val cometColor = if (i % 2 == 0) primary else tertiary
                    for (k in 0 until 3) {
                        val ang = baseAngle - k * 0.26f
                        val dotR = r * (0.115f - k * 0.026f)
                        val a = 1f - k * 0.30f
                        drawCircle(
                            color = cometColor.copy(alpha = a),
                            radius = dotR,
                            center = Offset(
                                c.x + orbit * cos(ang),
                                c.y + orbit * sin(ang)
                            )
                        )
                    }
                }
            }
            LoadPhase.CHATTING -> {
                val dotRadius = r * 0.15f
                val span = r * 1.12f
                for (i in 0 until 3) {
                    val q = (p + i * 0.16f) % 1f
                    val bounce = sin(PI.toFloat() * q).coerceAtLeast(0f)
                    drawCircle(
                        color = primary.copy(alpha = 0.42f + 0.58f * (0.35f + 0.65f * bounce)),
                        radius = dotRadius * (0.90f + 0.16f * bounce),
                        center = Offset(
                            c.x + (i - 1) * (span * 0.5f),
                            c.y - r * 0.42f * bounce * 0.85f
                        )
                    )
                }
            }
        }
    }
}
