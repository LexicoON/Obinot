package com.obinot.app.platform

import android.content.Context

/** Contexto de aplicación para motores que no reciben un Context (p. ej. LocalAiEngine). */
object AndroidAppContext {
    @Volatile
    var appContext: Context? = null
}
