package com.obinot.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * Caché de portadas (artwork embebido) de audios importados:
 * memoria (LRU) + disco en cacheDir/media_cache/audio_artwork.
 */
object AudioArtworkCache {
    private val memory = object : LruCache<String, Bitmap>(48) {
        override fun sizeOf(key: String, value: Bitmap): Int = 1
    }

    private fun dir(context: Context): File =
        File(context.cacheDir, "media_cache/audio_artwork").apply { mkdirs() }

    private fun fileKey(uri: Uri): String {
        val s = uri.toString()
        return "art_${s.hashCode().toUInt().toString(16)}_${s.length}.img"
    }

    fun load(context: Context, uri: Uri): ImageBitmap? {
        val key = fileKey(uri)
        val cached = memory.get(key)
        if (cached != null && !cached.isRecycled) return cached.asImageBitmap()
        return try {
            val file = File(dir(context), key)
            val bmp = if (file.exists() && file.length() > 0) {
                BitmapFactory.decodeFile(file.absolutePath)
            } else {
                val extracted = extract(context, uri)
                if (extracted != null) {
                    try {
                        File(file.parentFile, file.name + ".tmp").outputStream().use { out ->
                            extracted.compress(Bitmap.CompressFormat.JPEG, 84, out)
                        }
                        File(file.parentFile, file.name + ".tmp").renameTo(file)
                        prune(context)
                    } catch (_: Exception) { }
                }
                extracted
            }
            if (bmp != null) {
                memory.put(key, bmp)
                bmp.asImageBitmap()
            } else null
        } catch (_: Exception) { null }
    }

    private fun extract(context: Context, uri: Uri): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val picture = retriever.embeddedPicture
            if (picture != null && picture.isNotEmpty()) {
                BitmapFactory.decodeByteArray(picture, 0, picture.size)
            } else null
        } catch (_: Exception) { null }
        finally { try { retriever.release() } catch (_: Exception) { } }
    }

    private fun prune(context: Context) {
        val files = dir(context).listFiles { f -> f.isFile && f.name.endsWith(".img") } ?: return
        if (files.size > 240) {
            files.sortedBy { it.lastModified() }.take(files.size - 180).forEach { runCatching { it.delete() } }
        }
    }
}
