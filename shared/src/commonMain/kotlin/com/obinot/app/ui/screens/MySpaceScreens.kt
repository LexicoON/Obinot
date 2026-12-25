@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.obinot.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items as rowItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.StickyNote2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.scale
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.filled.SelectAll
import com.obinot.app.ui.components.tween
import com.obinot.app.data.FolderEntity
import com.obinot.app.data.NoteEntity
import com.obinot.app.data.formatMillis
import com.obinot.app.platform.PlatformUri
import com.obinot.app.platform.exportNoteMarkdownToUri
import com.obinot.app.platform.rememberFileCreateLauncher
import com.obinot.app.platform.rememberPlatformContext
import com.obinot.app.platform.rememberTextSharer
import com.obinot.app.resources.Res
import com.obinot.app.resources.*
import com.obinot.app.ui.components.BouncyButton
import com.obinot.app.ui.components.bouncyClickable
import com.obinot.app.ui.components.BouncyIconButton
import com.obinot.app.ui.components.FrostedModalBottomSheet
import com.obinot.app.ui.components.LocalBottomBarInset
import com.obinot.app.ui.components.NoteImagesSection
import com.obinot.app.ui.components.LocalFrostedBackdrop
import com.obinot.app.ui.components.frostedSurface
import com.obinot.app.ui.components.hairlineBorder
import com.obinot.app.ui.components.MarkdownText
import com.obinot.app.ui.components.TextExportSheet
import com.obinot.app.ui.theme.readerBackgroundColor
import com.obinot.app.viewmodel.HistoryViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

private fun coverTitleFor(note: NoteEntity): String {
    val t = note.title.trim().ifEmpty {
        note.rawText.lineSequence().map { it.trim() }.firstOrNull { it.isNotBlank() }?.take(60) ?: ""
    }
    val emoji = note.emoji?.trim().orEmpty()
    return if (emoji.isNotEmpty() && t.isNotEmpty()) "$emoji $t" else t.ifEmpty { emoji }
}

// ============================================================
// MySpace tab content (folder rail + cover grid + selection)
// ============================================================


@Composable
fun MySpaceIntroDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Icon(
                Icons.AutoMirrored.Filled.StickyNote2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        },
        title = {
            Text(
                stringResource(Res.string.myspace_intro_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                stringResource(Res.string.myspace_intro_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(Res.string.myspace_intro_ok),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
fun MySpaceTabContent(
    notes: List<NoteEntity>,
    folders: List<FolderEntity>,
    selectedFolderId: Long?,
    aiAvailable: Boolean,
    onFolderSelected: (Long?) -> Unit,
    onCreateFolder: (String) -> Unit,
    onCreateFolderForMove: suspend (String) -> Long?,
    onDeleteFolder: (FolderEntity) -> Unit,
    onOpenNote: (NoteEntity) -> Unit,
    onDeleteNotes: suspend (Set<Int>) -> Unit,
    onDuplicateNotes: suspend (Set<Int>) -> Unit,
    onMoveNotesToFolder: suspend (Set<Int>, Long?) -> Unit,
    onMergeNotesAi: suspend (Set<Int>) -> Result<Int>,
    onMergeDone: (() -> Unit)? = null,
    onOpenChat: () -> Unit = {},
    onSetCover: suspend (Int, String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val context = rememberPlatformContext()
    val clipboardManager = LocalClipboardManager.current
    val textSharer = rememberTextSharer()
    val mdLauncher = rememberFileCreateLauncher("text/markdown")

    var showNewFolderDialog by remember { mutableStateOf(false) }
    var folderToDelete by remember { mutableStateOf<FolderEntity?>(null) }
    var selectedIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var coverEditingId by remember { mutableStateOf<Int?>(null) }
    var showExportSheet by remember { mutableStateOf(false) }
    var showFolderPicker by remember { mutableStateOf(false) }
    var showMergeConfirm by remember { mutableStateOf(false) }
    var merging by remember { mutableStateOf(false) }

    val selectionActive = selectedIds.isNotEmpty()

    val duplicatedMsg = stringResource(Res.string.myspace_duplicated)
    val mergeDoneMsg = stringResource(Res.string.myspace_merge_ai_done)
    val mergeFailedMsg = stringResource(Res.string.myspace_merge_ai_failed)
    val aiUnavailableMsg = stringResource(Res.string.myspace_ai_unavailable)
    val copiedMsg = stringResource(Res.string.result_text_copied)
    val mdSuccessMsg = stringResource(Res.string.result_export_markdown_success)
    val mdFailedMsg = stringResource(Res.string.result_export_markdown_failed)

    // Carpetas reales: la vista sin carpeta muestra solo las notas sueltas;
    // las que están en una carpeta se ven únicamente dentro de ella.
    val unfiledNotes = remember(notes) { notes.filter { it.folderId == null } }
    val visibleNotes = remember(notes, selectedFolderId) {
        if (selectedFolderId == null) unfiledNotes else notes.filter { it.folderId == selectedFolderId }
    }

    // Evita seleccionar notas que desaparecen (borradas, cambiadas de carpeta o filtradas).
    LaunchedEffect(visibleNotes, selectionActive) {
        if (selectionActive) {
            val alive = visibleNotes.map { it.id }.toSet()
            if (selectedIds.any { it !in alive }) selectedIds = selectedIds.intersect(alive)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (selectionActive) {
            val countLabel = stringResource(Res.string.myspace_selection_count, selectedIds.size)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                BouncyIconButton(onClick = { selectedIds = emptySet() }) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(Res.string.common_cancel))
                }
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp).weight(1f)
                )
                val allSelected = visibleNotes.isNotEmpty() && selectedIds.size >= visibleNotes.size
                BouncyIconButton(onClick = {
                    selectedIds = if (allSelected) emptySet() else visibleNotes.map { it.id }.toSet()
                }) {
                    Icon(
                        Icons.Default.SelectAll,
                        contentDescription = stringResource(Res.string.select_all),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectionActionChip(
                    icon = Icons.Default.Share,
                    label = stringResource(Res.string.share)
                ) {
                    showExportSheet = true
                }
                if (selectedIds.size == 1) {
                    SelectionActionChip(
                        icon = Icons.Default.Palette,
                        label = stringResource(Res.string.myspace_cover)
                    ) {
                        coverEditingId = selectedIds.firstOrNull()
                    }
                }
                SelectionActionChip(
                    icon = Icons.Default.ContentCopy,
                    label = stringResource(Res.string.common_duplicate)
                ) {
                    val ids = selectedIds
                    coroutineScope.launch {
                        onDuplicateNotes(ids)
                        selectedIds = emptySet()
                        onShowMessage(duplicatedMsg)
                    }
                }
                SelectionActionChip(
                    icon = Icons.Default.Folder,
                    label = stringResource(Res.string.myspace_move_action)
                ) {
                    showFolderPicker = true
                }
                SelectionActionChip(
                    icon = Icons.Default.AutoAwesome,
                    label = stringResource(Res.string.myspace_merge_ai),
                    enabled = !merging
                ) {
                    if (!aiAvailable) {
                        onShowMessage(aiUnavailableMsg)
                    } else {
                        showMergeConfirm = true
                    }
                }
                SelectionActionChip(
                    icon = Icons.Default.Delete,
                    label = stringResource(Res.string.common_delete),
                    destructive = true
                ) {
                    val ids = selectedIds
                    coroutineScope.launch {
                        onDeleteNotes(ids)
                        selectedIds = emptySet()
                    }
                }
            }
            if (merging) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
                ) {
                    com.obinot.app.ui.components.PhaseLoader(
                        phase = com.obinot.app.ui.components.LoadPhase.PROCESSING,
                        size = 24.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(Res.string.myspace_merge_ai_working),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 0.dp,
                bottom = LocalBottomBarInset.current + 100.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
                if (!selectionActive) {
                    // La fila de carpetas + chat vive dentro del grid: se desliza
                    // con la página y deja de estorbar al hacer scroll.
                    item(key = "folders_header", span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp)
                        ) {
                            LazyRow(
                                contentPadding = PaddingValues(end = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                item(key = "unfiled") {
                                    FolderTile(
                                        label = stringResource(Res.string.myspace_folder_none),
                                        count = unfiledNotes.size,
                                        selected = selectedFolderId == null,
                                        onClick = { onFolderSelected(null) },
                                        compact = true
                                    )
                                }
                                rowItems(folders, key = { it.id }) { folder ->
                                    val folderNotes = remember(notes, folder.id) { notes.filter { it.folderId == folder.id } }
                                    FolderTile(
                                        label = folder.name,
                                        count = folderNotes.size,
                                        selected = selectedFolderId == folder.id,
                                        onClick = { onFolderSelected(folder.id) },
                                        onLongClick = { folderToDelete = folder },
                                        previewCovers = folderNotes.take(3).map { parseMySpaceCover(it.coverJson) }
                                    )
                                }
                                item(key = "new") {
                                    FolderTile(
                                        label = stringResource(Res.string.myspace_folder_new),
                                        count = null,
                                        selected = false,
                                        icon = true,
                                        onClick = { showNewFolderDialog = true }
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                BouncyIconButton(onClick = onOpenChat, modifier = Modifier.fillMaxSize()) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = stringResource(Res.string.myspace_chat_cd),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (visibleNotes.isEmpty()) {
                    item(key = "empty_state", span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(top = 56.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            ) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(72.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(32.dp))
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    stringResource(Res.string.myspace_empty_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    stringResource(Res.string.myspace_empty_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    gridItems(visibleNotes, key = { it.id }) { note ->
                        val isSelected = note.id in selectedIds
                        val cover = remember(note.coverJson) { parseMySpaceCover(note.coverJson) }
                        val title = remember(note.title, note.rawText, note.emoji) { coverTitleFor(note) }
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(0.92f)) {
                            MySpaceCoverArt(
                                text = title,
                                cover = cover,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (isSelected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(26.dp))
                                        else Modifier
                                    ),
                                onClick = {
                                    if (selectionActive) {
                                        selectedIds = if (isSelected) selectedIds - note.id else selectedIds + note.id
                                    } else {
                                        onOpenNote(note)
                                    }
                                },
                                onLongClick = {
                                    selectedIds = if (isSelected) selectedIds - note.id else selectedIds + note.id
                                }
                            )
                        }
                    }
                }
            }
        }

    if (showNewFolderDialog) {
        NewFolderDialog(
            onDismiss = { showNewFolderDialog = false },
            onCreate = { name ->
                showNewFolderDialog = false
                onCreateFolder(name)
            }
        )
    }

    folderToDelete?.let { folder ->
        AlertDialog(
            onDismissRequest = { folderToDelete = null },
            title = { Text(folder.name) },
            text = { Text(stringResource(Res.string.myspace_folder_delete_body)) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteFolder(folder)
                    if (selectedFolderId == folder.id) onFolderSelected(null)
                    folderToDelete = null
                }) { Text(stringResource(Res.string.common_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { folderToDelete = null }) { Text(stringResource(Res.string.common_cancel)) }
            }
        )
    }

    // Editar portada sin entrar al editor de texto (botón paleta o tap en la portada del lector).
    val editingNote = coverEditingId?.let { id -> notes.firstOrNull { it.id == id } }
    if (editingNote != null) {
        MySpaceCoverSheet(
            cover = parseMySpaceCover(editingNote.coverJson),
            onCoverChange = { newCover ->
                coroutineScope.launch { onSetCover(editingNote.id, newCover.toJson()) }
            },
            onDismiss = { coverEditingId = null }
        )
    }

    // Compartir / copiar / exportar notas seleccionadas.
    if (showExportSheet) {
        val exportNotes = selectedIds.mapNotNull { id -> notes.firstOrNull { it.id == id } }
        if (exportNotes.isNotEmpty()) {
            val exportText = remember(exportNotes) { buildExportText(exportNotes) }
            val combinedNote = remember(exportNotes) { buildCombinedNote(exportNotes) }
            TextExportSheet(
                title = stringResource(Res.string.result_export_title),
                onDismiss = {
                    showExportSheet = false
                    selectedIds = emptySet()
                },
                onShareText = {
                    textSharer(exportText)
                    showExportSheet = false
                    selectedIds = emptySet()
                },
                onCopyText = {
                    clipboardManager.setText(AnnotatedString(exportText))
                    showExportSheet = false
                    selectedIds = emptySet()
                    onShowMessage(copiedMsg)
                },
                onExportMarkdown = {
                    showExportSheet = false
                    val safeTitle = combinedNote.title.ifBlank { "Obinot_Note" }.replace(Regex("[^a-zA-Z0-9.-]"), "_")
                    mdLauncher.launch("$safeTitle.md") { uri: PlatformUri? ->
                        if (uri != null) {
                            coroutineScope.launch {
                                val ok = exportNoteMarkdownToUri(context, combinedNote, uri)
                                onShowMessage(if (ok) mdSuccessMsg else mdFailedMsg)
                            }
                        }
                    }
                    selectedIds = emptySet()
                }
            )
        }
    }

    if (showFolderPicker) {
        FolderPickerSheet(
            folders = folders,
            selectedCount = selectedIds.size,
            onDismiss = { showFolderPicker = false },
            onMove = { folderId ->
                val ids = selectedIds
                showFolderPicker = false
                coroutineScope.launch {
                    onMoveNotesToFolder(ids, folderId)
                    selectedIds = emptySet()
                }
            },
            onCreateFolderAndMove = { name ->
                val ids = selectedIds
                val newId = onCreateFolderForMove(name)
                if (newId != null) onMoveNotesToFolder(ids, newId)
                showFolderPicker = false
                selectedIds = emptySet()
            }
        )
    }

    if (showMergeConfirm) {
        AlertDialog(
            onDismissRequest = { if (!merging) showMergeConfirm = false },
            title = { Text(stringResource(Res.string.myspace_merge_ai_confirm_title)) },
            text = { Text(stringResource(Res.string.myspace_merge_ai_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showMergeConfirm = false
                    val ids = selectedIds
                    coroutineScope.launch {
                        merging = true
                        val result = onMergeNotesAi(ids)
                        merging = false
                        if (result.isSuccess) {
                            selectedIds = emptySet()
                            if (onMergeDone != null) onMergeDone() else onShowMessage(mergeDoneMsg)
                        } else {
                            onShowMessage(mergeFailedMsg)
                        }
                    }
                }) { Text(stringResource(Res.string.myspace_merge_ai)) }
            },
            dismissButton = {
                TextButton(onClick = { showMergeConfirm = false }) { Text(stringResource(Res.string.common_cancel)) }
            }
        )
    }
}

private fun buildExportText(notes: List<NoteEntity>): String =
    notes.joinToString("\n\n---\n\n") { n ->
        val header = if (n.title.isNotBlank()) "# ${n.title}\n\n" else ""
        header + n.rawText
    }

private fun buildCombinedNote(notes: List<NoteEntity>): NoteEntity {
    if (notes.size == 1) return notes.first()
    val first = notes.first()
    return first.copy(
        id = 0,
        title = if (notes.size <= 3) notes.joinToString(" + ") { coverTitleFor(it).take(24) }.take(80) else "Obinot Notes",
        rawText = buildExportText(notes),
        summary = null,
        createdAt = 0L
    )
}

@Composable
fun SelectionActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean = true,
    destructive: Boolean = false,
    onClick: () -> Unit
) {
    val container = if (destructive) MaterialTheme.colorScheme.errorContainer
    else MaterialTheme.colorScheme.secondaryContainer
    val content = if (destructive) MaterialTheme.colorScheme.onErrorContainer
    else MaterialTheme.colorScheme.onSecondaryContainer
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (enabled) container else container.copy(alpha = 0.4f),
        modifier = Modifier.bouncyClickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, color = content, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FolderTile(
    label: String,
    count: Int?,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    icon: Boolean = false,
    previewCovers: List<MySpaceCover> = emptyList(),
    compact: Boolean = false
) {
    if (compact) {
        val chipBg = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
        val chipFg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        val pressSource = remember { MutableInteractionSource() }
        val pressed by pressSource.collectIsPressedAsState()
        val pressScale by animateFloatAsState(if (pressed) 0.94f else 1f, label = "folder_chip_scale")
        // "Sin carpeta": tile alto y angosto con solo un ícono representativo
        // (notas sueltas), sin texto ni ancho de carpeta; contador discreto si hay notas.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .scale(pressScale)
                .width(54.dp)
                .height(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(chipBg)
                .hairlineBorder(RoundedCornerShape(18.dp))
                .combinedClickable(
                    interactionSource = pressSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .semantics { contentDescription = label }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.AutoMirrored.Filled.StickyNote2,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                if (count != null && count > 0) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = chipFg.copy(alpha = 0.8f),
                        maxLines = 1
                    )
                }
            }
        }
        return
    }
    val backdrop = LocalFrostedBackdrop.current
    val shape = RoundedCornerShape(22.dp)
    val fallback = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    val tint = if (selected) fallback.copy(alpha = 0.82f)
    else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.68f)
    val backgroundModifier = if (backdrop != null) {
        Modifier.frostedSurface(
            backdrop = backdrop,
            shape = shape,
            tint = tint,
            fallbackColor = fallback,
            radius = 18.dp
        )
    } else {
        Modifier.clip(shape).background(fallback)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(64.dp)
            .then(backgroundModifier)
            .hairlineBorder(shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 12.dp, vertical = 0.dp)
    ) {
        if (icon) {
            Icon(
                Icons.Default.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        } else {
            // Mini portadas (solo color/patrón) asomando detrás del ícono de carpeta.
            Box(
                modifier = Modifier.size(width = 46.dp, height = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                val shown = previewCovers.take(3)
                shown.forEachIndexed { index, cover ->
                    val palette = COVER_PALETTES[cover.palette.mod(COVER_PALETTES.size)]
                    val spread = (index - (shown.size - 1) / 2f) * 12f
                    Box(
                        modifier = Modifier
                            .size(width = 18.dp, height = 22.dp)
                            .graphicsLayer {
                                rotationZ = spread
                                translationY = -8f
                            }
                            .blur(0.8.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Brush.linearGradient(listOf(palette.top, palette.bottom)))
                    )
                }
                Icon(
                    Icons.Default.Folder,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (count != null) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun NewFolderDialog(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.myspace_folder_new)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text(stringResource(Res.string.myspace_folder_name_hint)) },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onCreate(name.trim()) },
                enabled = name.isNotBlank()
            ) { Text(stringResource(Res.string.myspace_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) }
        }
    )
}

// ============================================================
// MySpace reader
// ============================================================

@Composable
fun MySpaceReaderScreen(
    note: NoteEntity,
    fontIndex: Int,
    onFontChange: (Int) -> Unit,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onCoverChange: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    noteImagesEnabled: Boolean = false,
    appLanguage: String = "device",
    modifier: Modifier = Modifier
) {
    val context = rememberPlatformContext()
    val clipboardManager = LocalClipboardManager.current
    val textSharer = rememberTextSharer()
    val exportLauncher = rememberFileCreateLauncher("text/markdown")
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    var showExportSheet by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }
    var showCoverSheet by remember { mutableStateOf(false) }
    var exportMessage by remember { mutableStateOf<String?>(null) }

    val cover = remember(note.coverJson) { parseMySpaceCover(note.coverJson) }
    val title = remember(note.title, note.rawText, note.emoji) { coverTitleFor(note) }
    val readerText = remember(note.summary, note.rawText) {
        note.summary?.replace(Regex("<!--BINOT_META:.*?-->"), "")?.trim()?.takeIf { it.isNotBlank() }
            ?: note.rawText
    }
    val imageSummary = remember(note.summary, note.rawText) {
        note.summary?.takeIf { it.isNotBlank() } ?: note.rawText
    }
    val wordCount = remember(readerText) {
        readerText.split(Regex("[\\s\\p{Punct}]+")).count { it.isNotBlank() }
    }
    val dateText = remember(note.timestamp) { formatMillis(note.timestamp, "dd MMM yyyy, HH:mm") }

    val coverHeight = 148.dp
    val coverHeightPx = with(density) { coverHeight.roundToPx() }
    val headerHeight = 56.dp
    val headerHeightPx = with(density) { headerHeight.roundToPx() }
    val bodyFont = mySpaceReadingFontFamily(fontIndex)

    // Header que se oculta al bajar y reaparece al subir (igual que la nota de audio).
    var headerVisible by remember { mutableStateOf(true) }
    LaunchedEffect(scrollState) {
        var previous = 0
        snapshotFlow { scrollState.value }.collect { value ->
            headerVisible = when {
                value <= 24 -> true
                value > previous + 6 -> false
                previous - value > 12 -> true
                else -> headerVisible
            }
            previous = value
        }
    }

    val copiedMsg = stringResource(Res.string.result_text_copied)
    val noteLabels = remember(note.label) {
        note.label?.split("|")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
    }

    Surface(modifier = modifier.fillMaxSize(), color = readerBackgroundColor()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).clipToBounds()) {
                SelectionContainer {
                    MarkdownText(
                        text = readerText,
                        scrollState = scrollState,
                        fontFamily = bodyFont,
                        topPadding = headerHeight + coverHeight + 12.dp,
                        modifier = Modifier.fillMaxSize(),
                        footer = {
                            Column(modifier = Modifier.padding(top = 16.dp, bottom = LocalBottomBarInset.current + 32.dp)) {
                                if (noteImagesEnabled) {
                                    NoteImagesSection(
                                        title = note.title,
                                        labels = noteLabels,
                                        language = appLanguage,
                                        snackbarHostState = snackbarHostState,
                                        summary = imageSummary
                                    )
                                }
                                Text(
                                    text = "$dateText · $wordCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (exportMessage != null) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = exportMessage ?: "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    )
                }
                // Portada que se desliza con el texto, como el reproductor en notas de audio.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = headerHeight)
                        .graphicsLayer {
                            // Desliza con el scroll real (antes se topaba en coverHeight y
                            // dejaba una franja de portada asomando bajo el header oculto).
                            translationY = -scrollState.value.toFloat()
                        }
                ) {
                    MySpaceCoverArt(
                        text = title,
                        cover = cover,
                        modifier = Modifier.fillMaxWidth().height(coverHeight),
                        onClick = { showCoverSheet = true },
                        onClickLabel = stringResource(Res.string.myspace_cover_edit_hint)
                    )
                }
            }
            AnimatedVisibility(
                visible = headerVisible,
                enter = fadeIn(tween(120)) + slideInVertically { -it / 2 },
                exit = fadeOut(tween(120)) + slideOutVertically { -it / 2 },
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(readerBackgroundColor())
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    BouncyIconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.common_back))
                    }
                    Spacer(Modifier.weight(1f))
                    BouncyIconButton(onClick = { showFontSheet = true }) {
                        Text(
                            text = "Aa",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BouncyIconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = stringResource(Res.string.result_edit))
                    }
                    BouncyIconButton(onClick = { showExportSheet = true }) {
                        Icon(Icons.Default.Share, contentDescription = stringResource(Res.string.result_export))
                    }
                }
            }
        }
    }

    if (showExportSheet) {
        TextExportSheet(
            title = stringResource(Res.string.result_export_title),
            onDismiss = { showExportSheet = false },
            onShareText = {
                showExportSheet = false
                textSharer((if (note.title.isNotBlank()) "# ${note.title}\n\n" else "") + readerText)
            },
            onCopyText = {
                showExportSheet = false
                clipboardManager.setText(AnnotatedString(readerText))
                onShowMessage(copiedMsg)
            },
            onExportMarkdown = {
                showExportSheet = false
                val safeTitle = note.title.ifBlank { "Obinot_Note" }.replace(Regex("[^a-zA-Z0-9.-]"), "_")
                exportLauncher.launch("$safeTitle.md") { uri: PlatformUri? ->
                    if (uri != null) {
                        coroutineScope.launch {
                            val ok = exportNoteMarkdownToUri(context, note, uri)
                            exportMessage = getString(if (ok) Res.string.result_export_markdown_success else Res.string.result_export_markdown_failed)
                        }
                    }
                }
            }
        )
    }

    if (showCoverSheet) {
        MySpaceCoverSheet(
            cover = cover,
            onCoverChange = { onCoverChange(it.toJson()) },
            onDismiss = { showCoverSheet = false }
        )
    }

    if (showFontSheet) {
        MySpaceFontSheet(
            selectedIndex = fontIndex,
            onSelect = { index ->
                onFontChange(index)
                showFontSheet = false
            },
            onDismiss = { showFontSheet = false }
        )
    }
}

@Composable
fun MySpaceFontSheet(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    FrostedModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(Res.string.myspace_font_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            MYSPACE_READING_FONT_NAMES.forEachIndexed { index, name ->
                val selected = selectedIndex == index
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .combinedClickable(onClick = { onSelect(index) })
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "Aa",
                            fontFamily = mySpaceReadingFontFamily(index),
                            fontSize = 22.sp,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(44.dp)
                        )
                        Text(
                            text = name,
                            fontFamily = mySpaceReadingFontFamily(index),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// MySpace editor
// ============================================================

@Composable
fun MySpaceEditorScreen(
    isNew: Boolean,
    initialTitle: String,
    initialBody: String,
    initialCover: MySpaceCover,
    aiAvailable: Boolean,
    fontIndex: Int,
    onBack: () -> Unit,
    onSave: (title: String, body: String, cover: MySpaceCover) -> Unit,
    onRestyleWithAi: suspend (String) -> Result<String>,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var title by remember { mutableStateOf(initialTitle) }
    var body by remember { mutableStateOf(initialBody) }
    var cover by remember { mutableStateOf(initialCover) }
    var showCoverSheet by remember { mutableStateOf(false) }
    var showAiConfirm by remember { mutableStateOf(false) }
    var isRestyling by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val bodyFont = mySpaceReadingFontFamily(fontIndex)

    val previewText = remember(title, body) {
        title.trim().ifBlank {
            body.lineSequence().map { it.trim().trimStart('#', '-', '*', ' ').trim() }.firstOrNull { it.isNotBlank() }?.take(40) ?: ""
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                BouncyIconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.common_back))
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(if (isNew) Res.string.myspace_new_note else Res.string.myspace_edit_note),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                BouncyIconButton(
                    onClick = {
                        if (!aiAvailable) {
                            coroutineScope.launch { snackbarHostState.showSnackbar(getString(Res.string.myspace_ai_unavailable)) }
                        } else {
                            showAiConfirm = true
                        }
                    },
                    enabled = !isRestyling && body.isNotBlank()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = stringResource(Res.string.myspace_ai_restyle))
                }
                BouncyIconButton(
                    onClick = { onSave(title.trim(), body, cover) },
                    enabled = body.isNotBlank() || title.isNotBlank()
                ) {
                    Icon(Icons.Default.Check, contentDescription = stringResource(Res.string.myspace_save))
                }
            }

            if (isRestyling) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
                ) {
                    com.obinot.app.ui.components.PhaseLoader(
                        phase = com.obinot.app.ui.components.LoadPhase.PROCESSING,
                        size = 24.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        stringResource(Res.string.myspace_ai_working),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            errorText?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = LocalBottomBarInset.current)
            ) {
                MySpaceCoverArt(
                    text = previewText,
                    cover = cover,
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    onClick = { showCoverSheet = true },
                    onClickLabel = stringResource(Res.string.myspace_cover_customize)
                )
                Spacer(Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (title.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.myspace_title_hint),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                    }
                    BasicTextField(
                        value = title,
                        onValueChange = { title = it.replace('\n', ' ') },
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        ),
                        singleLine = true,
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    if (body.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.myspace_body_hint),
                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = bodyFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                    }
                    BasicTextField(
                        value = body,
                        onValueChange = { body = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = bodyFont
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    if (showCoverSheet) {
        MySpaceCoverSheet(
            cover = cover,
            onCoverChange = { cover = it },
            onDismiss = { showCoverSheet = false }
        )
    }

    if (showAiConfirm) {
        AlertDialog(
            onDismissRequest = { showAiConfirm = false },
            title = { Text(stringResource(Res.string.myspace_ai_confirm_title)) },
            text = { Text(stringResource(Res.string.myspace_ai_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showAiConfirm = false
                    errorText = null
                    isRestyling = true
                    coroutineScope.launch {
                        val result = onRestyleWithAi(body)
                        result.onSuccess { newBody ->
                            if (newBody.isNotBlank()) body = newBody
                        }.onFailure {
                            errorText = getString(Res.string.myspace_ai_error)
                        }
                        isRestyling = false
                    }
                }) { Text(stringResource(Res.string.myspace_ai_restyle)) }
            },
            dismissButton = {
                TextButton(onClick = { showAiConfirm = false }) { Text(stringResource(Res.string.common_cancel)) }
            }
        )
    }
}

// ============================================================
// Cover customization sheet
// ============================================================

@Composable
fun MySpaceCoverSheet(
    cover: MySpaceCover,
    onCoverChange: (MySpaceCover) -> Unit,
    onDismiss: () -> Unit
) {
    FrostedModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(Res.string.myspace_cover_customize),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            MySpaceCoverArt(
                text = "Aa",
                cover = cover,
                modifier = Modifier.fillMaxWidth().height(104.dp)
            )
            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(Res.string.myspace_cover_pattern),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (p in 0 until COVER_PATTERN_COUNT) {
                    val selected = cover.pattern == p
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .then(
                                if (selected) Modifier.background(MaterialTheme.colorScheme.primary)
                                else Modifier
                            )
                            .padding(if (selected) 3.dp else 0.dp)
                    ) {
                        MySpaceCoverArt(
                            text = "",
                            cover = cover.copy(pattern = p),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxSize(),
                            onClick = { onCoverChange(cover.copy(pattern = p)) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(Res.string.myspace_cover_color),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (p in 0 until COVER_PALETTE_COUNT) {
                    val palette = COVER_PALETTES[p]
                    val selected = cover.palette == p
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .then(if (selected) Modifier.background(MaterialTheme.colorScheme.primary) else Modifier)
                            .padding(if (selected) 4.dp else 0.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(palette.top, palette.bottom)))
                            .combinedClickable(onClick = { onCoverChange(cover.copy(palette = p)) })
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(Res.string.myspace_cover_font),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                COVER_FONT_NAMES.forEachIndexed { index, name ->
                    val selected = cover.font == index
                    val font = coverFontFamily(index)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.combinedClickable(onClick = { onCoverChange(cover.copy(font = index)) })
                    ) {
                        Text(
                            text = name,
                            fontFamily = font,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            fontSize = 20.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

// ============================================================
// Move to MySpace sheet
// ============================================================

@Composable
fun MoveToMySpaceSheet(
    selectedCount: Int,
    folders: List<FolderEntity>,
    aiAvailable: Boolean,
    inProgress: Boolean,
    aiInProgress: Boolean,
    onDismiss: () -> Unit,
    onCreateFolder: suspend (String) -> Long?,
    onConfirm: (folderId: Long?, mode: HistoryViewModel.MoveMode) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var folderId by remember { mutableStateOf<Long?>(null) }
    var mode by remember { mutableStateOf(HistoryViewModel.MoveMode.KEEP) }
    var showNewFolder by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var creatingFolder by remember { mutableStateOf(false) }

    FrostedModalBottomSheet(
        onDismissRequest = { if (!inProgress) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(Res.string.myspace_move_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.myspace_selection_count, selectedCount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(Res.string.myspace_move_destination),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FolderChoiceChip(
                    label = stringResource(Res.string.myspace_folder_none),
                    selected = folderId == null,
                    onClick = { folderId = null }
                )
                folders.forEach { folder ->
                    FolderChoiceChip(
                        label = folder.name,
                        selected = folderId == folder.id,
                        onClick = { folderId = folder.id; showNewFolder = false }
                    )
                }
                FolderChoiceChip(
                    label = stringResource(Res.string.myspace_folder_new),
                    selected = showNewFolder,
                    onClick = { showNewFolder = !showNewFolder }
                )
            }
            if (showNewFolder) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        singleLine = true,
                        label = { Text(stringResource(Res.string.myspace_folder_name_hint)) },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    BouncyButton(
                        onClick = {
                            val name = newFolderName.trim()
                            if (name.isNotBlank() && !creatingFolder) {
                                creatingFolder = true
                                coroutineScope.launch {
                                    val id = onCreateFolder(name)
                                    if (id != null) {
                                        folderId = id
                                        showNewFolder = false
                                        newFolderName = ""
                                    }
                                    creatingFolder = false
                                }
                            }
                        },
                        enabled = newFolderName.isNotBlank() && !creatingFolder,
                        modifier = Modifier.height(56.dp)
                    ) {
                        Text(stringResource(Res.string.myspace_folder_create), fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))

            Text(
                text = stringResource(Res.string.myspace_move_mode_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            MoveModeCard(
                icon = Icons.Default.Description,
                title = stringResource(Res.string.myspace_move_keep),
                description = stringResource(Res.string.myspace_move_keep_desc),
                selected = mode == HistoryViewModel.MoveMode.KEEP,
                enabled = true,
                onClick = { mode = HistoryViewModel.MoveMode.KEEP }
            )
            if (selectedCount > 1) {
                Spacer(Modifier.height(8.dp))
                MoveModeCard(
                    icon = Icons.AutoMirrored.Filled.StickyNote2,
                    title = stringResource(Res.string.myspace_move_merge),
                    description = stringResource(Res.string.myspace_move_merge_desc),
                    selected = mode == HistoryViewModel.MoveMode.MERGE,
                    enabled = true,
                    onClick = { mode = HistoryViewModel.MoveMode.MERGE }
                )
            }
            Spacer(Modifier.height(8.dp))
            MoveModeCard(
                icon = Icons.Default.AutoAwesome,
                title = stringResource(Res.string.myspace_move_ai),
                description = if (aiAvailable) stringResource(Res.string.myspace_move_ai_desc)
                else stringResource(Res.string.myspace_ai_unavailable),
                selected = mode == HistoryViewModel.MoveMode.AI_SPLIT,
                enabled = aiAvailable && !inProgress,
                onClick = { if (aiAvailable) mode = HistoryViewModel.MoveMode.AI_SPLIT }
            )
            Spacer(Modifier.height(20.dp))

            BouncyButton(
                onClick = { onConfirm(folderId, mode) },
                enabled = !inProgress,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (inProgress) {
                    com.obinot.app.ui.components.PhaseLoader(
                        phase = com.obinot.app.ui.components.LoadPhase.CHATTING,
                        size = 22.dp,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (aiInProgress) stringResource(Res.string.myspace_move_ai_working)
                        else stringResource(Res.string.myspace_move_action),
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(Icons.AutoMirrored.Filled.StickyNote2, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.myspace_move_action), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FolderChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.combinedClickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun MoveModeCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val container = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    val content = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (enabled) container else container.copy(alpha = 0.45f),
        border = if (selected || !enabled) null
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth().combinedClickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = content)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = content.copy(alpha = 0.78f)
                )
            }
            if (selected) {
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.Check, contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun FolderPickerSheet(
    folders: List<FolderEntity>,
    selectedCount: Int,
    onDismiss: () -> Unit,
    onMove: (Long?) -> Unit,
    onCreateFolderAndMove: suspend (String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var folderId by remember { mutableStateOf<Long?>(null) }
    var showNewFolder by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var creating by remember { mutableStateOf(false) }

    FrostedModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(Res.string.myspace_move_to_folder_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.myspace_selection_count, selectedCount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FolderChoiceChip(
                    label = stringResource(Res.string.myspace_folder_none),
                    selected = folderId == null && !showNewFolder,
                    onClick = { folderId = null; showNewFolder = false }
                )
                folders.forEach { folder ->
                    FolderChoiceChip(
                        label = folder.name,
                        selected = folderId == folder.id && !showNewFolder,
                        onClick = { folderId = folder.id; showNewFolder = false }
                    )
                }
                FolderChoiceChip(
                    label = stringResource(Res.string.myspace_folder_new),
                    selected = showNewFolder,
                    onClick = { showNewFolder = !showNewFolder }
                )
            }
            if (showNewFolder) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        singleLine = true,
                        label = { Text(stringResource(Res.string.myspace_folder_name_hint)) },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    BouncyButton(
                        onClick = {
                            val name = newFolderName.trim()
                            if (name.isNotBlank() && !creating) {
                                creating = true
                                coroutineScope.launch {
                                    onCreateFolderAndMove(name)
                                    creating = false
                                }
                            }
                        },
                        enabled = newFolderName.isNotBlank() && !creating,
                        modifier = Modifier.height(56.dp)
                    ) {
                        Text(stringResource(Res.string.myspace_folder_create), fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            BouncyButton(
                onClick = { onMove(folderId) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.myspace_move_action), fontWeight = FontWeight.Bold)
            }
        }
    }
}
