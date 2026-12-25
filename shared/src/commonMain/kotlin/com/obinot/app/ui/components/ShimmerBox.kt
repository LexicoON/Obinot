package com.obinot.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp

// ============================================================
// Shimmer placeholder
// ============================================================

/**
 * Placeholder de carga con barrido de luz tintado del tema (surfaceVariant +
 * primary). Usa drawWithCache: el brush se construye una vez por tamaño y el
 * frame solo traslada el canvas (sin allocations por frame).
 */
@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    val reduceMotion = LocalReduceMotion.current
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val progressState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(ObinotMotion.SHIMMER, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )

    val base = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f)
    val highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
    val midTone = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .drawWithCache {
                val bandWidth = (size.width * 0.55f).coerceAtLeast(48f)
                val brush = Brush.linearGradient(
                    colors = listOf(base, midTone, highlight, midTone, base),
                    start = Offset.Zero,
                    end = Offset(bandWidth, bandWidth * 0.65f)
                )
                onDrawBehind {
                    drawRect(color = base)
                    val p = if (reduceMotion) 0.35f else progressState.value
                    val x = -bandWidth + p * (size.width + bandWidth)
                    translate(left = x) {
                        drawRect(brush = brush, size = Size(bandWidth, size.height))
                    }
                }
            }
    )
}
