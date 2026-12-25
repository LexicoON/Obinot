package com.obinot.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.obinot.app.resources.Res
import com.obinot.app.resources.fraunces_bold
import com.obinot.app.resources.fraunces_extrabold
import com.obinot.app.resources.fraunces_semibold
import com.obinot.app.resources.lexend_bold
import com.obinot.app.resources.lexend_medium
import com.obinot.app.resources.lexend_regular
import com.obinot.app.resources.lexend_semibold
import org.jetbrains.compose.resources.Font

/**
 * Tipografía de Obinot:
 *  - Lexend (cuerpo, UI, etiquetas): diseñada para lectura, alta legibilidad.
 *  - Fraunces (títulos y portadas): serif editorial expresiva.
 *
 * Las fuentes se cargan desde `composeResources/font` (OFL, ver NOTICE).
 */
@Composable
fun obinotTypography(): Typography {
    val lexend = FontFamily(
        Font(Res.font.lexend_regular, FontWeight.Normal),
        Font(Res.font.lexend_medium, FontWeight.Medium),
        Font(Res.font.lexend_semibold, FontWeight.SemiBold),
        Font(Res.font.lexend_bold, FontWeight.Bold),
    )
    val fraunces = FontFamily(
        Font(Res.font.fraunces_semibold, FontWeight.SemiBold),
        Font(Res.font.fraunces_bold, FontWeight.Bold),
        Font(Res.font.fraunces_extrabold, FontWeight.ExtraBold),
    )

    return Typography(
        displayLarge = TextStyle(
            fontFamily = fraunces,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 64.sp,
            lineHeight = 72.sp,
            letterSpacing = (-1.5).sp,
        ),
        displayMedium = TextStyle(
            fontFamily = fraunces,
            fontWeight = FontWeight.Bold,
            fontSize = 52.sp,
            lineHeight = 60.sp,
            letterSpacing = (-1.0).sp,
        ),
        displaySmall = TextStyle(
            fontFamily = fraunces,
            fontWeight = FontWeight.Bold,
            fontSize = 44.sp,
            lineHeight = 52.sp,
            letterSpacing = (-0.5).sp,
        ),
        headlineLarge = TextStyle(
            fontFamily = fraunces,
            fontWeight = FontWeight.Bold,
            fontSize = 40.sp,
            lineHeight = 48.sp,
            letterSpacing = (-0.4).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = fraunces,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.5).sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = fraunces,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            lineHeight = 34.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = fraunces,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = (-0.2).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = lexend,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            lineHeight = 24.sp,
        ),
        titleSmall = TextStyle(
            fontFamily = lexend,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = lexend,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = lexend,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.1.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = lexend,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.1.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = lexend,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = lexend,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = lexend,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
    )
}
