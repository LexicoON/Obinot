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
import com.obinot.app.data.providers.ProviderHttp
import com.obinot.app.data.providers.ProviderRouter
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
import com.obinot.app.data.platformNowMillis
import com.obinot.app.platform.deleteLocalFile
import com.obinot.app.platform.PlatformContext
import com.obinot.app.platform.PlatformUri
import com.obinot.app.platform.copyUriToCacheFile
import com.obinot.app.platform.ioDispatcher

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

    val folders: StateFlow<List<FolderEntity>> =
        (folderRepository?.allFolders ?: flowOf(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** True cuando hay al menos una clave de IA configurada. */
    val aiAvailable: StateFlow<Boolean> =
        (settingsRepository?.let { settings ->
            combine(settings.geminiApiKeysFlow, settings.groqApiKeysFlow) { gemini, groq ->
                gemini.any { it.isNotBlank() } || groq.any { it.isNotBlank() }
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
        _space
    ) { query, labels, sort, space -> SpaceFilter(query, labels, sort, space) }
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

                val labelFiltered = if (labels.isEmpty()) realNotes else realNotes.filter { note ->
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

    data class MySpaceMoveEvent(val count: Int, val merged: Boolean)

    private data class MoveUndo(
        val originals: List<NoteEntity>,
        val createdId: Int?,
        val audioPaths: List<String>
    )

    private var pendingUndo: MoveUndo? = null
    private var cleanupJob: Job? = null

    private val _moveEvent = MutableStateFlow<MySpaceMoveEvent?>(null)
    val moveEvent: StateFlow<MySpaceMoveEvent?> = _moveEvent.asStateFlow()

    fun consumeMoveEvent() {
        _moveEvent.value = null
    }

    suspend fun createMySpaceNote(title: String, body: String, folderId: Long?, coverJson: String?): Int =
        withContext(ioDispatcher) {
            repository.insert(
                NoteEntity(
                    title = title,
                    rawText = body,
                    summary = null,
                    space = NoteEntity.SPACE_MYSPACE,
                    folderId = folderId,
                    coverJson = coverJson
                )
            ).toInt()
        }

    suspend fun updateMySpaceNote(note: NoteEntity, title: String, body: String, coverJson: String?) =
        withContext(ioDispatcher) {
            repository.update(
                note.copy(
                    title = title,
                    rawText = body,
                    coverJson = coverJson ?: note.coverJson,
                    timestamp = platformNowMillis()
                )
            )
        }

    suspend fun trashNote(note: NoteEntity) = withContext(ioDispatcher) {
        repository.update(note.copy(isTrashed = true))
    }

    suspend fun setNoteCover(note: NoteEntity, coverJson: String) = withContext(ioDispatcher) {
        repository.update(note.copy(coverJson = coverJson))
    }

    suspend fun createFolder(name: String) {
        folderRepository?.create(name)
    }

    suspend fun deleteFolder(id: Long) {
        folderRepository?.delete(id)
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

    /**
     * Mueve notas de Audio a MySpace. Con [merge] y varias notas, las fusiona en
     * una sola. Guarda un snapshot para deshacer y borra los audios cuando
     * expira la ventana de deshacer.
     */
    suspend fun moveNotesToMySpace(ids: Set<Int>, folderId: Long?, merge: Boolean): Boolean =
        withContext(ioDispatcher) {
            val notes = ids.mapNotNull { repository.getNoteById(it) }.filter { !it.isTrashed }
            if (notes.isEmpty()) return@withContext false
            val audioPaths = notes.mapNotNull { it.audioPath }
            if (merge && notes.size > 1) {
                val first = notes.first()
                val mergedBody = notes.joinToString("\n\n") { n ->
                    if (!n.summary.isNullOrBlank()) n.summary!! else n.rawText
                }
                val newId = repository.insert(
                    NoteEntity(
                        title = first.title,
                        rawText = mergedBody,
                        summary = null,
                        label = first.label,
                        space = NoteEntity.SPACE_MYSPACE,
                        folderId = folderId,
                        coverJson = null
                    )
                ).toInt()
                notes.forEach { repository.deleteById(it.id) }
                pendingUndo = MoveUndo(originals = notes, createdId = newId, audioPaths = audioPaths)
            } else {
                notes.forEach { n ->
                    repository.update(
                        n.copy(
                            space = NoteEntity.SPACE_MYSPACE,
                            folderId = folderId,
                            coverJson = n.coverJson,
                            audioPath = null,
                            emoji = null
                        )
                    )
                }
                pendingUndo = MoveUndo(originals = notes, createdId = null, audioPaths = audioPaths)
            }
            cleanupJob?.cancel()
            cleanupJob = viewModelScope.launch(ioDispatcher) {
                delay(8000)
                audioPaths.forEach { deleteLocalFile(it) }
            }
            _moveEvent.value = MySpaceMoveEvent(count = notes.size, merged = merge && notes.size > 1)
            true
        }

    fun undoLastMove() {
        val undo = pendingUndo ?: return
        pendingUndo = null
        cleanupJob?.cancel()
        cleanupJob = null
        viewModelScope.launch(ioDispatcher) {
            undo.createdId?.let { repository.deleteById(it) }
            undo.originals.forEach { repository.insert(it) }
        }
    }

    /** Reorganiza una nota de texto con el proveedor de IA configurado. */
    suspend fun restyleWithAi(text: String): Result<String> = withContext(ioDispatcher) {
        runCatching {
            val settings = settingsRepository ?: error("no settings")
            val provider = settings.aiProviderFlow.first()
            val map = mutableMapOf<String, List<String>>()
            val geminiKeys = settings.geminiApiKeysFlow.first().filter { it.isNotBlank() }
            val groqKeys = settings.groqApiKeysFlow.first().filter { it.isNotBlank() }
            when (provider) {
                0 -> if (geminiKeys.isNotEmpty()) map["gemini"] = geminiKeys
                1 -> if (groqKeys.isNotEmpty()) map["groq"] = groqKeys
                else -> {
                    if (geminiKeys.isNotEmpty()) map["gemini"] = geminiKeys
                    if (groqKeys.isNotEmpty()) map["groq"] = groqKeys
                }
            }
            if (map.isEmpty()) error("no api key")
            val aiLanguage = SettingsRepository.resolveAiLanguage(settings.aiLanguageFlow.first())
            val out = ProviderRouter.default().generateTextWithFallback(
                capability = ProviderCapability.CHAT,
                apiKeys = map,
                systemPrompt = "You reorganize and style the user's personal notes in clean Markdown. " +
                    "Output ONLY the reformatted note in $aiLanguage, using short headings, short paragraphs and lists where useful. " +
                    "Keep every idea and fact from the user's text; never invent content. No preamble, no code fences around the whole answer.",
                userPrompt = text,
                preferredProviderId = when (provider) {
                    0 -> "gemini"
                    1 -> "groq"
                    else -> null
                }
            )
            out?.trim()?.takeIf { it.isNotBlank() } ?: error("empty response")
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