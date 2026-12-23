package com.obinot.core

internal actual suspend fun platformImageCacheRead(key: String): ByteArray? = null
internal actual suspend fun platformImageCacheWrite(key: String, bytes: ByteArray) {}
