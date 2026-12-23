package com.obinot.app.data.providers

import com.obinot.core.data.api.GroqChatRequest
import com.obinot.core.data.api.GroqFunctionDefinition
import com.obinot.core.data.api.GroqMessage
import com.obinot.core.data.api.GroqTool
import com.obinot.core.data.providers.ProviderCapability
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import com.obinot.core.data.providers.ProviderModel
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.io.IOException
import okio.Path

/**
 * Provider de Groq.
 *
 * Ventajas: velocidad excepcional (especialmente Whisper Large v3 Turbo
 * para transcripción). Free tier generoso.
 *
 * Desventajas: límite duro de 25 MB por archivo de audio (el caller tiene
 * que comprimir antes si excede). Sin soporte de LaTeX tan bueno como Gemini.
 *
 * Modelos:
 *   - openai/gpt-oss-120b: calidad alta, largo contexto.
 *   - openai/gpt-oss-20b: rápido y barato, títulos y chat.
 *   - whisper-large-v3-turbo: transcripción de audio.
 *
 * El orden importa. Ponemos el 120B primero para que las tareas de
 * procesamiento caigan ahí; el 20B queda para títulos y chat.
 */
class GroqProvider : AiProvider() {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    override val id: String = PROVIDER_ID
    override val displayName: String = "Groq AI"
    override val requiresApiKey: Boolean = true
    override val supportsKeyRotation: Boolean = true

    override val models: List<ProviderModel> = listOf(
        ProviderModel(
            id = "openai/gpt-oss-120b",
            displayName = "GPT-OSS 120B",
            capabilities = setOf(
                ProviderCapability.QUALITY,
                ProviderCapability.LONG_CONTEXT
            )
        ),
        ProviderModel(
            id = "openai/gpt-oss-20b",
            displayName = "GPT-OSS 20B",
            capabilities = setOf(
                ProviderCapability.FAST,
                ProviderCapability.TITLE,
                ProviderCapability.CHAT
            )
        ),
        ProviderModel(
            id = "whisper-large-v3-turbo",
            displayName = "Whisper Large v3 Turbo",
            capabilities = setOf(
                ProviderCapability.TRANSCRIPTION
            )
        ),
        // Fallback cuando Groq rechaza el turbo por su cuota de segundos de audio
        // por hora (p. ej. audios de 30+ min); whisper-large-v3 tiene otro cupo.
        ProviderModel(
            id = "whisper-large-v3",
            displayName = "Whisper Large v3",
            capabilities = setOf(
                ProviderCapability.TRANSCRIPTION
            )
        )
    )

    override suspend fun generateText(
        apiKey: String,
        model: ProviderModel,
        systemPrompt: String,
        userPrompt: String,
        maxOutputTokens: Int?,
        temperature: Float?
    ): String? {
        val request = GroqChatRequest(
            model = model.id,
            messages = listOf(
                GroqMessage(role = "system", content = AiPrompts.forProvider(id, systemPrompt)),
                GroqMessage(role = "user", content = userPrompt)
            )
        )
        val response = ProviderHttp.groqChatCompletion(apiKey = apiKey, request = request)
        return response.choices?.firstOrNull()?.message?.content?.trim()
    }

    override suspend fun generateWithTools(
        apiKey: String,
        model: ProviderModel,
        systemPrompt: String,
        userPrompt: String,
        tools: List<AiToolSpec>,
        maxOutputTokens: Int?,
        temperature: Float?
    ): AiToolResponse? {
        val request = GroqChatRequest(
            model = model.id,
            messages = listOf(
                GroqMessage(role = "system", content = AiPrompts.forProvider(id, systemPrompt)),
                GroqMessage(role = "user", content = userPrompt)
            ),
            tools = tools.map { t ->
                GroqTool(function = GroqFunctionDefinition(t.name, t.description, t.parameters.normalizeSchemaTypes(upper = false)))
            }
        )
        val response = ProviderHttp.groqChatCompletion(apiKey = apiKey, request = request)
        val msg = response.choices?.firstOrNull()?.message ?: return null
        val calls = msg.toolCalls.orEmpty().mapNotNull { tc ->
            val fn = tc.function ?: return@mapNotNull null
            val args = try {
                json.parseToJsonElement(fn.arguments ?: "{}") as? JsonObject ?: JsonObject(emptyMap())
            } catch (_: Exception) {
                JsonObject(emptyMap())
            }
            AiToolCall(fn.name, args)
        }
        val text = msg.content?.trim()?.ifBlank { null }
        if (calls.isEmpty() && text == null) return null
        return AiToolResponse(text = text, toolCalls = calls)
    }

    override suspend fun transcribe(
        apiKey: String,
        model: ProviderModel,
        audioFile: Path
    ): String? {
        // Groq tiene un límite duro de 25 MB. El caller (ViewModel) tiene
        // que comprimir antes. Acá solo chequeamos y fallamos temprano con
        // un mensaje claro, para que el router pueda hacer failover a Gemini.
        val size = fileSizeBytes(audioFile)
        if (size > MAX_AUDIO_BYTES) {
            throw IllegalArgumentException(
                "Audio exceeds Groq's 25MB limit ($size bytes). " +
                "Caller must compress before calling GroqProvider.transcribe."
            )
        }

        return try {
            val response = ProviderHttp.groqTranscribe(
                apiKey = apiKey,
                model = model.id,
                audioFile = audioFile
            )
            response.text?.trim()
        } catch (e: ResponseException) {
            // Groq devuelve 400/413 cuando el audio excede la cuota de segundos
            // por hora del modelo (p. ej. 1860 s pedidos con límite 1800 s).
            // Lo convertimos en IOException para que el router pruebe el
            // siguiente modelo de Groq (whisper-large-v3) o Gemini.
            val status = e.response.status.value
            if (status == 400 || status == 413 || status == 429) {
                val body = runCatching { e.response.bodyAsText() }.getOrNull().orEmpty()
                val lower = body.lowercase()
                if (lower.contains("seconds of audio") ||
                    lower.contains("request too large") ||
                    lower.contains("reduce your message size")
                ) {
                    throw IOException("Groq audio limit (${model.id}): $body")
                }
            }
            throw e
        }
    }

    companion object {
        const val PROVIDER_ID = "groq"

        /** Límite duro de Groq: 25 MB. Dejamos un margen por headers. */
        private const val MAX_AUDIO_BYTES = 24L * 1024 * 1024
    }
}
