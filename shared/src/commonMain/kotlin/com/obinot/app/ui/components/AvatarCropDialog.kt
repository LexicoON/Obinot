package com.obinot.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.obinot.app.platform.AvatarCrop
import com.obinot.app.platform.AvatarSourceInfo
import com.obinot.app.platform.PlatformUri
import com.obinot.app.platform.inspectAvatarSource
import com.obinot.app.platform.rememberPlatformContext
import com.obinot.app.resources.Res
import com.obinot.app.resources.avatar_crop_gif_hint
import com.obinot.app.resources.avatar_crop_gif_label
import com.obinot.app.resources.avatar_crop_hint
import com.obinot.app.resources.avatar_crop_title
import com.obinot.app.resources.avatar_crop_use
import com.obinot.app.resources.common_cancel
import org.jetbrains.compose.resources.stringResource
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Diálogo para recortar/ajustar la foto de perfil antes de guardarla.
 *
 * - Arrastrar mueve la imagen, pellizcar acerca (1x–4x).
 * - La máscara circular marca el resultado final (512×512, círculo).
 * - Si la imagen es un GIF, se ofrece conservar la animación sin recortar.
 */
@Composable
fun AvatarCropDialog(
    uri: PlatformUri?,
    onDismiss: () -> Unit,
    onConfirm: (AvatarCrop?, Boolean) -> Unit
) {
    if (uri == null) return

    val context = rememberPlatformContext()
    val bitmap = rememberAvatarPreviewBitmap(uri)
    var info by remember(uri) { mutableStateOf<AvatarSourceInfo?>(null) }
    LaunchedEffect(uri) { info = inspectAvatarSource(context, uri) }

    val isGif = info?.isAnimatedGif == true
    var keepGif by remember(uri) { mutableStateOf(true) }
    var zoom by remember(uri) { mutableFloatStateOf(1f) }
    var offset by remember(uri) { mutableStateOf(Offset.Zero) }

    val viewportDp = 280.dp
    val viewportPx = with(LocalDensity.current) { viewportDp.toPx() }
    val srcW = (info?.width ?: bitmap?.width ?: 0).coerceAtLeast(1)
    val srcH = (info?.height ?: bitmap?.height ?: 0).coerceAtLeast(1)
    val canCrop = !(isGif && keepGif)

    fun clampOffset(value: Offset, z: Float): Offset {
        val base = max(viewportPx / srcW, viewportPx / srcH)
        val scale = base * z
        val dispW = srcW * scale
        val dispH = srcH * scale
        val maxX = ((dispW - viewportPx) / 2f).coerceAtLeast(0f)
        val maxY = ((dispH - viewportPx) / 2f).coerceAtLeast(0f)
        return Offset(
            value.x.coerceIn(-maxX, maxX),
            value.y.coerceIn(-maxY, maxY)
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(Res.string.avatar_crop_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .size(viewportDp)
                        .clip(RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val preview = bitmap
                    if (preview == null) {
                        PhaseLoader(
                            phase = LoadPhase.COMPRESSING,
                            size = 48.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(canCrop, srcW, srcH) {
                                    if (!canCrop) return@pointerInput
                                    detectTransformGestures { _, pan, zoomChange, _ ->
                                        val newZoom = (zoom * zoomChange).coerceIn(1f, 4f)
                                        zoom = newZoom
                                        offset = clampOffset(offset + pan, newZoom)
                                    }
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val base = max(size.width / srcW, size.height / srcH)
                                val scale = base * zoom
                                val dispW = (srcW * scale).roundToInt().coerceAtLeast(1)
                                val dispH = (srcH * scale).roundToInt().coerceAtLeast(1)
                                val ox = (size.width / 2f - dispW / 2f + offset.x).roundToInt()
                                val oy = (size.height / 2f - dispH / 2f + offset.y).roundToInt()
                                drawImage(
                                    image = preview,
                                    dstOffset = IntOffset(ox, oy),
                                    dstSize = IntSize(dispW, dispH)
                                )
                            }
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val radius = size.minDimension / 2f - 3f
                                val mask = Path().apply {
                                    fillType = PathFillType.EvenOdd
                                    addRect(Rect(0f, 0f, size.width, size.height))
                                    addOval(Rect(center, radius))
                                }
                                drawPath(mask, Color.Black.copy(alpha = 0.55f))
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.95f),
                                    radius = radius,
                                    center = center,
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                if (isGif) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(Res.string.avatar_crop_gif_label),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = stringResource(Res.string.avatar_crop_gif_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = keepGif,
                            onCheckedChange = {
                                keepGif = it
                                zoom = 1f
                                offset = Offset.Zero
                            }
                        )
                    }
                } else {
                    Text(
                        text = stringResource(Res.string.avatar_crop_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(Res.string.common_cancel))
                    }
                    BouncyButton(
                        onClick = {
                            if (isGif && keepGif) {
                                onConfirm(null, true)
                            } else {
                                val base = max(viewportPx / srcW, viewportPx / srcH)
                                val scale = base * zoom
                                val sideSrc = viewportPx / scale
                                val centerX = srcW / 2f - offset.x / scale
                                val centerY = srcH / 2f - offset.y / scale
                                val left = (centerX - sideSrc / 2f).roundToInt().coerceIn(0, (srcW - 1).coerceAtLeast(0))
                                val top = (centerY - sideSrc / 2f).roundToInt().coerceIn(0, (srcH - 1).coerceAtLeast(0))
                                val side = min(
                                    sideSrc.roundToInt().coerceAtLeast(1),
                                    min(srcW - left, srcH - top).coerceAtLeast(1)
                                )
                                onConfirm(AvatarCrop(left, top, side), false)
                            }
                        },
                        enabled = bitmap != null && info != null
                    ) {
                        Text(stringResource(Res.string.avatar_crop_use))
                    }
                }
            }
        }
    }
}
