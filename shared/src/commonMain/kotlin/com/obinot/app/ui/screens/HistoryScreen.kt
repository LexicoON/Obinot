@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.obinot.app.ui.screens
import com.obinot.core.data.api.androidApkUrl
import com.obinot.app.ui.components.TextExportSheet
import com.obinot.app.ui.components.LocalReduceMotion
import com.obinot.app.platform.exportNoteMarkdownToUri
import com.obinot.app.platform.rememberFileCreateLauncher
import com.obinot.app.platform.rememberTextSharer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material.icons.filled.Folder
import com.obinot.app.ui.components.LocalFrostedBackdrop
import com.obinot.app.ui.components.frostedSurface
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult

import com.obinot.app.ui.components.FrostedModalBottomSheet
import com.obinot.app.ui.components.MySpaceChatSheet
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.togetherWith
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import com.obinot.app.ui.components.spring
import com.obinot.app.ui.components.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items as staggeredItems
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.StickyNote2
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.backhandler.BackHandler
import com.obinot.app.data.formatMillis
import com.obinot.app.data.parseIsoUtcMillis
import com.obinot.app.platform.PlatformFilePickerSheetHost
import com.obinot.app.platform.PlatformUri
import com.obinot.app.platform.exportNoteToBinotFile
import com.obinot.app.platform.rememberAppVersionName
import com.obinot.app.platform.rememberDocumentPicker
import com.obinot.app.platform.rememberExternalUrlOpener
import com.obinot.app.platform.rememberFileDropImporter
import com.obinot.app.platform.rememberFileSharer
import com.obinot.app.platform.rememberFlagPref
import com.obinot.app.platform.rememberIsLandscape
import com.obinot.app.platform.rememberPlatformContext
import com.obinot.app.platform.supportsCustomPickerSheet
import com.obinot.app.platform.supportsInAppUpdate
import com.obinot.app.resources.*
import com.obinot.app.ui.theme.parseHexColor
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obinot.app.data.LabelEntity
import com.obinot.app.data.NoteEntity
import com.obinot.app.ui.components.BouncyButton
import com.obinot.app.ui.components.BouncyIconButton
import com.obinot.app.ui.components.BouncyOutlinedButton
import com.obinot.app.ui.components.BouncyToggleButton
import com.obinot.app.ui.components.expressiveSegmentedSpacing
import com.obinot.app.ui.components.MarkdownText
import com.obinot.app.ui.components.bouncyClickable
import com.obinot.app.ui.components.observeBouncyPress
import com.obinot.app.ui.theme.isDynamicLabelColor
import com.obinot.app.ui.theme.resolveLabelColors
import com.obinot.app.ui.theme.resolveLabelDotColor
import com.obinot.app.viewmodel.HistoryViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Stable
class MagneticSwipeState {
    var activeId by mutableStateOf<Int?>(null)
    var dragX by mutableFloatStateOf(0f)
    var isDismissing by mutableStateOf(false)

    /**
     * Columnas actuales del grid que contiene las cards.
     * 1 = lista simple (portrait, vista lista).
     * 2+ = grid (multi-columna).
     *
     * Lo usa DismissibleNoteCard para decidir el ripple de vecinos:
     *   - 1 columna: ripple sobre todos los vecinos verticales.
     *   - 2+ columnas: solo el vecino inmediato en la MISMA columna.
     *     Los vecinos de la misma fila (columnas adyacentes) NO se mueven,
     *     para evitar overlap horizontal.
     */
    var columnCount by mutableIntStateOf(1)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    onNoteClick: (Int) -> Unit,
    onTrashClick: () -> Unit,
    onImportFile: suspend (PlatformUri) -> Int?,
    useNativePicker: Boolean = false,
    onOverlayOpenChange: (Boolean) -> Unit = {}
) {
    val context = rememberPlatformContext()
    val haptics = LocalHapticFeedback.current
    val isLandscape = rememberIsLandscape()
    val openUrl = rememberExternalUrlOpener()
    val fileSharer = rememberFileSharer()
    val rawNotes by viewModel.filteredNotes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val latestRelease by viewModel.latestRelease.collectAsState()
    val labelColors by viewModel.labelColors.collectAsState()

    val uniqueLabels by viewModel.uniqueLabels.collectAsState()
    val selectedLabels by viewModel.selectedLabels.collectAsState()
    val isMultiSelectLabelMode by viewModel.isMultiSelectLabelMode.collectAsState()
    val sortMode by viewModel.sortMode.collectAsState()

    var selectionMode by remember { mutableStateOf(false) }
    var selectedNotes by remember { mutableStateOf(setOf<Int>()) }
    var showSelectionMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showNewLabelDialog by remember { mutableStateOf(false) }
    var newLabelInput by remember { mutableStateOf("") }
    var newLabelColor by remember { mutableStateOf(LabelEntity.DEFAULT_COLOR) }

    var labelBeingManaged by remember { mutableStateOf<String?>(null) }
    var renameLabelInput by remember { mutableStateOf("") }
    var renameLabelColor by remember { mutableStateOf(LabelEntity.DEFAULT_COLOR) }
    var showDeleteMultipleLabelsDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    var isSearchFocused by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    val space by viewModel.space.collectAsState()
    // Filtrado síncrono por espacio: `filteredNotes` llega un instante después de
    // cambiar de pestaña; sin esto se alcanzan a pintar notas de Audio con la UI
    // de MySpace (y viceversa) produciendo el parpadeo.
    val notes = remember(rawNotes, space) {
        rawNotes.filter {
            if (space == NoteEntity.SPACE_MYSPACE) it.space == NoteEntity.SPACE_MYSPACE
            else it.space != NoteEntity.SPACE_MYSPACE
        }
    }
    val folders by viewModel.folders.collectAsState()
    val moveEvent by viewModel.moveEvent.collectAsState()
    val aiAvailable by viewModel.aiAvailable.collectAsState()
    val mySpaceFont by viewModel.mySpaceFont.collectAsState()

    // Motor de precarga: guarda las notas visibles y pre-renderiza sus
    // diagramas/imágenes para que abrir una nota sea instantáneo.
    LaunchedEffect(notes) { com.obinot.app.data.NotePreloadCache.putAll(notes) }
    com.obinot.app.ui.components.PreloadNotesEffect(notes)
    val mySpaceChatMessages by viewModel.mySpaceChatMessages.collectAsState()
    val isMySpaceChatSending by viewModel.isMySpaceChatSending.collectAsState()
    val pendingChatEdit by viewModel.pendingChatEdit.collectAsState()
    var showMySpaceChat by remember { mutableStateOf(false) }
    val noteImagesEnabled by viewModel.noteImagesEnabled.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val reduceMotion = LocalReduceMotion.current
    val clipboardManager = LocalClipboardManager.current
    val textSharer = rememberTextSharer()
    val exportMdLauncher = rememberFileCreateLauncher("text/markdown")
    val dupSuffix = stringResource(Res.string.myspace_duplicate_suffix)
    var selectedFolderId by remember { mutableStateOf<Long?>(null) }
    var mySpaceOverlay by remember { mutableStateOf<MySpaceOverlay>(MySpaceOverlay.None) }
    val overlayOpen = mySpaceOverlay !is MySpaceOverlay.None
    LaunchedEffect(overlayOpen) { onOverlayOpenChange(overlayOpen) }
    DisposableEffect(Unit) { onDispose { onOverlayOpenChange(false) } }
    var showMoveDialog by remember { mutableStateOf(false) }
    var moveMode by remember { mutableStateOf(HistoryViewModel.MoveMode.KEEP) }
    var moveFolderId by remember { mutableStateOf<Long?>(null) }
    var moveInProgress by remember { mutableStateOf(false) }
    var showDeleteAudioDialog by remember { mutableStateOf(false) }
    var showSelectionExport by remember { mutableStateOf(false) }

    val gridPref = rememberFlagPref("is_grid_view", true)
    var isGridView by remember { mutableStateOf(gridPref.value) }

    val focusManager = LocalFocusManager.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val notesById = remember(notes) { notes.associateBy { it.id } }
    val isAllPinned = remember(selectedNotes, notesById) {
        selectedNotes.isNotEmpty() && selectedNotes.all { notesById[it]?.isPinned == true }
    }

    val pinnedNotes = remember(notes) { notes.filter { it.isPinned } }
    val unpinnedNotes = remember(notes) { notes.filter { !it.isPinned } }

    val gridState = rememberLazyStaggeredGridState()
    val isFabExpanded by remember { derivedStateOf { gridState.firstVisibleItemIndex == 0 } }

    val swipeState = remember { MagneticSwipeState() }
    val orderedNoteIds = remember(pinnedNotes, unpinnedNotes) {
        pinnedNotes.map { it.id } + unpinnedNotes.map { it.id }
    }

    // Número real de columnas del grid. Se computa acá (en vez de in-line
    // en el LazyVerticalStaggeredGrid) porque también lo consume
    // swipeState.columnCount para el ripple de vecinos.
    val gridColumnCount = when {
        !isGridView -> if (isLandscape) 2 else 1
        isLandscape -> 3
        else -> 2
    }
    // Vista de una sola columna (lista): los emojis de nota se muestran más
    // grandes para destacar como marcador visual.
    val isSingleColumn = gridColumnCount == 1

    LaunchedEffect(gridColumnCount) {
        swipeState.columnCount = gridColumnCount
    }

    val sortOptions = remember {
        listOf(
            Icons.Default.Edit to Res.string.sort_modified,
            Icons.Default.CalendarToday to Res.string.sort_created,
            Icons.Default.SortByAlpha to Res.string.history_sort_alpha
        )
    }
    // La fecha mostrada en cada tarjeta sigue al criterio activo: creación o
    // última modificación. Así el orden de la lista siempre coincide con la fecha
    // visible en la tarjeta.
    val showCreatedDate = sortMode == 1

    val currentVersion = rememberAppVersionName()

    val isTransitioning = animatedVisibilityScope.transition.currentState != animatedVisibilityScope.transition.targetState

    LaunchedEffect(Unit) {
        if (supportsInAppUpdate) {
            viewModel.checkForAppUpdate(currentVersion)
        }
    }

    val documentPicker = rememberDocumentPicker(arrayOf("*/*"))
    val startImport: () -> Unit = {
        documentPicker.launch { uri ->
            if (uri != null) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(getString(Res.string.snackbar_importing))
                    val newId = onImportFile(uri)
                    if (newId != null) {
                        onNoteClick(newId)
                    } else {
                        snackbarHostState.showSnackbar(getString(Res.string.snackbar_import_failed))
                    }
                }
            }
        }
    }

    var showNativePickerSheet by remember { mutableStateOf(false) }
    val useCustomPickerSheet = useNativePicker && supportsCustomPickerSheet

    fun launchImportPicker() {
        if (useCustomPickerSheet) {
            showNativePickerSheet = true
        } else {
            startImport()
        }
    }

    var isDragHovering by remember { mutableStateOf(false) }

    val dropModifier = rememberFileDropImporter(
        snackbarHostState = snackbarHostState,
        onHoverChange = { isDragHovering = it },
        onImportFile = onImportFile,
        onFirstImported = onNoteClick
    )

    LaunchedEffect(moveEvent) {
        val ev = moveEvent ?: return@LaunchedEffect
        val msg = when {
            ev.mode == HistoryViewModel.MoveMode.AI_SPLIT -> getString(Res.string.myspace_move_success)
            ev.count > 1 && ev.mode == HistoryViewModel.MoveMode.KEEP -> getString(Res.string.myspace_move_success_many, ev.count)
            else -> getString(Res.string.myspace_move_success)
        }
        // No consumir antes de mostrar: cambiar el estado cancelaría el efecto
        // (y el snackbar con "Deshacer" desaparecía antes de verse).
        val res = snackbarHostState.showSnackbar(
            message = msg,
            actionLabel = getString(Res.string.common_undo),
            duration = SnackbarDuration.Long
        )
        if (res == SnackbarResult.ActionPerformed) viewModel.undoLastMove()
        viewModel.consumeMoveEvent()
    }

    BackHandler(enabled = overlayOpen || searchOpen || isSearchFocused || searchQuery.isNotEmpty() || selectionMode || drawerState.isOpen) {
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else if (overlayOpen) {
            mySpaceOverlay = MySpaceOverlay.None
        } else if (selectionMode) {
            selectionMode = false; selectedNotes = emptySet()
        } else if (searchOpen) {
            focusManager.clearFocus()
            viewModel.updateSearchQuery("")
            isSearchFocused = false
            searchOpen = false
        } else if (isSearchFocused) {
            focusManager.clearFocus()
        } else {
            viewModel.updateSearchQuery("")
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !isTransitioning && !overlayOpen,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(bottom = com.obinot.app.ui.components.LocalBottomBarInset.current)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(Modifier.height(24.dp))

                    // ---------- Drawer header ----------
                    Text(
                        text = stringResource(Res.string.history_drawer_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                    )
                    Text(
                        text = stringResource(Res.string.history_drawer_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                    )

                    Spacer(Modifier.height(20.dp))

                    // ---------- Sort ----------
                    DrawerSectionHeader(
                        icon = Icons.AutoMirrored.Filled.Sort,
                        title = stringResource(Res.string.history_sort_by)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(expressiveSegmentedSpacing)
                    ) {
                        sortOptions.forEachIndexed { index, (icon, descriptionRes) ->
                            BouncyToggleButton(
                                checked = sortMode == index,
                                onCheckedChange = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.setSortMode(index)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = stringResource(descriptionRes),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Vista y etiquetas solo existen en Audio; en MySpace se ocultan.
                    if (space != NoteEntity.SPACE_MYSPACE) {
                    // ---------- View (grid/list) ----------
                    DrawerSectionHeader(
                        icon = Icons.Outlined.GridView,
                        title = stringResource(Res.string.history_view_section)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(expressiveSegmentedSpacing)
                    ) {
                        BouncyToggleButton(
                            checked = isGridView,
                            onCheckedChange = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                isGridView = true
                                gridPref.set(true)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Outlined.GridView,
                                contentDescription = stringResource(Res.string.history_view_grid),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        BouncyToggleButton(
                            checked = !isGridView,
                            onCheckedChange = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                isGridView = false
                                gridPref.set(false)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Outlined.ViewAgenda,
                                contentDescription = stringResource(Res.string.history_view_list),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(12.dp))

                    // ---------- Labels ----------
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Label,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            stringResource(Res.string.history_labels_header),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (isMultiSelectLabelMode && selectedLabels.isNotEmpty()) {
                            BouncyIconButton(
                                onClick = { showDeleteMultipleLabelsDialog = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = stringResource(Res.string.history_labels_delete_cd),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        BouncyIconButton(
                            onClick = { viewModel.setMultiSelectLabelMode(!isMultiSelectLabelMode) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Default.Checklist,
                                contentDescription = stringResource(Res.string.history_labels_multiselect_cd),
                                tint = if (isMultiSelectLabelMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    // All notes item
                    LabelDrawerItem(
                        text = stringResource(Res.string.history_all_notes),
                        leadingContent = {
                            Icon(
                                Icons.AutoMirrored.Filled.StickyNote2,
                                contentDescription = null,
                                tint = if (selectedLabels.isEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        isSelected = selectedLabels.isEmpty(),
                        onClick = {
                            viewModel.clearLabelFilter()
                            if (!isMultiSelectLabelMode) coroutineScope.launch { drawerState.close() }
                        }
                    )

                    uniqueLabels.forEach { label ->
                        val isLabelSelected = label in selectedLabels
                        val assignedHex = labelColors[label]
                        val dotColor = resolveLabelDotColor(assignedHex)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isLabelSelected) MaterialTheme.colorScheme.secondaryContainer
                                    else Color.Transparent
                                )
                                .combinedClickable(
                                    onClick = {
                                        viewModel.toggleLabelFilter(label)
                                        if (!isMultiSelectLabelMode) coroutineScope.launch { drawerState.close() }
                                    },
                                    onLongClick = {
                                        labelBeingManaged = label
                                        renameLabelInput = label
                                        renameLabelColor = assignedHex ?: LabelEntity.DEFAULT_COLOR
                                    }
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            if (isMultiSelectLabelMode) {
                                Checkbox(
                                    checked = isLabelSelected,
                                    onCheckedChange = { viewModel.toggleLabelFilter(label) }
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                label,
                                color = if (isLabelSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (!isMultiSelectLabelMode) {
                                BouncyIconButton(
                                    onClick = {
                                        labelBeingManaged = label
                                        renameLabelInput = label
                                        renameLabelColor = assignedHex ?: LabelEntity.DEFAULT_COLOR
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = stringResource(Res.string.history_label_edit_cd),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    // Create label item
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .bouncyClickable(pressedScale = 0.97f) {
                                newLabelInput = ""
                                newLabelColor = LabelEntity.DEFAULT_COLOR
                                showNewLabelDialog = true
                                coroutineScope.launch { drawerState.close() }
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.5.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            stringResource(Res.string.history_create_label),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    }

                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(12.dp))

                    // ---------- Trash ----------
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .bouncyClickable(pressedScale = 0.97f) {
                                coroutineScope.launch { drawerState.close() }
                                onTrashClick()
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            stringResource(Res.string.trash_title),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            snackbarHost = {
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.padding(bottom = com.obinot.app.ui.components.LocalBottomBarInset.current)
    )
},
            topBar = {
                if (!overlayOpen) {
                if (selectionMode) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.displayCutout)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                            ) {
                                BouncyIconButton(onClick = { selectionMode = false; selectedNotes = emptySet() }) {
                                    Icon(Icons.Default.Close, contentDescription = stringResource(Res.string.common_cancel))
                                }
                                Text(
                                    text = stringResource(Res.string.history_selected_count, selectedNotes.size),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(start = 4.dp).weight(1f)
                                )
                                val allAudioSelected = notes.isNotEmpty() && selectedNotes.size >= notes.size
                                BouncyIconButton(onClick = {
                                    selectedNotes = if (allAudioSelected) emptySet() else notes.map { it.id }.toSet()
                                    if (selectedNotes.isEmpty()) selectionMode = false
                                }) {
                                    Icon(
                                        Icons.Default.SelectAll,
                                        contentDescription = stringResource(Res.string.select_all),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (selectedNotes.size == 1) {
                                    SelectionActionChip(
                                        icon = Icons.Default.Share,
                                        label = stringResource(Res.string.share)
                                    ) { showSelectionExport = true }
                                }
                                SelectionActionChip(
                                    icon = Icons.Default.PushPin,
                                    label = stringResource(if (isAllPinned) Res.string.unpin else Res.string.pin)
                                ) {
                                    viewModel.togglePinMultiple(selectedNotes, !isAllPinned)
                                    selectionMode = false; selectedNotes = emptySet()
                                }
                                SelectionActionChip(
                                    icon = Icons.Default.ContentCopy,
                                    label = stringResource(Res.string.clone)
                                ) {
                                    viewModel.cloneMultiple(selectedNotes)
                                    selectionMode = false; selectedNotes = emptySet()
                                }
                                SelectionActionChip(
                                    icon = Icons.AutoMirrored.Filled.StickyNote2,
                                    label = stringResource(Res.string.myspace_move_to)
                                ) {
                                    moveFolderId = null
                                    moveMode = HistoryViewModel.MoveMode.KEEP
                                    showMoveDialog = true
                                }
                                SelectionActionChip(
                                    icon = Icons.Default.Audiotrack,
                                    label = stringResource(Res.string.delete_audio_keep_text)
                                ) { showDeleteAudioDialog = true }
                                SelectionActionChip(
                                    icon = Icons.Default.Delete,
                                    label = stringResource(Res.string.common_delete),
                                    destructive = true
                                ) { showDeleteDialog = true }
                            }
                        }
                    }
                } else {
                    with(animatedVisibilityScope) {
                        NotesTopBar(
                            space = space,
                            onSpaceChange = { newSpace ->
                                if (newSpace != space) {
                                    viewModel.setSpace(newSpace)
                                    viewModel.clearLabelFilter()
                                    selectionMode = false
                                    selectedNotes = emptySet()
                                    viewModel.updateSearchQuery("")
                                    searchOpen = false
                                    focusManager.clearFocus()
                                    selectedFolderId = null
                                }
                            },
                            query = searchQuery,
                            onQueryChange = { viewModel.updateSearchQuery(it) },
                            isSearchOpen = searchOpen,
                            onSearchOpenChange = { open ->
                                searchOpen = open
                                if (!open) {
                                    viewModel.updateSearchQuery("")
                                    focusManager.clearFocus()
                                    isSearchFocused = false
                                }
                            },
                            onFocusChange = { isSearchFocused = it },
                            onMenuClick = {
                                if (!isTransitioning) {
                                    coroutineScope.launch { drawerState.open() }
                                }
                            },
                            modifier = Modifier.animateEnterExit(
                                enter = scaleIn(initialScale = 0.9f, animationSpec = tween(300)) + fadeIn(tween(300)),
                                exit = scaleOut(targetScale = 0.9f, animationSpec = tween(300)) + fadeOut(tween(300))
                            )
                        )
                    }
                }
                }
            },
            floatingActionButton = {
                if (!selectionMode && !overlayOpen) {
                    with(sharedTransitionScope) {
                        val corner by animateDpAsState(
                            targetValue = if (isFabExpanded) 28.dp else 16.dp,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "fabCorner"
                        )
                        val fabInteractionSource = remember { MutableInteractionSource() }
                        val fabScale = remember { Animatable(1f) }
                        LaunchedEffect(fabInteractionSource) {
                            observeBouncyPress(fabInteractionSource, fabScale, pressedScale = 0.92f)
                        }

                        FloatingActionButton(
                            onClick = {
                                if (space == NoteEntity.SPACE_MYSPACE) {
                                    mySpaceOverlay = MySpaceOverlay.Editor(-1)
                                } else {
                                    launchImportPicker()
                                }
                            },
                            shape = RoundedCornerShape(corner),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp,
                                focusedElevation = 0.dp,
                                hoveredElevation = 0.dp
                            ),
                            interactionSource = fabInteractionSource,
                            modifier = Modifier
                                .padding(bottom = com.obinot.app.ui.components.LocalBottomBarInset.current)
                                .renderInSharedTransitionScopeOverlay(zIndexInOverlay = 1f)
                                .alpha(if (animatedVisibilityScope.transition.targetState == EnterExitState.Visible) 1f else 0f)
                                .graphicsLayer {
                                    scaleX = fabScale.value
                                    scaleY = fabScale.value
                                }
                                .then(
                                    with(animatedVisibilityScope) {
                                        Modifier.animateEnterExit(
                                            enter = scaleIn(
                                                initialScale = 0f,
                                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                            ),
                                            exit = scaleOut(targetScale = 0f, animationSpec = tween(300))
                                        )
                                    }
                                )
                                .animateContentSize(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    ),
                                    alignment = Alignment.Center
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = if (isFabExpanded) 20.dp else 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (space == NoteEntity.SPACE_MYSPACE) Icons.Default.Add else Icons.Default.Audiotrack,
                                    contentDescription = stringResource(
                                        if (space == NoteEntity.SPACE_MYSPACE) Res.string.myspace_new_note else Res.string.history_fab_import
                                    )
                                )
                                AnimatedVisibility(
                                    visible = isFabExpanded,
                                    enter = expandHorizontally(expandFrom = Alignment.Start, animationSpec = spring()) + fadeIn(animationSpec = spring()),
                                    exit = shrinkHorizontally(shrinkTowards = Alignment.Start, animationSpec = spring()) + fadeOut(animationSpec = spring())
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            stringResource(
                                                if (space == NoteEntity.SPACE_MYSPACE) Res.string.myspace_new_note else Res.string.history_fab_import
                                            ),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(dropModifier)
            ) {
                val isFiltered = searchQuery.isNotEmpty() || (space != NoteEntity.SPACE_MYSPACE && selectedLabels.isNotEmpty())

                // Cambio de pestaña con shared-axis suave + escala y fade:
                // ambos árboles se componen durante la transición, así nunca
                // queda un frame vacío ni se mezclan notas de espacios distintos.
                val isMySpaceTab = space == NoteEntity.SPACE_MYSPACE && !selectionMode
                val expoEase = com.obinot.app.ui.components.ObinotMotion.ExpressiveEase
                Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = isMySpaceTab,
                    transitionSpec = {
                        val toMySpace = targetState
                        (fadeIn(tween(300, easing = expoEase)) +
                            slideInHorizontally(tween(420, easing = expoEase)) { w ->
                                if (toMySpace) w / 6 else -w / 6
                            } +
                            scaleIn(
                                animationSpec = spring(dampingRatio = 0.78f, stiffness = 300f),
                                initialScale = 0.92f
                            ))
                            .togetherWith(
                                fadeOut(tween(190)) +
                                    slideOutHorizontally(tween(260, easing = expoEase)) { w ->
                                        if (toMySpace) -w / 9 else w / 9
                                    } +
                                    scaleOut(tween(240), targetScale = 0.96f)
                            )
                    },
                    contentAlignment = Alignment.Center,
                    label = "history_space_switch",
                    modifier = Modifier.fillMaxSize()
                ) { tabIsMySpace ->
                if (tabIsMySpace) {
                    val mySpaceIntroSeen by viewModel.mySpaceIntroSeen.collectAsState()
                    if (!mySpaceIntroSeen) {
                        MySpaceIntroDialog(onDismiss = { viewModel.dismissMySpaceIntro() })
                    }
                    MySpaceTabContent(
                        notes = notes,
                        folders = folders,
                        selectedFolderId = selectedFolderId,
                        aiAvailable = aiAvailable,
                        onFolderSelected = { selectedFolderId = it },
                        onCreateFolder = { name -> coroutineScope.launch { viewModel.createFolder(name) } },
                        onCreateFolderForMove = { name -> viewModel.createFolder(name) },
                        onDeleteFolder = { folder -> coroutineScope.launch { viewModel.deleteFolder(folder.id) } },
                        onOpenNote = { note -> mySpaceOverlay = MySpaceOverlay.Reader(note.id) },
                        onDeleteNotes = { ids -> viewModel.trashNotes(ids) },
                        onDuplicateNotes = { ids -> viewModel.duplicateNotes(ids, dupSuffix) },
                        onMoveNotesToFolder = { ids, folderId -> viewModel.moveMySpaceNotesToFolder(ids, folderId) },
                        onMergeNotesAi = { ids -> viewModel.mergeMySpaceNotesWithAi(ids) },
                        onMergeDone = {
                            coroutineScope.launch {
                                val res = snackbarHostState.showSnackbar(
                                    message = getString(Res.string.myspace_merge_ai_done),
                                    actionLabel = getString(Res.string.common_undo),
                                    duration = SnackbarDuration.Long
                                )
                                if (res == SnackbarResult.ActionPerformed) viewModel.undoLastMove()
                            }
                        },
                        onOpenChat = { showMySpaceChat = true },
                        onSetCover = { id, json ->
                            notes.firstOrNull { it.id == id }?.let { viewModel.setNoteCover(it, json) }
                        },
                        onShowMessage = { msg -> coroutineScope.launch { snackbarHostState.showSnackbar(msg) } },
                        modifier = Modifier.fillMaxSize()
                    )
                    if (showMySpaceChat) {
                        MySpaceChatSheet(
                            messages = mySpaceChatMessages,
                            isSending = isMySpaceChatSending,
                            hasNotes = notes.any { it.folderId == selectedFolderId },
                            pendingEdit = pendingChatEdit,
                            onSend = { text -> viewModel.sendMySpaceChat(text, selectedFolderId) },
                            onClear = { viewModel.clearMySpaceChat() },
                            onConfirmEdit = { viewModel.confirmPendingChatEdit() },
                            onDismissEdit = { viewModel.dismissPendingChatEdit() },
                            onDismiss = { showMySpaceChat = false }
                        )
                    }
                } else if (notes.isEmpty()) {
                    if (isFiltered) {
                        HistoryEmptyState(
                            icon = Icons.Default.Search,
                            title = stringResource(Res.string.history_no_results_title),
                            subtitle = stringResource(Res.string.history_no_results_subtitle),
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        HistoryEmptyState(
                            icon = Icons.Default.Audiotrack,
                            title = stringResource(Res.string.history_empty_title),
                            subtitle = stringResource(Res.string.history_empty_subtitle),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Chip de filtro activo (solo si hay search o labels).
                        if (isFiltered) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                            ) {
                                val resultCount = notes.size
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Search,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = pluralStringResource(
                                                Res.plurals.history_results_count,
                                                resultCount,
                                                resultCount
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        with(animatedVisibilityScope) {
                            LazyVerticalStaggeredGrid(
                                columns = StaggeredGridCells.Fixed(gridColumnCount),
                                state = gridState,
                                contentPadding = PaddingValues(bottom = com.obinot.app.ui.components.LocalBottomBarInset.current + 88.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                                    .animateEnterExit(
                                        enter = slideInVertically(initialOffsetY = { 100 }, animationSpec = tween(300)) + fadeIn(tween(300)),
                                        exit = slideOutVertically(targetOffsetY = { 100 }, animationSpec = tween(300)) + fadeOut(tween(300))
                                    ),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalItemSpacing = 8.dp
                            ) {
                                if (pinnedNotes.isNotEmpty()) {
                                    item(span = StaggeredGridItemSpan.FullLine) {
                                        HistorySectionChip(
                                            icon = Icons.Default.PushPin,
                                            title = stringResource(Res.string.history_section_pinned),
                                            count = pinnedNotes.size,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    staggeredItems(pinnedNotes, key = { it.id }) { note ->
                                        DismissibleNoteCard(
                                            note = note,
                                            modifier = Modifier.animateItem(),
                                            showCreatedDate = showCreatedDate,
                                            singleColumn = isSingleColumn,
                                            isSelected = selectedNotes.contains(note.id),
                                            selectedLabels = selectedLabels,
                                            labelColors = labelColors,
                                            selectionMode = selectionMode,
                                            sharedTransitionScope = sharedTransitionScope,
                                            animatedVisibilityScope = animatedVisibilityScope,
                                            viewModel = viewModel,
                                            parentScope = coroutineScope,
                                            snackbarHostState = snackbarHostState,
                                            swipeState = swipeState,
                                            orderedNoteIds = orderedNoteIds,
                                            onSelect = {
                                                if (selectionMode) {
                                                    selectedNotes = if (selectedNotes.contains(note.id)) selectedNotes - note.id else selectedNotes + note.id
                                                    if (selectedNotes.isEmpty()) selectionMode = false
                                                } else { onNoteClick(note.id) }
                                            },
                                            onLongSelect = { if (!selectionMode) { selectionMode = true; selectedNotes = setOf(note.id) } }
                                        )
                                    }
                                }

                                if (unpinnedNotes.isNotEmpty()) {
                                    item(span = StaggeredGridItemSpan.FullLine) {
                                        HistorySectionChip(
                                            icon = Icons.AutoMirrored.Filled.StickyNote2,
                                            title = stringResource(Res.string.history_section_collection),
                                            count = unpinnedNotes.size,
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    staggeredItems(unpinnedNotes, key = { it.id }) { note ->
                                        DismissibleNoteCard(
                                            note = note,
                                            modifier = Modifier.animateItem(),
                                            showCreatedDate = showCreatedDate,
                                            singleColumn = isSingleColumn,
                                            isSelected = selectedNotes.contains(note.id),
                                            selectedLabels = selectedLabels,
                                            labelColors = labelColors,
                                            selectionMode = selectionMode,
                                            sharedTransitionScope = sharedTransitionScope,
                                            animatedVisibilityScope = animatedVisibilityScope,
                                            viewModel = viewModel,
                                            parentScope = coroutineScope,
                                            snackbarHostState = snackbarHostState,
                                            swipeState = swipeState,
                                            orderedNoteIds = orderedNoteIds,
                                            onSelect = {
                                                if (selectionMode) {
                                                    selectedNotes = if (selectedNotes.contains(note.id)) selectedNotes - note.id else selectedNotes + note.id
                                                    if (selectedNotes.isEmpty()) selectionMode = false
                                                } else { onNoteClick(note.id) }
                                            },
                                            onLongSelect = { if (!selectionMode) { selectionMode = true; selectedNotes = setOf(note.id) } }
                                        )
                                    }
                                }
                                item(span = StaggeredGridItemSpan.FullLine) { Spacer(modifier = Modifier.height(100.dp)) }
                            }
                        }
                    }
                }

                } // AnimatedContent space switch

                if (isDragHovering) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = 3.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 32.dp, vertical = 24.dp)
                        ) {
                            Icon(
                                Icons.Default.Audiotrack,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                stringResource(Res.string.history_drop_to_import),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                stringResource(Res.string.history_drop_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            
                }

                // ============ MySpace overlays (editor / reader) ============
                AnimatedContent(
                    targetState = mySpaceOverlay,
                    transitionSpec = {
                        val easing = com.obinot.app.ui.components.ObinotMotion.ExpressiveEase
                        (fadeIn(tween(300, easing = easing)) +
                            slideInVertically(tween(420, easing = easing)) { it / 7 } +
                            scaleIn(
                                animationSpec = spring(dampingRatio = 0.80f, stiffness = 320f),
                                initialScale = 0.94f
                            )).togetherWith(
                            fadeOut(tween(180)) +
                                slideOutVertically(tween(240)) { it / 12 } +
                                scaleOut(tween(220), targetScale = 0.98f)
                        )
                    },
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize(),
                    label = "myspace_overlay"
                ) { overlay ->
                    when (overlay) {
                        is MySpaceOverlay.None -> Unit
                        is MySpaceOverlay.Editor -> {
                            val editorId = overlay.noteId
                            val editingNote = if (editorId >= 0) notes.firstOrNull { it.id == editorId } else null
                            val initialBody = editingNote?.let { n ->
                                n.summary?.replace(Regex("<!--BINOT_META:.*?-->"), "")?.trim()?.takeIf { it.isNotBlank() }
                                    ?: n.rawText
                            } ?: ""
                            MySpaceEditorScreen(
                                isNew = editorId < 0,
                                initialTitle = editingNote?.title ?: "",
                                initialBody = initialBody,
                                initialCover = remember(editorId, editingNote?.coverJson) {
                                    if (editingNote == null) randomMySpaceCover()
                                    else parseMySpaceCover(editingNote.coverJson)
                                },
                                aiAvailable = aiAvailable,
                                fontIndex = mySpaceFont,
                                onBack = { mySpaceOverlay = MySpaceOverlay.None },
                                onSave = { newTitle, newBody, newCover ->
                                    val safeTitle = newTitle.ifBlank { editingNote?.title?.takeIf { it.isNotBlank() } ?: "" }
                                    coroutineScope.launch {
                                        if (editingNote != null) {
                                            viewModel.updateMySpaceNote(editingNote, safeTitle, newBody, newCover.toJson())
                                        } else {
                                            viewModel.createMySpaceNote(safeTitle, newBody, selectedFolderId, newCover.toJson())
                                        }
                                        mySpaceOverlay = MySpaceOverlay.None
                                    }
                                },
                                onRestyleWithAi = { text -> viewModel.restyleWithAi(text) },
                                snackbarHostState = snackbarHostState,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        is MySpaceOverlay.Reader -> {
                            val readingNote = notes.firstOrNull { it.id == overlay.noteId }
                            if (readingNote != null) {
                                MySpaceReaderScreen(
                                    note = readingNote,
                                    fontIndex = mySpaceFont,
                                    onFontChange = { viewModel.saveMySpaceFont(it) },
                                    onBack = { mySpaceOverlay = MySpaceOverlay.None },
                                    onEdit = { mySpaceOverlay = MySpaceOverlay.Editor(readingNote.id) },
                                    onCoverChange = { json ->
                                        coroutineScope.launch { viewModel.setNoteCover(readingNote, json) }
                                    },
                                    onShowMessage = { msg -> coroutineScope.launch { snackbarHostState.showSnackbar(msg) } },
                                    snackbarHostState = snackbarHostState,
                                    noteImagesEnabled = noteImagesEnabled,
                                    appLanguage = appLanguage,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                // ============ Audio selection export sheet ============
                if (showSelectionExport) {
                    val exportNotes = selectedNotes.mapNotNull { id -> notesById[id] }
                    if (exportNotes.isNotEmpty()) {
                        val exportText = exportNotes.joinToString("\n\n---\n\n") { n ->
                            val header = if (n.title.isNotBlank()) "# ${n.title}\n\n" else ""
                            header + (n.summary?.takeIf { it.isNotBlank() } ?: n.rawText)
                        }
                        val combinedNote = if (exportNotes.size == 1) exportNotes.first() else exportNotes.first().copy(
                            id = 0,
                            title = "Obinot Notes",
                            rawText = exportText,
                            summary = null,
                            createdAt = 0L
                        )
                        fun closeSelection() {
                            showSelectionExport = false
                            selectionMode = false
                            selectedNotes = emptySet()
                        }
                        TextExportSheet(
                            title = stringResource(Res.string.result_export_title),
                            onDismiss = { closeSelection() },
                            extraOption = if (exportNotes.size == 1) {
                                {
                                    val noteToShare = exportNotes.first()
                                    BouncyButton(
                                        onClick = {
                                            closeSelection()
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(getString(Res.string.snackbar_generating_binot))
                                                val outcome = exportNoteToBinotFile(context, noteToShare, labelColors)
                                                val shareUri = outcome.shareUri
                                                if (shareUri != null) {
                                                    fileSharer(
                                                        shareUri,
                                                        "application/zip",
                                                        getString(Res.string.share_text_binot, noteToShare.title)
                                                    )
                                                } else {
                                                    snackbarHostState.showSnackbar(getString(Res.string.snackbar_generate_failed))
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(stringResource(Res.string.result_export_share), fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else null,
                            onShareText = {
                                closeSelection()
                                textSharer(exportText)
                            },
                            onCopyText = {
                                closeSelection()
                                clipboardManager.setText(AnnotatedString(exportText))
                                coroutineScope.launch { snackbarHostState.showSnackbar(getString(Res.string.result_text_copied)) }
                            },
                            onExportMarkdown = {
                                closeSelection()
                                val safeTitle = combinedNote.title.ifBlank { "Obinot_Note" }.replace(Regex("[^a-zA-Z0-9.-]"), "_")
                                exportMdLauncher.launch("$safeTitle.md") { uri ->
                                    uri?.let {
                                        coroutineScope.launch {
                                            val ok = exportNoteMarkdownToUri(context, combinedNote, it)
                                            snackbarHostState.showSnackbar(
                                                getString(
                                                    if (ok) Res.string.result_export_markdown_success
                                                    else Res.string.result_export_markdown_failed
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                // ============ Move to MySpace sheet ============
                if (showMoveDialog) {
                    val moveIds = selectedNotes
                    MoveToMySpaceSheet(
                        selectedCount = moveIds.size,
                        folders = folders,
                        aiAvailable = aiAvailable,
                        inProgress = moveInProgress,
                        aiInProgress = moveInProgress && moveMode == HistoryViewModel.MoveMode.AI_SPLIT,
                        onDismiss = { if (!moveInProgress) showMoveDialog = false },
                        onCreateFolder = { name -> viewModel.createFolder(name) },
                        onConfirm = { folderId, mode ->
                            moveFolderId = folderId
                            moveMode = mode
                            moveInProgress = true
                            coroutineScope.launch {
                                val ok = viewModel.moveNotesToMySpace(moveIds, folderId, mode)
                                moveInProgress = false
                                showMoveDialog = false
                                selectionMode = false
                                selectedNotes = emptySet()
                                if (ok) {
                                    selectedFolderId = folderId
                                    viewModel.refreshNotes()
                                } else {
                                    snackbarHostState.showSnackbar(getString(Res.string.myspace_move_failed))
                                }
                            }
                        }
                    )
                }

                if (showDeleteAudioDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeleteAudioDialog = false },
                        title = { Text(stringResource(Res.string.delete_audio_confirm_title)) },
                        text = { Text(stringResource(Res.string.delete_audio_confirm_body)) },
                        confirmButton = {
                            TextButton(onClick = {
                                showDeleteAudioDialog = false
                                val ids = selectedNotes
                                selectionMode = false
                                selectedNotes = emptySet()
                                coroutineScope.launch {
                                    viewModel.deleteAudioKeepingText(ids)
                                    snackbarHostState.showSnackbar(getString(Res.string.delete_audio_done))
                                }
                            }) { Text(stringResource(Res.string.delete_audio_keep_text), color = MaterialTheme.colorScheme.error) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteAudioDialog = false }) { Text(stringResource(Res.string.common_cancel)) }
                        }
                    )
                }
}
        }
    }

    if (showNativePickerSheet && useCustomPickerSheet) {
        PlatformFilePickerSheetHost(
            onDismiss = { showNativePickerSheet = false },
            onFileSelected = { uri ->
                showNativePickerSheet = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(getString(Res.string.snackbar_importing))
                    val newId = onImportFile(uri)
                    if (newId != null) {
                        onNoteClick(newId)
                    } else {
                        snackbarHostState.showSnackbar(getString(Res.string.snackbar_import_failed))
                    }
                }
            }
        )
    }

    if (showNewLabelDialog) {
        AlertDialog(
            onDismissRequest = { showNewLabelDialog = false },
            title = { Text(stringResource(Res.string.history_create_label)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = newLabelInput,
                        onValueChange = { newLabelInput = it },
                        label = { Text(stringResource(Res.string.history_label_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(stringResource(Res.string.history_label_color), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    LabelColorPicker(
                        selectedHex = newLabelColor,
                        onSelect = { newLabelColor = it }
                    )
                }
            },
            confirmButton = {
                BouncyButton(
                    onClick = {
                        if (newLabelInput.isNotBlank()) {
                            viewModel.createIndependentLabel(newLabelInput.trim(), newLabelColor)
                            showNewLabelDialog = false
                            newLabelInput = ""
                            newLabelColor = LabelEntity.DEFAULT_COLOR
                        }
                    }
                ) { Text(stringResource(Res.string.history_create)) }
            },
            dismissButton = {
                TextButton(onClick = { showNewLabelDialog = false }) {
                    Text(stringResource(Res.string.common_cancel))
                }
            }
        )
    }

    if (labelBeingManaged != null) {
        AlertDialog(
            onDismissRequest = { labelBeingManaged = null },
            title = { Text(stringResource(Res.string.history_edit_label)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = renameLabelInput,
                        onValueChange = { renameLabelInput = it },
                        label = { Text(stringResource(Res.string.history_label_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(stringResource(Res.string.history_label_color), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    LabelColorPicker(
                        selectedHex = renameLabelColor,
                        onSelect = { renameLabelColor = it }
                    )
                    TextButton(
                        onClick = {
                            labelBeingManaged?.let { viewModel.deleteLabel(it) }
                            labelBeingManaged = null
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(Res.string.history_delete_label))
                    }
                }
            },
            confirmButton = {
                BouncyButton(
                    onClick = {
                        val oldLabel = labelBeingManaged
                        if (oldLabel != null) {
                            if (renameLabelInput.isNotBlank() && renameLabelInput.trim() != oldLabel) {
                                viewModel.renameLabel(oldLabel, renameLabelInput.trim())
                                viewModel.setLabelColor(renameLabelInput.trim(), renameLabelColor)
                            } else {
                                viewModel.setLabelColor(oldLabel, renameLabelColor)
                            }
                        }
                        labelBeingManaged = null
                    }
                ) { Text(stringResource(Res.string.history_save)) }
            },
            dismissButton = {
                TextButton(onClick = { labelBeingManaged = null }) { Text(stringResource(Res.string.common_cancel)) }
            }
        )
    }

    if (showDeleteMultipleLabelsDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteMultipleLabelsDialog = false },
            title = { Text(stringResource(Res.string.history_delete_labels_title)) },
            text = { Text(stringResource(Res.string.history_delete_labels_body, selectedLabels.size)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteMultipleLabels(selectedLabels)
                    showDeleteMultipleLabelsDialog = false
                }) { Text(stringResource(Res.string.common_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteMultipleLabelsDialog = false }) { Text(stringResource(Res.string.common_cancel)) }
            }
        )
    }

    if (showDeleteDialog) {
        val deleteNotesMsg = pluralStringResource(
            Res.plurals.notes_moved_to_trash,
            selectedNotes.size,
            selectedNotes.size
        )
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(Res.string.history_delete_notes_title)) },
            text = { Text(stringResource(Res.string.history_delete_notes_body, selectedNotes.size)) },
            confirmButton = {
                TextButton(onClick = {
                    val idsToDelete = selectedNotes
                    viewModel.deleteMultiple(idsToDelete)
                    showDeleteDialog = false
                    selectionMode = false
                    selectedNotes = emptySet()
                    coroutineScope.launch {
                        val msg = deleteNotesMsg
                        val result = snackbarHostState.showSnackbar(
                            message = msg,
                            actionLabel = getString(Res.string.common_undo),
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            viewModel.undoDelete()
                        } else {
                            viewModel.clearRecentlyDeleted()
                        }
                    }
                }) { Text(stringResource(Res.string.common_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(stringResource(Res.string.common_cancel)) }
            }
        )
    }

    if (latestRelease != null && supportsInAppUpdate) {
        val scrollWall = remember {
            object : NestedScrollConnection {
                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset = available
                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = available
            }
        }
        val updateScrollState = rememberScrollState()
        val updateSheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
            confirmValueChange = { it != SheetValue.Hidden }
        )

        FrostedModalBottomSheet(
            // Intentionally non-dismissible: outside taps, back press and drag
            // gestures are ignored. The user closes it explicitly with "Later".
            onDismissRequest = {},
            sheetState = updateSheetState,
            sheetGesturesEnabled = false
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.66f)
                    .padding(horizontal = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.NewReleases,
                                contentDescription = stringResource(Res.string.update_icon_cd),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(Res.string.update_available_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = latestRelease!!.tag_name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            val releaseDate = remember(latestRelease!!.published_at) {
                                formatReleaseDate(latestRelease!!.published_at)
                            }
                            if (releaseDate != null) {
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(Res.string.update_released_on, releaseDate),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    stringResource(Res.string.update_changelog_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .nestedScroll(scrollWall)
                ) {
                    MarkdownText(
                        text = latestRelease!!.body?.takeIf { it.isNotBlank() }
                            ?: stringResource(Res.string.update_default_body),
                        scrollState = updateScrollState,
                        highlightsInfo = null,
                        onSavedHighlightClick = { _, _, _, _, _ -> },
                        onResolveSelection = { null },
                        highlightQuery = "",
                        fontFamily = FontFamily.SansSerif,
                        compact = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                BouncyButton(
                    onClick = {
                        val apkUrl = latestRelease!!.androidApkUrl() ?: latestRelease!!.html_url
                        apkUrl?.let(openUrl)
                        viewModel.dismissUpdateNotification()
                    },
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text(stringResource(Res.string.update_download_button), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BouncyOutlinedButton(
                        onClick = {
                            latestRelease?.html_url?.let(openUrl)
                            viewModel.dismissUpdateNotification()
                        },
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Text(
                            stringResource(Res.string.update_view_github),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                    BouncyOutlinedButton(
                        onClick = { viewModel.dismissUpdateNotification() },
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Text(
                            stringResource(Res.string.update_later),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

/** Formats GitHub's ISO-8601 `published_at` into a short local date, or null if unavailable. */
private fun formatReleaseDate(isoDate: String?): String? {
    if (isoDate.isNullOrBlank()) return null
    val millis = parseIsoUtcMillis(isoDate) ?: return isoDate.take(10).takeIf { it.isNotBlank() }
    return formatMillis(millis, "MMM d, yyyy")
}

// ============================================================
// Helper composables
// ============================================================

/**
 * Header de sección del drawer: ícono circular + título.
 */
@Composable
private fun DrawerSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Item de label en el drawer (All Notes y labels). Con dot + edit icon.
 */
@Composable
private fun LabelDrawerItem(
    text: String,
    leadingContent: @Composable () -> Unit,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
            )
            .bouncyClickable(pressedScale = 0.97f) { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        leadingContent()
        Spacer(Modifier.width(12.dp))
        Text(
            text,
            color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Chip de header de sección del grid (Pinned / Collection).
 */
@Composable
private fun HistorySectionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    count: Int,
    containerColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, top = 8.dp, bottom = 4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = containerColor
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}

/**
 * Empty state del History: ícono circular grande + título + subtítulo.
 * Consistente con el empty state del TrashScreen.
 */
@Composable
private fun HistoryEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            com.obinot.app.ui.components.EmptyStateArt(icon = icon)
            Spacer(Modifier.height(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

// ============================================================
// Selection dropdown
// ============================================================

@Composable
private fun SelectionDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    isAllPinned: Boolean,
    selectedCount: Int,
    onSelectAll: () -> Unit,
    onTogglePin: () -> Unit,
    onClone: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onMoveToMySpace: () -> Unit,
    onDeleteAudio: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest
    ) {
        DropdownMenuItem(
            text = { Text(stringResource(Res.string.select_all)) },
            leadingIcon = { Icon(Icons.Default.SelectAll, contentDescription = null) },
            onClick = onSelectAll
        )
        DropdownMenuItem(
            text = { Text(if (isAllPinned) stringResource(Res.string.unpin) else stringResource(Res.string.pin)) },
            leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null) },
            onClick = onTogglePin
        )
        DropdownMenuItem(
            text = { Text(stringResource(Res.string.clone)) },
            leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
            onClick = onClone
        )
        if (selectedCount == 1) {
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.share)) },
                leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                onClick = onShare
            )
        }
        DropdownMenuItem(
            text = { Text(stringResource(Res.string.myspace_move_to)) },
            leadingIcon = { Icon(Icons.AutoMirrored.Filled.StickyNote2, contentDescription = null) },
            onClick = onMoveToMySpace
        )
        DropdownMenuItem(
            text = { Text(stringResource(Res.string.delete_audio_keep_text)) },
            leadingIcon = { Icon(Icons.Default.Audiotrack, contentDescription = null) },
            onClick = onDeleteAudio
        )
        DropdownMenuItem(
            text = { Text(stringResource(Res.string.common_delete), color = MaterialTheme.colorScheme.error) },
            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            onClick = onDelete
        )
    }
}

// ============================================================
// Label color picker
// ============================================================

@Composable
private fun LabelColorPicker(
    selectedHex: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(LabelEntity.FULL_PALETTE) { hex ->
            val dynamic = isDynamicLabelColor(hex)
            val color = if (dynamic) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                parseHexColor(hex) ?: Color.Gray
            }
            val isSelected = if (dynamic) isDynamicLabelColor(selectedHex)
                             else selectedHex.equals(hex, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSelected) 3.dp else 0.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = stringResource(Res.string.common_selected_cd),
                        tint = if (color.luminance() > 0.5f) Color(0xFF1A1A1A) else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// ============================================================
// Dismissible note card (con fix multi-columna)
// ============================================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun DismissibleNoteCard(
    note: NoteEntity,
    modifier: Modifier = Modifier,
    showCreatedDate: Boolean = false,
    singleColumn: Boolean = false,
    isSelected: Boolean,
    selectedLabels: Set<String>,
    labelColors: Map<String, String>,
    selectionMode: Boolean,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: HistoryViewModel,
    parentScope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
    swipeState: MagneticSwipeState,
    orderedNoteIds: List<Int>,
    onSelect: () -> Unit,
    onLongSelect: () -> Unit
) {
    val context = rememberPlatformContext()
    val density = LocalDensity.current
    val maxOffsetPx = with(density) { 300.dp.toPx() }
    val thresholdPx = with(density) { 130.dp.toPx() }

    var localOffsetX by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()

    val isActive = swipeState.activeId == note.id

    val myIndex = remember(orderedNoteIds, note.id) { orderedNoteIds.indexOf(note.id) }
    val activeIndex = remember(orderedNoteIds, swipeState.activeId) {
        swipeState.activeId?.let { orderedNoteIds.indexOf(it) } ?: -1
    }
    val distance = if (myIndex == -1 || activeIndex == -1) 0 else abs(myIndex - activeIndex)
    val columnCount = swipeState.columnCount.coerceAtLeast(1)

    val neighborFactor = when {
        isActive -> 1f
        distance == 0 -> 0f
        columnCount == 1 -> {
            // Vista lista (1 columna): ripple exponencial sobre vecinos
            // verticales. Comportamiento original, funciona perfecto.
            (1f / (distance.toFloat() * distance.toFloat())) * 0.30f
        }
        else -> {
            // Vista grid (multi-columna): solo el vecino inmediato en la
            // MISMA columna. Los vecinos de la misma fila NO se mueven,
            // porque el ripple horizontal causaba overlap entre cards.
            val myColumn = myIndex % columnCount
            val activeColumn = activeIndex % columnCount
            val sameColumn = myColumn == activeColumn
            val rowDistance = distance / columnCount
            if (sameColumn && rowDistance == 1) 0.20f else 0f
        }
    }

    val neighborTarget = swipeState.dragX * neighborFactor
    val animatedNeighborOffset by androidx.compose.animation.core.animateFloatAsState(
        targetValue = neighborTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "neighborOffset"
    )

    val displayOffset = if (isActive) localOffsetX else animatedNeighborOffset

    val dragProgress = (abs(displayOffset) / thresholdPx).coerceIn(0f, 1f)
    val deleteColor by animateColorAsState(
        targetValue = if (dragProgress > 0f && isActive)
            MaterialTheme.colorScheme.errorContainer.copy(alpha = dragProgress)
        else Color.Transparent,
        label = "deleteColor"
    )
    val iconScale = 0.75f + 0.4f * dragProgress
    val iconAlpha = (dragProgress * 1.7f).coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            Modifier
                .matchParentSize()
                .background(deleteColor, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (isActive && dragProgress > 0.03f) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(Res.string.common_delete),
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                            alpha = iconAlpha
                        }
                )
            }
        }

        with(sharedTransitionScope) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(displayOffset.roundToInt(), 0) }
                    .draggable(
                        orientation = Orientation.Horizontal,
                        enabled = !selectionMode,
                        state = rememberDraggableState { delta ->
                            if (swipeState.activeId != note.id) {
                                swipeState.activeId = note.id
                            }
                            val progress = (abs(localOffsetX) / maxOffsetPx).coerceIn(0f, 1f)
                            val friction = if (progress < 0.35f) {
                                0.78f
                            } else {
                                val t = (progress - 0.35f) / 0.65f
                                0.78f + t * 0.22f
                            }
                            localOffsetX = (localOffsetX + delta * friction)
                                .coerceIn(-maxOffsetPx, maxOffsetPx)
                            swipeState.dragX = localOffsetX
                        },
                        onDragStopped = { velocity ->
                            val currentOffset = localOffsetX
                            val shouldDismiss = abs(currentOffset) > thresholdPx || abs(velocity) > 1200f
                            if (shouldDismiss) {
                                val target = if (currentOffset > 0) maxOffsetPx * 1.6f else -maxOffsetPx * 1.6f
                                scope.launch {
                                    animate(
                                        initialValue = currentOffset,
                                        targetValue = target,
                                        animationSpec = spring(
                                            dampingRatio = 0.70f,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    ) { value, _ ->
                                        localOffsetX = value
                                        swipeState.dragX = value
                                    }

                                    swipeState.activeId = null
                                    swipeState.dragX = 0f

                                    viewModel.deleteMultiple(setOf(note.id))
                                    parentScope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = getString(Res.string.snackbar_note_moved_to_trash),
                                            actionLabel = getString(Res.string.common_undo),
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.undoDelete()
                                        } else {
                                            viewModel.clearRecentlyDeleted()
                                        }
                                    }
                                }
                            } else {
                                scope.launch {
                                    animate(
                                        initialValue = currentOffset,
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.30f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) { value, _ ->
                                        localOffsetX = value
                                        swipeState.dragX = value
                                    }
                                    swipeState.activeId = null
                                    swipeState.dragX = 0f
                                }
                            }
                        }
                    )
            ) {
                NoteCard(
                    note = note,
                    isSelected = isSelected,
                    selectedLabels = selectedLabels,
                    labelColors = labelColors,
                    showCreatedDate = showCreatedDate,
                    singleColumn = singleColumn,
                    modifier = Modifier.sharedBounds(
                        sharedContentState = rememberSharedContentState("note-${note.id}"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
                        boundsTransform = { _, _ -> tween(300) }
                    ),
                    onLongClick = onLongSelect,
                    onClick = onSelect,
                    onLabelClick = { label -> viewModel.toggleLabelFilter(label) }
                )
            }
        }
    }
}

// ============================================================
// Notes top bar — barra flotante de Notas (título + lupa)
// ============================================================

@Composable
fun NotesTopBar(
    space: String,
    onSpaceChange: (String) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    isSearchOpen: Boolean,
    onSearchOpenChange: (Boolean) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val topInsets = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
    val safeTopMargin = if (topInsets < 24.dp) 24.dp else topInsets
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isSearchOpen) {
        if (isSearchOpen) {
            try {
                focusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = safeTopMargin + 8.dp, bottom = 6.dp)
    ) {
    AnimatedContent(
        targetState = isSearchOpen,
        transitionSpec = {
            (fadeIn(tween(180)) + slideInHorizontally { it / 5 })
                .togetherWith(fadeOut(tween(120)) + slideOutHorizontally { -it / 5 })
        },
        label = "topbar_search",
        modifier = Modifier.fillMaxWidth()
    ) { searchOpenNow ->
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        if (!searchOpenNow) {
            GlassIconButton(onClick = onMenuClick) {
                Icon(Icons.Default.Menu, stringResource(Res.string.history_menu_cd), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = stringResource(Res.string.nav_history),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp)
            )
            GlassIconButton(onClick = { onSearchOpenChange(true) }) {
                Icon(Icons.Default.Search, stringResource(Res.string.common_search), tint = MaterialTheme.colorScheme.onSurface)
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 14.dp)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Default.Search, stringResource(Res.string.common_search), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            stringResource(Res.string.history_search_placeholder),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .onFocusChanged { onFocusChange(it.isFocused) }
                    )
                }
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(Res.string.history_close_cd),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onQueryChange("")
                            onSearchOpenChange(false)
                        }
                )
            }
        }
    }
    }

    AnimatedVisibility(
        visible = !isSearchOpen,
        enter = expandVertically(tween(200)) + fadeIn(tween(180)),
        exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
    ) {
        val backdrop = LocalFrostedBackdrop.current
        val shape = RoundedCornerShape(26.dp)
        val containerModifier = if (backdrop != null) {
            Modifier
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .fillMaxWidth()
                .frostedSurface(
                    backdrop = backdrop,
                    shape = shape,
                    tint = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f),
                    fallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    radius = 20.dp
                )
        } else {
            Modifier
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .fillMaxWidth()
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        }
        Row(
            modifier = containerModifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(expressiveSegmentedSpacing)
        ) {
            BouncyToggleButton(
                checked = space != NoteEntity.SPACE_MYSPACE,
                onCheckedChange = { onSpaceChange(NoteEntity.SPACE_AUDIO) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Audiotrack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.notes_space_audio), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
            BouncyToggleButton(
                checked = space == NoteEntity.SPACE_MYSPACE,
                onCheckedChange = { onSpaceChange(NoteEntity.SPACE_MYSPACE) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.AutoMirrored.Filled.StickyNote2, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.notes_space_myspace), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
    }
}

@Composable
private fun GlassIconButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    val backdrop = LocalFrostedBackdrop.current
    val shape = CircleShape
    val glass = if (backdrop != null) {
        Modifier.size(44.dp).frostedSurface(
            backdrop = backdrop,
            shape = shape,
            tint = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f),
            fallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            radius = 18.dp
        )
    } else {
        Modifier.size(44.dp).clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHigh)
    }
    Box(modifier = glass, contentAlignment = Alignment.Center) {
        BouncyIconButton(onClick = onClick, modifier = Modifier.size(44.dp)) {
            content()
        }
    }
}

// ============================================================
// Note card (revamped)
// ============================================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteCard(
    note: NoteEntity,
    isSelected: Boolean = false,
    selectedLabels: Set<String> = emptySet(),
    labelColors: Map<String, String> = emptyMap(),
    showCreatedDate: Boolean = false,
    singleColumn: Boolean = false,
    modifier: Modifier = Modifier,
    onLongClick: () -> Unit = {},
    onClick: () -> Unit = {},
    onLabelClick: (String) -> Unit = {}
) {
    val displayDateMillis = if (showCreatedDate) note.creationMillis() else note.timestamp
    val formattedTimestamp = remember(displayDateMillis) { formatMillis(displayDateMillis, "dd MMM, HH:mm") }
    val parsedLabels = remember(note.label) {
        note.label?.split("|")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
    }
    val rawDisplayText = remember(note.summary, note.rawText) {
        if (!note.summary.isNullOrEmpty()) note.summary
        else if (note.rawText.isNotBlank()) note.rawText
        else null
    }

    val interactionSource = remember { MutableInteractionSource() }
    val cardScale = remember { Animatable(1f) }
    LaunchedEffect(interactionSource) {
        observeBouncyPress(interactionSource, cardScale, pressedScale = 0.97f)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = modifier
            .graphicsLayer {
                scaleX = cardScale.value
                scaleY = cardScale.value
            }
            .fillMaxWidth()
            .heightIn(max = 280.dp)
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Metadata chip: fecha. Con ícono de calendario.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = formattedTimestamp,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                if (note.isPinned) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Default.PushPin,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                }
                if (note.audioPath != null) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Audiotrack,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                if (!note.emoji.isNullOrBlank()) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = note.emoji,
                        style = MaterialTheme.typography.titleMedium,
                        // En vista de una columna el emoji es el marcador visual
                        // principal de la tarjeta: algo más grande que en la cuadrícula.
                        fontSize = if (singleColumn) 26.sp else 18.sp,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            // Labels: una sola fila con scroll horizontal.
            if (parsedLabels.isNotEmpty()) {
                val labels = parsedLabels
                if (labels.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        labels.forEach { label ->
                            val isLabelActive = label in selectedLabels
                            val assignedHex = labelColors[label]
                            val (chipColor, chipContentColor) = resolveLabelColors(assignedHex, isLabelActive)

                            Box(
                                modifier = Modifier
                                    .background(chipColor, RoundedCornerShape(50))
                                    .clickable { onLabelClick(label) }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Label,
                                        contentDescription = null,
                                        tint = chipContentColor,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = chipContentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (note.title.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (rawDisplayText != null) {
                Spacer(Modifier.height(6.dp))
                CardMarkdownPreview(
                    text = rawDisplayText,
                    maxLines = 6,
                    modifier = Modifier.weight(1f, fill = false)
                )
            } else {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(Res.string.history_waiting_ai),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
        }
    }
}

// ============================================================
// Card markdown preview
// ============================================================

@Composable
fun CardMarkdownPreview(
    text: String,
    maxLines: Int = 7,
    modifier: Modifier = Modifier
) {
    val onSurface = MaterialTheme.colorScheme.onSurface

    val cleaned = remember(text) { cleanMarkdownForPreview(text) }

    val previewLines = remember(cleaned, maxLines) {
        cleaned.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .take(maxLines)
    }

    val annotated = remember(previewLines, onSurface) {
        buildAnnotatedString {
            previewLines.forEachIndexed { i, line ->
                when {
                    line.startsWith("# ") -> {
                        withStyle(SpanStyle(fontSize = 11.sp, color = onSurface.copy(alpha = 0.85f))) {
                            appendInlineMarkdown(line.removePrefix("# "))
                        }
                    }
                    line.startsWith("## ") -> {
                        withStyle(SpanStyle(fontSize = 11.sp, color = onSurface.copy(alpha = 0.75f))) {
                            appendInlineMarkdown(line.removePrefix("## "))
                        }
                    }
                    line.startsWith("### ") -> {
                        withStyle(SpanStyle(fontSize = 11.sp, color = onSurface.copy(alpha = 0.65f))) {
                            appendInlineMarkdown(line.removePrefix("### "))
                        }
                    }
                    line.startsWith("- ") || line.startsWith("* ") -> {
                        withStyle(SpanStyle(color = onSurface.copy(alpha = 0.7f), fontSize = 11.sp)) {
                            append("• ")
                            appendInlineMarkdown(line.drop(2))
                        }
                    }
                    CARD_ORDERED_LINE_REGEX.matches(line) -> {
                        withStyle(SpanStyle(color = onSurface.copy(alpha = 0.7f), fontSize = 11.sp)) {
                            appendInlineMarkdown(line.replace(NUMBERED_PREFIX_REGEX, ""))
                        }
                    }
                    else -> {
                        withStyle(SpanStyle(color = onSurface.copy(alpha = 0.7f), fontSize = 11.sp)) {
                            appendInlineMarkdown(line)
                        }
                    }
                }
                if (i < previewLines.lastIndex) append("\n")
            }
        }
    }

    Text(
        text = annotated,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        lineHeight = 17.sp,
        modifier = modifier
    )
}

// Regexes hoisteados: antes se creaban en cada recomposición y por cada línea.
private val BINOT_META_STRIP_REGEX = Regex("<!--BINOT_META:.*?-->")
private val MERMAID_BLOCK_STRIP_REGEX = Regex("```mermaid[\\s\\S]*?```", RegexOption.MULTILINE)
private val MATH_BLOCK_STRIP_REGEX = Regex("\\$\\$[\\s\\S]*?\\$\\$", RegexOption.MULTILINE)
private val INLINE_MATH_STRIP_REGEX = Regex("""\$[^$\n]+?\$""")
private val QUOTE_PREFIX_REGEX = Regex("^> ?", RegexOption.MULTILINE)
private val NUMBERED_PREFIX_REGEX = Regex("^\\d+\\. ")
private val CARD_ORDERED_LINE_REGEX = Regex("^\\d+\\. .*")
private val INLINE_MD_PREVIEW_REGEX = Regex("\\*\\*(.*?)\\*\\*|\\*(.*?)\\*|_(.*?)_")

private fun cleanMarkdownForPreview(text: String): String {
    var t = text
    t = t.replace(BINOT_META_STRIP_REGEX, "")
    t = t.replace(MERMAID_BLOCK_STRIP_REGEX, "")
    t = t.replace(MATH_BLOCK_STRIP_REGEX, "")
    t = t.replace(INLINE_MATH_STRIP_REGEX, "")
    t = t.replace(QUOTE_PREFIX_REGEX, "")
    return t.trim()
}

private fun androidx.compose.ui.text.AnnotatedString.Builder.appendInlineMarkdown(text: String) {
    val pattern = INLINE_MD_PREVIEW_REGEX
    var cursor = 0
    for (match in pattern.findAll(text)) {
        if (match.range.first > cursor) append(text.substring(cursor, match.range.first))
        when {
            match.groups[1] != null -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(match.groups[1]!!.value) }
            match.groups[2] != null -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(match.groups[2]!!.value) }
            match.groups[3] != null -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(match.groups[3]!!.value) }
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) append(text.substring(cursor))
}

private sealed interface MySpaceOverlay {
    data object None : MySpaceOverlay
    data class Editor(val noteId: Int) : MySpaceOverlay
    data class Reader(val noteId: Int) : MySpaceOverlay
}
