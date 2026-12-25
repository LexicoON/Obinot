package com.obinot.app.ui.components

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import com.obinot.app.platform.AndroidAppContext
import com.obinot.app.platform.PlatformUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private fun decodeSampled(path: String, target: Int): ImageBitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        while (bounds.outWidth / sample > target || bounds.outHeight / sample > target) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeFile(path, opts)?.asImageBitmap()
    } catch (_: Exception) { null }
}

@Composable
actual fun rememberProfileImageBitmap(imagePath: String?): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = imagePath) {
        value = withContext(Dispatchers.IO) {
            if (imagePath.isNullOrBlank() || !File(imagePath).exists()) null
            else decodeSampled(imagePath, 256)
        }
    }
    return bitmap
}

@Composable
actual fun rememberAvatarPreviewBitmap(uri: PlatformUri?): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = uri) {
        value = withContext(Dispatchers.IO) {
            if (uri == null) return@withContext null
            try {
                val resolver = AndroidAppContext.appContext?.contentResolver ?: return@withContext null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                var sample = 1
                while (bounds.outWidth / sample > 1024 || bounds.outHeight / sample > 1024) sample *= 2
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                resolver.openInputStream(uri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, opts)?.asImageBitmap()
                }
            } catch (_: Exception) { null }
        }
    }
    return bitmap
}

@Composable
actual fun AvatarImageContent(imagePath: String, modifier: Modifier) {
    val isGif = imagePath.endsWith(".gif", ignoreCase = true)
    if (isGif && Build.VERSION.SDK_INT >= 28) {
        val drawable by produceState<android.graphics.drawable.Drawable?>(initialValue = null, key1 = imagePath) {
            value = withContext(Dispatchers.IO) {
                try {
                    val file = File(imagePath)
                    if (!file.exists()) return@withContext null
                    ImageDecoder.decodeDrawable(ImageDecoder.createSource(file))
                } catch (_: Exception) { null }
            }
        }
        val current = drawable
        if (current != null) {
            AndroidView(
                factory = { ctx ->
                    ImageView(ctx).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                    }
                },
                update = { view ->
                    if (view.drawable !== current) {
                        view.setImageDrawable(current)
                        (current as? AnimatedImageDrawable)?.let { anim ->
                            if (!anim.isRunning) anim.start()
                        }
                    }
                },
                modifier = modifier
            )
        }
    } else {
        val bitmap = rememberProfileImageBitmap(imagePath)
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
    }
}
