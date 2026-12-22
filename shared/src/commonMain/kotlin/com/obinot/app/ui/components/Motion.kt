package com.obinot.app.ui.components

import androidx.compose.runtime.compositionLocalOf

/**
 * true cuando el usuario pidió "Reducir animaciones" en Ajustes → Apariencia.
 * Las animaciones decorativas (loops infinitos) deben quedarse quietas.
 */
val LocalReduceMotion = compositionLocalOf { false }
