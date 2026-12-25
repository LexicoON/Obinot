package com.obinot.app.data.local

/** iOS: el motor local (llama.cpp/whisper.cpp) aún no está integrado; la UI lo indica. */
actual object LocalAiEngine {
    actual val supported: Boolean = false
    actual val deviceRamGb: Float = 0f
    actual val deviceSocName: String = "iOS"
    actual val deviceCpuCores: Int = 0
    actual val devicePerfCores: Int = 0
    actual val deviceIsLowRam: Boolean = false
    actual val deviceHasNpu: Boolean = false
    actual fun trimMemory(releaseModels: Boolean) {}
    actual fun recommendedLlmTierIndex(): Int = LocalLlmTier.BALANCED.index
    actual fun recommendedWhisperSizeIndex(): Int = LocalWhisperSize.LOW.index

    actual fun isModelDownloaded(fileName: String): Boolean = false

    actual suspend fun downloadModel(
        url: String,
        fileName: String,
        onProgress: (Float) -> Unit
    ): Boolean = false

    actual fun deleteModel(fileName: String) {}

    actual suspend fun generateLlm(
        fileName: String,
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int,
        temperature: Float?
    ): String? = throw UnsupportedOperationException("Local AI is not available on iOS yet")

    actual suspend fun transcribeAudio(
        fileName: String,
        audioPath: String,
        language: String?
    ): String? = throw UnsupportedOperationException("Local Whisper is not available on iOS yet")
}
