package com.obinot.app.data.providers

import com.obinot.app.data.local.LocalAiEngine
import com.obinot.app.data.local.LocalAiState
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
        val out = LocalAiEngine.generateLlm(
            fileName = tier.fileName,
            systemPrompt = AiPrompts.forProvider(id, systemPrompt),
            userPrompt = userPrompt,
            maxTokens = maxOutputTokens ?: 1024,
            temperature = temperature
        )
        return out?.let { cleanLocalOutput(it) }
    }

    /** Recorta comentarios meta que los modelos pequeños agregan al final/principio. */
    private fun cleanLocalOutput(raw: String): String {
        var text = raw.trim()
        // Algunos modelos LFM2.5 dejan el bloque de razonamiento <think>.
        text = text.replace(Regex("(?is)<think>.*?</think>"), "").trim()
        if (text.startsWith("<think>")) {
            text = text.substringAfter("</think>", text.removePrefix("<think>")).trim()
        }
        // Quitar bloques de código que envuelven TODA la respuesta.
        if (text.startsWith("```") && text.endsWith("```") && text.count { it == '\n' } >= 1) {
            val firstNl = text.indexOf('\n')
            if (firstNl > 0) text = text.substring(firstNl + 1).removeSuffix("```").trim()
        }
        // Quitar prefijos tipo "EL PROCESO ... EN ESPAÑOL:" o "Claro, aquí tienes ...:".
        val lines = text.lines().toMutableList()
        while (lines.isNotEmpty()) {
            val first = lines.first().trim()
            val upper = first.uppercase()
            val looksMetaTitle = (first.endsWith(":") || first.endsWith("：")) && (
                upper.contains("TRADUCC") || upper.contains("TRANSLAT") ||
                    upper.startsWith("EL PROCESO") || upper.startsWith("AQUÍ") ||
                    upper.startsWith("AQUI") || upper.startsWith("RESULTADO") ||
                    upper.startsWith("OUTPUT") || upper.startsWith("HERE IS") ||
                    upper.startsWith("CLARO") || upper.startsWith("POR SUPUESTO") ||
                    upper.startsWith("A CONTINUACIÓN") || upper.startsWith("AQUI TIENES") ||
                    upper.startsWith("AQUÍ TIENES") || upper.startsWith("AQUÍ ESTÁ")
                )
            if (looksMetaTitle) lines.removeAt(0) else break
        }
        text = lines.joinToString("\n").trim()
        // Quitar anuncios iniciales en la misma línea:
        // "Claro, aquí tienes el resultado final en español: ..."
        val preamble = Regex(
            "(?is)^\\s*(claro|por supuesto|perfecto|entendido|de acuerdo|aquí tienes|aqui tienes|aquí está|aqui esta|a continuación|a continuacion|este es|esta es|el resultado final|resultado final)" +
                "[^\\n:：]{0,120}?[:：]\\s*"
        )
        repeat(3) {
            val next = preamble.replaceFirst(text, "")
            if (next == text) return@repeat
            text = next.trim()
        }
        // Cortar secciones meta finales típicas de LFM2 pequeño.
        val metaHeading = Regex(
            "(?im)^\\s*(#{1,6}\\s*)?(correcciones y mejoras|corrections and improvements|" +
                "aclaraciones?|cambios realizados|mejoras realizadas|correcciones|notas?|notes?|explicaci[oó]n|explicaci[oó]n de cambios|comentarios?)\\s*:?\\s*$"
        )
        metaHeading.find(text)?.let { m ->
            if (m.range.first > 0) text = text.substring(0, m.range.first).trim()
        }
        // Quitar notas finales entre paréntesis o con "Note:".
        text = text.replace(Regex("(?is)\\n*\\(((note|nota)\\s*:.*?)\\)\\s*$"), "").trim()
        text = text.replace(Regex("(?is)\\n*(note|nota)\\s*:.*$"), "").trim()
        // Quitar muletillas/cierres típicos del modelo pequeño.
        val boilerplates = listOf(
            Regex("(?is)¡?\\s*hazlo tú mismo!?\\s*"),
            Regex("(?is)¡?\\s*hazlo tu mismo!?\\s*"),
            Regex("(?is)\\b(si (me)?(cesitas|necesitas|requieres|tienes)[^.!?\\n]{0,70}(ayuda|dudas|preguntas|detalles)[^.!?\\n]{0,90}[.!?]?)"),
            Regex("(?is)¡?\\s*\\bno dudes en [^.!?\\n]*[.!?]?"),
            Regex("(?is)\\bespero que (esto )?(te )?(ayude|sirva)[^.!?\\n]*[.!?]?"),
            Regex("(?is)\\bavísame si [^.!?\\n]*[.!?]?"),
            Regex("(?is)\\bif you (need|have) (any )?(questions|help|doubts)[^.!?\\n]*[.!?]?"),
            Regex("(?is)\\bdo not hesitate to [^!.?\\n]*[.!?]?"),
            Regex("(?is)\\bpara más información[^.!?\\n]*[.!?]?")
        )
        boilerplates.forEach { text = it.replace(text, "") }
        // Restos de signos sueltos tras quitar muletillas ("... específica, ¡").
        text = text.replace(Regex("¡(?=\\s|$|[.,;:!?])"), "")
        text = text.replace(Regex("(?m)[ \\t]{2,}"), " ")
            .replace(Regex("\\s+([.,;:!?])"), "$1")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
        return text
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
