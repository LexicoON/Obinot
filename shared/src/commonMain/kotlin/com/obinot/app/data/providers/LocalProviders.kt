package com.obinot.app.data.providers

import com.obinot.app.data.local.LocalAiEngine
import com.obinot.app.data.local.LocalAiState
import com.obinot.app.data.local.LocalOutput
import com.obinot.core.data.providers.ProviderCapability
import com.obinot.core.data.providers.ProviderModel
import okio.Path

/**
 * Provider de texto 100% local con Liquid AI LFM2 (llama.cpp vía `llama-android`).
 * El modelo activo depende del nivel elegido en Ajustes (350M / 700M / 1.2B).
 */
class LocalLlmProvider : AiProvider() {

    override val id: String = PROVIDER_ID
    override val displayName: String = "Liquid AI (local)"
    override val requiresApiKey: Boolean = false
    override val supportsKeyRotation: Boolean = false

    override val models: List<ProviderModel>
        get() {
            val tier = LocalAiState.selectedLlm
            return listOf(
                ProviderModel(
                    id = "local-${tier.key}",
                    displayName = tier.displayName,
                    capabilities = setOf(
                        ProviderCapability.FAST,
                        ProviderCapability.QUALITY,
                        ProviderCapability.LONG_CONTEXT,
                        ProviderCapability.CHAT,
                        ProviderCapability.TITLE
                    )
                )
            )
        }

    override suspend fun generateText(
        apiKey: String,
        model: ProviderModel,
        systemPrompt: String,
        userPrompt: String,
        maxOutputTokens: Int?,
        temperature: Float?
    ): String? {
        val tier = LocalAiState.selectedLlm
        val guardedSystem = AiPrompts.forProvider(id, systemPrompt)
        val out = LocalAiEngine.generateLlm(
            fileName = tier.fileName,
            systemPrompt = guardedSystem,
            userPrompt = userPrompt,
            maxTokens = maxOutputTokens ?: 1024,
            temperature = temperature
        )
        val cleaned = out?.let { LocalOutput.clean(it) }.orEmpty()
        if (LocalOutput.isUsable(cleaned, userPrompt)) return cleaned
        // Los modelos 1.2B/2.6B a veces devuelven solo una confirmación
        // ("Se analizó y corrigió el texto..."), repiten la pregunta o, en el
        // 2.6B, se les acaba el presupuesto dentro de <think> (sin cierre).
        // Un segundo intento con una orden explícita al final suele alcanzar;
        // si falla de nuevo, devolvemos null para caer a la API si está.
        val retryGuard = when {
            out != null && LocalOutput.hasUnclosedThinking(out) ->
                "\n\nCerrá el razonamiento con </think> de inmediato y escribí solo la respuesta final.\n"
            LocalOutput.isEcho(cleaned, userPrompt) ->
                "\n\nNo repitas la pregunta del usuario. Empezá directamente por la respuesta.\n"
            else ->
                "\n\nNo confirmes ni describas lo que hiciste. Devolvé directamente el contenido final solicitado, " +
                    "empezando por la primera palabra del resultado.\n"
        }
        val retry = LocalAiEngine.generateLlm(
            fileName = tier.fileName,
            systemPrompt = guardedSystem + retryGuard,
            userPrompt = userPrompt,
            maxTokens = maxOutputTokens ?: 1024,
            temperature = temperature
        )
        val retryCleaned = retry?.let { LocalOutput.clean(it) }.orEmpty()
        return retryCleaned.takeIf { LocalOutput.isUsable(it, userPrompt) }
    }

    override suspend fun transcribe(
        apiKey: String,
        model: ProviderModel,
        audioFile: Path
    ): String? = null

    companion object {
        const val PROVIDER_ID = "local"
    }
}

/**
 * Provider de transcripción 100% local con Whisper (whisper.cpp vía
 * `whisper-android`). Se activa con su propio interruptor, independiente de si
 * el texto usa API o no.
 */
class LocalWhisperProvider : AiProvider() {

    override val id: String = PROVIDER_ID
    override val displayName: String = "Whisper local"
    override val requiresApiKey: Boolean = false
    override val supportsKeyRotation: Boolean = false

    override val models: List<ProviderModel>
        get() {
            val size = LocalAiState.selectedWhisper
            return listOf(
                ProviderModel(
                    id = "local-whisper-${size.key}",
                    displayName = size.displayName,
                    capabilities = setOf(ProviderCapability.TRANSCRIPTION)
                )
            )
        }

    override suspend fun generateText(
        apiKey: String,
        model: ProviderModel,
        systemPrompt: String,
        userPrompt: String,
        maxOutputTokens: Int?,
        temperature: Float?
    ): String? = null

    override suspend fun transcribe(
        apiKey: String,
        model: ProviderModel,
        audioFile: Path
    ): String? {
        val size = LocalAiState.selectedWhisper
        val out = LocalAiEngine.transcribeAudio(
            fileName = size.fileName,
            audioPath = audioFile.toString(),
            language = LocalAiState.whisperLanguage
        )
        return out?.trim()
    }

    companion object {
        const val PROVIDER_ID = "local_whisper"
    }
}
