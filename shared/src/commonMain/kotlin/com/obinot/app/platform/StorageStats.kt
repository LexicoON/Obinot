package com.obinot.app.platform

/** Tamaños (en bytes) de lo que guarda la app en el dispositivo. */
data class StorageStats(
    val databaseBytes: Long = 0L,
    val audioBytes: Long = 0L,
    val cacheBytes: Long = 0L,
    val imageCacheBytes: Long = 0L
)

expect suspend fun platformStorageStats(context: PlatformContext): StorageStats

/** Vacía la caché de la app (no toca notas, audios ni ajustes). */
expect suspend fun platformClearCache(context: PlatformContext)
