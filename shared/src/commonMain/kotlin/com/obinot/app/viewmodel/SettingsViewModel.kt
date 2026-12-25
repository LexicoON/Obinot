package com.obinot.app.viewmodel

import com.obinot.core.data.api.androidApkUrl
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.obinot.app.data.LabelEntity
import com.obinot.app.data.LabelRepository
import com.obinot.app.data.NoteEntity
import com.obinot.app.data.NoteRepository
import com.obinot.app.data.SettingsRepository
import com.obinot.app.data.local.LocalAiEngine
import com.obinot.app.data.local.LocalAiState
import com.obinot.app.data.local.LocalDownloadState
import com.obinot.app.data.local.allLocalModelFiles
import com.obinot.app.data.providers.ProviderHttp
import com.obinot.app.platform.PlatformContext
import com.obinot.app.platform.AvatarCrop
import com.obinot.app.platform.PlatformUri
import com.obinot.app.platform.appStrings
import com.obinot.app.platform.deleteAvatarFile
import com.obinot.app.platform.downloadApk
import com.obinot.app.platform.promptInstallApk
import com.obinot.app.platform.readBackupArchive
import com.obinot.app.platform.requiredPermissionsAfterRestore
import com.obinot.app.platform.saveAvatarFromUriCropped
import com.obinot.app.platform.writeBackupZip
import com.obinot.app.platform.writeLegacyBackupZip
import io.ktor.client.plugins.ResponseException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import com.obinot.app.platform.ioDispatcher

enum class UpdateState { Idle, Checking, Available, Downloading, Downloaded, Error }

/**
 * Resultado de importar un backup.
 *
 * [message] es el texto a mostrar en el snackbar (éxito o error).
 * [permissionsToRequest] son los permisos del sistema que hay que pedirle
 * al usuario porque el backup ACTIVÓ una feature que los necesita. Ej: si
 * el backup tenía background recording activado, hace falta
 * POST_NOTIFICATIONS para que el foreground service sea visible.
 *
 * El launcher de permisos vive en el composable (Activity-scoped), no acá,
 * por eso el ViewModel devuelve la lista y el composable la ejecuta.
 */
data class ImportResult(
    val message: String,
    val permissionsToRequest: List<String> = emptyList()
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val noteRepository: NoteRepository,
    private val labelRepository: LabelRepository
) : ViewModel() {

    private val _isDataLoaded = MutableStateFlow(false)
    val isDataLoaded: StateFlow<Boolean> = _isDataLoaded.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.enforceLiveTranscriptAlphaOffOnce()
            settingsRepository.userNameFlow.first()
            settingsRepository.duoModeMigrationPromptedFlow.first()
            _isDataLoaded.value = true
        }
    }

    val userName: StateFlow<String> = settingsRepository.userNameFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val apiKey: StateFlow<String> = settingsRepository.geminiApiKeyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val groqApiKey: StateFlow<String> = settingsRepository.groqApiKeyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val geminiApiKeys: StateFlow<List<String>> = settingsRepository.geminiApiKeysFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val groqApiKeys: StateFlow<List<String>> = settingsRepository.groqApiKeysFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val keyRotationEnabled: StateFlow<Boolean> = settingsRepository.keyRotationEnabledFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val alphaUnlocked: StateFlow<Boolean> = settingsRepository.alphaUnlockedFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val blurEnabled: StateFlow<Boolean> = settingsRepository.blurEnabledFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val reduceMotion: StateFlow<Boolean> = settingsRepository.reduceMotionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val readingFont: StateFlow<Int> = settingsRepository.readingFontFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val mySpaceFont: StateFlow<Int> = settingsRepository.mySpaceFontFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val profileAvatarPath: StateFlow<String?> = settingsRepository.profileAvatarPathFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val themeMode: StateFlow<Int> = settingsRepository.themeModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val amoledEnabled: StateFlow<Boolean> = settingsRepository.amoledEnabledFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val desertEnabled: StateFlow<Boolean> = settingsRepository.desertEnabledFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val recordMode: StateFlow<Int> = settingsRepository.recordModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val aiProvider: StateFlow<Int> = settingsRepository.aiProviderFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val aiProcessingMode: StateFlow<Int> = settingsRepository.aiProcessingModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val localLlmTier: StateFlow<Int> = settingsRepository.localLlmTierFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 1
    )

    val localWhisperEnabled: StateFlow<Boolean> = settingsRepository.localWhisperEnabledFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val localFallbackEnabled: StateFlow<Boolean> = settingsRepository.localFallbackEnabledFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val localWhisperSize: StateFlow<Int> = settingsRepository.localWhisperSizeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 1
    )

    private val _localDownloads = MutableStateFlow<Map<String, LocalDownloadState>>(emptyMap())
    val localDownloads: StateFlow<Map<String, LocalDownloadState>> = _localDownloads.asStateFlow()

    /** RAM total del dispositivo (0 si no se puede leer; iOS no soporta local aún). */
    val localDeviceRamGb: Float get() = LocalAiEngine.deviceRamGb
    val localEngineSupported: Boolean get() = LocalAiEngine.supported

    init {
        refreshLocalModels()
    }

    fun refreshLocalModels() {
        val current = _localDownloads.value
        val updated = mutableMapOf<String, LocalDownloadState>()
        allLocalModelFiles().forEach { file ->
            val existing = current[file.fileName]
            updated[file.fileName] = if (existing?.downloading == true) existing
                else LocalDownloadState(downloaded = LocalAiEngine.isModelDownloaded(file.fileName))
        }
        _localDownloads.value = updated
    }

    fun downloadLocalModel(fileName: String, url: String) {
        val current = _localDownloads.value[fileName]
        if (current?.downloading == true) return
        if (!LocalAiEngine.supported) {
            _localDownloads.value = _localDownloads.value + (fileName to LocalDownloadState(failed = true))
            return
        }
        viewModelScope.launch {
            _localDownloads.value = _localDownloads.value + (fileName to LocalDownloadState(downloading = true))
            val ok = runCatching {
                LocalAiEngine.downloadModel(url, fileName) { progress ->
                    val st = _localDownloads.value[fileName] ?: LocalDownloadState(downloading = true)
                    _localDownloads.value = _localDownloads.value + (fileName to st.copy(progress = progress))
                }
            }.getOrDefault(false)
            _localDownloads.value = _localDownloads.value + (
                fileName to if (ok) LocalDownloadState(downloaded = true)
                else LocalDownloadState(failed = true)
            )
            if (ok) {
                // Al terminar la descarga se selecciona automáticamente ese modelo
                // (evita que quede elegido otro que ni siquiera está descargado).
                com.obinot.app.data.local.LocalWhisperSize.entries
                    .firstOrNull { it.fileName == fileName }
                    ?.let { saveLocalWhisperSize(it.index) }
                com.obinot.app.data.local.LocalLlmTier.entries
                    .firstOrNull { it.fileName == fileName }
                    ?.let { saveLocalLlmTier(it.index) }
                // Los modelos Whisper de la versión anterior ya no se usan:
                // se liberan al descargar el nuevo nivel cuantizado.
                listOf(
                    "ggml-whisper-tiny.bin",
                    "ggml-whisper-base.bin",
                    "ggml-whisper-small.bin",
                    "ggml-whisper-small-q5_1.bin",
                    "LFM2-350M-Q4_0.gguf",
                    "LFM2-700M-Q4_0.gguf",
                    "LFM2-1.2B-Q4_K_M.gguf",
                    "LFM2.5-230M-Q4_0.gguf",
                    "LFM2.5-350M-Q4_0.gguf",
                    "LFM2.5-1.2B-Instruct-Q4_K_M.gguf",
                    "LFM2.5-1.2B-Instruct-QAD-Q4_0.gguf",
                    "LFM2.5-2.6B-Q5_K_M.gguf"
                ).forEach { legacy ->
                    if (legacy != fileName &&
                        com.obinot.app.data.local.LocalAiEngine.isModelDownloaded(legacy)) {
                        com.obinot.app.data.local.LocalAiEngine.deleteModel(legacy)
                    }
                }
            }
        }
    }

    fun deleteLocalModel(fileName: String) {
        viewModelScope.launch {
            LocalAiEngine.deleteModel(fileName)
            refreshLocalModels()
        }
    }

    fun saveAiProcessingMode(mode: Int) {
        val m = mode.coerceIn(0, 1)
        LocalAiState.localTextOnly = m == 1
        if (m == 1) LocalAiState.whisperLocalEnabled = true
        viewModelScope.launch {
            val whisperPref = settingsRepository.localWhisperEnabledFlow.first()
            settingsRepository.saveAiProcessingMode(m)
            LocalAiState.whisperLocalEnabled = (m == 1) || whisperPref
        }
    }

    fun saveLocalLlmTier(tier: Int) {
        LocalAiState.llmTier = tier.coerceIn(0, 2)
        viewModelScope.launch { settingsRepository.saveLocalLlmTier(tier) }
    }

    fun saveLocalWhisperEnabled(enabled: Boolean) {
        LocalAiState.whisperLocalEnabled = enabled
        viewModelScope.launch { settingsRepository.saveLocalWhisperEnabled(enabled) }
    }

    fun saveLocalWhisperSize(size: Int) {
        LocalAiState.whisperSize = size.coerceIn(0, 2)
        viewModelScope.launch { settingsRepository.saveLocalWhisperSize(size) }
    }

    fun saveLocalFallbackEnabled(enabled: Boolean) {
        LocalAiState.fallbackToLocal = enabled
        viewModelScope.launch { settingsRepository.saveLocalFallbackEnabled(enabled) }
    }

    val aiLanguage: StateFlow<String> = settingsRepository.aiLanguageFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "English"
    )

    val aiTask: StateFlow<Int> = settingsRepository.aiTaskFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val aiFormat: StateFlow<Int> = settingsRepository.aiFormatFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val backgroundRecordingEnabled: StateFlow<Boolean> = settingsRepository.backgroundRecordingFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val liveTranscriptEnabled: StateFlow<Boolean> = settingsRepository.liveTranscriptFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val autoCompressionMode: StateFlow<Int> = settingsRepository.autoCompressionModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 1
    )

    val colorStyle: StateFlow<Int> = settingsRepository.colorStyleFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsRepository.COLOR_STYLE_DUO_MODE
    )

    /** Estilo realmente guardado por el usuario (null = nunca eligió; default histórico). */
    val storedColorStyle: StateFlow<Int?> = settingsRepository.storedColorStyleFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )

    val duoModeMigrationPrompted: StateFlow<Boolean> = settingsRepository.duoModeMigrationPromptedFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false
    )

    val nativePickerEnabled: StateFlow<Boolean> = settingsRepository.nativePickerFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val appLanguage: StateFlow<String> = settingsRepository.appLanguageFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "device"
    )

    val autoProcessEnabled: StateFlow<Boolean> = settingsRepository.autoProcessFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val noteImagesEnabled: StateFlow<Boolean> = settingsRepository.noteImagesEnabledFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    private val _updateState = MutableStateFlow(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private val _downloadProgress = MutableStateFlow(0)
    val downloadProgress: StateFlow<Int> = _downloadProgress.asStateFlow()

    private val _latestVersionStr = MutableStateFlow("")
    val latestVersionStr: StateFlow<String> = _latestVersionStr.asStateFlow()

    private var apkDownloadUrl: String? = null
    private var downloadedApkUri: PlatformUri? = null

    fun saveUserName(name: String) {
        viewModelScope.launch { settingsRepository.saveUserName(name) }
    }

    /** Guarda la foto elegida con el Photo Picker: recortada a 512×512 o conservando GIF animado. */
    fun saveProfileAvatar(
        context: PlatformContext,
        uri: PlatformUri,
        crop: AvatarCrop? = null,
        keepAnimatedGif: Boolean = false
    ) {
        viewModelScope.launch(ioDispatcher) {
            try {
                val path = saveAvatarFromUriCropped(context, uri, crop, keepAnimatedGif)
                if (path != null) {
                    settingsRepository.saveProfileAvatarPath(path)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun clearProfileAvatar(context: PlatformContext) {
        viewModelScope.launch(ioDispatcher) {
            deleteAvatarFile(context)
            settingsRepository.saveProfileAvatarPath(null)
        }
    }

    /** Onboarding completo (usuario nuevo): nombre + migración a Duo ya resuelta. */
    fun completeOnboardingUserName(name: String) {
        viewModelScope.launch { settingsRepository.saveUserNameAndMarkDuoMigrationPrompted(name) }
    }

    /** Elección única del modal de bienvenida a Duo Mode para usuarios existentes. */
    fun completeDuoModeMigration(switchToDuo: Boolean) {
        viewModelScope.launch { settingsRepository.completeDuoModeMigration(switchToDuo) }
    }

    fun saveApiKey(key: String) {
        viewModelScope.launch { settingsRepository.saveGeminiApiKey(key) }
    }

    fun saveGroqApiKey(key: String) {
        viewModelScope.launch { settingsRepository.saveGroqApiKey(key) }
    }

    fun saveGeminiApiKeys(keys: List<String>) {
        viewModelScope.launch { settingsRepository.saveGeminiApiKeys(keys) }
    }

    fun saveGroqApiKeys(keys: List<String>) {
        viewModelScope.launch { settingsRepository.saveGroqApiKeys(keys) }
    }

    fun saveKeyRotationEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveKeyRotationEnabled(enabled) }
    }

    fun saveAlphaUnlocked(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveAlphaUnlocked(enabled) }
    }

    fun saveBlurEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveBlurEnabled(enabled) }
    }

    fun saveReduceMotion(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveReduceMotion(enabled) }
    }

    /** Cantidad de notas que todavía tienen audio adjunto. */
    suspend fun audioNoteCount(): Int =
        noteRepository.getAllNotesSync().count { !it.audioPath.isNullOrBlank() }

    /** Borra todos los archivos de audio y deja transcripción, resumen y etiquetas. */
    suspend fun deleteAllAudioKeepingText(): Int {
        var count = 0
        noteRepository.getAllNotesSync().forEach { note ->
            val path = note.audioPath ?: return@forEach
            com.obinot.app.platform.deleteLocalFile(path)
            noteRepository.update(note.copy(audioPath = null))
            count++
        }
        return count
    }

    fun saveThemeMode(mode: Int) {
        viewModelScope.launch { settingsRepository.saveThemeMode(mode) }
    }

    fun saveAmoledEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveAmoledEnabled(enabled) }
    }

    fun saveDesertEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveDesertEnabled(enabled) }
    }

    fun saveRecordMode(mode: Int) {
        viewModelScope.launch { settingsRepository.saveRecordMode(mode) }
    }

    fun saveAiProvider(provider: Int) {
        viewModelScope.launch { settingsRepository.saveAiProvider(provider) }
    }

    fun saveBackgroundRecording(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveBackgroundRecording(enabled) }
    }

    fun saveLiveTranscript(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveLiveTranscript(enabled) }
    }

    fun saveAiLanguage(language: String) {
        viewModelScope.launch { settingsRepository.saveAiLanguage(language) }
    }

    fun saveAiTask(task: Int) {
        viewModelScope.launch { settingsRepository.saveAiTask(task) }
    }

    fun saveAiFormat(format: Int) {
        viewModelScope.launch { settingsRepository.saveAiFormat(format) }
    }

    fun saveAutoCompressionMode(mode: Int) {
        viewModelScope.launch { settingsRepository.saveAutoCompressionMode(mode) }
    }

    fun saveNativePicker(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveNativePicker(enabled) }
    }

    fun saveColorStyle(style: Int) {
        viewModelScope.launch { settingsRepository.saveColorStyle(style) }
    }

    fun saveAppLanguage(lang: String) {
        viewModelScope.launch { settingsRepository.saveAppLanguage(lang) }
    }

    fun saveReadingFont(mode: Int) {
        viewModelScope.launch { settingsRepository.saveReadingFont(mode) }
    }

    fun saveMySpaceFont(index: Int) {
        viewModelScope.launch { settingsRepository.saveMySpaceFont(index) }
    }

    fun saveAutoProcess(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveAutoProcess(enabled) }
    }

    fun saveNoteImagesEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.saveNoteImagesEnabled(enabled) }
    }

    fun applyAiPreferencesToAllNotes(onResult: (String) -> Unit) {
        viewModelScope.launch(ioDispatcher) {
            try {
                noteRepository.resetAllSummaries()
                launch(Dispatchers.Main) { onResult("Preferences applied! Old AI results have been reset.") }
            } catch (e: Exception) {
                launch(Dispatchers.Main) { onResult("Failed to apply preferences: ${e.message}") }
            }
        }
    }

    fun exportBackup(context: PlatformContext, uri: PlatformUri, onResult: (String) -> Unit) {
        viewModelScope.launch(ioDispatcher) {
            val strings = appStrings(context)
            try {
                val notes = noteRepository.getAllNotesSync()
                val labels = labelRepository.getAllLabelsSync()

                val userName = settingsRepository.userNameFlow.first()
                val themeMode = settingsRepository.themeModeFlow.first()
                val amoledEnabled = settingsRepository.amoledEnabledFlow.first()
                val desertEnabled = settingsRepository.desertEnabledFlow.first()
                val recordMode = settingsRepository.recordModeFlow.first()
                val aiProvider = settingsRepository.aiProviderFlow.first()
                val aiLanguage = settingsRepository.aiLanguageFlow.first()
                val aiTask = settingsRepository.aiTaskFlow.first()
                val aiFormat = settingsRepository.aiFormatFlow.first()
                val autoCompressionMode = settingsRepository.autoCompressionModeFlow.first()
                val liveTranscript = settingsRepository.liveTranscriptFlow.first()
                val backgroundRecording = settingsRepository.backgroundRecordingFlow.first()
                val nativePicker = settingsRepository.nativePickerFlow.first()
                val colorStyle = settingsRepository.colorStyleFlow.first()

                val labelsJson = buildJsonObject {
                    put("version", BACKUP_FORMAT_VERSION)
                    putJsonArray("labels") {
                        labels.forEach { label ->
                            addJsonObject {
                                put("name", label.name)
                                put("colorHex", label.colorHex)
                            }
                        }
                    }
                }.toString()

                // Profile avatar image is stored locally only and intentionally
                // excluded from backups so .binotbak stays small.
                val settingsJson = buildJsonObject {
                    put("userName", userName)
                    put("themeMode", themeMode)
                    put("amoledEnabled", amoledEnabled)
                    put("desertEnabled", desertEnabled)
                    put("recordMode", recordMode)
                    put("aiProvider", aiProvider)
                    put("aiLanguage", aiLanguage)
                    put("aiTask", aiTask)
                    put("aiFormat", aiFormat)
                    put("autoCompressionMode", autoCompressionMode)
                    put("liveTranscriptEnabled", liveTranscript)
                    put("backgroundRecordingEnabled", backgroundRecording)
                    put("nativePickerEnabled", nativePicker)
                    put("colorStyle", colorStyle)
                }.toString()

                writeBackupZip(context, uri, notes, labelsJson, settingsJson, BACKUP_FORMAT_VERSION)
                launch(Dispatchers.Main) { onResult(strings.get("backup_successful")) }
            } catch (e: Exception) {
                launch(Dispatchers.Main) { onResult(strings.get("backup_failed", e.message ?: "")) }
            }
        }
    }

    fun exportBackupLegacy(context: PlatformContext, uri: PlatformUri, onResult: (String) -> Unit) {
        viewModelScope.launch(ioDispatcher) {
            val strings = appStrings(context)
            try {
                val notes = noteRepository.getAllNotesSync()
                writeLegacyBackupZip(context, uri, notes)
                launch(Dispatchers.Main) { onResult(strings.get("backup_legacy_successful")) }
            } catch (e: Exception) {
                launch(Dispatchers.Main) { onResult(strings.get("backup_legacy_failed", e.message ?: "")) }
            }
        }
    }

    fun importBackup(context: PlatformContext, uri: PlatformUri, onResult: (ImportResult) -> Unit) {
        viewModelScope.launch(ioDispatcher) {
            val strings = appStrings(context)
            try {
                val archive = readBackupArchive(context, uri)
                val notes = archive.notes
                if (notes == null) {
                    launch(Dispatchers.Main) { onResult(ImportResult(strings.get("restore_invalid"))) }
                    return@launch
                }

                val importedSettingsJson = archive.settingsJson
                if (importedSettingsJson != null) {
                    try {
                        applyImportedSettings(importedSettingsJson)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                val importedLabelsJson = archive.labelsJson
                if (importedLabelsJson != null) {
                    try {
                        applyImportedLabels(importedLabelsJson)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                val remappedNotes = notes.map { note ->
                    val audioFileName = note.audioPath
                    val finalAudioPath: String? = if (audioFileName != null) {
                        archive.audioPaths[audioFileName] ?: note.audioPath
                    } else {
                        null
                    }
                    note.copy(audioPath = finalAudioPath)
                }
                noteRepository.deleteAllNotes()
                noteRepository.insertNotes(remappedNotes)

                val isV2 = importedLabelsJson != null || importedSettingsJson != null
                val msg = if (isV2) {
                    strings.get("restore_successful")
                } else {
                    strings.get("restore_successful_legacy")
                }

                // Detectar qué permisos activó el backup. Se chequea acá
                // (después de aplicar los settings) porque las flows de
                // DataStore ya tienen los valores nuevos, así que podemos
                // leer el estado real post-restore sin parsear el JSON.
                val requiredPermissions = computeRequiredPermissionsAfterRestore()

                launch(Dispatchers.Main) {
                    onResult(ImportResult(msg, requiredPermissions))
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    onResult(ImportResult(strings.get("restore_failed", e.message ?: "")))
                }
            }
        }
    }

    /**
     * Devuelve los permisos del sistema que el backup acaba de activar y
     * que el user todavía no tiene concedidos.
     *
     * Puntos de extensión documentados:
     *   - POST_NOTIFICATIONS: activado por `backgroundRecordingEnabled = true`
     *     en API 33+. Sin esto el foreground service igual corre, pero el
     *     user no ve la notificación persistente y piensa que la grabación
     *     se detuvo.
     *
     * Cuando se agregue otra feature que necesite permiso, se suma acá.
     * El composable no necesita saber de esta lógica: solo itera la lista
     * que le devolvemos.
     */
    private suspend fun computeRequiredPermissionsAfterRestore(): List<String> {
        // Background recording usa un foreground service con notificación
        // persistente. En Android 13+ sin POST_NOTIFICATIONS el service
        // igual corre, pero la notificación no se muestra.
        val bgRecording = settingsRepository.backgroundRecordingFlow.first()
        return requiredPermissionsAfterRestore(bgRecording)
    }

    private suspend fun applyImportedSettings(settingsJson: String) {
        val obj = Json.parseToJsonElement(settingsJson) as? JsonObject ?: return
        fun str(name: String, def: String): String = (obj[name] as? JsonPrimitive)?.contentOrNull ?: def
        fun int(name: String, def: Int): Int = (obj[name] as? JsonPrimitive)?.intOrNull ?: def
        fun bool(name: String, def: Boolean): Boolean = (obj[name] as? JsonPrimitive)?.booleanOrNull ?: def
        if (obj.containsKey("userName")) settingsRepository.saveUserName(str("userName", ""))
        if (obj.containsKey("themeMode")) settingsRepository.saveThemeMode(int("themeMode", 0))
        if (obj.containsKey("amoledEnabled")) settingsRepository.saveAmoledEnabled(bool("amoledEnabled", false))
        if (obj.containsKey("desertEnabled")) settingsRepository.saveDesertEnabled(bool("desertEnabled", false))
        if (obj.containsKey("recordMode")) settingsRepository.saveRecordMode(int("recordMode", 0))
        if (obj.containsKey("aiProvider")) settingsRepository.saveAiProvider(int("aiProvider", 0))
        if (obj.containsKey("aiLanguage")) settingsRepository.saveAiLanguage(str("aiLanguage", "English"))
        if (obj.containsKey("aiTask")) settingsRepository.saveAiTask(int("aiTask", 0))
        if (obj.containsKey("aiFormat")) settingsRepository.saveAiFormat(int("aiFormat", 0))
        if (obj.containsKey("autoCompressionMode")) settingsRepository.saveAutoCompressionMode(int("autoCompressionMode", 1))
        // El texto en vivo es alpha y se activa solo a mano; no se restaura
        // desde respaldos (para no reactivarlo sin querer al reinstalar).
        settingsRepository.saveLiveTranscript(false)
        if (obj.containsKey("backgroundRecordingEnabled")) settingsRepository.saveBackgroundRecording(bool("backgroundRecordingEnabled", false))
        if (obj.containsKey("nativePickerEnabled")) settingsRepository.saveNativePicker(bool("nativePickerEnabled", false))
        if (obj.containsKey("colorStyle")) settingsRepository.saveColorStyle(int("colorStyle", 0))
    }

    private suspend fun applyImportedLabels(labelsJson: String) {
        val obj = Json.parseToJsonElement(labelsJson) as? JsonObject ?: return
        val labelsArray = obj["labels"] as? JsonArray ?: return
        for (item in labelsArray) {
            val labelObj = item as? JsonObject ?: continue
            val name = ((labelObj["name"] as? JsonPrimitive)?.contentOrNull ?: "").trim()
            if (name.isBlank()) continue
            val hex = (labelObj["colorHex"] as? JsonPrimitive)?.contentOrNull ?: LabelEntity.DEFAULT_COLOR
            val existing = labelRepository.getLabel(name)
            if (existing == null) {
                labelRepository.createLabel(name, hex)
            } else {
                labelRepository.updateColor(name, hex)
            }
        }
    }

    fun checkForUpdate(context: PlatformContext, currentVersion: String) {
        val strings = appStrings(context)
        _updateState.value = UpdateState.Checking
        viewModelScope.launch(ioDispatcher) {
            try {
                val release = ProviderHttp.githubLatestRelease()
                _latestVersionStr.value = release.tag_name
                if (isVersionGreater(release.tag_name, currentVersion)) {
                    apkDownloadUrl = release.androidApkUrl()
                    if (apkDownloadUrl != null) {
                        _updateState.value = UpdateState.Available
                    } else {
                        _latestVersionStr.value = strings.get("update_no_apk")
                        _updateState.value = UpdateState.Error
                    }
                } else {
                    delay(500)
                    _updateState.value = UpdateState.Idle
                }
            } catch (e: ResponseException) {
                val code = e.response.status.value
                e.printStackTrace()
                if (code == 403) _latestVersionStr.value = strings.get("update_server_limit")
                else if (code == 404) _latestVersionStr.value = strings.get("update_no_release")
                else _latestVersionStr.value = strings.get("update_http_error", code)
                _updateState.value = UpdateState.Error
            } catch (e: Exception) {
                e.printStackTrace()
                _latestVersionStr.value = strings.get("update_network_error")
                _updateState.value = UpdateState.Error
            }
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

    fun startDownload(context: PlatformContext) {
        val url = apkDownloadUrl ?: return
        _updateState.value = UpdateState.Downloading
        _downloadProgress.value = 0
        val version = _latestVersionStr.value
        viewModelScope.launch(ioDispatcher) {
            val strings = appStrings(context)
            downloadApk(
                context = context,
                url = url,
                version = version,
                onProgress = { percent -> _downloadProgress.value = percent },
                onCompleted = { uri ->
                    _downloadProgress.value = 100
                    downloadedApkUri = uri
                    _updateState.value = UpdateState.Downloaded
                    promptInstall(context, uri)
                },
                onFailed = {
                    _latestVersionStr.value = strings.get("update_download_failed")
                    _updateState.value = UpdateState.Error
                }
            )
        }
    }

    fun promptInstall(context: PlatformContext, uri: PlatformUri? = downloadedApkUri) {
        if (uri == null) return
        val ok = promptInstallApk(context, uri)
        if (!ok) {
            _latestVersionStr.value = appStrings(context).get("update_install_failed")
            _updateState.value = UpdateState.Error
        }
    }

    companion object {
        private const val BACKUP_FORMAT_VERSION = 2

        fun provideFactory(
            settingsRepository: SettingsRepository,
            noteRepository: NoteRepository,
            labelRepository: LabelRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SettingsViewModel(settingsRepository, noteRepository, labelRepository)
            }
        }
    }
}