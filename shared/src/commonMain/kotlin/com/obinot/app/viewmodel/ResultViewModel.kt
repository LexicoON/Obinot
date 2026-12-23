package com.obinot.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.obinot.app.data.LabelRepository
import com.obinot.app.data.NoteEntity
import com.obinot.app.data.NoteRepository
import com.obinot.app.data.SettingsRepository
import com.obinot.app.data.local.LocalAiState
import com.obinot.app.data.local.LocalPrompts
import com.obinot.app.data.local.LocalAiEngine
import com.obinot.app.data.platformNowMillis
import com.obinot.app.data.providers.ProviderRouter
import com.obinot.app.data.providers.imageQueries
import com.obinot.app.data.providers.noteEmoji
import com.obinot.app.data.providers.AiPrompts
import com.obinot.app.data.providers.ProviderUsed
import com.obinot.app.data.providers.parseProviderFromMeta
import com.obinot.app.data.providers.httpErrorBodyOrNull
import com.obinot.app.data.providers.httpStatusOrNull
import com.obinot.app.platform.AppStrings
import com.obinot.app.platform.AudioPlayerHandle
import com.obinot.app.platform.PlatformContext
import com.obinot.app.platform.PlatformUri
import com.obinot.app.platform.appStrings
import com.obinot.app.platform.audioDurationMs
import com.obinot.app.platform.audioRecordsDirPath
import com.obinot.app.platform.compressAudio
import com.obinot.app.platform.createAudioPlayer
import com.obinot.app.platform.deleteLocalFile
import com.obinot.app.platform.exportLocalFileToUri
import com.obinot.app.platform.exportNoteMarkdownToUri
import com.obinot.app.platform.exportNoteToBinotFile
import com.obinot.app.platform.isNetworkAvailable
import com.obinot.app.platform.localFileExists
import com.obinot.app.platform.localFileSize
import com.obinot.app.platform.replaceAudioFile
import com.obinot.app.platform.supportsAudioTrim
import com.obinot.app.utils.AudioCompressor
import com.obinot.core.data.AudioMarkers
import com.obinot.core.data.TextChunker
import com.obinot.core.data.providers.ProviderCapability
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put
import okio.Path.Companion.toPath
import com.obinot.app.platform.ioDispatcher

/**
 * Un mensaje dentro de la conversación del chat sobre la nota.
 *
 * Se persiste en la nota (campo chatHistory). Sobrevive al cierre del sheet
 * y de la app.
 */
data class ChatMessage(
    val role: String,   // "user" o "assistant"
    val content: String
)

private val CHECKLIST_LINE_REGEX = Regex("""^(\s*)([-*+])\s+\[([ xX])\](.*)$""")

class ResultViewModel(
    private val noteId: Int,
    private val noteRepository: NoteRepository,
    private val settingsRepository: SettingsRepository,
    private val labelRepository: LabelRepository,
    private val appContext: PlatformContext
) : ViewModel() {

    /** Strings resolved through the platform (Android resources on androidMain). */
    private val strings: AppStrings = appStrings(appContext)

    /**
     * Router de providers. Ver ProviderRouter para la lógica de fallback
     * y preferencia. Los providers son stateless, así que instanciar uno
     * por ViewModel no tiene costo real.
     */
    private val router: ProviderRouter = ProviderRouter.default()

    private val _note = MutableStateFlow<NoteEntity?>(null)
    val note: StateFlow<NoteEntity?> = _note.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _loadingMessage = MutableStateFlow("")
    val loadingMessage: StateFlow<String> = _loadingMessage.asStateFlow()

    /** "compress" | "transcribe" | "process" | "" — para elegir la animación de fase. */
    private val _loadingKind = MutableStateFlow("")
    val loadingKind: StateFlow<String> = _loadingKind.asStateFlow()

    /** Provider+modelo que REALMENTE procesó el análisis de la nota actual. */
    private val _processingAi = MutableStateFlow<ProviderUsed?>(null)
    val processingAi: StateFlow<ProviderUsed?> = _processingAi.asStateFlow()

    /** Provider+modelo que REALMENTE transcribió la nota actual. */
    private val _transcriptionAi = MutableStateFlow<ProviderUsed?>(null)
    val transcriptionAi: StateFlow<ProviderUsed?> = _transcriptionAi.asStateFlow()

    /** Aviso cuando la respuesta real no coincide con lo configurado (fallback). */
    private val _aiNotice = MutableStateFlow<String?>(null)
    val aiNotice: StateFlow<String?> = _aiNotice.asStateFlow()

    fun consumeAiNotice() {
        _aiNotice.value = null
    }

    private fun preferredLabel(id: String?): String? = when (id) {
        "gemini" -> "Gemini"
        "groq" -> "Groq"
        "local" -> "Local"
        "local_whisper" -> "Whisper local"
        else -> null
    }

    /** Preferencia efectiva (config + modo local/whisper) para detectar fallbacks. */
    private fun effectivePreference(provider: Int, picked: String?): String? = when {
        LocalAiState.localTextOnly -> "local"
        provider == 0 -> "gemini"
        provider == 1 -> "groq"
        else -> picked
    }

    private fun recordProviderUsed(used: ProviderUsed, transcription: Boolean) {
        if (transcription) _transcriptionAi.value = used else _processingAi.value = used
        if (used.usedFallback) {
            val pref = preferredLabel(used.preferredProviderId)
            if (pref != null) {
                _aiNotice.value = strings.get(
                    "ai_fallback_notice",
                    used.providerName,
                    used.modelName,
                    pref
                )
            }
        }
    }

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var mediaPlayer: AudioPlayerHandle? = null
    private var progressJob: Job? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f)
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()
    


    val labelColors: StateFlow<Map<String, String>> = labelRepository.allLabels
        .map { labels -> labels.associate { it.name to it.colorHex } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val allLabels: StateFlow<List<String>> = combine(
        noteRepository.getAllLabelStrings(),
        noteRepository.getSystemNote()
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
     * Estado interno: true cuando el auto-procesamiento falló o está deshabilitado
     * y la nota quedó sin summary. Alimenta la visibilidad del chip "Analyze".
     */
    private val _processingFailed = MutableStateFlow(false)

    /**
     * true cuando hay que mostrar el chip "Analyze" arriba del contenido.
     * Combina:
     *  - La nota no tiene summary todavía
     *  - Tiene rawText válido (no pending, no marcador de transcripción del teléfono)
     *  - No hay un procesamiento en curso
     *  - O bien el toggle "Auto-process" está apagado, o bien el auto-procesamiento falló
     */
    val showAnalyzeChip: StateFlow<Boolean> = combine(
        _processingFailed,
        settingsRepository.autoProcessFlow,
        _note,
        _isLoading
    ) { failed, autoEnabled, currentNote, loading ->
        currentNote != null
            && currentNote.summary == null
            && currentNote.rawText.isNotBlank()
            && currentNote.rawText != AudioMarkers.PENDING_TRANSCRIPTION
            && !currentNote.rawText.startsWith(AudioMarkers.PHONE_TRANSCRIPTION_MARKER)
            && !loading
            && (!autoEnabled || failed)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    /**
     * Preferencia global de fuente de lectura. 0 = Sans, 1 = Serif, 2 = Mono.
     * Persistida en DataStore, sobrevive rotaciones y cierres de nota.
     */
    val readingFont: StateFlow<Int> = settingsRepository.readingFontFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    /** Fuente de lectura compartida con MySpace (mismo catálogo y selector). */
    val mySpaceFont: StateFlow<Int> = settingsRepository.mySpaceFontFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    /** Toggle de imágenes relacionadas (Wikipedia) al final del resumen. */
    val noteImagesEnabled: StateFlow<Boolean> = settingsRepository.noteImagesEnabledFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    /** Idioma de la app para elegir la edición de Wikipedia. */
    val appLanguage: StateFlow<String> = settingsRepository.appLanguageFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "device"
    )

    private val _explainResult = MutableStateFlow<String?>(null)
    val explainResult: StateFlow<String?> = _explainResult.asStateFlow()

    private val _isExplaining = MutableStateFlow(false)
    val isExplaining: StateFlow<Boolean> = _isExplaining.asStateFlow()

    /** Oferta única por nota: re-transcribir offline con Whisper local. */
    private val _offerLocalWhisper = MutableStateFlow(false)
    val offerLocalWhisper: StateFlow<Boolean> = _offerLocalWhisper.asStateFlow()

    // ============================================================
    // AI Chat about this note (2.1)
    // ============================================================

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    val aiChatTooltipShown: StateFlow<Boolean> = settingsRepository.aiChatTooltipShownFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    init {
        // Apertura instantánea: pinta la nota desde la caché de precarga antes
        // de que termine la lectura de SQLite.
        com.obinot.app.data.NotePreloadCache.get(noteId)?.let { cached ->
            _note.value = cached
            _processingAi.value = parseProviderFromMeta(cached.summary)
            _chatMessages.value = parseChatHistory(cached.chatHistory)
        }
        loadNote()
    }

    private fun loadNote() {
        viewModelScope.launch {
            val fetchedNote = noteRepository.getNoteById(noteId)
            _note.value = fetchedNote
            _processingFailed.value = false
            _transcriptionAi.value = null
            _processingAi.value = parseProviderFromMeta(fetchedNote?.summary)
            _aiNotice.value = null


            // Restaurar el historial del chat desde la nota persistida.
            if (fetchedNote != null) {
                _chatMessages.value = parseChatHistory(fetchedNote.chatHistory)
            }

            if (fetchedNote != null) {
                val rawText = fetchedNote.rawText
                val hasPhoneMarker = rawText.startsWith(AudioMarkers.PHONE_TRANSCRIPTION_MARKER)
                val isPending = rawText.isBlank() || rawText == AudioMarkers.PENDING_TRANSCRIPTION

                when {
                    hasPhoneMarker -> { /* nada — la UI maneja */ }
                    isPending && fetchedNote.audioPath != null -> transcribeAudio()
                    isPending && fetchedNote.audioPath == null -> {
                        _error.value = strings.get("error_audio_not_found_pending")
                    }
                    rawText.isNotBlank() -> checkAndTriggerAutoProcess(fetchedNote)
                }
            }
        }
    }

    private fun checkAndTriggerAutoProcess(noteToProcess: NoteEntity) {
        viewModelScope.launch {
            val lang = com.obinot.app.data.SettingsRepository.resolveAiLanguage(settingsRepository.aiLanguageFlow.first())
            val task = settingsRepository.aiTaskFlow.first()
            val format = settingsRepository.aiFormatFlow.first()
            val currentMeta = "<!--BINOT_META:${lang}_${task}_${format}-->"

            if (noteToProcess.summary == null) {
                val autoProcessEnabled = settingsRepository.autoProcessFlow.first()
                if (!autoProcessEnabled) {
                    // Auto-process apagado: no disparamos. Marcamos el estado
                    // para que el chip "Analyze" aparezca en la UI.
                    _processingFailed.value = true
                    return@launch
                }
                val providerForProcessing = settingsRepository.aiProviderFlow.first()
                processTextAuto(noteToProcess, lang, task, format, currentMeta, providerForProcessing)
            }
        }
    }

    /**
     * Dispara el procesamiento con IA de forma manual, ignorando el toggle
     * "Auto-process transcriptions". Se llama desde el chip "Analyze" del
     * ResultScreen. No hace nada si no hay texto que procesar, si ya hay un
     * summary, o si el procesamiento ya está en curso.
     */
    fun analyzeManually() {
        val currentNote = _note.value ?: return
        if (currentNote.summary != null) return
        if (currentNote.rawText.isBlank()) return
        if (currentNote.rawText == AudioMarkers.PENDING_TRANSCRIPTION) return
        if (currentNote.rawText.startsWith(AudioMarkers.PHONE_TRANSCRIPTION_MARKER)) return
        if (_isLoading.value) return

        viewModelScope.launch {
            val lang = com.obinot.app.data.SettingsRepository.resolveAiLanguage(settingsRepository.aiLanguageFlow.first())
            val format = settingsRepository.aiFormatFlow.first()
            // En modo local el chip "Analizar" SIEMPRE ejecuta tarea 2
            // (analizar), aunque en Ajustes haya otra tarea para el
            // auto-procesado: antes usaba aiTaskFlow (por defecto 0 = Ordenar)
            // y guardaba un texto ordenado/confirmación con meta ..._0_....
            // En modo API se mantiene la tarea configurada de siempre.
            val localOnly = LocalAiState.localTextOnly
            val task = if (localOnly) LocalPrompts.TASK_ANALYZE else settingsRepository.aiTaskFlow.first()
            val currentMeta = if (localOnly) {
                LocalPrompts.analysisMeta(lang, format)
            } else {
                "<!--BINOT_META:${lang}_${task}_${format}-->"
            }
            val provider = settingsRepository.aiProviderFlow.first()
            processTextAuto(currentNote, lang, task, format, currentMeta, provider)
        }
    }

    fun saveReadingFont(mode: Int) {
        viewModelScope.launch { settingsRepository.saveReadingFont(mode) }
    }

    fun saveMySpaceFont(index: Int) {
        viewModelScope.launch { settingsRepository.saveMySpaceFont(index) }
    }

    /**
     * Genera el archivo .binot y lo guarda en la carpeta pública de Documentos
     * del usuario (API 29+). Devuelve el URI del archivo en cache listo para
     * ser compartido vía FileProvider. En API < 29 no se guarda en Documentos,
     * solo se comparte desde cache (comportamiento previo).
     */
    fun shareBinotToDocuments(context: PlatformContext, onResult: (PlatformUri?, String) -> Unit) {
        val currentNote = _note.value
        if (currentNote == null) {
            onResult(null, strings.get("error_note_empty"))
            return
        }
        val colorsSnapshot = labelColors.value
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _loadingMessage.value = strings.get("loading_generating_binot")

            val outcome = exportNoteToBinotFile(context, currentNote, colorsSnapshot)

            _isLoading.value = false
            launch(Dispatchers.Main) {
                val msg = when {
                    outcome.shareUri == null -> strings.get("error_generate_binot_failed")
                    !outcome.attemptedSaveToDocuments -> strings.get("error_file_ready")
                    outcome.savedToDocuments -> strings.get("result_share_binot_saved")
                    else -> strings.get("result_share_binot_not_saved")
                }
                onResult(outcome.shareUri, msg)
            }
        }
    }

    /**
     * Escribe el archivo Markdown al [outputUri] dado (típicamente uno obtenido
     * vía SAF CreateDocument, que ya preguntó al usuario dónde guardar). No
     * dispara ningún share intent.
     */
    fun exportMarkdownToUri(context: PlatformContext, outputUri: PlatformUri, onResult: (Boolean, String) -> Unit) {
        val currentNote = _note.value
        if (currentNote == null) {
            onResult(false, strings.get("error_note_empty"))
            return
        }
        viewModelScope.launch(ioDispatcher) {
            val success = exportNoteMarkdownToUri(context, currentNote, outputUri)
            launch(Dispatchers.Main) {
                if (success) {
                    onResult(true, strings.get("result_export_markdown_success"))
                } else {
                    onResult(false, strings.get("result_export_markdown_failed"))
                }
            }
        }
    }

    fun updateTitle(newTitle: String) {
        val currentNote = _note.value ?: return
        val updatedNote = currentNote.copy(title = newTitle, timestamp = platformNowMillis())
        _note.value = updatedNote
        viewModelScope.launch { noteRepository.update(updatedNote) }
    }

    fun updateRawText(newRawText: String) {
        val currentNote = _note.value ?: return
        val updatedNote = currentNote.copy(
            rawText = newRawText,
            originalRawText = null,
            summary = null,
            timestamp = platformNowMillis()
        )
        _note.value = updatedNote
        _processingFailed.value = false
        viewModelScope.launch {
            noteRepository.update(updatedNote)
            checkAndTriggerAutoProcess(updatedNote)
        }
    }

    fun reanalyzeWithAI() {
        val currentNote = _note.value ?: return
        val hasMarker = currentNote.rawText.startsWith(AudioMarkers.PHONE_TRANSCRIPTION_MARKER)
        val isPending = currentNote.rawText == AudioMarkers.PENDING_TRANSCRIPTION
        if (!hasMarker && !isPending) return

        if (currentNote.audioPath == null) {
            _error.value = strings.get("error_no_audio_to_reanalyze")
            return
        }

        val updated = currentNote.copy(
            rawText = AudioMarkers.PENDING_TRANSCRIPTION,
            summary = null,
            timestamp = platformNowMillis()
        )
        _note.value = updated
        _processingFailed.value = false
        viewModelScope.launch {
            noteRepository.update(updated)
            transcribeAudio()
        }
    }

    fun replaceAudio(context: PlatformContext, newAudioUri: PlatformUri, onResult: (Boolean) -> Unit) {
        val currentNote = _note.value
        if (currentNote == null) {
            onResult(false); return
        }
        viewModelScope.launch(ioDispatcher) {
            try {
                val newPath = replaceAudioFile(
                    context,
                    newAudioUri,
                    "RECORD_${platformNowMillis()}.mp4",
                    currentNote.audioPath
                )

                val updated = currentNote.copy(
                    audioPath = newPath,
                    rawText = AudioMarkers.PENDING_TRANSCRIPTION,
                    summary = null,
                    timestamp = platformNowMillis()
                )
                _note.value = updated
                _processingFailed.value = false
                noteRepository.update(updated)

                launch(Dispatchers.Main) {
                    onResult(true)
                    transcribeAudio()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                launch(Dispatchers.Main) { onResult(false) }
            }
        }
    }

    fun toggleLabel(label: String) {
        val currentNote = _note.value ?: return
        val currentLabels = currentNote.label
            ?.split("|")?.map { it.trim() }?.filter { it.isNotBlank() }?.toMutableList()
            ?: mutableListOf()

        if (currentLabels.contains(label)) {
            currentLabels.remove(label)
        } else {
            currentLabels.add(label)
        }

        val newLabelString = if (currentLabels.isEmpty()) null else currentLabels.joinToString("|")
        val updatedNote = currentNote.copy(label = newLabelString, timestamp = platformNowMillis())
        _note.value = updatedNote

        viewModelScope.launch(ioDispatcher) {
            noteRepository.update(updatedNote)
            if (label.isNotBlank()) {
                val sysNote = noteRepository.getSystemNoteSync()
                if (sysNote != null) {
                    val labels = sysNote.rawText.split("|").filter { it.isNotBlank() }.toMutableSet()
                    labels.add(label)
                    noteRepository.update(sysNote.copy(rawText = labels.joinToString("|")))
                } else {
                    noteRepository.insert(NoteEntity(title = "[[BINOT_SYSTEM_LABELS]]", rawText = label, summary = null))
                }
                labelRepository.createLabel(label)
            }
        }
    }

    fun updateNoteEmoji(noteId: Int, emoji: String?) {
        val cleaned = emoji?.trim()?.takeIf { it.isNotEmpty() }
        val current = _note.value
        if (current != null && current.id == noteId) {
            _note.value = current.copy(emoji = cleaned)
        }
        viewModelScope.launch { noteRepository.updateNoteEmoji(noteId, cleaned) }
    }

    fun restoreRawText() {
        val currentNote = _note.value ?: return
        if (currentNote.summary == null) return
        val updatedNote = currentNote.copy(summary = null, timestamp = platformNowMillis())
        _note.value = updatedNote
        _processingFailed.value = false
        viewModelScope.launch { noteRepository.update(updatedNote) }
    }

    /**
     * Actualiza el summary con el texto editado por el usuario desde el
     * SummaryEditorSheet. Preserva el meta tag BINOT_META (que guarda las
     * preferencias con las que se generó), re-adjuntándolo al final del
     * nuevo contenido.
     */
    fun updateSummary(newCleanSummary: String) {
        val currentNote = _note.value ?: return
        val originalSummary = currentNote.summary ?: return

        val metaTag = Regex("<!--BINOT_META:.*?-->").find(originalSummary)?.value
        val trimmed = newCleanSummary.trimEnd()
        val newSummary = if (metaTag != null) "$trimmed\n\n$metaTag" else trimmed

        val updated = currentNote.copy(summary = newSummary, timestamp = platformNowMillis())
        _note.value = updated
        viewModelScope.launch { noteRepository.update(updated) }
    }

    fun toggleCheckbox(lineIndex: Int) {
        val currentNote = _note.value ?: return
        val originalSummary = currentNote.summary ?: return

        val metaTag = Regex("<!--BINOT_META:.*?-->").find(originalSummary)?.value
        val cleanSummary = originalSummary
            .replace(Regex("<!--BINOT_META:.*?-->"), "")
            .trimEnd()

        val lines = cleanSummary.split("\n").toMutableList()
        if (lineIndex !in lines.indices) return

        val match = CHECKLIST_LINE_REGEX.matchEntire(lines[lineIndex]) ?: return
        val checked = match.groupValues[3].equals("x", ignoreCase = true)
        val newMark = if (checked) " " else "x"
        lines[lineIndex] = "${match.groupValues[1]}${match.groupValues[2]} [$newMark]${match.groupValues[4]}"

        val newClean = lines.joinToString("\n")
        val newSummary = if (metaTag != null) "$newClean\n\n$metaTag" else newClean

        val updated = currentNote.copy(summary = newSummary, timestamp = platformNowMillis())
        _note.value = updated
        viewModelScope.launch { noteRepository.update(updated) }
    }

    fun toggleAudio() {
        val path = _note.value?.audioPath ?: return
        if (!localFileExists(path)) {
            _error.value = strings.get("error_audio_not_found_pending")
            return
        }

        if (mediaPlayer == null) {
            try {
                mediaPlayer = createAudioPlayer(path) {
                    _isPlaying.value = false
                    _playbackProgress.value = 0f
                    progressJob?.cancel()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _error.value = strings.get("processing_failed", e.message ?: "")
                mediaPlayer?.release()
                mediaPlayer = null
                return
            }
        }

        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            _isPlaying.value = false
            progressJob?.cancel()
        } else {
            player.play()
            _isPlaying.value = true
            startProgressTracker()
        }
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (_isPlaying.value) {
                mediaPlayer?.let {
                    if (it.durationMs > 0) {
                        val progress = it.positionMs.toFloat() / it.durationMs.toFloat()
                        // Solo emitimos cuando el cambio es visible (> 0.5%),
                        // para no recomponer la UI diez veces por segundo.
                        if (kotlin.math.abs(progress - _playbackProgress.value) >= 0.005f) {
                            _playbackProgress.value = progress
                        }
                    }
                }
                delay(100)
            }
        }
    }

    fun seekAudio(progress: Float) {
        mediaPlayer?.let {
            val seekTo = (it.durationMs * progress).toInt()
            it.seekTo(seekTo)
            _playbackProgress.value = progress
        }
    }

    fun exportAudio(context: PlatformContext, uri: PlatformUri, onResult: (String) -> Unit) {
        val path = _note.value?.audioPath
        if (path == null || !localFileExists(path)) {
            onResult(strings.get("error_no_audio_to_reanalyze"))
            return
        }
        viewModelScope.launch(ioDispatcher) {
            try {
                exportLocalFileToUri(context, path, uri)
                launch(Dispatchers.Main) { onResult(strings.get("error_file_ready")) }
            } catch (e: Exception) {
                launch(Dispatchers.Main) { onResult(strings.get("processing_failed", e.message ?: "")) }
            }
        }
    }

    // ============================================================
    // DYNAMIC ROUTING (Gemini + Groq)
    // ============================================================

    private enum class MixTask {
        SHORT_AUDIO, LONG_AUDIO, SHORT_TEXT, LONG_TEXT, TITLE, EXPLAIN, CHAT
    }

    /**
     * Modo Dynamic (único): Gemini es el recurso escaso y más sensible a
     * ráfagas, así que se reserva para lo que solo él hace bien:
     *   - Audio que no entra en Groq (> límite de Whisper) → Gemini.
     *   - Texto largo (contexto grande) → Gemini.
     * Todo lo demás (audio corto, títulos, explicaciones, chat, texto corto)
     * va primero a Groq, que es más rápido y no compite con la cuota de
     * audio de Gemini. Si el provider elegido tiene todas sus keys en
     * cooldown y el otro no, se elige el otro sin gastar un intento.
     * Si el elegido falla igual, el router hace failover.
     */
    private suspend fun pickPreferredProvider(provider: Int, task: MixTask): String? {
        if (provider != 2) return null   // modos individuales: un solo provider
        val keys = buildApiKeysMap(provider)
        val wanted = when (task) {
            MixTask.LONG_AUDIO, MixTask.LONG_TEXT -> "gemini"
            else -> "groq"
        }
        val other = if (wanted == "gemini") "groq" else "gemini"
        fun usable(id: String) = keys[id].orEmpty().any { !ProviderRouter.isOnCooldown(id, it) }
        return when {
            usable(wanted) -> wanted
            usable(other) -> other
            else -> wanted
        }
    }

    // ============================================================
    // BUILD API KEYS MAP
    // ============================================================

    /**
     * Map de listas de API keys según el modo:
     *   0 = Gemini solo → {gemini}
     *   1 = Groq solo   → {groq}
     *   2 = Dynamic     → {gemini, groq} (las que estén configuradas)
     */
    private suspend fun buildApiKeysMap(provider: Int): Map<String, List<String>> {
        val map = mutableMapOf<String, List<String>>()
        val geminiKeys = settingsRepository.geminiApiKeysFlow.first().filter { it.isNotBlank() }
        val groqKeys = settingsRepository.groqApiKeysFlow.first().filter { it.isNotBlank() }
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

    // ============================================================
    // EXPLAIN
    // ============================================================

    fun explainText(selectedText: String, deviceLanguage: String) {
        _isExplaining.value = true
        _explainResult.value = null

        viewModelScope.launch(ioDispatcher) {
            try {
                val provider = settingsRepository.aiProviderFlow.first()
                val apiKeys = buildApiKeysMap(provider)

                if (apiKeys.isEmpty() && !LocalAiState.localTextOnly && !LocalAiState.fallbackReady) {
                    launch(Dispatchers.Main) {
                        _explainResult.value = strings.get("error_api_key_missing")
                        _isExplaining.value = false
                    }
                    return@launch
                }

                val targetLanguage = com.obinot.app.data.SettingsRepository.resolveAiLanguage(settingsRepository.aiLanguageFlow.first())

                // Prompt unificado: sirve tanto para Gemini como para Groq.
                // Los overrides de Groq (math isolation, mermaid explícito) se
                // incorporan en el mismo prompt, así no importa qué provider
                // termine ganando en el router.
                val systemPrompt = if (LocalAiState.localTextOnly) LocalPrompts.explain(targetLanguage) else """
                    You are an expert encyclopedia. Explain the given term/sentence purely, briefly, and with high relevance.
                    STRICT RULES YOU MUST OBEY:
                    1. Output language MUST follow: $targetLanguage.
                    2. NO conversational filler, pleasantries, or introductions.
                    3. Format nicely using Markdown. ABSOLUTELY NO BACKTICKS (`), EXCEPT if you need to generate a ```mermaid diagram.
                    4. CRITICAL: DO NOT generate tables under any circumstances.
                    5. STRICT MATH FORMATTING: Convert all mathematical formulas into valid LaTeX syntax using `${'$'}${'$'}` or `${'$'}`. NEVER translate math/chemistry formulas into spoken words.
                    6. NO MATH MARKDOWN & NO QUOTES: NEVER use Markdown asterisks (`**`, `*`) or underscores (`_`) INSIDE or immediately touching LaTeX blocks.
                       - FATAL WRONG: `**${'$'}x=1${'$'}**` or `${'$'}**x=1**${'$'}`
                       - CORRECT: `${'$'}x=1${'$'}`
                       If you desperately need to bold a mathematical variable, YOU MUST use pure LaTeX: `${'$'}\mathbf{x}=1${'$'}`. NEVER wrap LaTeX blocks in quotes.
                    7. STRICT MATH ISOLATION: Keep math symbols inside `${'$'}${'$'}` strictly in Latin/Greek/Numbers. DO NOT put Arabic, Chinese, Korean, or any non-Latin translations INSIDE the math block. Put translated text OUTSIDE.
                    8. MERMAID ALLOWED: You are ALLOWED and ENCOURAGED to use ` ```mermaid ` blocks for diagrams. Do not avoid backticks for diagrams.
                """.trimIndent()

                val userPrompt = "Term to explain: \"$selectedText\""

                // En Standard mode, el preferido se decide por el contador
                // (alterna). En modos explícitos el preferred es irrelevante
                // porque solo hay un provider en el map.
                val preferred = pickPreferredProvider(provider, MixTask.EXPLAIN)

                val resultText = router.generateTextWithFallback(
                    capability = ProviderCapability.FAST,
                    apiKeys = apiKeys,
                    systemPrompt = systemPrompt,
                    userPrompt = userPrompt,
                    maxOutputTokens = 600,
                    temperature = 0.3f,
                    preferredProviderId = preferred
                )

                launch(Dispatchers.Main) {
                    _explainResult.value = resultText?.trim() ?: strings.get("error_explain_failed")
                    _isExplaining.value = false
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _explainResult.value = handleExceptionError(e)
                    _isExplaining.value = false
                }
            }
        }
    }

    fun clearExplainResult() {
        _explainResult.value = null
    }

    // ============================================================
    // HIGHLIGHTS
    // ============================================================

    fun saveHighlightNote(highlightText: String, noteText: String, lineIndex: Int = -1, startIndex: Int = -1, endIndex: Int = -1) {
        val currentNote = _note.value ?: return
        val currentJson = currentNote.highlightsInfo ?: "[]"

        try {
            val items = (Json.parseToJsonElement(currentJson) as JsonArray).toMutableList()
            var found = false
            for (i in items.indices) {
                val obj = items[i] as? JsonObject ?: continue
                val start = obj["start"].asIntOrNull() ?: -1
                val line = obj["line"].asIntOrNull() ?: -1
                val text = obj["text"].stringOrNull()
                val sameSpot = startIndex >= 0 && start == startIndex && line == lineIndex
                val sameLegacyText = startIndex < 0 && text == highlightText && start < 0
                if (sameSpot || sameLegacyText) {
                    items[i] = buildJsonObject {
                        put("text", highlightText)
                        put("note", noteText)
                        if (startIndex >= 0) {
                            put("line", lineIndex)
                            put("start", startIndex)
                            put("end", endIndex)
                        }
                    }
                    found = true
                    break
                }
            }
            if (!found) {
                items.add(buildJsonObject {
                    put("text", highlightText)
                    put("note", noteText)
                    if (startIndex >= 0) {
                        put("line", lineIndex)
                        put("start", startIndex)
                        put("end", endIndex)
                    }
                })
            }
            val updatedNote = currentNote.copy(highlightsInfo = JsonArray(items).toString(), timestamp = platformNowMillis())
            _note.value = updatedNote
            viewModelScope.launch { noteRepository.update(updatedNote) }
        } catch (e: Exception) { e.printStackTrace() }
    }

    fun removeHighlight(highlightText: String, lineIndex: Int = -1, startIndex: Int = -1) {
        val currentNote = _note.value ?: return
        val currentJson = currentNote.highlightsInfo ?: return
        try {
            val array = Json.parseToJsonElement(currentJson) as JsonArray
            val kept = array.filterNot { element ->
                val obj = element as? JsonObject ?: return@filterNot false
                val start = obj["start"].asIntOrNull() ?: -1
                val line = obj["line"].asIntOrNull() ?: -1
                val text = obj["text"].stringOrNull()
                val sameSpot = startIndex >= 0 && start == startIndex && line == lineIndex
                val sameLegacyText = startIndex < 0 && text == highlightText && start < 0
                sameSpot || sameLegacyText
            }
            val updatedString = if (kept.isEmpty()) null else JsonArray(kept).toString()
            val updatedNote = currentNote.copy(highlightsInfo = updatedString, timestamp = platformNowMillis())
            _note.value = updatedNote
            viewModelScope.launch { noteRepository.update(updatedNote) }
        } catch (e: Exception) { e.printStackTrace() }
    }

    // ============================================================
    // TRANSCRIBE
    // ============================================================

    private var transcribeJob: Job? = null

    /** Cancela la transcripción en curso (Whisper local corta entre bloques de 30 s). */
    fun cancelLoading() {
        transcribeJob?.cancel()
        transcribeJob = null
        LocalAiState.whisperProgress.value = null
        _isLoading.value = false
        _loadingKind.value = ""
        _loadingMessage.value = ""
    }

    private fun isConnectionFailure(e: Throwable): Boolean {
        var t: Throwable? = e
        while (t != null) {
            val name = t::class.simpleName.orEmpty()
            val msg = t.message.orEmpty().lowercase()
            if (name.contains("Timeout", true) || name.contains("Connect", true) ||
                name.contains("UnknownHost", true) || name.contains("UnresolvedAddress", true) ||
                msg.contains("timeout") || msg.contains("timed out") || msg.contains("unable to resolve") ||
                msg.contains("unknown host") || msg.contains("failed to connect") ||
                msg.contains("connection refused") || msg.contains("connection reset") ||
                msg.contains("network is unreachable") || msg.contains("no address associated") ||
                msg.contains("offline") || msg.contains("no route")
            ) return true
            t = t.cause
        }
        return false
    }

    /** Solo al fallar por conexión la transcripción de una nota nueva (sin texto aún). */
    private suspend fun maybeOfferLocalWhisper(note: NoteEntity): Boolean {
        if (note.audioPath == null) return false
        val isPending = note.rawText.isBlank() || note.rawText == AudioMarkers.PENDING_TRANSCRIPTION
        if (!isPending) return false
        if (LocalAiState.localTextOnly || LocalAiState.whisperLocalEnabled) return false
        if (!LocalAiEngine.supported || !LocalAiEngine.isModelDownloaded(LocalAiState.selectedWhisper.fileName)) return false
        if (settingsRepository.wasLocalWhisperOfferShown(note.id)) return false
        settingsRepository.markLocalWhisperOfferShown(note.id)
        _offerLocalWhisper.value = true
        return true
    }

    fun dismissLocalWhisperOffer() {
        _offerLocalWhisper.value = false
    }

    fun acceptLocalWhisperOffer() {
        _offerLocalWhisper.value = false
        transcribeJob?.cancel()
        transcribeJob = null
        LocalAiState.whisperProgress.value = null
        transcribeAudio(forceLocalWhisper = true)
    }

    private fun transcribeAudio(forceLocalWhisper: Boolean = false) {
        val currentNote = _note.value ?: return
        val audioPath = currentNote.audioPath ?: return

        _isLoading.value = true
        _error.value = null

        transcribeJob = viewModelScope.launch(ioDispatcher) {
            val provider = settingsRepository.aiProviderFlow.first()
            val apiKeys = buildApiKeysMap(provider)
            val whisperLocalForced = forceLocalWhisper || LocalAiState.localTextOnly
            val whisperLocal = forceLocalWhisper || LocalAiState.whisperLocalEnabled || LocalAiState.localTextOnly

            if (apiKeys.isEmpty() && !whisperLocal) {
                launch(Dispatchers.Main) {
                    _error.value = strings.get("error_api_key_required_transcribe")
                    _isLoading.value = false
                }
                return@launch
            }

            try {
                if (!localFileExists(audioPath)) throw Exception(strings.get("error_audio_not_found_pending"))
                _transcriptionAi.value = null

                var transcript: String? = null
                var fileToUpload = audioPath
                var tempUploadFile: String? = null
                var workingNote = currentNote
                val compressionMode = settingsRepository.autoCompressionModeFlow.first()

                // 0) CÁLCULO PREVIO (instantáneo): ¿entra en Groq si comprimimos?
                //    Si no entra ni al mínimo de calidad, avisamos de una vez
                //    en vez de gastar minutos comprimiendo.
                val groqLimit = 24L * 1024 * 1024
                val targetSizeMB = if (compressionMode == 2) 15.0 else 24.0
                val durationMs = audioDurationMs(audioPath)
                val originalSize = localFileSize(audioPath)
                val estimate = AudioCompressor.estimate(durationMs, originalSize, groqLimit, targetSizeMB)
                val fitsGroqRaw = originalSize <= groqLimit

                if (provider == 1 && !fitsGroqRaw && !whisperLocal) {
                    val msgKey = when {
                        compressionMode == 0 -> "error_file_exceeds_groq"
                        !estimate.canFitLimit -> "error_audio_cannot_fit_groq"
                        else -> null
                    }
                    if (msgKey != null) {
                        launch(Dispatchers.Main) {
                            _error.value = strings.get(msgKey)
                            _isLoading.value = false
                        }
                        return@launch
                    }
                }

                // 1) COMPRESIÓN / RECORTE DE SILENCIOS. Para audios largos
                //    (25 min+) también quitamos silencios reales con VAD muy
                //    conservador, para reducir segundos facturados (Groq) sin
                //    cortar voz bajita. Si solo recortamos, el audio original de
                //    la nota se conserva y el recorte es temporal para subirlo.
                val targetBitrate = estimate.targetBitrate
                val doCompress = compressionMode > 0 && estimate.worthCompressing && targetBitrate != null
                val wantsSilenceTrim = supportsAudioTrim && !whisperLocal && durationMs >= 25 * 60 * 1000L
                if (doCompress || wantsSilenceTrim) {
                    val trimOnly = !doCompress
                    val bitrate = if (doCompress) {
                        targetBitrate!!
                    } else {
                        ((originalSize * 8.0) / (durationMs / 1000.0)).toInt().coerceIn(48_000, 96_000)
                    }
                    val trimLabel = strings.get("loading_trimming_silence")
                    launch(Dispatchers.Main) {
                        _loadingKind.value = "compress"
                        _loadingMessage.value = if (trimOnly) trimLabel else strings.get("loading_compressing")
                    }
                    val audioDir = audioRecordsDirPath(appContext)
                    val outPath = "$audioDir/${if (trimOnly) "TRIM" else "RECORD"}_${platformNowMillis()}.mp4"
                    val compressed = compressAudio(
                        inputPath = audioPath,
                        outputPath = outPath,
                        targetBitrate = bitrate,
                        onProgress = { percent ->
                            launch(Dispatchers.Main) {
                                _loadingMessage.value = if (trimOnly) "$trimLabel $percent%"
                                else strings.get("loading_compressing_pct", percent)
                            }
                        },
                        trimSilence = wantsSilenceTrim
                    )
                    val trimmedDuration = if (trimOnly && compressed != null) {
                        audioDurationMs(compressed.outputPath)
                    } else 0L
                    val trimUseful = !trimOnly || (trimmedDuration in 1 until (durationMs - 500L))
                    if (compressed != null && compressed.newSize in 1 until compressed.originalSize && trimUseful) {
                        fileToUpload = compressed.outputPath
                        if (doCompress) {
                            workingNote = currentNote.copy(audioPath = compressed.outputPath)
                            _note.value = workingNote
                            noteRepository.update(workingNote)
                            deleteLocalFile(audioPath)
                        } else {
                            tempUploadFile = compressed.outputPath
                        }
                    } else {
                        deleteLocalFile(outPath)
                    }
                }

                // 2) Groq solo: si aun comprimido no entra, error claro.
                if (provider == 1 && localFileSize(fileToUpload) > groqLimit && !whisperLocal) {
                    launch(Dispatchers.Main) {
                        _error.value = strings.get("error_audio_cannot_fit_groq")
                        _isLoading.value = false
                    }
                    return@launch
                }

                // 3) Provider preferido (ya con el tamaño final): lo que entra
                //    en Groq va a Groq; lo demás a Gemini (que queda reservado
                //    para audio grande y no gasta cuota en lo corto).
                val audioTask = if (localFileSize(fileToUpload) <= groqLimit) MixTask.SHORT_AUDIO else MixTask.LONG_AUDIO
                val preferred: String? = pickPreferredProvider(provider, audioTask)
                val effectivePreferred = if (whisperLocal) "local_whisper" else effectivePreference(provider, preferred)

                val loadingText = when {
                    whisperLocal -> strings.get(
                        "loading_transcribing_local",
                        LocalAiState.selectedWhisper.displayName
                    )
                    effectivePreferred == "groq" -> strings.get("loading_transcribing_groq")
                    else -> strings.get("loading_transcribing_gemini")
                }
                launch(Dispatchers.Main) {
                    _loadingKind.value = "transcribe"
                    _loadingMessage.value = loadingText
                }

                // Contador visible: en audios largos Groq/Gemini pueden tardar
                // minutos; así el usuario ve que sigue trabajando y no cancela.
                val transcribeTicker = launch {
                    var secs = 0
                    while (true) {
                        delay(1000)
                        secs++
                        if (secs >= 2) {
                            launch(Dispatchers.Main) {
                                _loadingMessage.value = "$loadingText ($secs s)"
                            }
                        }
                    }
                }
                try {
                    transcript = router.transcribeWithFallback(
                        apiKeys = apiKeys,
                        audioFile = fileToUpload.toPath(),
                        preferredProviderId = if (whisperLocal) "local_whisper" else effectivePreferred,
                        forceLocalWhisper = whisperLocalForced,
                        onUsed = { used -> recordProviderUsed(used, transcription = true) }
                    )
                } finally {
                    transcribeTicker.cancel()
                    tempUploadFile?.let { runCatching { deleteLocalFile(it) } }
                }

                launch(Dispatchers.Main) {
                    if (transcript != null && !transcript.contains("[No speech detected]")) {
                        val updatedNote = workingNote.copy(rawText = transcript, timestamp = platformNowMillis())
                        _note.value = updatedNote
                        noteRepository.update(updatedNote)

                        launch(ioDispatcher) {
                            var noteWithTitle = updatedNote
                            try {
                                noteWithTitle = generateTitleFromTranscript(updatedNote, transcript, provider) ?: updatedNote
                            } catch (e: Exception) {
                                e.printStackTrace()
                                if (noteWithTitle.title.isBlank()) {
                                    val fallbackTitle = transcript.take(60).trim().lineSequence().firstOrNull { it.isNotBlank() } ?: "Untitled Note"
                                    noteWithTitle = noteWithTitle.copy(title = fallbackTitle)
                                    launch(Dispatchers.Main) {
                                        _note.value = noteWithTitle
                                        noteRepository.update(noteWithTitle)
                                    }
                                }
                            }
                            launch(Dispatchers.Main) {
                                checkAndTriggerAutoProcess(noteWithTitle)
                            }
                        }
                    } else if (transcript?.contains("[No speech detected]") == true) {
                        _error.value = strings.get("error_no_speech_detected")
                    } else {
                        _error.value = strings.get("error_ai_empty_transcript")
                    }
                    _isLoading.value = false
                    _loadingKind.value = ""
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                launch(Dispatchers.Main) {
                    _isLoading.value = false
                    _loadingKind.value = ""
                    _loadingMessage.value = ""
                    LocalAiState.whisperProgress.value = null
                }
            } catch (e: Exception) {
                val connectionFailure = !isNetworkAvailable() || isConnectionFailure(e)
                val offered = if (connectionFailure) {
                    runCatching { maybeOfferLocalWhisper(currentNote) }.getOrDefault(false)
                } else false
                launch(Dispatchers.Main) {
                    if (!offered) _error.value = handleExceptionError(e)
                    _isLoading.value = false
                    _loadingKind.value = ""
                    _loadingMessage.value = ""
                }
            }
        }
    }

    private suspend fun generateTitleFromTranscript(
        note: NoteEntity,
        transcript: String,
        provider: Int
    ): NoteEntity? {
        val apiKeys = buildApiKeysMap(provider)
        if (apiKeys.isEmpty() && !LocalAiState.localTextOnly && !LocalAiState.fallbackReady) return null

        val localOnly = LocalAiState.localTextOnly
        val systemPrompt = if (localOnly) LocalPrompts.title() else """
            You write a short title for a personal note.
            Output ONLY the title (3-5 words) in the same language as the text.
            No quotes, no final period, no emojis, no explanations or commentary.
        """.trimIndent()
        val userPrompt = "Texto:\n${transcript.take(500)}"

        val preferred = pickPreferredProvider(provider, MixTask.TITLE)

        val aiTitle = router.generateTextWithFallback(
            capability = ProviderCapability.TITLE,
            apiKeys = apiKeys,
            systemPrompt = systemPrompt,
            userPrompt = userPrompt,
            maxOutputTokens = if (localOnly) {
                if (LocalAiState.selectedLlm.reasoning) 1100 else 80
            } else 32,
            temperature = 0.2f,
            preferredProviderId = if (localOnly) "local" else preferred
        )

        if (!aiTitle.isNullOrBlank()) {
            val finalNote = note.copy(title = aiTitle)
            _note.value = finalNote
            noteRepository.update(finalNote)
            return finalNote
        }
        return null
    }

    private fun sanitizeEmoji(raw: String?): String? {
        val token = raw?.trim()?.split(Regex("\\s+"))?.firstOrNull()
            ?.trim('"', '\'', '.', ' ') ?: return null
        if (token.isBlank() || token.length > 12) return null
        if (token.any { it.isLetterOrDigit() }) return null
        return token
    }

    /** Emoji con IA local (solo modelos sin razonamiento, para no añadir una espera larga). */
    private suspend fun localEmojiForText(text: String): String? {
        if (!LocalAiState.localTextOnly || !LocalAiEngine.supported) return null
        if (LocalAiState.selectedLlm.reasoning) return null
        if (!LocalAiEngine.isModelDownloaded(LocalAiState.selectedLlm.fileName)) return null
        val raw = runCatching {
            router.generateTextWithFallback(
                capability = ProviderCapability.TITLE,
                apiKeys = emptyMap(),
                systemPrompt = LocalPrompts.emoji(),
                userPrompt = "Texto:\n${text.take(400)}",
                maxOutputTokens = 64,
                temperature = 0.2f,
                preferredProviderId = "local"
            )
        }.getOrNull()
        return sanitizeEmoji(raw)
    }

    // ============================================================
    // TEXT PROCESSING
    // ============================================================

    private fun processTextAuto(
        currentNote: NoteEntity,
        language: String,
        task: Int,
        format: Int,
        metaTag: String,
        provider: Int
    ) {
        _isLoading.value = true
        _error.value = null
        _processingFailed.value = false
        _processingAi.value = null
        _loadingKind.value = "process"
        _loadingMessage.value = if (LocalAiState.localTextOnly) {
            strings.get("loading_ai_local", LocalAiState.selectedLlm.displayName)
        } else {
            strings.get("loading_ai_structuring")
        }

        viewModelScope.launch(ioDispatcher) {
            try {
                val apiKeys = buildApiKeysMap(provider)
                val localOnly = LocalAiState.localTextOnly

                if (apiKeys.isEmpty() && !localOnly && !LocalAiState.fallbackReady) {
                    launch(Dispatchers.Main) {
                        _error.value = strings.get("error_api_key_required_engine")
                        _processingFailed.value = true
                        _isLoading.value = false
                    }
                    return@launch
                }

                val taskInstruction = when (task) {
                    0 -> "Task: TIDY UP. Fix typos, grammar, and remove filler words/false starts. Be precise. TRANSCRIPTION ERROR CORRECTION (CRITICAL): This text comes from speech-to-text, so it may contain words that the transcriber misheard — especially proper nouns, technical terms, and names. When a word looks phonetically close to a plausible real word or name, INFER the intended word from context and replace it. Only apply when the word is clearly not a real word in the target language OR when the context strongly indicates a proper noun. Example: the misheard 'clatney' should become 'Chladny' or 'Chladney'; 'open AI' should become 'OpenAI'. Do NOT flatten the speaker's voice into generic corporate or robotic prose — keep their natural tone, word choices, and register exactly as it was (casual stays casual, formal stays formal, funny stays funny). You're cleaning up how it was said, not rewriting who said it. DO NOT add outside facts. If it's a multi-sentence text, divide it logically into sections. BREVITY: drop repetitions, tangents and filler; aim for 50-60% of the original length."
                    1 -> "Task: SUMMARIZE. Extract ONLY the essential ideas as a short, easy-to-read summary. Ignore examples, repetitions, tangents and filler. Target length: at most 25% of the original and never more than 110 words. Use short sentences and simple vocabulary."
                    2 -> "Task: ANALYZE. Extract the main points, the overall sentiment and any decisions or action items. Be concise: short phrases, no repetition. Target length: at most 140 words total."
                    else -> "Task: TIDY UP."
                }

                val formatInstruction = when (format) {
                    0 -> "Format: MANDATORY: You MUST structure the text using logical Subheadings (##) only. DO NOT generate a Main Title (#) — it is already set separately. Start directly with the first Subheading. Do not output a flat wall of text. Use PARAGRAPHS for the details under each heading. DO NOT use bullet points. Use **bold** for key concepts, *italic* for emphasis, and > for quotes. DO NOT wrap text in quotes."
                    1 -> "Format: MANDATORY: You MUST structure the text using logical Subheadings (##) only. DO NOT generate a Main Title (#) — it is already set separately. Start directly with the first Subheading. Use BULLET POINTS ('-') for the details under each heading. NEVER use asterisks ('*'). Use **bold** for key concepts."
                    else -> ""
                }

                val taskFormatHint = when {
                    task == 0 && format == 1 -> "Hint: When tidying up into bullets, each bullet should be one complete thought. Don't split a single sentence across multiple bullets."
                    task == 1 && format == 0 -> "Hint: When summarizing into paragraphs, write 2-4 short paragraphs maximum. Each paragraph should cover one main theme."
                    task == 2 && format == 1 -> "Hint: When analyzing into bullets, group related points together. Start with 'Main Points', then 'Sentiments', then 'Action Items' if they exist."
                    else -> ""
                }

                // Prompt unificado. Incorpora los overrides específicos de
                // Groq (math isolation, mermaid enforcement) al prompt general
                // para que sirva con cualquier provider que gane el router.
                val localSystemPrompt = LocalPrompts.process(
                    task = task,
                    format = format,
                    language = language,
                    reasoning = LocalAiState.selectedLlm.reasoning
                )
                val localUserContent = currentNote.rawText

                val systemPrompt = if (localOnly) localSystemPrompt else """
                    [SYSTEM: TEXT PROCESSOR MODE]
                    You process text for a note-taking app, not a chatbot: never chat, greet, or comment — just return the processed text. Within that, write like a careful human editor, not a corporate style guide: match the register of the source instead of defaulting to stiff, formal phrasing.
                    TARGET LANGUAGE: $language. You MUST translate the output to $language if the input is different.

                    $taskInstruction
                    $formatInstruction
                    $taskFormatHint

                    CRITICAL STRICT RULES YOU MUST OBEY:
                    1. ZERO YAPPING: Output EXACTLY the final processed text. NO greetings, NO introductions, NO explanations of what you did.
                    2. NO GLOBAL WRAPPING: DO NOT wrap your entire output in quotes or a global markdown code block. (EXCEPTION: mermaid diagrams, see rule 7.)
                    3. MANDATORY LATEX & CHEMISTRY: Convert ALL mathematical concepts, formulas, and equations into valid LaTeX syntax. Use `${'$'}${'$'}` for block equations and `${'$'}` for inline math. For CHEMICAL formulas and reactions, you MUST use the `\ce{}` macro inside LaTeX.
                    4. NO MATH MARKDOWN & NO QUOTES: KaTeX WILL CRASH if you use Markdown inside it. NEVER use asterisks (`**`, `*`) or underscores (`_`) INSIDE or immediately touching LaTeX blocks.
                       - FATAL WRONG: `**${'$'}E=mc^2${'$'}**` or `${'$'}**E=mc^2**${'$'}`
                       - CORRECT: `${'$'}E=mc^2${'$'}`
                       If you desperately need to bold a mathematical element, YOU MUST use pure LaTeX: `${'$'}\mathbf{E}=mc^2${'$'}`. NEVER wrap equations in single or double quotes.
                    5. CRITICAL: DO NOT generate tables under any circumstances.
                    6. VISUAL DIAGRAMS (MANDATORY ANALYSIS):
                       - Silently check: Does the text contain a process, schedule, logic, IF/THEN, or sequence?
                       - IF YES: You MUST generate a Mermaid diagram in a ```mermaid ... ``` block.
                       - STRICT MERMAID RULES:
                         a) ONLY use `flowchart TD` or `flowchart LR`. DO NOT use sequenceDiagram, timeline, or anything else.
                         b) ALWAYS wrap node labels in double quotes. Example: `A["Start"] --> B["Check Data"]`.
                         c) For IF/THEN conditions, use standard edge text. Example: `B -->|Yes| C["Success"]` or `B -->|No| D["Fail"]`. NEVER use `|>`.
                         d) DO NOT use nested double quotes inside labels; use single quotes instead (e.g., `D["Kelas '07.00'"]`). Keep labels short (max 6 words).
                       - IF NO (purely descriptive): Skip diagram completely.
                    7. MERMAID ALLOWANCE: Rule #2 forbids global wrapping, but you MUST use ` ```mermaid ` blocks for diagrams. DO NOT avoid backticks for diagrams!
                    8. MERMAID ENFORCEMENT: If the text explains a system flow, login steps, conditions, or processes, YOU ARE FORCED to output a flowchart. Do not ignore logic.
                    9. STRICT MATH ISOLATION: Equations inside `${'$'}${'$'}` or `${'$'}` MUST remain in standard universal symbols (Latin/Greek/Numbers). DO NOT translate variables or put Arabic, Chinese, Korean, or any Non-Latin characters INSIDE the math blocks. Put all translated text OUTSIDE the LaTeX blocks.
                    10. BREVITY / BREVIDAD Y LECTURA: la nota debe ser fácil de leer de un vistazo. Párrafos de 2-3 frases como máximo; cada viñeta una sola idea en una línea. No repitas lo mismo en dos secciones. No agregues datos que no estén en el texto original. Si el texto es corto, no lo infles.
                """.trimIndent()

                val userContent = if (localOnly) localUserContent else "Process this text strictly into $language:\n\n${currentNote.rawText}"

                val taskType = if (currentNote.rawText.length > 600) MixTask.LONG_TEXT else MixTask.SHORT_TEXT
                val preferred = pickPreferredProvider(provider, taskType)
                val effectivePreferred = effectivePreference(provider, preferred)
                val processingLabel = when (effectivePreferred) {
                    "local" -> strings.get("loading_ai_local", LocalAiState.selectedLlm.displayName)
                    "gemini" -> strings.get("loading_gemini_processing")
                    "groq" -> strings.get("loading_groq_processing")
                    else -> strings.get("loading_ai_structuring")
                }
                launch(Dispatchers.Main) {
                    _loadingKind.value = "process"
                    _loadingMessage.value = processingLabel
                }

                val processedText = router.generateTextWithFallback(
                    capability = ProviderCapability.QUALITY,
                    apiKeys = apiKeys,
                    systemPrompt = systemPrompt,
                    userPrompt = userContent,
                    maxOutputTokens = if (localOnly) {
                        // Topes cortos: en teléfonos el decode domina el tiempo
                        // (700 tokens ≈ 60-90 s en un A256E). 2.6B suma margen
                        // para su razonamiento (necesita >= 1.100 tokens).
                        LocalPrompts.processMaxTokens(task, currentNote.rawText, LocalAiState.selectedLlm.reasoning)
                    } else when (task) {
                        0 -> 2400  // ordenar: no truncar información de audios largos
                        1 -> 1000  // resumen (el prompt ya pide <=110 palabras)
                        else -> 1400 // análisis (el prompt ya pide <=140 palabras)
                    },
                    temperature = 0.25f,
                    preferredProviderId = effectivePreferred,
                    onUsed = { used -> recordProviderUsed(used, transcription = false) }
                )

                val cleanedText = processedText?.trim()
                    ?.removeSurrounding("'", "'")
                    ?.removeSurrounding("\"", "\"")
                var imageQueries: List<String> = emptyList()
                var aiEmoji: String? = null
                if (processedText != null) {
                    if (!localOnly) {
                        val toolResponse = runCatching {
                            router.generateWithToolsWithFallback(
                                capability = ProviderCapability.TITLE,
                                apiKeys = apiKeys,
                                systemPrompt = "Label this note in $language. Call set_image_queries once with ONE emoji " +
                                    "that best represents its topic and 0 to 6 concrete, Wikipedia-friendly image search " +
                                    "terms (characters, people, places, objects, key words or short phrases) that would " +
                                    "illustrate it. Use an empty queries list only if no image would help.",
                                userPrompt = "Nota:\n${cleanedText.orEmpty().take(6000)}",
                                tools = listOf(AiPrompts.setImageQueriesTool()),
                                maxOutputTokens = 220,
                                temperature = 0.2f,
                                preferredProviderId = effectivePreferred
                            )
                        }.getOrNull()
                        imageQueries = toolResponse.imageQueries()
                        aiEmoji = toolResponse.noteEmoji()
                    } else {
                        aiEmoji = localEmojiForText(cleanedText.orEmpty())
                    }
                }

                launch(Dispatchers.Main) {
                    if (processedText != null && cleanedText != null) {
                        // El summary se guarda tal cual (Markdown estándar); el color
                        // se deriva del MaterialTheme en el renderer, no del texto.
                        // El meta tag guarda el provider/modelo y las consultas de
                        // imagen de la IA para no mostrarlas ni perderlas al editar.
                        val used = _processingAi.value
                        val inner = metaTag.removePrefix("<!--BINOT_META:").removeSuffix("-->")
                        val withUsed = if (used != null) {
                            "$inner|${used.providerId}|${used.modelId}|${used.providerName}|${used.modelName}"
                        } else inner
                        val withImages = if (imageQueries.isNotEmpty()) {
                            "$withUsed|IMG:${imageQueries.joinToString(";")}"
                        } else withUsed
                        val metaWithAi = "<!--BINOT_META:$withImages-->"
                        val finalOutput = cleanedText + "\n\n" + metaWithAi

                        val updatedNote = currentNote.copy(
                            summary = finalOutput,
                            colorSpans = null,
                            timestamp = platformNowMillis(),
                            emoji = currentNote.emoji?.takeIf { it.isNotBlank() } ?: aiEmoji ?: currentNote.emoji
                        )
                        _note.value = updatedNote
                        noteRepository.update(updatedNote)
                    } else {
                        _error.value = strings.get("error_ai_empty_text")
                        _processingFailed.value = true
                    }
                    _isLoading.value = false
                    _loadingKind.value = ""
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _error.value = handleExceptionError(e)
                    _processingFailed.value = true
                    _isLoading.value = false
                    _loadingKind.value = ""
                }
            }
        }
    }

    private suspend fun handleExceptionError(e: Exception): String {
        val rawMsg = e.message.orEmpty()
        if (rawMsg.contains("not downloaded", ignoreCase = true)) {
            return strings.get("error_local_model_missing")
        }
        val status = e.httpStatusOrNull()
        if (status != null) {
            // Prioridad 1: mensaje del servidor. Suele ser específico (quota
            // de modelo, país bloqueado, key deshabilitada, etc.) y nos da
            // contexto que un código numérico no da. Si el server no manda
            // nada, caemos al fallback por código.
            val serverMsg = extractServerErrorMessage(e)
            if (!serverMsg.isNullOrBlank()) {
                return serverMsg
            }
            val key = when (status) {
                400 -> "http_400"
                401 -> "http_401"
                402 -> "http_402"
                403 -> "http_403"
                404 -> "http_404"
                408 -> "http_408"
                413 -> "http_413"
                415 -> "http_415"
                422 -> "http_422"
                429 -> "http_429"
                500 -> "http_500"
                502 -> "http_502"
                503 -> "http_503"
                504 -> "http_504"
                else -> null
            }
            return if (key != null) strings.get(key) else strings.get("http_generic", status)
        }
        return strings.get("processing_failed", e.message ?: "")
    }

    /**
     * Extrae el mensaje de error del body de la respuesta HTTP.
     *
     * Gemini, Groq y OpenAI comparten el patrón: {"error": {"message": "..."}}.
     * Algunos APIs mandan {"message": "..."} o {"detail": "..."} plano.
     * Como último recurso, si el body es corto y no es HTML, lo usamos tal cual.
     *
     * El mensaje se trunca a 300 chars por si algún server manda algo enorme
     * (una HTML de error, un stacktrace, etc.). El stream del errorBody se
     * consume una sola vez, así que la llamada se hace desde acá sin riesgo.
     */
    private suspend fun extractServerErrorMessage(e: Throwable): String? {
        return try {
            val body = e.httpErrorBodyOrNull() ?: return null
            if (body.isBlank()) return null
            val parsed = try {
                val root = Json.parseToJsonElement(body) as? JsonObject
                    ?: throw IllegalArgumentException("not a JSON object")
                (root["error"] as? JsonObject)?.get("message").stringOrNull()?.takeIf { it.isNotBlank() }
                    ?: root["message"].stringOrNull()?.takeIf { it.isNotBlank() }
                    ?: root["detail"].stringOrNull()?.takeIf { it.isNotBlank() }
            } catch (ex: Exception) {
                body.takeIf { it.length < 200 && !it.trimStart().startsWith("<") }
            }
            parsed?.trim()?.take(300)
        } catch (ex: Exception) {
            null
        }
    }

    // ============================================================
    // AI Chat about this note (2.1)
    // ============================================================

    /**
     * Envía un mensaje del usuario al chat y agrega la respuesta del modelo
     * al historial. Si el historial ya llegó al límite (40 mensajes), ignora
     * el envío. No hace nada si el texto está vacío o si ya hay un envío en curso.
     *
     * El historial se persiste con cada mensaje agregado (user y assistant),
     * así sobrevive al cierre de la app. Ver persistChatHistory().
     */
    fun sendChatMessage(userMessage: String) {
        val trimmed = userMessage.trim()
        if (trimmed.isEmpty()) return
        if (_isChatSending.value) return
        if (_chatMessages.value.size >= MAX_CHAT_MESSAGES) return

        val currentNote = _note.value ?: return

        _chatMessages.value = _chatMessages.value + ChatMessage("user", trimmed)
        _isChatSending.value = true
        persistChatHistory()

        viewModelScope.launch(ioDispatcher) {
            try {
                val provider = settingsRepository.aiProviderFlow.first()
                val apiKeys = buildApiKeysMap(provider)
                val localModelReady = LocalAiEngine.supported && LocalAiEngine.isModelDownloaded(LocalAiState.selectedLlm.fileName)
                val useLocalChat = localModelReady && LocalAiState.localTextOnly

                if (apiKeys.isEmpty() && !LocalAiState.localTextOnly && !useLocalChat && !LocalAiState.fallbackReady) {
                    launch(Dispatchers.Main) {
                        _chatMessages.value = _chatMessages.value + ChatMessage(
                            "assistant",
                            strings.get("error_api_key_missing")
                        )
                        _isChatSending.value = false
                        persistChatHistory()
                    }
                    return@launch
                }

                val targetLanguage = com.obinot.app.data.SettingsRepository.resolveAiLanguage(settingsRepository.aiLanguageFlow.first())

                val cleanSummary = currentNote.summary
                    ?.replace(Regex("<!--BINOT_META:.*?-->"), "")
                    ?.trimEnd()

                // Chunks relevantes por BM25 en vez de truncado por chars.
                //
                // Por qué: el truncado lineal (tomar los primeros 10k chars)
                // cortaba el final de la nota, justo donde suele estar la
                // información más específica (conclusiones, action items).
                // BM25 rankea por relevancia contra el último mensaje del
                // user y devuelve los fragmentos que más probablemente
                // contengan la respuesta.
                //
                // Si el rawText es corto (< 1 chunk), no hay nada que rankear
                // y se manda entero. Si es largo, se mandan los top-N chunks
                // (N=5) más relevantes, con sus offsets para que el modelo
                // sepa de dónde vienen.
                //
                // El summary se sigue mandando completo. Es corto por diseño
                // (la AI lo genera resumido) y siempre es contexto útil.
                val rawChunks = TextChunker.chunk(currentNote.rawText)
                val relevantChunks = if (rawChunks.size <= 1) {
                    rawChunks
                } else {
                    TextChunker.topChunksByBm25(
                        chunks = rawChunks,
                        query = trimmed,
                        topN = MAX_CHAT_TOP_CHUNKS
                    ).sortedBy { it.startChar } // reordenar por posición en el doc
                }

                val rawTextForContext = if (relevantChunks.isEmpty()) {
                    "(empty note)"
                } else if (relevantChunks.size == 1 && rawChunks.size <= 1) {
                    // Nota corta: se manda entera sin marcadores de chunk.
                    relevantChunks.first().text
                } else {
                    // Nota larga: se mandan los chunks relevantes con offsets
                    // para que el modelo sepa que no es el texto completo.
                    buildString {
                        appendLine("[... note is long; showing the ${relevantChunks.size} most relevant excerpt(s) ...]")
                        relevantChunks.forEachIndexed { idx, chunk ->
                            appendLine()
                            appendLine("--- excerpt ${idx + 1} (chars ${chunk.startChar}-${chunk.endChar}) ---")
                            appendLine(chunk.text)
                        }
                    }
                }

                val summaryForContext = cleanSummary ?: "(no summary yet)"

                val systemPrompt = if (useLocalChat) LocalPrompts.chat(
                    language = targetLanguage,
                    title = currentNote.title,
                    summary = summaryForContext,
                    noteText = rawTextForContext,
                    reasoning = LocalAiState.selectedLlm.reasoning
                ) else """
                    You are an AI assistant helping the user understand their own note.
                    Output language: $targetLanguage. If the user writes in a different language, reply in the user's language instead.

                    The note's content is provided below for context. Answer the user's questions based strictly on it. If the answer isn't in the note, say so politely.

                    STRICT RULES YOU MUST OBEY:
                    1. ZERO YAPPING: No greetings, no introductions, no self-references. Answer directly.
                    2. Markdown allowed: headers, bold, italic, lists, code blocks, links.
                    3. NO TABLES under any circumstances.
                    4. MATH DELIMITERS (CRITICAL):
                       - Inline math: ALWAYS use `${'$'}...${'$'}` (single dollar signs). Example: "The work is ${'$'}W = F \\cdot d${'$'} in joules."
                       - Block math: ALWAYS use `${'$'}${'$'}...${'$'}${'$'}` (double dollar signs) on their own line.
                       - NEVER use `\\(...\\)` or `\\[...\\]` — those delimiters are NOT supported by this app's renderer.
                       - NEVER wrap math in quotes or bold markers (`**${'$'}...${'$'}**` is forbidden).
                    5. NO MERMAID DIAGRAMS. This chat is for math and text only. Do not emit ```mermaid blocks.

                    --- NOTE TITLE ---
                    ${currentNote.title}

                    --- NOTE SUMMARY ---
                    $summaryForContext

                    --- NOTE RAW TEXT ---
                    $rawTextForContext
                    --- END OF NOTE ---
                """.trimIndent()

                // Historial: solo los últimos N mensajes, con cap total de
                // caracteres por si los mensajes son inusualmente largos.
                val recentMessages = _chatMessages.value.takeLast(MAX_CHAT_HISTORY_MESSAGES)
                val priorMessages = recentMessages.dropLast(1)
                val localHistory = priorMessages.takeLast(4).joinToString("\n") { msg ->
                    (if (msg.role == "user") "Usuario: " else "Asistente: ") + msg.content.take(400)
                }.let { h -> if (h.length > 1600) h.takeLast(1600) else h }
                val apiHistory = recentMessages
                    .joinToString("\n\n") { msg ->
                        when (msg.role) {
                            "user" -> "User: ${msg.content}"
                            else -> "Assistant: ${msg.content}"
                        }
                    }
                    .let { history ->
                        if (history.length > MAX_CHAT_HISTORY_CHARS) history.takeLast(MAX_CHAT_HISTORY_CHARS) else history
                    }
                // Para el modelo local la pregunta actual va sola (o tras un
                // resumen breve): mandar "User: ..." dentro del turno user hacía
                // que los modelos 230M/350M repitieran la pregunta.
                val userPrompt = if (useLocalChat) {
                    LocalPrompts.chatUser(trimmed, localHistory)
                } else {
                    apiHistory
                }

                val preferred = if (useLocalChat) "local" else pickPreferredProvider(provider, MixTask.CHAT)

                val responseText = router.generateTextWithFallback(
                    capability = ProviderCapability.CHAT,
                    apiKeys = apiKeys,
                    systemPrompt = systemPrompt,
                    userPrompt = userPrompt,
                    maxOutputTokens = if (useLocalChat) {
                        LocalPrompts.chatMaxTokens(LocalAiState.selectedLlm.reasoning)
                    } else 900,
                    temperature = if (useLocalChat) 0.3f else 0.55f,
                    preferredProviderId = preferred
                )

                launch(Dispatchers.Main) {
                    val reply = if (responseText.isNullOrBlank()) {
                        strings.get("error_ai_empty_text")
                    } else {
                        responseText
                    }
                    _chatMessages.value = _chatMessages.value + ChatMessage("assistant", reply)
                    _isChatSending.value = false
                    persistChatHistory()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    _chatMessages.value = _chatMessages.value + ChatMessage(
                        "assistant",
                        handleExceptionError(e)
                    )
                    _isChatSending.value = false
                    persistChatHistory()
                }
            }
        }
    }

    /**
     * Borra el historial del chat de la nota (tanto en memoria como en la DB).
     * Se llama desde el botón "Clear conversation" del ChatSheet, con
     * confirmación previa del usuario.
     */
    fun clearChat() {
        _chatMessages.value = emptyList()
        _isChatSending.value = false
        viewModelScope.launch(ioDispatcher) {
            val currentNote = _note.value ?: return@launch
            val updated = currentNote.copy(chatHistory = null)
            _note.value = updated
            noteRepository.update(updated)
        }
    }

    /**
     * Serializa el historial actual a JSON y lo guarda en la nota.
     * Se llama después de agregar cada mensaje (user o assistant) para que
     * el chat sobreviva al cierre de la app.
     */
    private fun persistChatHistory() {
        val messages = _chatMessages.value
        val currentNote = _note.value ?: return
        val json = chatHistoryToJson(messages)
        val updated = currentNote.copy(chatHistory = json)
        _note.value = updated
        viewModelScope.launch(ioDispatcher) {
            noteRepository.update(updated)
        }
    }

    /** Marca que el tooltip del long-press ya se mostró, para no repetirlo. */
    fun markChatTooltipShown() {
        viewModelScope.launch { settingsRepository.saveAiChatTooltipShown(true) }
    }

    override fun onCleared() {
        super.onCleared()
        mediaPlayer?.release()
        mediaPlayer = null
        progressJob?.cancel()
    }



    companion object {
        /** Cap total de mensajes persistidos por nota. Más allá de esto, el
         *  usuario debe limpiar el chat. 40 = 20 turnos. */
        private const val MAX_CHAT_MESSAGES = 40

        /**
         * Límites para el contexto que se envía al modelo en cada mensaje del
         * chat. Existen para prevenir el error 413 Payload Too Large de Groq
         * (y de cualquier provider con límite estricto de body). Notas típicas
         * entran sin truncar; notas largas se cortan con un marcador explícito.
         */


        /** Cantidad de chunks del rawText que se mandan al modelo en el chat.
         *  Con notas típicas (5-30 chunks de 800 chars), 5 cubre ~4000 chars
         *  de contexto relevante. Subirlo aumenta tokens y latencia sin
         *  beneficio claro en la mayoría de las preguntas. */
        private const val MAX_CHAT_TOP_CHUNKS = 5

        /** Cap total de mensajes del historial que se mandan al modelo.
         *  El resto se descarta (pero sigue persistido en la nota). */
        private const val MAX_CHAT_HISTORY_MESSAGES = 12
        private const val MAX_CHAT_HISTORY_CHARS = 12_000

        /** Parsea el JSON de chatHistory a la lista de mensajes. Devuelve lista
         *  vacía si el JSON está ausente o malformado. */
        private fun parseChatHistory(json: String?): List<ChatMessage> {
            if (json.isNullOrBlank() || json == "[]") return emptyList()
            return try {
                val array = Json.parseToJsonElement(json) as JsonArray
                array.mapNotNull { element ->
                    val obj = element as? JsonObject ?: return@mapNotNull null
                    ChatMessage(
                        role = obj["role"].stringOrNull() ?: "assistant",
                        content = obj["content"].stringOrNull() ?: ""
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }

        /** Serializa la lista de mensajes a un JSON array. Null si está vacía. */
        private fun chatHistoryToJson(messages: List<ChatMessage>): String? {
            if (messages.isEmpty()) return null
            return try {
                buildJsonArray {
                    messages.forEach { msg ->
                        addJsonObject {
                            put("role", msg.role)
                            put("content", msg.content)
                        }
                    }
                }.toString()
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        fun provideFactory(
            noteId: Int,
            repository: NoteRepository,
            settingsRepository: SettingsRepository,
            labelRepository: LabelRepository,
            appContext: PlatformContext
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ResultViewModel(noteId, repository, settingsRepository, labelRepository, appContext)
            }
        }
    }
}

private fun JsonElement?.stringOrNull(): String? = (this as? JsonPrimitive)?.contentOrNull

private fun JsonElement?.asIntOrNull(): Int? = (this as? JsonPrimitive)?.intOrNull
