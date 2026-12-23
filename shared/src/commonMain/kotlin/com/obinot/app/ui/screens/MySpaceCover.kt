@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.obinot.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obinot.app.resources.Res
import com.obinot.app.resources.atkinson_hyperlegible_bold
import com.obinot.app.resources.atkinson_hyperlegible_regular
import com.obinot.app.resources.bricolage_grotesque_bold
import com.obinot.app.resources.bricolage_grotesque_regular
import com.obinot.app.resources.fraunces_bold
import com.obinot.app.resources.fraunces_extrabold
import com.obinot.app.resources.fraunces_regular
import com.obinot.app.resources.fraunces_semibold
import com.obinot.app.resources.gabarito_bold
import com.obinot.app.resources.gabarito_regular
import com.obinot.app.resources.instrument_serif
import com.obinot.app.resources.jetbrains_mono_bold
import com.obinot.app.resources.jetbrains_mono_regular
import com.obinot.app.resources.lexend_bold
import com.obinot.app.resources.lexend_medium
import com.obinot.app.resources.lexend_regular
import com.obinot.app.resources.lexend_semibold
import com.obinot.app.resources.literata_regular
import com.obinot.app.resources.literata_semibold
import com.obinot.app.resources.press_start_2p
import com.obinot.app.resources.story_script
import com.obinot.app.resources.vt323
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.Font
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Portada de una nota de MySpace: patrón de fondo, paleta y fuente del título. */
@Serializable
data class MySpaceCover(
    val pattern: Int = 0,
    val palette: Int = 0,
    val font: Int = 0
)

private val COVER_JSON = Json { ignoreUnknownKeys = true; encodeDefaults = true }

fun MySpaceCover.toJson(): String = COVER_JSON.encodeToString(MySpaceCover.serializer(), this)

/** Portada aleatoria para notas nuevas (evita que todas se vean iguales). */
fun randomMySpaceCover(random: Random = Random.Default): MySpaceCover = MySpaceCover(
    pattern = random.nextInt(COVER_PATTERN_COUNT),
    palette = random.nextInt(COVER_PALETTE_COUNT),
    font = random.nextInt(COVER_FONT_NAMES.size)
)

fun parseMySpaceCover(json: String?): MySpaceCover {
    if (json.isNullOrBlank()) return MySpaceCover()
    return runCatching { COVER_JSON.decodeFromString(MySpaceCover.serializer(), json) }
        .getOrDefault(MySpaceCover())
}

/** Cantidad de patrones disponibles (0..PATTERN_COUNT-1). */
const val COVER_PATTERN_COUNT = 6
/** Cantidad de paletas disponibles. */
const val COVER_PALETTE_COUNT = 6
/** Nombres de fuentes para el selector de portada. */
val COVER_FONT_NAMES = listOf(
    "Fraunces", "Instrument Serif", "Bricolage", "Gabarito",
    "Story Script", "JetBrains Mono", "Press Start 2P", "VT323"
)

data class CoverPalette(
    val top: Color,
    val bottom: Color,
    val ink: Color,
    val accent: Color
)

val COVER_PALETTES = listOf(
    // Lavanda
    CoverPalette(Color(0xFFEDE7FF), Color(0xFFB7A4FF), Color(0xFF1B1430), Color(0xFF3B2A6B)),
    // Menta
    CoverPalette(Color(0xFFD8F5EC), Color(0xFF8ADBC6), Color(0xFF0D2B24), Color(0xFF0F5B4C)),
    // Melocotón
    CoverPalette(Color(0xFFFFE9E3), Color(0xFFFFB8A5), Color(0xFF3A1418), Color(0xFF8A2E36)),
    // Cian oscuro
    CoverPalette(Color(0xFF12202A), Color(0xFF0C3D4C), Color(0xFFEAF6FF), Color(0xFF22D3EE)),
    // Negro cálido
    CoverPalette(Color(0xFF1B1B1B), Color(0xFF2E2A26), Color(0xFFF7F1E6), Color(0xFFE9B45B)),
    // Papel
    CoverPalette(Color(0xFFF7F3EA), Color(0xFFE2D8C6), Color(0xFF2A241C), Color(0xFF6B5A44))
)

/** Fuentes disponibles para el cuerpo de las notas de MySpace (lectura y edición). */
val MYSPACE_READING_FONT_NAMES = listOf(
    "Lexend", "Fraunces", "Bricolage", "Gabarito",
    "Atkinson Hyperlegible", "JetBrains Mono", "Literata"
)

@Composable
fun mySpaceReadingFontFamily(fontId: Int): FontFamily {
    val loaded = when (fontId) {
        1 -> listOf(
            Font(Res.font.fraunces_regular, FontWeight.Normal),
            Font(Res.font.fraunces_semibold, FontWeight.SemiBold),
            Font(Res.font.fraunces_bold, FontWeight.Bold),
            Font(Res.font.fraunces_extrabold, FontWeight.ExtraBold)
        )
        2 -> listOf(
            Font(Res.font.bricolage_grotesque_regular, FontWeight.Normal),
            Font(Res.font.bricolage_grotesque_bold, FontWeight.Bold)
        )
        3 -> listOf(
            Font(Res.font.gabarito_regular, FontWeight.Normal),
            Font(Res.font.gabarito_bold, FontWeight.Bold)
        )
        4 -> listOf(
            Font(Res.font.atkinson_hyperlegible_regular, FontWeight.Normal),
            Font(Res.font.atkinson_hyperlegible_bold, FontWeight.Bold)
        )
        5 -> listOf(
            Font(Res.font.jetbrains_mono_regular, FontWeight.Normal),
            Font(Res.font.jetbrains_mono_bold, FontWeight.Bold)
        )
        6 -> listOf(
            Font(Res.font.literata_regular, FontWeight.Normal),
            Font(Res.font.literata_semibold, FontWeight.SemiBold)
        )
        else -> listOf(
            Font(Res.font.lexend_regular, FontWeight.Normal),
            Font(Res.font.lexend_medium, FontWeight.Medium),
            Font(Res.font.lexend_semibold, FontWeight.SemiBold),
            Font(Res.font.lexend_bold, FontWeight.Bold)
        )
    }
    return remember(fontId, loaded) { FontFamily(loaded) }
}

@Composable
fun coverFontFamily(fontId: Int): FontFamily {
    val font = when (fontId) {
        1 -> Font(Res.font.instrument_serif, FontWeight.Normal)
        2 -> Font(Res.font.bricolage_grotesque_bold, FontWeight.Normal)
        3 -> Font(Res.font.gabarito_bold, FontWeight.Normal)
        4 -> Font(Res.font.story_script, FontWeight.Normal)
        5 -> Font(Res.font.jetbrains_mono_bold, FontWeight.Normal)
        6 -> Font(Res.font.press_start_2p, FontWeight.Normal)
        7 -> Font(Res.font.vt323, FontWeight.Normal)
        else -> Font(Res.font.fraunces_bold, FontWeight.Normal)
    }
    return remember(fontId, font) { FontFamily(font) }
}

/** Fondo + patrón + título autoajustado de una portada de MySpace. */
@Composable
fun MySpaceCoverArt(
    text: String,
    cover: MySpaceCover,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(26.dp),
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    showPattern: Boolean = true,
    showText: Boolean = true
) {
    val palette = COVER_PALETTES[cover.palette.mod(COVER_PALETTES.size)]
    val font = coverFontFamily(cover.font)
    val interactionSource = remember { MutableInteractionSource() }
    val base = modifier
        .clip(shape)
        .background(Brush.linearGradient(listOf(palette.top, palette.bottom)))
    val clickableModifier = if (onClick != null || onLongClick != null) {
        base.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClickLabel = onClickLabel,
            onLongClick = onLongClick,
            onClick = { onClick?.invoke() }
        )
    } else base

    Box(modifier = clickableModifier) {
        if (showPattern) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCoverPattern(cover.pattern, palette)
            }
        }
        if (showText) {
            Box(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                AutoSizeCoverTitle(
                    text = text,
                    fontFamily = font,
                    color = palette.ink,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/** Ajusta el tamaño del título de portada para que entre lo más grande posible. */
@Composable
fun AutoSizeCoverTitle(
    text: String,
    fontFamily: FontFamily,
    color: Color,
    modifier: Modifier = Modifier,
    maxFontSizeSp: Float = 40f,
    minFontSizeSp: Float = 11f
) {
    BoxWithConstraints(modifier = modifier) {
        val measurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val maxWidthPx = with(density) { maxWidth.toPx() }.toInt().coerceAtLeast(1)
        val maxHeightPx = with(density) { maxHeight.toPx() }.toInt().coerceAtLeast(1)

        val fontSize = remember(text, fontFamily, maxWidthPx, maxHeightPx, maxFontSizeSp, minFontSizeSp) {
            var size = maxFontSizeSp
            var chosen = minFontSizeSp
            while (size >= minFontSizeSp) {
                val result = measurer.measure(
                    text = text,
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = size.sp,
                        lineHeight = (size * 1.04f).sp
                    ),
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 5,
                    constraints = Constraints(maxWidth = maxWidthPx)
                )
                if (result.size.height <= maxHeightPx && !result.hasVisualOverflow) {
                    chosen = size
                    break
                }
                size -= 1f
            }
            chosen
        }

        Text(
            text = text,
            color = color,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize.sp,
            lineHeight = (fontSize * 1.04f).sp,
            maxLines = 5,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxSize()
        )
    }
}

private fun DrawScope.drawCoverPattern(pattern: Int, palette: CoverPalette) {
    val w = size.width
    val h = size.height
    val accent = palette.accent
    when (pattern.mod(COVER_PATTERN_COUNT)) {
        0 -> {
            // Puntos
            val step = w / 12f
            var y = step / 2f
            while (y < h) {
                var x = step / 2f
                while (x < w) {
                    drawCircle(accent.copy(alpha = 0.22f), radius = step * 0.09f, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }
        1 -> {
            // Rayas diagonales
            val gap = w / 9f
            var x = -h
            while (x < w + h) {
                drawLine(
                    color = accent.copy(alpha = 0.16f),
                    start = Offset(x, h),
                    end = Offset(x + h, 0f),
                    strokeWidth = gap * 0.42f,
                    cap = StrokeCap.Butt
                )
                x += gap
            }
        }
        2 -> {
            // Blobs
            drawCircle(accent.copy(alpha = 0.20f), radius = w * 0.42f, center = Offset(w * 0.86f, h * 0.16f))
            drawCircle(accent.copy(alpha = 0.12f), radius = w * 0.34f, center = Offset(w * 0.12f, h * 0.92f))
        }
        3 -> {
            // Cuadrícula
            val step = w / 7f
            var i = 0
            while (i * step < w) {
                drawLine(accent.copy(alpha = 0.14f), Offset(i * step, 0f), Offset(i * step, h), strokeWidth = 1.5f)
                i++
            }
            i = 0
            while (i * step < h) {
                drawLine(accent.copy(alpha = 0.14f), Offset(0f, i * step), Offset(w, i * step), strokeWidth = 1.5f)
                i++
            }
        }
        4 -> {
            // Ondas
            val amp = h * 0.05f
            val waves = 5
            for (k in 0 until waves) {
                val baseY = h * (k + 1f) / (waves + 1f)
                var prev: Offset? = null
                var x = 0f
                while (x <= w) {
                    val y = baseY + sin((x / w) * 3.2f * PI.toFloat() + k).toFloat() * amp
                    val cur = Offset(x, y)
                    prev?.let {
                        drawLine(
                            accent.copy(alpha = 0.20f),
                            it, cur,
                            strokeWidth = 2.5f,
                            cap = StrokeCap.Round
                        )
                    }
                    prev = cur
                    x += w / 28f
                }
            }
        }
        else -> {
            // Anillos concéntricos desde la esquina superior derecha
            val center = Offset(w * 0.9f, h * 0.1f)
            for (i in 1..5) {
                drawCircle(
                    color = accent.copy(alpha = 0.14f),
                    radius = w * 0.12f * i,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
                )
            }
        }
    }
}
