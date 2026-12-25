package com.obinot.app.platform

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import com.obinot.app.data.NoteEntity
import com.obinot.app.utils.ImportExportHelper
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun copyUriToCacheFile(
    context: PlatformContext,
    uri: PlatformUri,
    fileName: String
): String = withContext(Dispatchers.IO) {
    val inputStream = context.contentResolver.openInputStream(uri)
    val file = File(context.cacheDir, fileName)
    val outputStream = FileOutputStream(file)
    inputStream?.copyTo(outputStream)
    inputStream?.close()
    outputStream.close()
    file.absolutePath
}

actual suspend fun replaceAudioFile(
    context: PlatformContext,
    uri: PlatformUri,
    fileName: String,
    oldPath: String?
): String = withContext(Dispatchers.IO) {
    val audioDir = File(context.filesDir, "audio_records").apply { mkdirs() }
    val newFile = File(audioDir, fileName)
    context.contentResolver.openInputStream(uri)?.use { input ->
        newFile.outputStream().use { output -> input.copyTo(output) }
    } ?: throw Exception("Could not open selected file")
    oldPath?.let { old -> try { File(old).delete() } catch (_: Exception) {} }
    newFile.absolutePath
}

actual suspend fun saveAvatarFromUri(context: PlatformContext, uri: PlatformUri): String? =
    withContext(Dispatchers.IO) {
        try {
            val appContext = context.applicationContext
            val dest = File(appContext.filesDir, "avatar.jpg")
            val tmp = File(appContext.filesDir, "avatar_tmp.jpg")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                tmp.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext null
            if (tmp.exists() && tmp.length() > 0) {
                if (dest.exists()) dest.delete()
                if (!tmp.renameTo(dest)) {
                    tmp.copyTo(dest, overwrite = true)
                    tmp.delete()
                }
                dest.absolutePath
            } else {
                tmp.delete()
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

actual suspend fun deleteAvatarFile(context: PlatformContext) {
    withContext(Dispatchers.IO) {
        try {
            val appContext = context.applicationContext
            File(appContext.filesDir, "avatar.jpg").delete()
            File(appContext.filesDir, "avatar.gif").delete()
            File(appContext.filesDir, "avatar_tmp.jpg").delete()
        } catch (_: Exception) { }
    }
}

private fun androidIsGif(context: PlatformContext, uri: PlatformUri): Boolean {
    return try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val header = ByteArray(6)
            val n = input.read(header)
            n >= 4 && header[0] == 'G'.code.toByte() && header[1] == 'I'.code.toByte() &&
                header[2] == 'F'.code.toByte() && header[3] == '8'.code.toByte()
        } ?: false
    } catch (_: Exception) { false }
}

actual suspend fun inspectAvatarSource(context: PlatformContext, uri: PlatformUri): AvatarSourceInfo? =
    withContext(Dispatchers.IO) {
        try {
            val appContext = context.applicationContext
            val isGif = androidIsGif(appContext, uri)
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            appContext.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
            if (opts.outWidth > 0 && opts.outHeight > 0) {
                AvatarSourceInfo(opts.outWidth, opts.outHeight, isGif)
            } else null
        } catch (_: Exception) { null }
    }

actual suspend fun saveAvatarFromUriCropped(
    context: PlatformContext,
    uri: PlatformUri,
    crop: AvatarCrop?,
    keepAnimatedGif: Boolean
): String? = withContext(Dispatchers.IO) {
    try {
        val appContext = context.applicationContext
        val resolver = appContext.contentResolver
        val destJpg = File(appContext.filesDir, "avatar.jpg")
        val destGif = File(appContext.filesDir, "avatar.gif")
        val isGif = androidIsGif(appContext, uri)

        if (isGif && keepAnimatedGif) {
            val tmp = File(appContext.filesDir, "avatar_tmp.gif")
            resolver.openInputStream(uri)?.use { input ->
                tmp.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext null
            if (tmp.length() <= 0L) { tmp.delete(); return@withContext null }
            if (destGif.exists()) destGif.delete()
            if (!tmp.renameTo(destGif)) { tmp.copyTo(destGif, overwrite = true); tmp.delete() }
            if (destJpg.exists()) destJpg.delete()
            return@withContext destGif.absolutePath
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val srcW = bounds.outWidth
        val srcH = bounds.outHeight
        if (srcW <= 0 || srcH <= 0) return@withContext null

        var sample = 1
        while (maxOf(srcW, srcH) / sample > 2048) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: return@withContext null
        val bw = decoded.width
        val bh = decoded.height
        val scaleX = bw.toFloat() / srcW
        val scaleY = bh.toFloat() / srcH
        val minSide = minOf(srcW, srcH)
        val c = crop ?: AvatarCrop((srcW - minSide) / 2, (srcH - minSide) / 2, minSide)
        val left = (c.left * scaleX).toInt().coerceIn(0, (bw - 1).coerceAtLeast(0))
        val top = (c.top * scaleY).toInt().coerceIn(0, (bh - 1).coerceAtLeast(0))
        val side = maxOf(1, minOf((c.size * scaleX).toInt(), minOf(bw - left, bh - top)))
        val cropped = Bitmap.createBitmap(decoded, left, top, side, side)
        val scaled = if (side != 512) Bitmap.createScaledBitmap(cropped, 512, 512, true) else cropped

        val tmp = File(appContext.filesDir, "avatar_tmp.jpg")
        FileOutputStream(tmp).use { out -> scaled.compress(Bitmap.CompressFormat.JPEG, 90, out) }
        if (tmp.length() <= 0L) { tmp.delete(); return@withContext null }
        if (destJpg.exists()) destJpg.delete()
        if (!tmp.renameTo(destJpg)) { tmp.copyTo(destJpg, overwrite = true); tmp.delete() }
        if (destGif.exists()) destGif.delete()
        destJpg.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

actual suspend fun exportLocalFileToUri(
    context: PlatformContext,
    sourcePath: String,
    uri: PlatformUri
): Boolean = withContext(Dispatchers.IO) {
    val sourceFile = File(sourcePath)
    context.contentResolver.openOutputStream(uri)?.use { output ->
        sourceFile.inputStream().use { input -> input.copyTo(output) }
    }
    true
}

actual suspend fun exportNoteMarkdownToUri(
    context: PlatformContext,
    note: NoteEntity,
    outputUri: PlatformUri
): Boolean = ImportExportHelper.exportNoteToMarkdownUri(context, note, outputUri)

actual suspend fun exportNoteToBinotFile(
    context: PlatformContext,
    note: NoteEntity,
    colors: Map<String, String>
): BinotExportOutcome {
    val shareUri = ImportExportHelper.exportNoteToBinot(context, note, colors)
    val attempted = shareUri != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
    val saved = if (attempted) {
        val safeName = "${note.title.ifBlank { "Obinot_Note" }}.binot"
        ImportExportHelper.copyUriToDocuments(context, shareUri!!, safeName) != null
    } else {
        false
    }
    return BinotExportOutcome(shareUri, attempted, saved)
}
