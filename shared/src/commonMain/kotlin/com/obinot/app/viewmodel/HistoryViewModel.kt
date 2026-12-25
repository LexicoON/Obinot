package com.obinot.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.obinot.core.data.api.GithubRelease
import com.obinot.app.data.FolderEntity
import com.obinot.app.data.FolderRepository
import com.obinot.app.data.LabelEntity
import com.obinot.app.data.LabelRepository
import com.obinot.app.data.NoteEntity
import com.obinot.app.data.NoteRepository
import com.obinot.app.data.SettingsRepository
import com.obinot.app.data.providers.AiPrompts
import com.obinot.app.data.providers.AiToolResponse
import com.obinot.app.data.providers.ProviderHttp
import com.obinot.app.data.providers.ProviderRouter
import com.obinot.app.data.local.LocalAiEngine
import com.obinot.app.data.local.LocalAiState
import com.obinot.app.data.local.LocalPrompts
import com.obinot.app.data.providers.imageQueries
import com.obinot.app.data.providers.noteEmoji
import com.obinot.app.ui.screens.MySpaceCover
import com.obinot.app.ui.screens.randomMySpaceCover
import com.obinot.app.ui.screens.toJson
import com.obinot.core.data.TextChunker
import com.obinot.core.data.providers.ProviderCapability
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import com.obinot.app.data.platformNowMillis
import com.obinot.app.platform.deleteLocalFile
import com.obinot.app.platform.PlatformContext
import com.obinot.app.platform.PlatformUri
import com.obinot.app.platform.copyUriToCacheFile
import com.obinot.app.platform.ioDispatcher

data class PendingMySpaceEdit(
    val noteId: Int,
    val noteTitle: String,
    val newTitle: String? = null,
    val newContent: String? = null
)

class HistoryViewModel(
    private val repository: NoteRepository,
    private val labelRepository: LabelRepository,
    private val folderRepository: FolderRepository? = null,
    private val settingsRepository: SettingsRepository? = null
) : ViewModel() {

    /** Espacio activo en Notas: "audio" (Historial) o "myspace" (notas de texto). */
    private val _space = MutableStateFlow(NoteEntity.SPACE_AUDIO)
    val space: StateFlow<String> = _space.asStateFlow()

    fun setSpace(space: String) {
        _space.value = space
    }

    /** Fuerza re-suscribirse a la consulta de notas (p. ej. tras mover con IA). */
    private val _refreshTick = MutableStateFlow(0)
    fun refreshNotes() {
        _refreshTick.value = _refreshTick.value + 1
    }

    val folders: StateFlow<List<FolderEntity>> =
        (folderRepository?.allFolders ?: flowOf(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** True cuando hay al menos una clave de IA configurada. */
    val aiAvailable: StateFlow<Boolean> =
        (settingsRepository?.let { settings ->
            combine(
                settings.geminiApiKeysFlow,
                settings.groqApiKeysFlow,
                settings.aiProcessingModeFlow,
                settings.localWhisperEnabledFlow,
                settings.localFallbackEnabledFlow
            ) { gemini, groq, mode, whisperLocal, fallbackLocal ->
                mode == 1 || whisperLocal || gemini.any { it.isNotBlank() } || groq.any { it.isNotBlank() } ||
                    (fallbackLocal && LocalAiEngine.isModelDownloaded(LocalAiState.selectedLlm.fileName))
            }
        } ?: flowOf(false))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private data class SpaceFilter(
        val query: String,
        val labels: Set<String>,
        val sort: Int,
        val space: String
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLabels = MutableStateFlow<Set<String>>(emptySet())
    val selectedLabels: StateFlow<Set<String>> = _selectedLabels.asStateFlow()

    private val _isMultiSelectLabelMode = MutableStateFlow(false)
    val isMultiSelectLabelMode: StateFlow<Boolean> = _isMultiSelectLabelMode.asStateFlow()

    private val _sortMode = MutableStateFlow(0)
    val sortMode: StateFlow<Int> = _sortMode.asStateFlow()

    private val _latestRelease = MutableStateFlow<GithubRelease?>(null)
    val latestRelease: StateFlow<GithubRelease?> = _latestRelease.asStateFlow()

    val labelColors: StateFlow<Map<String, String>> = labelRepository.allLabels
        .map { labels -> labels.associate { it.name to it.colorHex } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val trashedNotes: StateFlow<List<NoteEntity>> = repository.trashedNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uniqueLabels: StateFlow<List<String>> = combine(
        repository.getAllLabelStrings(),
        repository.getSystemNote()
    ) { labelStrings, sysNote ->
        val customLabels = sysNote?.rawText
            ?.split("|")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        val noteLabels = labelStrings.flatMap { raw ->
            raw.split("|").map { it.trim() }.filter { it.isNotBlank() }
        }
        (customLabels + noteLabels).distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Lista filtrada de notas.
     *
     * Cuando hay query, FTS4 filtra candidatos (MATCH rápido sobre índice
     * invertido) y BM25 en Kotlin los re-rankea por relevancia real. Sin
     * query, se muestran todas y se aplica el sort del usuario.
     *
     * El sort manual NO se aplica cuando hay query: el ranking BM25 sería
     * destruido por un sort distinto. En su lugar, las notas fijadas van
     * primero y el resto preserva el orden de BM25.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val filteredNotes: StateFlow<List<NoteEntity>> = combine(
        _searchQuery,
        _selectedLabels,
        _sortMode,
        _space,
        _refreshTick
    ) { query, labels, sort, space, _ -> SpaceFilter(query, labels, sort, space) }
        .flatMapLatest { filter ->
            val query = filter.query
            val labels = filter.labels
            val sort = filter.sort
            val activeSpace = filter.space
            val ftsQuery = sanitizeFtsQuery(query)
            val hasQuery = ftsQuery.isNotEmpty()
            val sourceFlow = if (!hasQuery) {
                repository.allNotes
            } else {
                repository.searchNotes(ftsQuery)
            }
            sourceFlow.map { notes ->
                val spacedNotes = notes.filter {
                    it.title != "[[BINOT_SYSTEM_LABELS]]" &&
                        (if (activeSpace == NoteEntity.SPACE_MYSPACE) it.space == NoteEntity.SPACE_MYSPACE
                         else it.space != NoteEntity.SPACE_MYSPACE)
                }
                val realNotes = spacedNotes

                // El filtro por etiquetas es solo de Audio: en MySpace las etiquetas
                // no se muestran ni deben ocultar notas.
                val labelFiltered = if (labels.isEmpty() || activeSpace == NoteEntity.SPACE_MYSPACE) realNotes else realNotes.filter { note ->
                    val noteLabels = note.label?.split("|")?.map { it.trim() }?.toSet() ?: emptySet()
                    labels.all { it in noteLabels }
                }

                if (!hasQuery) {
                    when (sort) {
                        // 0 = última modificación (timestamp), 1 = creación, 2 = alfabético.
                        1 -> labelFiltered.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.creationMillis() })
                        2 -> labelFiltered.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenBy { it.title.lowercase() })
                        else -> labelFiltered.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.timestamp })
                    }
                } else {
                    // Re-ranking BM25 en Kotlin. El documento indexado por BM25
                    // es la concatenación de los campos que FTS4 matchea:
                    // title + summary + rawText. El título pesa más en la
                    // práctica porque es más corto (mayor densidad de término).
                    val ranked = TextChunker.rankByBm25(
                        items = labelFiltered,
                        query = query
                    ) { note ->
                        buildString {
                            append(note.title)
                            append('\n')
                            note.summary?.let { append(it) }
                            append('\n')
                            append(note.rawText)
                        }
                    }
                    // Pinned primero, preservando el orden BM25 dentro de
                    // cada grupo. `partition` es estable.
                    val (pinned, unpinned) = ranked.partition { it.isPinned }
                    pinned + unpinned
                }
            }
        }
        // Filtrar, ordenar y rankear (BM25) fuera del hilo principal.
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch(ioDispatcher) {
            uniqueLabels.collect { labels ->
                if (labels.isNotEmpty()) {
                    try {
                        labelRepository.ensureLabelsExist(labels)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    // ============================================================
    // Label color API
    // ============================================================

    fun setLabelColor(label: String, colorHex: String) {
        viewModelScope.launch(ioDispatcher) {
            labelRepository.updateColor(label.trim(), colorHex)
        }
    }

    fun getLabelColor(label: String): String {
        return labelColors.value[label] ?: LabelEntity.DEFAULT_COLOR
    }

    // ============================================================
    // Label filters
    // ============================================================

    fun toggleLabelFilter(label: String) {
        if (_isMultiSelectLabelMode.value) {
            _selectedLabels.value = if (label in _selectedLabels.value) {
                _selectedLabels.value - label
            } else {
                _selectedLabels.value + label
            }
        } else {
            _selectedLabels.value = if (_selectedLabels.value == setOf(label)) {
                emptySet()
            } else {
                setOf(label)
            }
        }
    }

    fun clearLabelFilter() {
        _selectedLabels.value = emptySet()
    }

    fun setMultiSelectLabelMode(enabled: Boolean) {
        _isMultiSelectLabelMode.value = enabled
        if (!enabled) {
            _selectedLabels.value = emptySet()
        }
    }

    fun deleteMultipleLabels(labels: Set<String>) {
        labels.forEach { deleteLabel(it) }
    }

    fun setSortMode(mode: Int) {
        _sortMode.value = mode
    }

    // ============================================================
    // Label CRUD
    // ============================================================

    fun createIndependentLabel(label: String, colorHex: String = LabelEntity.DEFAULT_COLOR) {
        val cleanLabel = label.replace("|", "").trim()
        if (cleanLabel.isBlank()) return

        viewModelScope.launch(ioDispatcher) {
            val sysNote = repository.getSystemNoteSync()

            if (sysNote != null) {
                val existingLabels = sysNote.rawText.split("|").map { it.trim() }.filter { it.isNotBlank() }.toMutableSet()
                if (!existingLabels.contains(cleanLabel)) {
                    existingLabels.add(cleanLabel)
                    repository.update(sysNote.copy(
                        rawText = existingLabels.joinToString("|"),
                        timestamp = platformNowMillis()
                    ))
                }
            } else {
                val newSysNote = NoteEntity(
                    title = "[[BINOT_SYSTEM_LABELS]]",
                    rawText = cleanLabel,
                    summary = null,
                    timestamp = platformNowMillis()
                )
                repository.insert(newSysNote)
            }

            labelRepository.createLabel(cleanLabel, colorHex)
        }
    }

    fun renameLabel(oldLabel: String, newLabel: String) {
        val cleanOld = oldLabel.trim()
        val cleanNew = newLabel.replace("|", "").trim()
        if (cleanOld.isBlank() || cleanNew.isBlank() || cleanOld == cleanNew) return

        viewModelScope.launch(ioDispatcher) {
            val candidateNotes = repository.getNotesWithLabelSync(cleanOld)

            candidateNotes.forEach { note ->
                val labels = note.label?.split("|")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
                if (labels.contains(cleanOld)) {
                    val updatedLabels = labels.map { if (it == cleanOld) cleanNew else it }.distinct()
                    repository.update(note.copy(
                        label = updatedLabels.joinToString("|"),
                        timestamp = platformNowMillis()
                    ))
                }
            }

            val sysNote = repository.getSystemNoteSync()
            if (sysNote != null) {
                val existingLabels = sysNote.rawText.split("|").map { it.trim() }.filter { it.isNotBlank() }.toMutableSet()
                if (existingLabels.remove(cleanOld)) {
                    existingLabels.add(cleanNew)
                    repository.update(sysNote.copy(
                        rawText = existingLabels.joinToString("|"),
                        timestamp = platformNowMillis()
                    ))
                }
            }

            val oldEntity = labelRepository.getLabel(cleanOld)
            if (oldEntity != null) {
                labelRepository.deleteLabel(cleanOld)
                labelRepository.createLabel(cleanNew, oldEntity.colorHex)
            } else {
                labelRepository.createLabel(cleanNew)
            }

            if (cleanOld in _selectedLabels.value) {
                _selectedLabels.value = (_selectedLabels.value - cleanOld) + cleanNew
            }
        }
    }

    fun deleteLabel(label: String) {
        val cleanLabel = label.trim()
        if (cleanLabel.isBlank()) return

        viewModelScope.launch(ioDispatcher) {
            val candidateNotes = repository.getNotesWithLabelSync(cleanLabel)

            candidateNotes.forEach { note ->
                val labels = note.label?.split("|")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
                if (labels.contains(cleanLabel)) {
                    val updatedLabels = labels.filter { it != cleanLabel }
                    val newLabelString = if (updatedLabels.isEmpty()) null else updatedLabels.joinToString("|")
                    repository.update(note.copy(
                        label = newLabelString,
                        timestamp = platformNowMillis()
                    ))
                }
            }

            val sysNote = repository.getSystemNoteSync()
            if (sysNote != null) {
                val existingLabels = sysNote.rawText.split("|").map { it.trim() }.filter { it.isNotBlank() }.toMutableSet()
                if (existingLabels.remove(cleanLabel)) {
                    if (existingLabels.isEmpty()) {
                        repository.deleteById(sysNote.id)
                    } else {
                        repository.update(sysNote.copy(
                            rawText = existingLabels.joinToString("|"),
                            timestamp = platformNowMillis()
                        ))
                    }
                }
            }

            labelRepository.deleteLabel(cleanLabel)

            if (cleanLabel in _selectedLabels.value) {
                _selectedLabels.value = _selectedLabels.value - cleanLabel
            }
        }
    }

    // ============================================================
    // App update
    // ============================================================

    fun checkForAppUpdate(currentVersion: String) {
        if (_latestRelease.value != null) return
        viewModelScope.launch(ioDispatcher) {
            try {
                val release = ProviderHttp.githubLatestRelease()
                if (isVersionGreater(release.tag_name, currentVersion)) {
                    _latestRelease.value = release
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    private fun isVersionGreater(latest: String, current: String): Boolean {
        val l = latest.replace("v", "").replace("V", "").split(".").map { it.toIntOrNull() ?: 0 }
        val c = current.replace("v", "").replace("V", "").split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(l.size, c.size)) {
            val lVal = l.getOrNull(i) ?: 0
            val cVal = c.getOrNull(i) ?: 0
            if (lVal > cVal) return true
            if (lVal < cVal) return false
        }
        return false
    }

    fun dismissUpdateNotification() {
        _latestRelease.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // ============================================================
    // Trash / Undo / Bulk ops
    // ============================================================

    private val _recentlyDeleted = MutableStateFlow<List<NoteEntity>>(emptyList())
    val recentlyDeleted: StateFlow<List<NoteEntity>> = _recentlyDeleted.asStateFlow()

    fun deleteMultiple(ids: Set<Int>) {
        viewModelScope.launch {
            val notesToTrash = ids.mapNotNull { repository.getNoteById(it) }
            _recentlyDeleted.value = notesToTrash
            notesToTrash.forEach { repository.update(it.copy(isTrashed = true)) }
        }
    }

    fun undoDelete() {
        viewModelScope.launch {
            _recentlyDeleted.value.forEach { note ->
                repository.update(note.copy(isTrashed = false))
            }
            _recentlyDeleted.value = emptyList()
        }
    }

    fun clearRecentlyDeleted() {
        _recentlyDeleted.value = emptyList()
    }

    fun restoreMultipleFromTrash(ids: Set<Int>) {
        viewModelScope.launch {
            ids.forEach { id ->
                val note = repository.getNoteById(id)
                if (note != null) repository.update(note.copy(isTrashed = false))
            }
        }
    }

    fun deletePermanentlyMultiple(ids: Set<Int>) {
        viewModelScope.launch {
            ids.forEach { id -> repository.deleteById(id) }
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            repository.emptyTrash()
        }
    }

    fun cloneMultiple(ids: Set<Int>) {
        viewModelScope.launch {
            ids.forEach { id ->
                val note = repository.getNoteById(id)
                if (note != null) {
                    // La copia es una nota nueva: su creación y modificación son ahora.
                    val now = platformNowMillis()
                    val clonedNote = note.copy(
                        id = 0,
                        title = "${note.title} (Copy)",
                        isPinned = false,
                        timestamp = now,
                        createdAt = now
                    )
                    repository.insert(clonedNote)
                }
            }
        }
    }

    fun togglePinMultiple(ids: Set<Int>, pinState: Boolean) {
        viewModelScope.launch {
            ids.forEach { id ->
                val note = repository.getNoteById(id)
                if (note != null) {
                    repository.update(note.copy(isPinned = pinState))
                }
            }
        }
    }

    // ============================================================
    // MySpace (notas de texto)
    // ============================================================

    enum class MoveMode { KEEP, MERGE, AI_SPLIT }

    data class MySpaceMoveEvent(val count: Int, val mode: MoveMode)

    private data class MoveUndo(
        val originals: List<NoteEntity>,
        val createdIds: List<Int>,
        val audioPaths: List<String>
    )

    private var pendingUndo: MoveUndo? = null
    private var cleanupJob: Job? = null

    private val _moveEvent = MutableStateFlow<MySpaceMoveEvent?>(null)
    val moveEvent: StateFlow<MySpaceMoveEvent?> = _moveEvent.asStateFlow()

    fun consumeMoveEvent() {
        _moveEvent.value = null
    }

    private val _moveFailed = MutableStateFlow(false)
    val moveFailed: StateFlow<Boolean> = _moveFailed.asStateFlow()

    fun consumeMoveFailed() {
        _moveFailed.value = false
    }

    val noteImagesEnabled: StateFlow<Boolean> =
        (settingsRepository?.noteImagesEnabledFlow ?: flowOf(false))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val mySpaceIntroSeen: StateFlow<Boolean> =
        (settingsRepository?.mySpaceIntroSeenFlow ?: flowOf(true))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun dismissMySpaceIntro() {
        viewModelScope.launch { settingsRepository?.saveMySpaceIntroSeen(true) }
    }

    val appLanguage: StateFlow<String> =
        (settingsRepository?.appLanguageFlow ?: flowOf("device"))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "device")

    /** Fuente elegida para leer y editar notas de MySpace (índice de MYSPACE_READING_FONT_NAMES). */
    val mySpaceFont: StateFlow<Int> =
        (settingsRepository?.mySpaceFontFlow ?: flowOf(0))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun saveMySpaceFont(index: Int) {
        viewModelScope.launch { settingsRepository?.saveMySpaceFont(index) }
    }

    suspend fun createMySpaceNote(title: String, body: String, folderId: Long?, coverJson: String?): Int =
        withContext(ioDispatcher) {
            val id = repository.insert(
                NoteEntity(
                    title = title,
                    rawText = body,
                    summary = null,
                    space = NoteEntity.SPACE_MYSPACE,
                    folderId = folderId,
                    coverJson = coverJson ?: randomMySpaceCover().toJson()
                )
            ).toInt()
            enrichMySpaceNotesAsync(listOf(id))
            id
        }

    suspend fun updateMySpaceNote(note: NoteEntity, title: String, body: String, coverJson: String?) =
        withContext(ioDispatcher) {
            val originalSummary = note.summary
            val cleanSummary = originalSummary?.replace(Regex("<!--BINOT_META:.*?-->"), "")?.trim().orEmpty()
            val updated = if (originalSummary != null && cleanSummary.isNotBlank()) {
                // El lector de MySpace muestra el análisis si existe: editar ahí
                // debe actualizar el análisis y preservar su meta tag oculto.
                val metaTag = Regex("<!--BINOT_META:.*?-->").find(originalSummary)?.value
                val trimmed = body.trimEnd()
                val newSummary = if (metaTag != null) "$trimmed\n\n$metaTag" else trimmed
                note.copy(
                    title = title,
                    summary = newSummary,
                    coverJson = coverJson ?: note.coverJson,
                    timestamp = platformNowMillis()
                )
            } else {
                note.copy(
                    title = title,
                    rawText = body,
                    coverJson = coverJson ?: note.coverJson,
                    timestamp = platformNowMillis()
                )
            }
            repository.update(updated)
        }

    suspend fun trashNote(note: NoteEntity) = withContext(ioDispatcher) {
        repository.update(note.copy(isTrashed = true))
    }

    suspend fun trashNotes(ids: Set<Int>) = withContext(ioDispatcher) {
        ids.forEach { id ->
            val note = repository.getNoteById(id) ?: return@forEach
            repository.update(note.copy(isTrashed = true))
        }
    }

    suspend fun setNoteCover(note: NoteEntity, coverJson: String) = withContext(ioDispatcher) {
        repository.update(note.copy(coverJson = coverJson))
    }

    suspend fun createFolder(name: String): Long? = folderRepository?.create(name)

    suspend fun deleteFolder(id: Long) {
        folderRepository?.delete(id)
    }

    /** Duplica notas de MySpace; [suffix] se añade al título para distinguirlas. */
    suspend fun duplicateNotes(ids: Set<Int>, suffix: String): Int = withContext(ioDispatcher) {
        var count = 0
        ids.forEach { id ->
            val note = repository.getNoteById(id) ?: return@forEach
            repository.insert(
                note.copy(
                    id = 0,
                    title = note.title + suffix,
                    timestamp = platformNowMillis(),
                    createdAt = platformNowMillis()
                )
            )
            count++
        }
        count
    }

    suspend fun moveMySpaceNotesToFolder(ids: Set<Int>, folderId: Long?) = withContext(ioDispatcher) {
        ids.forEach { id ->
            val note = repository.getNoteById(id) ?: return@forEach
            repository.update(note.copy(folderId = folderId))
        }
    }

    /** Borra el archivo de audio y deja texto, resumen, etiquetas y análisis. */
    suspend fun deleteAudioKeepingText(ids: Set<Int>): Int = withContext(ioDispatcher) {
        var count = 0
        ids.forEach { id ->
            val note = repository.getNoteById(id) ?: return@forEach
            val path = note.audioPath ?: return@forEach
            deleteLocalFile(path)
            repository.update(note.copy(audioPath = null))
            count++
        }
        count
    }

    // Limpieza de artefactos que a veces devuelve la IA o que vienen del
    // resumen de audio (p. ej. "<!--BINOT_META:...-->" o "<binot ...>").
    private val AI_META_COMMENT_REGEX = Regex("(?is)<!--.*?-->")
    private val AI_BINOT_TAG_REGEX = Regex("(?i)<\\s*/?\\s*binot[^>]*>")
    private val AI_TOPIC_MARKER_REGEX = Regex("(?i)\\s*={2,}\\s*NOTE:\\s*.+?\\s*={2,}\\s*$")

    internal fun cleanNoteText(raw: String): String = raw
        .replace(AI_META_COMMENT_REGEX, " ")
        .replace(AI_BINOT_TAG_REGEX, " ")
        .replace("[[BINOT_SYSTEM_LABELS]]", " ")
        .lines()
        .joinToString("\n") { it.trimEnd() }
        .trim()
        .trim('-')
        .trim()

    private fun cleanAiSection(section: Pair<String, String>): Pair<String, String> =
        cleanNoteText(section.first).takeIf { it.isNotBlank() }?.let { title ->
            cleanNoteText(section.second).takeIf { it.isNotBlank() }?.let { body -> title to body }
        } ?: ("" to "")

    private fun closestTopic(topics: List<String>, candidate: String): String? {
        val words = candidate.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.length >= 4 }.toSet()
        if (words.isEmpty()) return topics.firstOrNull()
        return topics.maxByOrNull { topic ->
            val topicWords = topic.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotBlank() }
            topicWords.count { it in words || words.any { w -> w.startsWith(it.take(4)) && it.length >= 4 } }
        }
    }

    /**
     * Mueve notas de Audio a MySpace según [mode]:
     *  - KEEP: cada nota pasa sin cambios.
     *  - MERGE: todas se unen en una sola nota.
     *  - AI_SPLIT: la IA lee el contenido y crea una nota por tema.
     * Guarda un snapshot para deshacer y borra los audios cuando expira la ventana de deshacer.
     */
    suspend fun moveNotesToMySpace(ids: Set<Int>, folderId: Long?, mode: MoveMode): Boolean =
        withContext(ioDispatcher) {
            val notes = ids.mapNotNull { repository.getNoteById(it) }.filter { !it.isTrashed }
            if (notes.isEmpty()) return@withContext false
            val first = notes.first()
            val audioPaths = notes.mapNotNull { it.audioPath }
            val movedIds = mutableListOf<Int>()

            fun buildSourceText(): String = notes.joinToString("\n\n---\n\n") { n ->
                val header = n.title.takeIf { it.isNotBlank() }?.let { "# $it\n" } ?: ""
                header + cleanNoteText(n.summary?.takeIf { it.isNotBlank() } ?: n.rawText)
            }

            when {
                mode == MoveMode.AI_SPLIT -> {
                    val aiLanguage = settingsRepository?.let {
                        SettingsRepository.resolveAiLanguage(it.aiLanguageFlow.first())
                    } ?: "English"

                    // Stage 1: la IA decide los temas generales leyendo título +
                    // extracto. Sin límite fijo: prefiere pocos temas/notas
                    // amplios, pero puede crear más si el material lo requiere.
                    val excerptInput = notes.joinToString("\n\n---\n\n") { n ->
                        val header = n.title.takeIf { it.isNotBlank() }?.let { "# $it\n" } ?: ""
                        val body = cleanNoteText(n.summary?.takeIf { it.isNotBlank() } ?: n.rawText)
                        header + body.take(AI_OUTLINE_EXCERPT_CHARS)
                    }.take(AI_OUTLINE_MAX_CHARS)
                    val allowTools = !LocalAiState.localTextOnly
                    val outlinePrompt = "Read these personal study notes and identify their main broad topics in $aiLanguage. " +
                        "Group related subtopics under general subjects. Prefer the FEWEST topics/notes that still organize the material " +
                        "(usually 1 to 4; use 1 if it is all one subject), but do not merge genuinely different subjects if that would lose information. " +
                        "Titles: 2-6 words. " +
                        (if (allowTools) "If the set_topics tool is available, call it with the topics. Otherwise " else "") +
                        "Output ONLY lines in this exact format, " +
                        "no numbering, no preamble, no closing remarks:\n" +
                        "=== TOPIC: <topic title> ==="
                    val topicRegex = Regex("(?im)^\\s*={2,}\\s*TOPIC:\\s*(.+?)\\s*={2,}\\s*$")
                    val outlineTool = generateToolsWithAi(
                        ProviderCapability.CHAT,
                        outlinePrompt,
                        excerptInput,
                        listOf(AiPrompts.setTopicsTool())
                    )
                    val topics = outlineTool?.toolCalls?.firstOrNull { it.name == "set_topics" }
                        ?.let { call -> AiPrompts.parseTopicsArgs(call.arguments) }
                        ?.map { it.trim() }?.filter { it.isNotBlank() }
                        ?.distinctBy { it.lowercase() }
                        ?.takeIf { it.isNotEmpty() }
                        ?: generateWithAi(outlinePrompt, excerptInput, maxOutputTokens = 240, temperature = 0.15f).getOrNull()
                            ?.let { raw -> topicRegex.findAll(raw).map { it.groupValues[1].trim() }.filter { it.isNotBlank() }.distinctBy { it.lowercase() }.toList() }
                            .orEmpty()

                    val chunks = chunkNotesForAi(notes)
                    val sections = mutableListOf<Pair<String, String>>()
                    var succeededChunks = 0

                    if (topics.isNotEmpty()) {
                        // Stage 2: cada bloque se reescribe como secciones con los
                        // títulos EXACTOS del esquema; luego se concatenan por tema.
                        val topicList = topics.mapIndexed { i, t -> "${i + 1}. $t" }.joinToString("\n")
                        val assignPrompt = "You organize personal study notes into these fixed broad topics in $aiLanguage:\n$topicList\n\n" +
                            "Rewrite the user's content as Markdown section(s) under the SAME topic titles (copy each title EXACTLY as listed). " +
                            "Merge all subtopics, definitions, examples and details into the corresponding broad topic; keep every fact and write clean Markdown with short headings and lists. " +
                            "If the content covers several topics, split it accordingly. Do not invent new topic titles and do not omit content. " +
                            (if (allowTools) "If the save_notes tool is available, call it once with one entry per topic (title + Markdown content). " else "Output the sections directly. ") +
                            "Output ONLY sections in this exact format, no preamble, no closing remarks:\n" +
                            "=== NOTE: <exact topic title> ===\n<Markdown body>"
                        val bodiesByTopic = LinkedHashMap<String, MutableList<String>>()
                        var totalSections = 0
                        chunks.forEachIndexed { index, chunk ->
                            val chunkText = chunk.joinToString("\n\n---\n\n") { (t, body) ->
                                (t.takeIf { it.isNotBlank() }?.let { "# $it\n" } ?: "") + cleanNoteText(body)
                            }
                            val toolSections = if (index < MAX_AI_CHUNKS) {
                                generateToolsWithAi(
                                    ProviderCapability.CHAT,
                                    assignPrompt,
                                    chunkText,
                                    listOf(AiPrompts.saveNotesTool())
                                )?.toolCalls?.filter { it.name == "save_notes" }
                                    ?.flatMap { AiPrompts.parseNotesArgs(it.arguments) }
                                    .orEmpty()
                            } else emptyList()
                            if (toolSections.isNotEmpty()) {
                                toolSections.forEach { section ->
                                    val canonical = topics.firstOrNull { it.equals(section.first.trim(), ignoreCase = true) }
                                        ?: closestTopic(topics, section.first)
                                        ?: topics.first()
                                    bodiesByTopic.getOrPut(canonical) { mutableListOf() }.add(section.second.trim())
                                    totalSections++
                                }
                                succeededChunks++
                            } else {
                            val ai = if (index < MAX_AI_CHUNKS) generateWithAi(assignPrompt, chunkText, maxOutputTokens = 2000, temperature = 0.25f)
                                     else Result.failure(IllegalStateException("chunk limit"))
                            if (ai.isSuccess) {
                                val parsed = parseAiSections(cleanNoteText(ai.getOrThrow()))
                                if (parsed.isNotEmpty()) {
                                    parsed.forEach { section ->
                                        val canonical = topics.firstOrNull { it.equals(section.first.trim(), ignoreCase = true) }
                                            ?: closestTopic(topics, section.first)
                                            ?: topics.first()
                                        bodiesByTopic.getOrPut(canonical) { mutableListOf() }.add(section.second.trim())
                                        totalSections++
                                    }
                                    succeededChunks++
                                } else {
                                    val body = cleanNoteText(ai.getOrThrow())
                                    if (body.isNotBlank()) {
                                        val target = closestTopic(topics, chunk.firstOrNull()?.first.orEmpty()) ?: topics.first()
                                        bodiesByTopic.getOrPut(target) { mutableListOf() }.add(body)
                                        totalSections++
                                        succeededChunks++
                                    }
                                }
                            } else {
                                // Bloque que falló (cuota/límite): se conserva su texto
                                // asignándolo al tema más cercano por título/contenido.
                                chunk.forEach { (t, body) ->
                                    val target = closestTopic(topics, t) ?: topics.first()
                                    val piece = cleanNoteText(body)
                                    if (piece.isNotBlank()) {
                                        bodiesByTopic.getOrPut(target) { mutableListOf() }.add("# ${t.ifBlank { target }}\n\n$piece")
                                        totalSections++
                                    }
                                }
                            }
                            }
                            if (index + 1 < chunks.size && index + 1 < MAX_AI_CHUNKS) delay(350)
                        }
                        if (totalSections > 0) {
                            topics.forEach { topic ->
                                bodiesByTopic[topic]?.takeIf { it.isNotEmpty() }?.let { bodies ->
                                    sections += topic to bodies.joinToString("\n\n").trim()
                                }
                            }
                        }
                    }

                    // Fallback: si el esquema falló o ningún bloque produjo nada,
                    // se usa el prompt clásico por bloques.
                    if (sections.isEmpty()) {
                        val splitPrompt = "You organize personal study notes into a few BROAD topic notes in $aiLanguage. " +
                            "Group by GENERAL SUBJECT, merging subtopics, definitions, examples and consecutive explanations of the same subject into one note. " +
                            "Prefer FEWER, more complete notes: usually 1 to 4 broad notes for the whole material (e.g. 10 biology notes about plants, fungi, cells usually become 1 to 4 notes), but create more if the material truly covers more distinct subjects. " +
                            "Never create a separate note for each definition, list, formula or subtopic, and NEVER omit information: every fact must end up in a note. " +
                            (if (allowTools) "If the save_notes tool is available, call it once with the resulting notes (title + Markdown content). " else "Output the notes directly. ") +
                            "Output ONLY notes in this exact format, no preamble, no closing remarks:\n" +
                            "=== NOTE: <broad subject title> ===\n<Markdown body>\n\n=== NOTE: <next broad subject title> ===\n<Markdown body>"
                        chunks.forEachIndexed { index, chunk ->
                            val chunkText = chunk.joinToString("\n\n---\n\n") { (t, body) ->
                                (t.takeIf { it.isNotBlank() }?.let { "# $it\n" } ?: "") + cleanNoteText(body)
                            }
                            val toolSections = if (index < MAX_AI_CHUNKS) {
                                generateToolsWithAi(
                                    ProviderCapability.CHAT,
                                    splitPrompt,
                                    chunkText,
                                    listOf(AiPrompts.saveNotesTool())
                                )?.toolCalls?.filter { it.name == "save_notes" }
                                    ?.flatMap { AiPrompts.parseNotesArgs(it.arguments) }
                                    .orEmpty()
                            } else emptyList()
                            if (toolSections.isNotEmpty()) {
                                sections += toolSections
                                succeededChunks++
                            } else {
                            val ai = if (index < MAX_AI_CHUNKS) generateWithAi(splitPrompt, chunkText, maxOutputTokens = 2400, temperature = 0.25f)
                                     else Result.failure(IllegalStateException("chunk limit"))
                            if (ai.isSuccess) {
                                val raw = cleanNoteText(ai.getOrThrow())
                                val parsed = parseAiSections(raw)
                                if (parsed.isNotEmpty()) {
                                    sections += parsed
                                } else {
                                    val firstTitle = chunk.firstOrNull()?.first?.takeIf { it.isNotBlank() } ?: "MySpace"
                                    sections += firstTitle to raw
                                }
                                succeededChunks++
                            } else {
                                chunk.forEach { (t, body) -> sections += t.ifBlank { "MySpace" } to cleanNoteText(body) }
                            }
                            }
                            if (index + 1 < chunks.size && index + 1 < MAX_AI_CHUNKS) delay(350)
                        }
                    }

                    if (succeededChunks == 0 && sections.isEmpty()) {
                        _moveFailed.value = true
                        return@withContext false
                    }
                    var cleaned = sections.map { cleanAiSection(it) }.filter { it.second.isNotBlank() }
                    val createdIds = cleaned.map { (sectionTitle, sectionBody) ->
                        repository.insert(
                            NoteEntity(
                                title = sectionTitle.ifBlank { first.title.ifBlank { "MySpace" } }.take(120),
                                rawText = sectionBody,
                                summary = null,
                                label = null,
                                space = NoteEntity.SPACE_MYSPACE,
                                folderId = folderId,
                                coverJson = randomMySpaceCover().toJson()
                            )
                        ).toInt()
                    }
                    movedIds.addAll(createdIds)
                    notes.forEach { repository.deleteById(it.id) }
                    pendingUndo = MoveUndo(originals = notes, createdIds = createdIds, audioPaths = audioPaths)
                }
                mode == MoveMode.MERGE && notes.size > 1 -> {
                    val newId = repository.insert(
                        NoteEntity(
                            title = first.title,
                            rawText = cleanNoteText(buildSourceText()),
                            summary = null,
                            label = null,
                            space = NoteEntity.SPACE_MYSPACE,
                            folderId = folderId,
                            coverJson = randomMySpaceCover().toJson()
                        )
                    ).toInt()
                    movedIds.add(newId)
                    notes.forEach { repository.deleteById(it.id) }
                    pendingUndo = MoveUndo(originals = notes, createdIds = listOf(newId), audioPaths = audioPaths)
                }
                else -> {
                    notes.forEach { n ->
                        // La nota de MySpace recibe el ANÁLISIS (summary) si existe;
                        // si no, la transcripción. Antes solo pasaba rawText y el
                        // análisis se perdía.
                        val analysis = n.summary?.takeIf { it.isNotBlank() }
                        val body = cleanNoteText(analysis ?: n.rawText)
                        val existingImgField = n.summary
                            ?.let { Regex("<!--BINOT_META:([^>]*?)-->").find(it)?.groupValues?.getOrNull(1) }
                            ?.split('|')
                            ?.firstOrNull { it.startsWith("IMG:") }
                        repository.update(
                            n.copy(
                                rawText = body,
                                summary = existingImgField?.let { "<!--BINOT_META:$it-->" },
                                originalRawText = if (analysis != null) n.rawText else n.originalRawText,
                                space = NoteEntity.SPACE_MYSPACE,
                                folderId = folderId,
                                coverJson = n.coverJson ?: randomMySpaceCover().toJson(),
                                audioPath = null,
                                emoji = n.emoji,
                                highlightsInfo = null
                            )
                        )
                        movedIds.add(n.id)
                    }
                    pendingUndo = MoveUndo(originals = notes, createdIds = emptyList(), audioPaths = audioPaths)
                }
            }
            cleanupJob?.cancel()
            cleanupJob = viewModelScope.launch(ioDispatcher) {
                delay(8000)
                audioPaths.forEach { deleteLocalFile(it) }
            }
            /** Emoji + consultas de imágenes para las notas que acaban de llegar a MySpace. */
            enrichMySpaceNotesAsync(movedIds)
            _moveEvent.value = MySpaceMoveEvent(count = notes.size, mode = mode)
            true
        }

    fun undoLastMove() {
        val undo = pendingUndo ?: return
        pendingUndo = null
        cleanupJob?.cancel()
        cleanupJob = null
        viewModelScope.launch(ioDispatcher) {
            undo.createdIds.forEach { repository.deleteById(it) }
            undo.originals.forEach { repository.insert(it) }
        }
    }

    private suspend fun apiKeysFor(provider: Int): Map<String, List<String>> {
        val settings = settingsRepository ?: error("no settings")
        val geminiKeys = settings.geminiApiKeysFlow.first().filter { it.isNotBlank() }
        val groqKeys = settings.groqApiKeysFlow.first().filter { it.isNotBlank() }
        val map = mutableMapOf<String, List<String>>()
        when (provider) {
            0 -> if (geminiKeys.isNotEmpty()) map["gemini"] = geminiKeys
            1 -> if (groqKeys.isNotEmpty()) map["groq"] = groqKeys
            else -> {
                if (geminiKeys.isNotEmpty()) map["gemini"] = geminiKeys
                if (groqKeys.isNotEmpty()) map["groq"] = groqKeys
            }
        }
        return map
    }

    private fun preferredFor(provider: Int): String? = when (provider) {
        0 -> "gemini"
        1 -> "groq"
        else -> null
    }

    private fun localChatReady(): Boolean =
        LocalAiEngine.supported &&
            LocalAiEngine.isModelDownloaded(LocalAiState.selectedLlm.fileName) &&
            LocalAiState.localTextOnly

    /** Llama al proveedor de IA configurado con el prompt dado. */
    private suspend fun generateWithAi(
        systemPrompt: String,
        userPrompt: String,
        maxOutputTokens: Int = 1000,
        temperature: Float = 0.3f,
        preferLocal: Boolean = false
    ): Result<String> {
        return runCatching {
            val provider = settingsRepository?.aiProviderFlow?.first() ?: 1
            val map = apiKeysFor(provider)
            val useLocal = preferLocal && localChatReady()
            if (map.isEmpty() && !LocalAiState.localTextOnly && !useLocal && !LocalAiState.fallbackReady) error("no api key")
            val out = ProviderRouter.default().generateTextWithFallback(
                capability = ProviderCapability.CHAT,
                apiKeys = map,
                systemPrompt = systemPrompt,
                userPrompt = userPrompt,
                maxOutputTokens = maxOutputTokens,
                temperature = temperature,
                preferredProviderId = if (useLocal) "local" else preferredFor(provider)
            )
            out?.trim()?.takeIf { it.isNotBlank() } ?: error("empty response")
        }
    }

    /** Llamada con tools (function calling / estilo MCP). null si el modelo no soporta tools. */
    private suspend fun generateToolsWithAi(
        capability: ProviderCapability,
        systemPrompt: String,
        userPrompt: String,
        tools: List<com.obinot.app.data.providers.AiToolSpec>,
        maxOutputTokens: Int = 2400,
        temperature: Float = 0.2f,
        preferLocal: Boolean = false
    ): AiToolResponse? = runCatching {
        val provider = settingsRepository?.aiProviderFlow?.first() ?: 1
        val map = apiKeysFor(provider)
        val useLocal = (preferLocal && localChatReady()) || (LocalAiState.localTextOnly && localChatReady())
        if (map.isEmpty() && !LocalAiState.localTextOnly && !useLocal && !LocalAiState.fallbackReady) return@runCatching null
        val effectiveTools = if (useLocal || LocalAiState.localTextOnly) {
            // Las IAs locales solo ven un subconjunto mínimo de tools.
            AiPrompts.toolsForLocal(tools)
        } else tools
        if (effectiveTools.isEmpty()) return@runCatching null
        ProviderRouter.default().generateWithToolsWithFallback(
            capability = capability,
            apiKeys = map,
            systemPrompt = systemPrompt,
            userPrompt = userPrompt,
            tools = effectiveTools,
            maxOutputTokens = maxOutputTokens,
            temperature = temperature,
            preferredProviderId = if (useLocal) "local" else preferredFor(provider)
        )
    }.getOrNull()

    // ============================================================
    // EDICIÓN CONFIRMADA POR EL USUARIO (tools update_note / update_note_title)
    // ============================================================

    private val _pendingChatEdit = MutableStateFlow<PendingMySpaceEdit?>(null)
    val pendingChatEdit: StateFlow<PendingMySpaceEdit?> = _pendingChatEdit.asStateFlow()

    fun dismissPendingChatEdit() {
        _pendingChatEdit.value = null
    }

    fun confirmPendingChatEdit() {
        val pending = _pendingChatEdit.value ?: return
        _pendingChatEdit.value = null
        viewModelScope.launch(ioDispatcher) {
            val note = repository.getNoteById(pending.noteId) ?: return@launch
            var updated = note
            if (pending.newContent != null) {
                val originalSummary = updated.summary
                val clean = originalSummary?.replace(Regex("<!--BINOT_META:.*?-->"), "")?.trim().orEmpty()
                updated = if (originalSummary != null && clean.isNotBlank()) {
                    val meta = Regex("<!--BINOT_META:.*?-->").find(originalSummary)?.value
                    updated.copy(summary = pending.newContent.trimEnd() + (if (meta != null) "\n\n$meta" else ""))
                } else {
                    updated.copy(rawText = pending.newContent.trimEnd())
                }
            }
            if (pending.newTitle != null) {
                updated = updated.copy(title = pending.newTitle.trim().take(120))
            }
            repository.update(updated.copy(timestamp = platformNowMillis()))
        }
    }

    // ============================================================
    // ETIQUETAS VISUALES DE MYSPACE (emoji + imágenes + portada)
    // ============================================================

    private fun sanitizeEmoji(raw: String?): String? {
        val token = raw?.trim()?.split(Regex("\\s+"))?.firstOrNull()
            ?.trim('"', '\'', '.', ' ') ?: return null
        if (token.isBlank() || token.length > 12) return null
        if (token.any { it.isLetterOrDigit() }) return null
        return token
    }

    private fun extractImageQueriesFromNote(note: NoteEntity): List<String> {
        val raw = note.summary?.takeIf { it.isNotBlank() } ?: note.rawText
        val content = Regex("<!--BINOT_META:([^>]*?)-->").find(raw)?.groupValues?.getOrNull(1) ?: return emptyList()
        val field = content.split('|').firstOrNull { it.startsWith("IMG:") } ?: return emptyList()
        return field.removePrefix("IMG:").split(';').map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6)
    }

    private suspend fun localEmojiForText(text: String): String? {
        if (!localChatReady() || LocalAiState.selectedLlm.reasoning) return null
        val raw = runCatching {
            ProviderRouter.default().generateTextWithFallback(
                capability = ProviderCapability.TITLE,
                apiKeys = emptyMap(),
                systemPrompt = LocalPrompts.emoji(),
                userPrompt = "Texto:\n${cleanNoteText(text).take(400)}",
                maxOutputTokens = 64,
                temperature = 0.2f,
                preferredProviderId = "local"
            )
        }.getOrNull()
        return sanitizeEmoji(raw)
    }

    /** Asigna emoji, consultas de imagen y portada aleatoria a una nota de MySpace. */
    private suspend fun enrichMySpaceNote(note: NoteEntity) {
        val existingQueries = extractImageQueriesFromNote(note)
        val needsEmoji = note.emoji.isNullOrBlank()
        val needsQueries = existingQueries.isEmpty()
        val language = settingsRepository?.let {
            SettingsRepository.resolveAiLanguage(it.aiLanguageFlow.first())
        } ?: "English"
        val text = cleanNoteText(note.summary?.takeIf { it.isNotBlank() } ?: note.rawText).take(5000)
        var emoji: String? = null
        var queries: List<String> = existingQueries
        if (!LocalAiState.localTextOnly && text.isNotBlank()) {
            val toolResponse = generateToolsWithAi(
                capability = ProviderCapability.TITLE,
                systemPrompt = "Label this personal note in $language. Call set_image_queries once with ONE emoji " +
                    "that best represents its topic and 0 to 6 concrete Wikipedia-friendly image search terms " +
                    "(characters, people, places, objects, key words or short phrases).",
                userPrompt = "Nota:\n$text",
                tools = listOf(AiPrompts.setImageQueriesTool()),
                maxOutputTokens = 220,
                temperature = 0.2f
            )
            emoji = toolResponse.noteEmoji()
            if (needsQueries) queries = toolResponse.imageQueries()
        } else if (needsEmoji && text.isNotBlank()) {
            emoji = localEmojiForText(text)
        }
        val metaInner = if (queries.isNotEmpty()) "IMG:${queries.joinToString(";")}" else ""
        val originalSummary = note.summary
        val cleanSummary = originalSummary?.replace(Regex("<!--BINOT_META:.*?-->"), "")?.trim().orEmpty()
        val newSummary = when {
            metaInner.isNotEmpty() && cleanSummary.isNotBlank() -> "$cleanSummary\n\n<!--BINOT_META:$metaInner-->"
            metaInner.isNotEmpty() -> "<!--BINOT_META:$metaInner-->"
            cleanSummary.isNotBlank() -> cleanSummary
            else -> originalSummary
        }
        val updated = note.copy(
            emoji = note.emoji?.takeIf { it.isNotBlank() } ?: emoji,
            summary = newSummary,
            coverJson = note.coverJson ?: randomMySpaceCover().toJson()
        )
        if (updated != note) repository.update(updated)
    }

    private fun enrichMySpaceNotesAsync(ids: List<Int>) {
        val unique = ids.distinct()
        if (unique.isEmpty()) return
        viewModelScope.launch(ioDispatcher) {
            unique.forEach { id ->
                runCatching {
                    repository.getNoteById(id)?.let { enrichMySpaceNote(it) }
                }
            }
        }
    }

    // ============================================================
    // CHAT DE MYSPACE (todas las notas de la carpeta actual)
    // ============================================================

    private val _mySpaceChatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val mySpaceChatMessages: StateFlow<List<ChatMessage>> = _mySpaceChatMessages.asStateFlow()

    private val _mySpaceChatSending = MutableStateFlow(false)
    val isMySpaceChatSending: StateFlow<Boolean> = _mySpaceChatSending.asStateFlow()

    fun clearMySpaceChat() {
        _mySpaceChatMessages.value = emptyList()
    }

    fun sendMySpaceChat(question: String, folderId: Long?) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _mySpaceChatSending.value) return
        _mySpaceChatMessages.value = _mySpaceChatMessages.value + ChatMessage("user", trimmed)
        _mySpaceChatSending.value = true
        viewModelScope.launch(ioDispatcher) {
            try {
                val notes = repository.getAllNotesSync()
                    .filter { !it.isTrashed && it.space == NoteEntity.SPACE_MYSPACE && it.folderId == folderId }
                val aiLanguage = settingsRepository?.let {
                    SettingsRepository.resolveAiLanguage(it.aiLanguageFlow.first())
                } ?: "English"
                val useLocalChat = localChatReady()
                val contextText = if (useLocalChat) {
                    val words = trimmed.lowercase().split(Regex("\\W+"))
                        .filter { it.length >= 4 }.distinct()
                    val ranked = notes.sortedByDescending { n ->
                        val hay = (n.title + "\n" + n.rawText).lowercase()
                        words.sumOf { w -> if (hay.contains(w)) 1 else 0 }
                    }
                    buildString {
                        if (notes.isEmpty()) appendLine("(This folder has no notes yet.)")
                        else ranked.take(4).forEach { n ->
                            appendLine("### ${n.title.ifBlank { "Untitled" }}")
                            appendLine(cleanNoteText(n.rawText).take(1200))
                            appendLine()
                        }
                    }.take(6000)
                } else {
                    buildString {
                        if (notes.isEmpty()) {
                            appendLine("(This folder has no notes yet.)")
                        } else {
                            notes.take(40).forEach { n ->
                                appendLine("## ${n.title.ifBlank { "Untitled" }}")
                                appendLine(cleanNoteText(n.rawText).take(2600))
                                appendLine()
                            }
                        }
                    }.take(18000)
                }
                val history = _mySpaceChatMessages.value.dropLast(1).takeLast(if (useLocalChat) 4 else 8)
                    .joinToString("\n") { m -> (if (m.role == "user") "User: " else "Assistant: ") + m.content.take(if (useLocalChat) 500 else 1200) }
                    .take(if (useLocalChat) 2000 else 6000)
                val systemPrompt = if (useLocalChat) """
                    Sos el asistente de estas notas personales del usuario.
                    Idioma de salida: $aiLanguage.

                    --- NOTAS ---
                    $contextText
                    --- FIN DE LAS NOTAS ---

                    Respondé la pregunta del usuario usando SOLO las notas de arriba. Si algo no está en ellas, decilo claramente.
                    Respondé directo en Markdown, en párrafos cortos o listas. No repitas la pregunta, no saludes, no anuncies el idioma ni ofrezcas ayuda extra.
                    Si el usuario pide crear una nota, indicá el título y el contenido en Markdown en tu respuesta.
                """.trimIndent() else """
                    You are the AI assistant inside a folder of personal notes in Obinot.
                    Answer in $aiLanguage. Base your answers ONLY on the notes below; if something is not there, say so.
                    If the user explicitly asks you to create/save/write a note, call the create_note tool with a short title, the full Markdown content and one emoji for its topic.
                    If the user explicitly asks to edit, rewrite or replace the content of an existing note, call update_note with its current title and the full new Markdown content. If they explicitly ask to rename or change the title, call update_note_title with the current title and new_title. Never edit or rename a note unless the user explicitly asks; the app shows a confirmation button before applying these changes.
                    If the user asks to change/customize a cover or portada, call the set_cover tool with the note title and the chosen pattern (0-5), palette (0-5) and font (0-7). Patterns are abstract art styles; palettes are 0 lavender, 1 mint, 2 peach, 3 dark cyan, 4 warm black, 5 paper; fonts are 0 Fraunces, 1 Instrument Serif, 2 Bricolage, 3 Gabarito, 4 Story Script, 5 JetBrains Mono, 6 Press Start 2P, 7 VT323.
                    Be concise: short paragraphs or bullet lists. Use Markdown. Do not add a preamble.
                    You cannot delete or move notes; if asked, explain what you can do.

                    --- NOTES IN THIS FOLDER ---
                    $contextText
                    --- END OF NOTES ---
                """.trimIndent()
                val userPrompt = if (useLocalChat) {
                    if (history.isNotBlank()) "Conversación previa:\n$history\n\nPregunta: $trimmed" else trimmed
                } else if (history.isNotBlank()) {
                    "Conversation so far:\n$history\n\nUser: $trimmed"
                } else trimmed
                val toolResponse = if (useLocalChat) null else generateToolsWithAi(
                    capability = ProviderCapability.CHAT,
                    systemPrompt = systemPrompt,
                    userPrompt = userPrompt,
                    tools = listOf(
                        AiPrompts.createNoteTool(),
                        AiPrompts.setCoverTool(),
                        AiPrompts.updateNoteTool(),
                        AiPrompts.updateNoteTitleTool()
                    )
                )
                val createdTitles = mutableListOf<String>()
                val updatedCovers = mutableListOf<String>()
                var pendingEdit: PendingMySpaceEdit? = null
                var pendingEditReply: String? = null
                fun resolveTargetNote(titleArg: String): NoteEntity? =
                    notes.firstOrNull { it.title.equals(titleArg, ignoreCase = true) }
                        ?: notes.firstOrNull {
                            titleArg.isNotBlank() && (it.title.contains(titleArg, ignoreCase = true) || titleArg.contains(it.title, ignoreCase = true))
                        }
                        ?: notes.firstOrNull {
                            val needle = titleArg.split(" ").firstOrNull { w -> w.length >= 3 }.orEmpty()
                            needle.isNotBlank() && it.title.contains(needle, ignoreCase = true)
                        }
                        ?: if (notes.size == 1) notes.first() else null
                toolResponse?.toolCalls?.forEach { call ->
                    if (call.name == "create_note") {
                        val title = (call.arguments["title"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                        val content = (call.arguments["content"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                        if (content.isNotBlank()) {
                            val emojiArg = sanitizeEmoji((call.arguments["emoji"] as? JsonPrimitive)?.contentOrNull)
                            val newId = repository.insert(
                                NoteEntity(
                                    title = title.ifBlank { "Nota IA" }.take(120),
                                    rawText = content,
                                    summary = null,
                                    label = null,
                                    space = NoteEntity.SPACE_MYSPACE,
                                    folderId = folderId,
                                    emoji = emojiArg,
                                    coverJson = randomMySpaceCover().toJson()
                                )
                            ).toInt()
                            enrichMySpaceNotesAsync(listOf(newId))
                            createdTitles += title.ifBlank { "Nota IA" }
                        }
                    } else if (call.name == "set_cover") {
                        val titleArg = (call.arguments["title"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                        val pattern = ((call.arguments["pattern"] as? JsonPrimitive)?.contentOrNull?.toIntOrNull() ?: 0)
                            .coerceIn(0, 5)
                        val palette = ((call.arguments["palette"] as? JsonPrimitive)?.contentOrNull?.toIntOrNull() ?: 0)
                            .coerceIn(0, 5)
                        val font = ((call.arguments["font"] as? JsonPrimitive)?.contentOrNull?.toIntOrNull() ?: 0)
                            .coerceIn(0, 7)
                        val target = resolveTargetNote(titleArg)
                        if (target != null) {
                            val cover = MySpaceCover(pattern, palette, font).toJson()
                            repository.update(target.copy(coverJson = cover))
                            updatedCovers += target.title.ifBlank { "Nota" }
                        }
                    } else if (call.name == "update_note") {
                        val titleArg = (call.arguments["title"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                        val content = (call.arguments["content"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                        val target = resolveTargetNote(titleArg)
                        if (target != null && content.isNotBlank()) {
                            val current = pendingEdit?.takeIf { it.noteId == target.id }
                            pendingEdit = PendingMySpaceEdit(
                                noteId = target.id,
                                noteTitle = target.title.ifBlank { "Nota" },
                                newTitle = current?.newTitle,
                                newContent = content
                            )
                        }
                    } else if (call.name == "update_note_title") {
                        val titleArg = (call.arguments["title"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                        val newTitle = (call.arguments["new_title"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                        val target = resolveTargetNote(titleArg)
                        if (target != null && newTitle.isNotBlank()) {
                            val current = pendingEdit?.takeIf { it.noteId == target.id }
                            pendingEdit = PendingMySpaceEdit(
                                noteId = target.id,
                                noteTitle = target.title.ifBlank { "Nota" },
                                newTitle = newTitle.take(120),
                                newContent = current?.newContent
                            )
                        }
                    }
                }
                if (pendingEdit != null) {
                    _pendingChatEdit.value = pendingEdit
                    val line = "✏️ ${pendingEdit!!.noteTitle}"
                    val prev = toolResponse?.text?.trim()?.takeIf { it.isNotBlank() }
                    // El cambio se aplica solo cuando el usuario lo confirma en el botón.
                    pendingEditReply = prev?.let { "$it\n\n$line" } ?: line
                }
                var reply = pendingEditReply ?: toolResponse?.text?.trim()?.takeIf { it.isNotBlank() }
                if (createdTitles.isNotEmpty()) {
                    val createdLine = "✅ " + createdTitles.joinToString(", ")
                    reply = if (reply != null) "$reply\n\n$createdLine" else createdLine
                }
                if (updatedCovers.isNotEmpty()) {
                    val coverLine = "🎨 " + updatedCovers.joinToString(", ")
                    reply = if (reply != null) "$reply\n\n$coverLine" else coverLine
                }
                if (reply == null) {
                    reply = generateWithAi(
                        systemPrompt,
                        userPrompt,
                        maxOutputTokens = if (useLocalChat) 700 else 800,
                        temperature = if (useLocalChat) 0.4f else 0.55f,
                        preferLocal = useLocalChat
                    ).getOrThrow().trim()
                }
                _mySpaceChatMessages.value = _mySpaceChatMessages.value + ChatMessage("assistant", reply)
            } catch (e: Exception) {
                _mySpaceChatMessages.value = _mySpaceChatMessages.value +
                    ChatMessage("assistant", "⚠️ " + (e.message ?: "Error"))
            } finally {
                _mySpaceChatSending.value = false
            }
        }
    }

    /**
     * Parte las notas en bloques de tamaño seguro para el proveedor de IA.
     * Las notas largas se cortan por línea en trozos de [AI_CHUNK_CHARS].
     */
    private fun chunkNotesForAi(notes: List<NoteEntity>): List<List<Pair<String, String>>> {
        val maxChars = AI_CHUNK_CHARS
        val items = mutableListOf<Pair<String, String>>()
        notes.forEach { n ->
            val title = n.title
            val body = cleanNoteText(n.summary?.takeIf { it.isNotBlank() } ?: n.rawText)
            if (body.length <= maxChars) {
                items += title to body
            } else {
                var start = 0
                var part = 0
                while (start < body.length) {
                    var end = (start + maxChars).coerceAtMost(body.length)
                    if (end < body.length) {
                        val cut = body.lastIndexOf('\n', end)
                        if (cut > start + maxChars / 2) end = cut
                    }
                    val piece = body.substring(start, end).trim()
                    if (piece.isNotEmpty()) {
                        items += (if (part == 0) title else "$title (${part + 1})") to piece
                    }
                    part++
                    start = end
                }
            }
        }
        val chunks = mutableListOf<List<Pair<String, String>>>()
        var current = mutableListOf<Pair<String, String>>()
        var currentChars = 0
        items.forEach { item ->
            val itemChars = item.first.length + item.second.length + 16
            if (current.isNotEmpty() && currentChars + itemChars > maxChars) {
                chunks += current
                current = mutableListOf()
                currentChars = 0
            }
            current += item
            currentChars += itemChars
        }
        if (current.isNotEmpty()) chunks += current
        return chunks.ifEmpty { listOf(listOf("MySpace" to "")) }
    }

    private fun parseAiSections(raw: String): List<Pair<String, String>> {
        val marker = Regex("""(?m)^\s*={2,}\s*NOTE:\s*(.+?)\s*={2,}\s*$""")
        val matches = marker.findAll(raw).toList()
        if (matches.isEmpty()) return emptyList()
        val result = mutableListOf<Pair<String, String>>()
        matches.forEachIndexed { index, match ->
            val title = match.groupValues[1].trim()
            val bodyStart = match.range.last + 1
            val bodyEnd = if (index + 1 < matches.size) matches[index + 1].range.first else raw.length
            val body = raw.substring(bodyStart, bodyEnd).trim().trim('-').trim()
            if (body.isNotBlank()) result.add(title to body)
        }
        return result
    }

    /** Reorganiza una nota de texto con el proveedor de IA configurado. */
    suspend fun restyleWithAi(text: String): Result<String> {
        val aiLanguage = settingsRepository?.let {
            SettingsRepository.resolveAiLanguage(it.aiLanguageFlow.first())
        } ?: "English"
        return generateWithAi(
            systemPrompt = "You reorganize and style the user's personal notes in clean Markdown. " +
                "Output ONLY the reformatted note in $aiLanguage, using short headings, short paragraphs and lists where useful. " +
                "Keep every idea and fact from the user's text; never invent content. No preamble, no code fences around the whole answer.",
            userPrompt = text,
            maxOutputTokens = 2000,
            temperature = 0.4f
        )
    }

    /** Mezcla varias notas de MySpace en una sola con IA; las originales van a la papelera. */
    suspend fun mergeMySpaceNotesWithAi(ids: Set<Int>): Result<Int> = withContext(ioDispatcher) {
        runCatching {
            val notes = ids.mapNotNull { repository.getNoteById(it) }
                .filter { !it.isTrashed && it.space == NoteEntity.SPACE_MYSPACE }
            require(notes.size >= 2) { "need at least two notes" }
            val aiLanguage = settingsRepository?.let {
                SettingsRepository.resolveAiLanguage(it.aiLanguageFlow.first())
            } ?: "English"
            val combined = notes.joinToString("\n\n---\n\n") { n ->
                val header = n.title.takeIf { it.isNotBlank() }?.let { "# $it\n" } ?: ""
                header + n.rawText
            }
            val out = generateWithAi(
                systemPrompt = "You merge several personal notes into ONE new note in clean Markdown, in $aiLanguage. " +
                    "Keep every fact, remove duplicates and organize with short headings and lists. " +
                    "Output format: first line '# <short title>', then a blank line, then the Markdown body. No preamble and no code fences around the whole answer.",
                userPrompt = combined,
                maxOutputTokens = 2400,
                temperature = 0.3f
            ).getOrThrow()
            val lines = out.trim().lines()
            var title = notes.first().title.ifBlank { "MySpace" }
            var body = out.trim()
            if (lines.firstOrNull()?.trimStart()?.startsWith("#") == true) {
                title = lines.first().trimStart().trimStart('#').trim().ifBlank { title }
                body = lines.drop(1).joinToString("\n").trim().ifBlank { out.trim() }
            }
            val folderId = notes.map { it.folderId }.distinct().singleOrNull()
            val newId = repository.insert(
                NoteEntity(
                    title = title,
                    rawText = body,
                    summary = null,
                    label = null,
                    space = NoteEntity.SPACE_MYSPACE,
                    folderId = folderId,
                    coverJson = randomMySpaceCover().toJson()
                )
            ).toInt()
            notes.forEach { repository.update(it.copy(isTrashed = true)) }
            enrichMySpaceNotesAsync(listOf(newId))
            // Mezclar es destructivo (las originales van a la papelera): se
            // deja un punto de deshacer para el aviso con "Deshacer".
            pendingUndo = MoveUndo(originals = notes, createdIds = listOf(newId), audioPaths = emptyList())
            newId
        }
    }

    fun importAudio(context: PlatformContext, uri: PlatformUri, onResult: (Int) -> Unit) {
        viewModelScope.launch(ioDispatcher) {
            try {
                val fileName = "Binot_Import_${platformNowMillis()}.mp3"
                val path = copyUriToCacheFile(context, uri, fileName)

                val note = NoteEntity(title = "Imported Audio", rawText = "", summary = null, audioPath = path)
                val id = repository.insert(note).toInt()
                launch(Dispatchers.Main) { onResult(id) }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    companion object {
        /** Tamaño máx. de cada bloque enviado a la IA al separar por temas. */
        private const val AI_CHUNK_CHARS = 9000
        private const val AI_CONSOLIDATE_MAX_CHARS = 18000
        private const val AI_OUTLINE_EXCERPT_CHARS = 700
        private const val AI_OUTLINE_MAX_CHARS = 9000
        /** Máx. de peticiones a la IA por operación (el resto se conserva sin cambios). */
        private const val MAX_AI_CHUNKS = 10
        fun provideFactory(
            repository: NoteRepository,
            labelRepository: LabelRepository,
            folderRepository: FolderRepository? = null,
            settingsRepository: SettingsRepository? = null
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { HistoryViewModel(repository, labelRepository, folderRepository, settingsRepository) }
        }
    }
}

/**
 * Sanitiza el input del usuario para que sea un query válido de FTS4.
 *
 * FTS4 acepta prefix matching con `token*` directamente, sin comillas.
 * Los caracteres especiales (`-`, `:`, `(`, `)`, `"`) se filtran con el
 * split. Los tokens resultantes son solo letras/números/underscore.
 *
 * Ejemplos:
 *  - "hello world"     → "hello* world*"
 *  - "reunión, lunes!" → "reunión* lunes*"
 *  - "a-b"             → "a* b*"
 *  - "!!!"             → "" (el caller lo trata como query vacío → allNotes)
 */
private fun sanitizeFtsQuery(input: String): String {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return ""
    return trimmed
        .split(Regex("[^\\p{L}\\p{N}_]+"))
        .filter { it.isNotBlank() }
        .joinToString(" ") { "$it*" }
}