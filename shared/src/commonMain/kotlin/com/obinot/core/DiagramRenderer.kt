package com.obinot.core

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Colors used to theme a Mermaid diagram. All colors are `#RRGGBB` strings. */
data class DiagramColors(
    val background: String,
    val surface: String,
    val text: String,
    val mutedText: String,
    val border: String,
    val accent: String,
    val fontFamily: String = "sans-serif",
    val fontSize: Double = 14.0,
    val dark: Boolean = false
)

sealed interface DiagramResult {
    data class Success(val svg: String) : DiagramResult
    data class Failure(val message: String) : DiagramResult
}

/**
 * Platform Mermaid -> SVG core.
 * Android: UniFFI/JNA bindings over the Rust crate (`mermaid-svg`).
 * iOS: C ABI in the same Rust crate linked through cinterop (with a fallback
 * when the static libraries were not built).
 */
internal expect suspend fun platformRenderMermaid(code: String, colors: DiagramColors): String

/**
 * Cross-platform entry point for Mermaid -> SVG. Calls the platform core off
 * the main thread and keeps a small in-memory LRU cache.
 */
object DiagramRenderer {

    private const val MAX_CACHE_ENTRIES = 24

    private val cacheMutex = Mutex()
    private val renderMutex = Mutex()
    private val cache = LinkedHashMap<String, String>()

    private suspend fun cacheGet(key: String): String? = cacheMutex.withLock {
        val value = cache.remove(key)
        if (value != null) cache[key] = value
        value
    }

    private suspend fun cachePut(key: String, value: String) = cacheMutex.withLock {
        cache.remove(key)
        cache[key] = value
        while (cache.size > MAX_CACHE_ENTRIES) {
            cache.remove(cache.keys.first())
        }
    }

    private fun stableKey(code: String, c: DiagramColors): String = buildString {
        append(c.background).append('|').append(c.surface).append('|').append(c.text).append('|')
        append(c.mutedText).append('|').append(c.border).append('|').append(c.accent).append('|')
        append(c.fontFamily).append('|').append(c.fontSize).append('|').append(c.dark)
        append('|').append(code)
    }

    suspend fun render(code: String, colors: DiagramColors): DiagramResult =
        withContext(Dispatchers.Default) {
            val key = stableKey(code, colors)
            cacheGet(key)?.let { return@withContext DiagramResult.Success(it) }
            // Caché en disco: evita re-renderizar el SVG al reabrir una nota.
            try {
                platformDiagramCacheRead(key)?.let { cached ->
                    cachePut(key, cached)
                    return@withContext DiagramResult.Success(cached)
                }
            } catch (_: Exception) { }
            try {
                val svg = renderMutex.withLock { platformRenderMermaid(code, colors) }
                cachePut(key, svg)
                try { platformDiagramCacheWrite(key, svg) } catch (_: Exception) { }
                DiagramResult.Success(svg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DiagramResult.Failure(e.message ?: "diagram render failed")
            }
        }

    /** Libera la caché en memoria (llamado desde onTrimMemory). */
    suspend fun trimMemory() {
        cacheMutex.withLock { cache.clear() }
    }
}
