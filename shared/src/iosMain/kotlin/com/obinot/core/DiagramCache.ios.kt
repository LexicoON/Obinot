package com.obinot.core

import com.obinot.app.platform.iosDocumentsDir
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path.Companion.toPath
import okio.buffer

private fun diagramDir() = (iosDocumentsDir() + "/media_cache/diagrams").toPath()
private fun fileNameFor(key: String) = "dg_${key.hashCode().toUInt().toString(16)}_${key.length}.svg"

internal actual suspend fun platformDiagramCacheRead(key: String): String? = withContext(Dispatchers.Default) {
    try {
        val fs = FileSystem.SYSTEM
        val f = diagramDir() / fileNameFor(key)
        if (!fs.exists(f)) return@withContext null
        fs.source(f).buffer().use { it.readUtf8() }
    } catch (_: Exception) { null }
}

internal actual suspend fun platformDiagramCacheWrite(key: String, svg: String) = withContext(Dispatchers.Default) {
    try {
        val fs = FileSystem.SYSTEM
        val dir = diagramDir()
        fs.createDirectories(dir)
        val target = dir / fileNameFor(key)
        val tmp = dir / (target.name + ".tmp")
        fs.sink(tmp).buffer().use { it.writeUtf8(svg) }
        if (fs.exists(target)) fs.delete(target)
        fs.rename(tmp, target)
        val files = fs.list(dir).filter { it.name.endsWith(".svg") }
        if (files.size > 300) {
            files.sortedBy { fs.metadataOrNull(it)?.lastModifiedAtMillis ?: 0L }
                .take(files.size - 240)
                .forEach { runCatching { fs.delete(it) } }
        }
    } catch (_: Exception) { }
}
