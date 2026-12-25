package com.obinot.app.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path.Companion.toPath
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

private fun sizeOf(path: String): Long {
    val p = path.toPath()
    return try {
        if (!FileSystem.SYSTEM.exists(p)) return 0L
        val meta = FileSystem.SYSTEM.metadataOrNull(p)
        if (meta?.isDirectory != true) return meta?.size ?: 0L
        var total = 0L
        FileSystem.SYSTEM.listRecursively(p).forEach { child ->
            val m = FileSystem.SYSTEM.metadataOrNull(child)
            if (m?.isDirectory != true) total += m?.size ?: 0L
        }
        total
    } catch (_: Exception) {
        0L
    }
}

private fun iosCacheDir(): String {
    val dirs = NSSearchPathForDirectoriesInDomains(NSCachesDirectory, NSUserDomainMask, true)
    return (dirs.firstOrNull() as? String) ?: (iosDocumentsDir() + "/../Library/Caches")
}

actual suspend fun platformStorageStats(context: PlatformContext): StorageStats =
    withContext(Dispatchers.Default) {
        val docs = iosDocumentsDir()
        val dbPath = "$docs/binot_db"
        val dbBytes = listOf(dbPath, "$dbPath-wal", "$dbPath-shm").sumOf { sizeOf(it) }
        val audioBytes = sizeOf("$docs/audio_records")
        val cacheDir = iosCacheDir()
        StorageStats(
            databaseBytes = dbBytes,
            audioBytes = audioBytes,
            cacheBytes = sizeOf(cacheDir),
            imageCacheBytes = sizeOf("$docs/image_cache"),
            wikipediaImagesBytes = sizeOf("$docs/media_cache/note_images"),
            audioArtworkBytes = sizeOf("$cacheDir/media_cache/audio_artwork"),
            diagramCacheBytes = sizeOf("$docs/media_cache/diagrams")
        )
    }

actual suspend fun platformClearCache(context: PlatformContext) {
    withContext(Dispatchers.Default) {
        val cacheDir = iosCacheDir().toPath()
        try {
            if (FileSystem.SYSTEM.exists(cacheDir)) {
                FileSystem.SYSTEM.list(cacheDir).forEach { child ->
                    try {
                        FileSystem.SYSTEM.deleteRecursively(child)
                    } catch (_: Exception) {
                    }
                }
            }
        } catch (_: Exception) {
        }
        // También limpia las cachés persistentes de imágenes y diagramas.
        try {
            val docs = iosDocumentsDir().toPath()
            listOf("image_cache", "media_cache").forEach { name ->
                val p = docs / name
                if (FileSystem.SYSTEM.exists(p)) runCatching { FileSystem.SYSTEM.deleteRecursively(p) }
            }
        } catch (_: Exception) { }
    }
}
