package com.obinot.app.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.ui.unit.IntOffset

/**
 * Tokens de movimiento de Obinot ("Ink & Spark").
 *
 * Una sola familia para toda la app: duraciones cortas para feedback,
 * eased-out exponencial para entradas y springs suaves para gestos.
 * Las specs pasan por los wrappers de Motion.kt, así que [LocalReduceMotion]
 * las convierte en snap automáticamente.
 */
object ObinotMotion {
    const val FAST = 160
    const val MEDIUM = 280
    const val SLOW = 480
    const val SHIMMER = 1100
    const val AMBIENT = 14000

    /** Curva de salida exponencial: rápida al entrar, larga cola de reposo. */
    val ExpressiveEase: Easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

    /** Curva estándar Material para cambios de estado y color. */
    val StandardEase: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** Resorte para feedback táctil (press / icon scale). */
    fun <T> softSpring(visibilityThreshold: T? = null): FiniteAnimationSpec<T> =
        spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow, visibilityThreshold)

    /** Resorte corto con un toque de rebote para selección de elementos. */
    fun <T> selectSpring(visibilityThreshold: T? = null): FiniteAnimationSpec<T> =
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium, visibilityThreshold)

    /** Resorte de asentamiento para superficies / transiciones de layout. */
    fun settleSpring(): FiniteAnimationSpec<IntOffset> =
        spring(Spring.DampingRatioNoBouncy, Spring.StiffnessLow, IntOffset.VisibilityThreshold)
}
