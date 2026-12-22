package com.obinot.core

/** Caché persistente (disco) de las imágenes relacionadas de las notas. */
internal expect suspend fun platformImageCacheRead(key: String): ByteArray?
internal expect suspend fun platformImageCacheWrite(key: String, bytes: ByteArray)
