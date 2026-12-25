@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.obinot.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.obinot.app.platform.IosPlatformUri
import com.obinot.app.platform.PlatformUri
import com.obinot.app.platform.ioDispatcher
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path.Companion.toPath
import org.jetbrains.skia.Image

@Composable
actual fun rememberProfileImageBitmap(imagePath: String?): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = imagePath) {
        value = withContext(ioDispatcher) {
            if (imagePath.isNullOrBlank()) {
                null
            } else {
                try {
                    val bytes = FileSystem.SYSTEM.read(imagePath.toPath()) { readByteArray() }
                    if (bytes.isEmpty()) null else Image.makeFromEncoded(bytes).toComposeImageBitmap()
                } catch (_: Exception) {
                    null
                }
            }
        }
    }
    return bitmap
}

@Composable
actual fun rememberAvatarPreviewBitmap(uri: PlatformUri?): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = uri) {
        value = withContext(ioDispatcher) {
            if (uri == null) return@withContext null
            try {
                val path = (uri as? IosPlatformUri)?.path ?: return@withContext null
                val bytes = FileSystem.SYSTEM.read(path.toPath()) { readByteArray() }
                if (bytes.isEmpty()) null else Image.makeFromEncoded(bytes).toComposeImageBitmap()
            } catch (_: Exception) { null }
        }
    }
    return bitmap
}

@Composable
actual fun AvatarImageContent(imagePath: String, modifier: Modifier) {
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
