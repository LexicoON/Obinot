@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.obinot.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items as rowItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obinot.app.data.FolderEntity
import com.obinot.app.data.NoteEntity
import com.obinot.app.data.platformNowMillis
import com.obinot.app.platform.PlatformUri
import com.obinot.app.platform.rememberFileCreateLauncher
import com.obinot.app.platform.rememberPlatformContext
import com.obinot.app.platform.rememberTextSharer
import com.obinot.app.platform.exportNoteMarkdownToUri
import com.obinot.app.resources.Res
import com.obinot.app.resources.*
import com.obinot.app.ui.components.BouncyButton
import com.obinot.app.ui.components.BouncyCapsule
import com.obinot.app.ui.components.BouncyIconButton
import com.obinot.app.ui.components.FrostedModalBottomSheet
import com.obinot.app.ui.components.LocalBottomBarInset
import com.obinot.app.ui.components.LocalFrostedBackdrop
import com.obinot.app.ui.components.MarkdownText
import com.obinot.app.ui.components.frostedSurface
import com.obinot.app.data.formatMillis
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

private fun coverTitleFor(note: NoteEntity): String {
    val t = note.title.trim()
    if (t.isNotEmpty()) return t
    return note.rawText.lineSequence().map { it.trim() }.firstOrNull { it.isNotBlank() }?.take(60) ?: ""
}

// ============================================================
// MySpace tab content (folder rail + cover grid)
// ============================================================

@Composable
fun MySpaceTabContent(
    notes: List<NoteEntity>,
    folders: List<FolderEntity>,
    selectedFolderId: Long?,
    onFolderSelected: (Long?) -> Unit,
    onCreateFolder: (String) -> Unit,
    onDeleteFolder: (FolderEntity) -> Unit,
    onOpenNote: (NoteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var folderToDelete by remember { mutableStateOf<FolderEntity?>(null) }

    val visibleNotes = remember(notes, selectedFolderId) {
        if (selectedFolderId == null) notes else notes.filter { it.folderId == selectedFolderId }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item(key = "all") {
                FolderTile(
                    label = stringResource(Res.string.myspace_folder_all),
                    count = notes.size,
                    selected = selectedFolderId == null,
                    onClick = { onFolderSelected(null) }
                )
            }
            rowItems(folders, key = { it.id }) { folder ->
                FolderTile(
                    label = folder.name,
                    count = notes.count { it.folderId == folder.id },
                    selected = selectedFolderId == folder.id,
                    onClick = { onFolderSelected(folder.id) },
                    onLongClick = { folderToDelete = folder }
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

        if (visibleNotes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = LocalBottomBarInset.current + 100.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                gridItems(visibleNotes, key = { it.id }) { note ->
                    val cover = remember(note.coverJson) { parseMySpaceCover(note.coverJson) }
                    val title = remember(note.title, note.rawText) { coverTitleFor(note) }
                    MySpaceCoverArt(
                        text = title,
                        cover = cover,
                        modifier = Modifier.fillMaxWidth().aspectRatio(0.92f),
                        onClick = { onOpenNote(note) }
                    )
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
}

@Composable
private fun FolderTile(
    label: String,
    count: Int?,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    icon: Boolean = false
) {
    val backdrop = LocalFrostedBackdrop.current
    val shape = RoundedCornerShape(22.dp)
    val selectedColor = MaterialTheme.colorScheme.primaryContainer
    val fallback = if (selected) selectedColor else MaterialTheme.colorScheme.surfaceContainerHigh
    val tint = if (selected) selectedColor.copy(alpha = 0.78f) else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.62f)
    val glassModifier = if (backdrop != null) {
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
        modifier = glassModifier
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        if (icon) {
            Icon(
                Icons.Default.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        } else {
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
    onBack: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = rememberPlatformContext()
    val clipboardManager = LocalClipboardManager.current
    val textSharer = rememberTextSharer()
    val exportLauncher = rememberFileCreateLauncher("text/markdown")
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var showExportSheet by remember { mutableStateOf(false) }
    var exportMessage by remember { mutableStateOf<String?>(null) }

    val cover = remember(note.coverJson) { parseMySpaceCover(note.coverJson) }
    val title = remember(note.title, note.rawText) { coverTitleFor(note) }
    val wordCount = remember(note.rawText) {
        note.rawText.split(Regex("[\\s\\p{Punct}]+")).count { it.isNotBlank() }
    }
    val dateText = remember(note.timestamp) { formatMillis(note.timestamp, "dd MMM yyyy, HH:mm") }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                BouncyIconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.common_back))
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = title.ifBlank { stringResource(Res.string.myspace_note_title_fallback) },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                BouncyIconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(Res.string.result_edit))
                }
                BouncyIconButton(onClick = { showExportSheet = true }) {
                    Icon(Icons.Default.Share, contentDescription = stringResource(Res.string.result_export))
                }
            }

            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                MySpaceCoverArt(
                    text = title,
                    cover = cover,
                    modifier = Modifier.fillMaxWidth().height(148.dp)
                )
                Spacer(Modifier.height(12.dp))
                MarkdownText(
                    text = note.rawText,
                    scrollState = scrollState,
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    footer = {
                        Column(modifier = Modifier.padding(top = 16.dp, bottom = LocalBottomBarInset.current + 32.dp)) {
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
        }
    }

    if (showExportSheet) {
        FrostedModalBottomSheet(
            onDismissRequest = { showExportSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(Res.string.result_export_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                BouncyButton(
                    onClick = {
                        showExportSheet = false
                        textSharer((if (note.title.isNotBlank()) "# ${note.title}\n\n" else "") + note.rawText)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.result_export_share), fontWeight = FontWeight.Bold)
                }
                BouncyButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(note.rawText))
                        showExportSheet = false
                        exportMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.result_export_copy), fontWeight = FontWeight.Bold)
                }
                BouncyButton(
                    onClick = {
                        showExportSheet = false
                        val safeTitle = note.title.ifBlank { "Obinot_Note" }.replace(Regex("[^a-zA-Z0-9.-]"), "_")
                        exportLauncher.launch("$safeTitle.md") { uri: PlatformUri? ->
                            if (uri != null) {
                                coroutineScope.launch {
                                    val ok = exportNoteMarkdownToUri(context, note, uri)
                                    exportMessage = if (ok) getString(Res.string.result_export_markdown_success)
                                    else getString(Res.string.result_export_markdown_failed)
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.result_export_markdown), fontWeight = FontWeight.Bold)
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

    val previewText = remember(title, body) {
        title.trim().ifBlank {
            body.lineSequence().map { it.trim().trimStart('#', '-', '*', ' ').trim() }.firstOrNull { it.isNotBlank() }?.take(40) ?: ""
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout)) {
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
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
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
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    if (body.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.myspace_body_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                    }
                    BasicTextField(
                        value = body,
                        onValueChange = { body = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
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
