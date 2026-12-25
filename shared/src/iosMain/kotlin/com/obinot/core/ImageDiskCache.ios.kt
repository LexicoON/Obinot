package com.obinot.core

import com.obinot.app.platform.iosDocumentsDir
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path.Companion.toPath
import okio.buffer

// Caché persistente en Documents (no en Caches, que iOS puede purgar):
// las imágenes de Wikipedia deben seguir disponibles offline tras reiniciar.
private fun imageDir() = (iosDocumentsDir() + "/media_cache/note_images").toPath()
private fun imageFileFor(key: String) = "ni_${key.hashCode().toUInt().toString(16)}_${key.length}.img"

internal actual suspend fun platformImageCacheRead(key: String): ByteArray? = withContext(Dispatchers.Default) {
    try {
        val fs = FileSystem.SYSTEM
        val f = imageDir() / imageFileFor(key)
        if (!fs.exists(f)) return@withContext null
        fs.source(f).buffer().use { it.readByteArray() }
    } catch (_: Exception) { null }
}

internal actual suspend fun platformImageCacheWrite(key: String, bytes: ByteArray) = withContext(Dispatchers.Default) {
    try {
        val fs = FileSystem.SYSTEM
        val dir = imageDir()
        fs.createDirectories(dir)
        val target = dir / imageFileFor(key)
        val tmp = dir / (target.name + ".tmp")
        fs.sink(tmp).buffer().use { it.write(bytes) }
        if (fs.exists(target)) fs.delete(target)
        fs.rename(tmp, target)
        val files = fs.list(dir).filter { it.name.endsWith(".img") }
        if (files.size > 160) {
            files.sortedBy { fs.metadataOrNull(it)?.lastModifiedAtMillis ?: 0L }
                .take(files.size - 120)
                .forEach { runCatching { fs.delete(it) } }
        }
    } catch (_: Exception) { }
}
