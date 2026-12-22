package com.obinot.core

/** Caché persistente (disco) del SVG renderizado de diagramas Mermaid. */
internal expect suspend fun platformDiagramCacheRead(key: String): String?
internal expect suspend fun platformDiagramCacheWrite(key: String, svg: String)
