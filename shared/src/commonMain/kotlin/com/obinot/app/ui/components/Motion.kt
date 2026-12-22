package com.obinot.app.ui.components

import androidx.compose.animation.core.AnimationConstants
import androidx.compose.animation.core.DurationBasedAnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.KeyframesSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.runtime.compositionLocalOf

/**
 * true cuando el usuario pidió "Reducir animaciones" en Ajustes → Apariencia
 * (o el sistema tiene las animaciones desactivadas).
 */
val LocalReduceMotion = compositionLocalOf { false }

/**
 * Espejo global de [LocalReduceMotion] para los wrappers de specs de abajo.
 * Se actualiza desde el root de la app con un SideEffect.
 */
object ReduceMotionOverride {
    // Leído desde composición/UI en cada frame; un boolean simple alcanza y es
    // portable a iOS (kotlin.concurrent.Volatile no está en commonMain).
    var enabled: Boolean = false
}

// ============================================================
// Wrappers de specs de animación: si "Reducir animaciones" está
// activo, todas las animaciones con spec explícita pasan a snap
// (sin duración) en cualquier pantalla, sin tocar cada call site.
// ============================================================

fun <T> tween(
    durationMillis: Int = AnimationConstants.DefaultDurationMillis,
    delayMillis: Int = 0,
    easing: Easing = FastOutSlowInEasing
): DurationBasedAnimationSpec<T> =
    if (ReduceMotionOverride.enabled) snap()
    else androidx.compose.animation.core.tween(durationMillis, delayMillis, easing)

fun <T> spring(
    dampingRatio: Float = Spring.DampingRatioNoBouncy,
    stiffness: Float = Spring.StiffnessMedium,
    visibilityThreshold: T? = null
): FiniteAnimationSpec<T> =
    if (ReduceMotionOverride.enabled) snap()
    else androidx.compose.animation.core.spring(dampingRatio, stiffness, visibilityThreshold)

fun <T> keyframes(init: KeyframesSpec.KeyframesSpecConfig<T>.() -> Unit): FiniteAnimationSpec<T> =
    if (ReduceMotionOverride.enabled) snap()
    else androidx.compose.animation.core.keyframes(init)

fun <T> snap(delayMillis: Int = 0): SnapSpec<T> =
    androidx.compose.animation.core.snap(delayMillis)

fun <T> infiniteRepeatable(
    animation: DurationBasedAnimationSpec<T>,
    repeatMode: RepeatMode = RepeatMode.Restart,
    initialStartOffset: StartOffset = StartOffset(0)
): InfiniteRepeatableSpec<T> =
    androidx.compose.animation.core.infiniteRepeatable(
        // OJO: infiniteRepeatable NO acepta una animación de duración 0
        // (snap) — crashea con IllegalArgumentException. Con reduce motion
        // usamos una duración enorme para que el valor quede prácticamente
        // congelado (y los call sites que ya leen LocalReduceMotion pintan
        // el estado estático igual).
        if (ReduceMotionOverride.enabled) {
            androidx.compose.animation.core.tween<T>(durationMillis = 600_000, easing = LinearEasing)
        } else animation,
        repeatMode,
        initialStartOffset
    )
