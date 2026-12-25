package com.obinot.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Borde hairline para tarjetas y filas: da estructura y define el borde de la
 * superficie en modo claro y oscuro sin competir con el contenido ni con la
 * elevación tonal. Usar en superficies interactivas con fondo `surface`.
 */
@Composable
fun Modifier.hairlineBorder(shape: Shape): Modifier =
    border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), shape)
