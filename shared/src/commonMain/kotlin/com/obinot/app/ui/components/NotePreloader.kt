package com.obinot.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.obinot.app.data.NoteEntity
import com.obinot.core.DiagramRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val MERMAID_BLOCK_REGEX = Regex("```mermaid\\s*([\\s\\S]*?)```")

/**
 * Precarga diagramas de las primeras notas en segundo plano para que al abrir
 * la nota el SVG ya esté renderizado (caché memoria + disco) y las imágenes
 * queden en la caché de Coil sin micro-stutters.
 */
@Composable
fun PreloadNotesEffect(notes: List<NoteEntity>, maxNotes: Int = 6) {
    val colors = rememberDiagramColors()
    val key = remember(notes) {
        notes.take(maxNotes).joinToString(",") { "${it.id}:${it.timestamp}" }
    }
    LaunchedEffect(key, colors) {
        if (key.isEmpty()) return@LaunchedEffect
        // Deja terminar la transición de espacio/scroll antes de tocar el CPU:
        // pre-renderizar diagramas durante el cambio Audio <-> MySpace causaba jank.
        delay(900)
        val candidates = notes.take(maxNotes).filter { note ->
            val quick = (note.summary ?: "") + "\n" + note.rawText
            quick.contains("```mermaid")
        }
        if (candidates.isEmpty()) return@LaunchedEffect
        withContext(Dispatchers.Default) {
            candidates.forEach { note ->
                val text = buildString {
                    if (!note.summary.isNullOrBlank()) append(note.summary).append('\n')
                    append(note.rawText)
                }
                MERMAID_BLOCK_REGEX.findAll(text).forEach { match ->
                    val code = match.groupValues[1]
                    if (code.isNotBlank()) {
                        DiagramRenderer.render(code, colors)
                    }
                }
                delay(16)
            }
        }
    }
}
