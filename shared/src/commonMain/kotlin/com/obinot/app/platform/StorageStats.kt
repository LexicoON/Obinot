package com.obinot.app.platform

/** Un modelo de IA local descargado en el dispositivo. */
data class LocalModelOnDisk(
    val fileName: String,
    val displayName: String,
    val sizeBytes: Long
)

/** Tamaños (en bytes) de lo que guarda la app en el dispositivo. */
data class StorageStats(
    val databaseBytes: Long = 0L,
    val audioBytes: Long = 0L,
    val cacheBytes: Long = 0L,
    /** Caché general de imágenes de Coil (image_cache). */
    val imageCacheBytes: Long = 0L,
    /** Imágenes relacionadas de Wikipedia (media_cache/note_images). */
    val wikipediaImagesBytes: Long = 0L,
    /** Portadas de audios importados (media_cache/audio_artwork). */
    val audioArtworkBytes: Long = 0L,
    /** Diagramas Mermaid renderizados (media_cache/diagrams). */
    val diagramCacheBytes: Long = 0L,
    val aiModelsBytes: Long = 0L,
    val localModels: List<LocalModelOnDisk> = emptyList()
) {
    /** Una sola barra en Almacenamiento: imágenes de Wikipedia + diagramas + caché de imágenes + portadas de audio. */
    val imagesAndDiagramsBytes: Long
        get() = imageCacheBytes + wikipediaImagesBytes + diagramCacheBytes + audioArtworkBytes
}

expect suspend fun platformStorageStats(context: PlatformContext): StorageStats

/** Vacía la caché de la app (no toca notas, audios ni ajustes). */
expect suspend fun platformClearCache(context: PlatformContext)
