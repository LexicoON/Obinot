package com.obinot.app.data.providers

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * Ajustes de prompt por familia de modelo.
 *
 * Cada modelo interpreta el system prompt a su manera: Gemini tolera prompts
 * largos y estructurados, los modelos de Groq (gpt-oss) tienden a razonar en
 * voz alta si no se les prohíbe, y los modelos locales pequeños (LFM2 350M–1.2B)
 * necesitan instrucciones cortas y un contrato de salida explícito.
 */
object AiPrompts {

    fun forProvider(providerId: String, systemPrompt: String): String {
        return when (providerId) {
            GroqProvider.PROVIDER_ID -> buildString {
                append(systemPrompt.trim())
                append(
                    "\n\nOUTPUT GUARD (gpt-oss): Do not include analysis, plans, reasoning or commentary. " +
                        "Return only the final output in the exact format requested. Keep the requested output language."
                )
            }
            LocalLlmProvider.PROVIDER_ID -> {
                // Los modelos pequeños se pierden y tardan mucho con el prompt
                // largo de reglas de LaTeX/Mermaid/tablas. Para local dejamos
                // solo tarea + formato + idioma. Los prompts de LocalPrompts ya
                // traen su propio contrato de salida; el guard solo se agrega a
                // los que vienen de las pantallas de la API.
                val compact = if (systemPrompt.contains("CRITICAL STRICT RULES YOU MUST OBEY:")) {
                    systemPrompt.substringBefore("CRITICAL STRICT RULES YOU MUST OBEY:").trim()
                } else {
                    systemPrompt.trim()
                }
                val hasContract = compact.contains("Devolvé solo", ignoreCase = true) ||
                    compact.contains("Respondé solo", ignoreCase = true) ||
                    compact.contains("Respondé directo", ignoreCase = true)
                if (hasContract) {
                    compact
                } else {
                    buildString {
                        append(
                            "Respondé solo con el contenido final en el idioma pedido. " +
                                "Sin saludos, preámbulos, confirmaciones, explicaciones ni cierres.\n\n"
                        )
                        append(compact)
                    }
                }
            }
            GeminiProvider.PROVIDER_ID -> buildString {
                append(systemPrompt.trim())
                append(
                    "\n\nFINAL CHECK (Gemini): obey the output format exactly and never add commentary before or after it."
                )
            }
            else -> systemPrompt
        }
    }

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /** Tool `save_notes`: la IA entrega las notas finales como estructura, no como texto a parsear. */
    fun saveNotesTool(maxNotes: Int? = null): AiToolSpec = AiToolSpec(
        name = "save_notes",
        description = "Save the organized notes. Call this tool once with the final notes " +
            "(grouped by broad topic; prefer fewer, more complete notes—usually 1 to 4 when the material fits—" +
            "but create as many as needed to avoid losing information; never omit content or details). " +
            "Each note has a short title and a Markdown body.",
        parameters = buildJsonObject {
            put("type", "OBJECT")
            putJsonObject("properties") {
                putJsonObject("notes") {
                    put("type", "ARRAY")
                    put("description", "Final notes grouped by broad topic")
                    putJsonObject("items") {
                        put("type", "OBJECT")
                        putJsonObject("properties") {
                            putJsonObject("title") {
                                put("type", "STRING")
                                put("description", "Short broad-topic title (2-6 words)")
                            }
                            putJsonObject("content") {
                                put("type", "STRING")
                                put("description", "Clean Markdown body for this topic")
                            }
                        }
                        putJsonArray("required") {
                            add(kotlinx.serialization.json.JsonPrimitive("title"))
                            add(kotlinx.serialization.json.JsonPrimitive("content"))
                        }
                    }
                }
            }
            putJsonArray("required") { add(kotlinx.serialization.json.JsonPrimitive("notes")) }
        }
    )

    /** Tool `set_topics`: la IA decide cuántas notas y sus temas antes de escribir. */
    fun setTopicsTool(maxTopics: Int? = null): AiToolSpec = AiToolSpec(
        name = "set_topics",
        description = "Set the broad topics for the notes. Call this tool once with short topic titles " +
            "(prefer the fewest topics that keep the material organized—often 1 to 4; add more only when the material " +
            "covers genuinely different subjects; merge subtopics into general subjects; never omit information).",
        parameters = buildJsonObject {
            put("type", "OBJECT")
            putJsonObject("properties") {
                putJsonObject("topics") {
                    put("type", "ARRAY")
                    put("description", "Broad topic titles (2-6 words each)")
                    putJsonObject("items") { put("type", "STRING") }
                }
            }
            putJsonArray("required") { add(kotlinx.serialization.json.JsonPrimitive("topics")) }
        }
    )

    /** Tool `create_note`: el chat de MySpace puede crear notas reales en la carpeta actual. */
    fun createNoteTool(): AiToolSpec = AiToolSpec(
        name = "create_note",
        description = "Create a new note in the current folder. Call this tool ONLY when the user explicitly asks " +
            "to create, save or write a note. Provide a short title and the full Markdown content.",
        parameters = buildJsonObject {
            put("type", "OBJECT")
            putJsonObject("properties") {
                putJsonObject("title") {
                    put("type", "STRING")
                    put("description", "Short note title")
                }
                putJsonObject("content") {
                    put("type", "STRING")
                    put("description", "Full Markdown body of the new note")
                }
            }
            putJsonArray("required") {
                add(kotlinx.serialization.json.JsonPrimitive("title"))
                add(kotlinx.serialization.json.JsonPrimitive("content"))
            }
        }
    )

    /** Tool `set_image_queries`: la IA elige 0..6 entidades para las imágenes relacionadas. */
    fun setImageQueriesTool(): AiToolSpec = AiToolSpec(
        name = "set_image_queries",
        description = "Choose 0 to 6 concrete visual search queries for images that would illustrate this note " +
            "(characters, people, places, objects, key words or short phrases, whatever benefits from an image). " +
            "Use concrete Wikipedia-friendly terms in the output language, prefer 3 to 6 terms when useful, " +
            "and return an empty list only if no image would add value. Call this tool once.",
        parameters = buildJsonObject {
            put("type", "OBJECT")
            putJsonObject("properties") {
                putJsonObject("queries") {
                    put("type", "ARRAY")
                    put("description", "0 to 6 short image search queries")
                    put("maxItems", 6)
                    putJsonObject("items") { put("type", "STRING") }
                }
            }
            putJsonArray("required") { add(kotlinx.serialization.json.JsonPrimitive("queries")) }
        }
    )

    /** Tool `set_cover`: permite a la IA personalizar la portada de una nota de MySpace. */
    fun setCoverTool(): AiToolSpec = AiToolSpec(
        name = "set_cover",
        description = "Change the visual cover of one MySpace note. Call this when the user asks to change, customize, restyle or pick a cover/portada. " +
            "pattern: 0-5; palette: 0 lavender, 1 mint, 2 peach, 3 dark cyan, 4 warm black, 5 paper; " +
            "font: 0 Fraunces, 1 Instrument Serif, 2 Bricolage, 3 Gabarito, 4 Story Script, 5 JetBrains Mono, 6 Press Start 2P, 7 VT323.",
        parameters = buildJsonObject {
            put("type", "OBJECT")
            putJsonObject("properties") {
                putJsonObject("title") {
                    put("type", "STRING")
                    put("description", "Title of the note whose cover will change")
                }
                putJsonObject("pattern") {
                    put("type", "INTEGER")
                    put("description", "Cover pattern index from 0 to 5")
                }
                putJsonObject("palette") {
                    put("type", "INTEGER")
                    put("description", "Cover palette index from 0 to 5")
                }
                putJsonObject("font") {
                    put("type", "INTEGER")
                    put("description", "Cover font index from 0 to 7")
                }
            }
            putJsonArray("required") {
                add(kotlinx.serialization.json.JsonPrimitive("title"))
                add(kotlinx.serialization.json.JsonPrimitive("pattern"))
                add(kotlinx.serialization.json.JsonPrimitive("palette"))
                add(kotlinx.serialization.json.JsonPrimitive("font"))
            }
        }
    )

    /** Lee `notes: [{title, content}]` de los args de una tool call. */
    fun parseNotesArgs(args: JsonObject): List<Pair<String, String>> {
        val arr = args["notes"] as? kotlinx.serialization.json.JsonArray ?: return emptyList()
        return arr.mapNotNull { el ->
            val obj = el as? JsonObject ?: return@mapNotNull null
            val title = (obj["title"] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNullSafe().orEmpty()
            val content = (obj["content"] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNullSafe().orEmpty()
            if (content.isBlank()) null else title to content
        }
    }

    /** Lee `topics: [..]` de los args de set_topics. */
    fun parseTopicsArgs(args: JsonObject): List<String> {
        val arr = args["topics"] as? kotlinx.serialization.json.JsonArray ?: return emptyList()
        return arr.mapNotNull { el ->
            (el as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNullSafe()
        }.map { it.trim() }.filter { it.isNotBlank() }
    }

    private fun kotlinx.serialization.json.JsonPrimitive.contentOrNullSafe(): String? =
        this.contentOrNull
}
