package com.obinot.core

internal actual suspend fun platformDiagramCacheRead(key: String): String? = null
internal actual suspend fun platformDiagramCacheWrite(key: String, svg: String) {}
