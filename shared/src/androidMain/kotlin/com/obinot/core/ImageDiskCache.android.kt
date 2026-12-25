package com.obinot.core

import com.obinot.app.platform.AndroidAppContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private fun imageDir(): File {
    val ctx = AndroidAppContext.appContext ?: return File("/dev/null")
    // Almacenamiento persistente (filesDir): la caché de Related images debe
    // sobrevivir reinicios y no la borra el sistema por falta de espacio.
    return File(ctx.filesDir, "media_cache/note_images").apply { mkdirs() }
}

private fun imageFileFor(key: String): String {
    val h = key.hashCode().toUInt().toString(16)
    return "ni_${h}_${key.length}.img"
}

internal actual suspend fun platformImageCacheRead(key: String): ByteArray? = withContext(Dispatchers.IO) {
    try {
        val f = File(imageDir(), imageFileFor(key))
        if (f.exists() && f.length() in 1..(12L * 1024 * 1024)) f.readBytes() else null
    } catch (_: Exception) { null }
}

internal actual suspend fun platformImageCacheWrite(key: String, bytes: ByteArray) = withContext(Dispatchers.IO) {
    try {
        val dir = imageDir()
        val target = File(dir, imageFileFor(key))
        val tmp = File(dir, target.name + ".tmp")
        tmp.writeBytes(bytes)
        if (target.exists()) target.delete()
        if (!tmp.renameTo(target)) { target.writeBytes(bytes); tmp.delete() }
        val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".img") } ?: return@withContext
        if (files.size > 160) {
            files.sortedBy { it.lastModified() }.take(files.size - 120).forEach { runCatching { it.delete() } }
        }
    } catch (_: Exception) { }
}
