package com.obinot.app.ui.screens.settings

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.obinot.app.platform.StorageStats
import com.obinot.app.platform.platformClearCache
import com.obinot.app.platform.platformStorageStats
import com.obinot.app.platform.rememberPlatformContext
import com.obinot.app.resources.Res
import com.obinot.app.resources.*
import com.obinot.app.ui.components.BouncyButton
import com.obinot.app.ui.components.BouncyOutlinedButton
import com.obinot.app.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val units = listOf("B", "KB", "MB", "GB")
    var value = bytes.toDouble()
    var unit = 0
    while (value >= 1024.0 && unit < units.lastIndex) {
        value /= 1024.0
        unit++
    }
    if (unit == 0) return "${value.toLong()} B"
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    val roundedText = if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString() else rounded.toString()
    return "$roundedText ${units[unit]}"
}

@Composable
fun StorageSettingsScreen(
    viewModel: SettingsViewModel,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onNavigateBack: () -> Unit
) {
    val context = rememberPlatformContext()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var stats by remember { mutableStateOf<StorageStats?>(null) }
    var audioCount by remember { mutableIntStateOf(0) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    suspend fun refresh() {
        stats = platformStorageStats(context)
        audioCount = viewModel.audioNoteCount()
    }

    LaunchedEffect(Unit) { refresh() }

    SettingsSubScreenScaffold(
        title = stringResource(Res.string.settings_storage_title),
        animatedVisibilityScope = animatedVisibilityScope,
        onNavigateBack = onNavigateBack,
        snackbarHostState = snackbarHostState
    ) {
        SettingsSectionCard(
            title = stringResource(Res.string.storage_total),
            icon = Icons.Default.Folder
        ) {
            val current = stats
            StorageRow(stringResource(Res.string.storage_notes), if (current != null) formatBytes(current.databaseBytes) else stringResource(Res.string.storage_calculating))
            SectionRowDivider()
            StorageRow(stringResource(Res.string.storage_audio), if (current != null) formatBytes(current.audioBytes) else stringResource(Res.string.storage_calculating))
            SectionRowDivider()
            StorageRow(stringResource(Res.string.storage_cache), if (current != null) formatBytes(current.cacheBytes) else stringResource(Res.string.storage_calculating))
            SectionRowDivider()
            StorageRow(stringResource(Res.string.storage_images), if (current != null) formatBytes(current.imageCacheBytes) else stringResource(Res.string.storage_calculating))
        }

        Spacer(Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BouncyOutlinedButton(
                onClick = {
                    coroutineScope.launch {
                        platformClearCache(context)
                        refresh()
                        snackbarHostState.showSnackbar(getString(Res.string.storage_clear_cache_done))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.storage_clear_cache), fontWeight = FontWeight.Bold)
            }
            BouncyButton(
                onClick = { showDeleteAllDialog = true },
                enabled = audioCount > 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.storage_delete_all_audio), fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text(stringResource(Res.string.storage_delete_all_audio_title)) },
            text = { Text(stringResource(Res.string.storage_delete_all_audio_body, audioCount)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteAllDialog = false
                    coroutineScope.launch {
                        val deleted = viewModel.deleteAllAudioKeepingText()
                        refresh()
                        snackbarHostState.showSnackbar(getString(Res.string.storage_delete_all_audio_done, deleted))
                    }
                }) { Text(stringResource(Res.string.storage_delete_all_audio), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) { Text(stringResource(Res.string.common_cancel)) }
            }
        )
    }
}

@Composable
private fun StorageRow(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
    }
}
