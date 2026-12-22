package com.obinot.app.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private fun dirSize(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    var total = 0L
    dir.walkTopDown().forEach { if (it.isFile) total += it.length() }
    return total
}

actual suspend fun platformStorageStats(context: PlatformContext): StorageStats =
    withContext(Dispatchers.IO) {
        val db = context.getDatabasePath("binot_db")
        val dbBytes = listOf(db, File(db.path + "-wal"), File(db.path + "-shm"))
            .filter { it.exists() }
            .sumOf { it.length() }
        val audioDir = File(context.filesDir, "audio_records")
        val cacheDir = context.cacheDir
        StorageStats(
            databaseBytes = dbBytes,
            audioBytes = dirSize(audioDir),
            cacheBytes = dirSize(cacheDir),
            imageCacheBytes = dirSize(File(cacheDir, "image_cache"))
        )
    }

actual suspend fun platformClearCache(context: PlatformContext): Unit = withContext(Dispatchers.IO) {
    context.cacheDir?.listFiles()?.forEach { it.deleteRecursively() }
    Unit
}
