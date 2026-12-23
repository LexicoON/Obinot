package com.obinot.app.data.local

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Catálogo de modelos locales (Liquid AI LFM2 GGUF y Whisper GGML) y contrato
 * multiplataforma del motor de inferencia on-device.
 *
 * Android usa los AARs ligeros `llama-android` (llama.cpp) y `whisper-android`
 * (whisper.cpp) desde Maven Central, sin NDK. iOS de momento devuelve
 * "no soportado" (se puede conectar después con llama.xcframework).
 */
enum class LocalLlmTier(
    val index: Int,
    val key: String,
    val displayName: String,
    val fileName: String,
    val url: String,
    val sizeMb: Int,
    val minRamGb: Int,
    /** true = modelo de razonamiento: la plantilla abre <think> y gasta ~1.000+ tokens pensando. */
    val reasoning: Boolean
) {
    /** Gama baja/media-baja (4–6 GB): el modelo coherente más liviano (QAD Q4_0). */
    LIGHT(
        index = 0,
        key = "light",
        displayName = "LFM2.5 1.2B QAD",
        fileName = "LFM2.5-1.2B-Instruct-QAD-Q4_0.gguf",
        url = "https://huggingface.co/LiquidAI/LFM2.5-1.2B-Instruct-GGUF/resolve/main/LFM2.5-1.2B-Instruct-QAD-Q4_0.gguf",
        sizeMb = 696,
        minRamGb = 4,
        reasoning = false
    ),
    /** Gama media (6–8 GB): Qwen3.5 2B Q4_K_M (~1,3 GB), no-thinking por defecto. */
    BALANCED(
        index = 1,
        key = "balanced",
        displayName = "Qwen3.5 2B",
        fileName = "Qwen3.5-2B-Q4_K_M.gguf",
        url = "https://huggingface.co/unsloth/Qwen3.5-2B-GGUF/resolve/main/Qwen3.5-2B-Q4_K_M.gguf",
        sizeMb = 1281,
        minRamGb = 6,
        reasoning = false
    ),
    /** Gama alta (8 GB+): LFM2.5 2.6B QAD; razona antes de responder. */
    CAPABLE(
        index = 2,
        key = "capable",
        displayName = "LFM2.5 2.6B QAD",
        fileName = "LFM2.5-2.6B-QAD-Q4_0.gguf",
        url = "https://huggingface.co/LiquidAI/LFM2.5-2.6B-GGUF/resolve/main/LFM2.5-2.6B-QAD-Q4_0.gguf",
        sizeMb = 1594,
        minRamGb = 8,
        reasoning = true
    );

    companion object {
        fun fromIndex(i: Int): LocalLlmTier = entries.getOrElse(i) { LIGHT }
    }
}

enum class LocalWhisperSize(
    val index: Int,
    val key: String,
    val displayName: String,
    val fileName: String,
    val url: String,
    val sizeMb: Int
) {
    /** Gama baja (Galaxy A0x/A1x/A2x y similares): el más rápido y fresco. */
    LOW(
        index = 0,
        key = "tiny_q5",
        displayName = "Whisper Tiny Q5",
        fileName = "ggml-whisper-tiny-q5_1.bin",
        url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny-q5_1.bin",
        sizeMb = 32
    ),
    /** Gama media (Galaxy A3x/A5x y similares): más preciso, aún ligero. */
    MID(
        index = 1,
        key = "base_q5",
        displayName = "Whisper Base Q5",
        fileName = "ggml-whisper-base-q5_1.bin",
        url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-base-q5_1.bin",
        sizeMb = 60
    ),
    /** Gama alta (Galaxy S/Z y flagships): máxima precisión. */
    HIGH(
        index = 2,
        key = "large_turbo_q5",
        displayName = "Whisper Large Turbo Q5",
        fileName = "ggml-whisper-large-v3-turbo-q5_0.bin",
        url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-large-v3-turbo-q5_0.bin",
        sizeMb = 574
    );

    companion object {
        fun fromIndex(i: Int): LocalWhisperSize = entries.getOrElse(i) { LOW }
    }
}

/** Todos los archivos que el usuario puede descargar (para la UI de Ajustes). */
data class LocalModelFile(val fileName: String, val displayName: String, val url: String, val sizeMb: Int)

val LocalLlmTier.modelFile: LocalModelFile get() = LocalModelFile(fileName, displayName, url, sizeMb)
val LocalWhisperSize.modelFile: LocalModelFile get() = LocalModelFile(fileName, displayName, url, sizeMb)

fun allLocalModelFiles(): List<LocalModelFile> =
    LocalLlmTier.entries.map { it.modelFile } + LocalWhisperSize.entries.map { it.modelFile }

/**
 * Estado de enrutamiento de IA en runtime. Lo mantiene sincronizado la app con
 * DataStore (MainActivity + SettingsViewModel) para que el ProviderRouter pueda
 * decidir sin acceso a SettingsRepository.
 */
object LocalAiState {
    /** true = procesamiento de texto/capacidades de IA solo en local (sin API). */
    var localTextOnly: Boolean = false

    /** Whisper local activado (en modo local se activa automáticamente). */
    var whisperLocalEnabled: Boolean = false

    /** En modo API, si la nube falla, intentar con el modelo local (beta). */
    var fallbackToLocal: Boolean = false

    var llmTier: Int = LocalLlmTier.LIGHT.index
    var whisperSize: Int = LocalWhisperSize.LOW.index

    /** Código ISO del idioma para Whisper ("es", "en"…), o null para autodetectar. */
    var whisperLanguage: String? = null

    /** Progreso 0..1 de la transcripción local (null si no hay una en curso). */
    val whisperProgress = MutableStateFlow<Float?>(null)

    val selectedLlm: LocalLlmTier get() = LocalLlmTier.fromIndex(llmTier)
    val selectedWhisper: LocalWhisperSize get() = LocalWhisperSize.fromIndex(whisperSize)

    /** Fallback activo y modelo local listo: permite operar sin claves de API. */
    val fallbackReady: Boolean
        get() = fallbackToLocal && LocalAiEngine.isModelDownloaded(selectedLlm.fileName)

    /** Nombre de idioma IA → código ISO de Whisper (solo idiomas que habla Whisper). */
    fun isoFromLanguageName(name: String?): String? = when (name?.trim()?.lowercase()) {
        "english" -> "en"; "spanish" -> "es"; "german" -> "de"; "french" -> "fr"
        "portuguese" -> "pt"; "italian" -> "it"; "dutch" -> "nl"; "swedish" -> "sv"
        "polish" -> "pl"; "russian" -> "ru"; "turkish" -> "tr"; "arabic" -> "ar"
        "hindi" -> "hi"; "japanese" -> "ja"; "korean" -> "ko"; "chinese (simplified)" -> "zh"
        "chinese (traditional)" -> "zh"; "vietnamese" -> "vi"; "thai" -> "th"
        "indonesian" -> "id"; "malay" -> "ms"; "urdu" -> "ur"; "bengali" -> "bn"
        else -> null
    }
}

/** Motor de inferencia local. Implementado en androidMain; en iOS es no-op. */
expect object LocalAiEngine {
    val supported: Boolean
    val deviceRamGb: Float

    /** SoC legible (p. ej. "Exynos 1280"), número de núcleos y núcleos de alto rendimiento. */
    val deviceSocName: String
    val deviceCpuCores: Int
    val devicePerfCores: Int
    val deviceIsLowRam: Boolean
    val deviceHasNpu: Boolean

    /** Libera memorias pesadas (modelos/caches) cuando el sistema lo pide. */
    fun trimMemory(releaseModels: Boolean)

    /** Recomendación combinando RAM + potencia de CPU/SoC (no solo RAM). */
    fun recommendedLlmTierIndex(): Int
    fun recommendedWhisperSizeIndex(): Int

    fun isModelDownloaded(fileName: String): Boolean
    suspend fun downloadModel(url: String, fileName: String, onProgress: (Float) -> Unit): Boolean
    fun deleteModel(fileName: String)

    /**
     * Genera texto con el GGUF indicado. `systemPrompt` y `userPrompt` viajan
     * con la plantilla de chat del propio modelo.
     */
    suspend fun generateLlm(
        fileName: String,
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int,
        temperature: Float? = null
    ): String?

    /** Transcribe un archivo de audio local con Whisper GGML. Devuelve null si no hay audio/vacío. */
    suspend fun transcribeAudio(
        fileName: String,
        audioPath: String,
        language: String?
    ): String?
}

/** Estado UI de descarga de un archivo de modelo local. */
data class LocalDownloadState(
    val downloaded: Boolean = false,
    val downloading: Boolean = false,
    val progress: Float = 0f,
    val failed: Boolean = false
)
