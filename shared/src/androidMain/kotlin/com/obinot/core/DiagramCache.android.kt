package com.obinot.core

import com.obinot.app.platform.AndroidAppContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private fun diagramDir(): File {
    val ctx = AndroidAppContext.appContext ?: return File("/dev/null")
    // SVG de diagramas en filesDir para que los diagramas cacheados sigan
    // disponibles offline tras reiniciar la app.
    return File(ctx.filesDir, "media_cache/diagrams").apply { mkdirs() }
}

private fun fileNameFor(key: String): String {
    val h = key.hashCode().toUInt().toString(16)
    return "dg_${h}_${key.length}.svg"
}

actual suspend fun platformDiagramCacheRead(key: String): String? = withContext(Dispatchers.IO) {
    try {
        val f = File(diagramDir(), fileNameFor(key))
        if (f.exists() && f.length() in 1..(2L * 1024 * 1024)) f.readText() else null
    } catch (_: Exception) { null }
}

actual suspend fun platformDiagramCacheWrite(key: String, svg: String) = withContext(Dispatchers.IO) {
    try {
        val dir = diagramDir()
        val target = File(dir, fileNameFor(key))
        val tmp = File(dir, target.name + ".tmp")
        tmp.writeText(svg)
        if (target.exists()) target.delete()
        if (!tmp.renameTo(target)) { target.writeText(svg); tmp.delete() }
        // Limpieza sencilla: si hay demasiados archivos, borra los más viejos.
        val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".svg") } ?: return@withContext
        if (files.size > 300) {
            files.sortedBy { it.lastModified() }.take(files.size - 240).forEach { runCatching { it.delete() } }
        }
    } catch (_: Exception) { }
}
