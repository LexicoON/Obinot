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
    val imageCacheBytes: Long = 0L,
    val aiModelsBytes: Long = 0L,
    val localModels: List<LocalModelOnDisk> = emptyList()
)

expect suspend fun platformStorageStats(context: PlatformContext): StorageStats

/** Vacía la caché de la app (no toca notas, audios ni ajustes). */
expect suspend fun platformClearCache(context: PlatformContext)
