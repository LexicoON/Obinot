package com.obinot.app.platform

import com.obinot.app.data.local.allLocalModelFiles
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
        val modelsDir = File(context.filesDir, "models")
        val localModels = allLocalModelFiles().mapNotNull { model ->
            val f = File(modelsDir, model.fileName)
            if (f.exists() && f.isFile && f.length() > 0L) {
                LocalModelOnDisk(model.fileName, model.displayName, f.length())
            } else null
        }
        StorageStats(
            databaseBytes = dbBytes,
            audioBytes = dirSize(audioDir),
            cacheBytes = dirSize(cacheDir),
            imageCacheBytes = dirSize(File(context.filesDir, "image_cache")),
            wikipediaImagesBytes = dirSize(File(context.filesDir, "media_cache/note_images")),
            audioArtworkBytes = dirSize(File(context.cacheDir, "media_cache/audio_artwork")),
            diagramCacheBytes = dirSize(File(context.filesDir, "media_cache/diagrams")),
            aiModelsBytes = localModels.sumOf { it.sizeBytes },
            localModels = localModels
        )
    }

actual suspend fun platformClearCache(context: PlatformContext): Unit = withContext(Dispatchers.IO) {
    context.cacheDir?.listFiles()?.forEach { it.deleteRecursively() }
    // Las cachés persistentes de imágenes/diagramas también se limpian cuando
    // el usuario pulsa "Borrar caché" en Ajustes -> Almacenamiento.
    runCatching { File(context.filesDir, "image_cache").deleteRecursively() }
    runCatching { File(context.filesDir, "media_cache").deleteRecursively() }
    Unit
}
