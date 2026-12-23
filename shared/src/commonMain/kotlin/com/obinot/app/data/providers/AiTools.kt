package com.obinot.app.data.providers

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Herramienta (tool) que la app expone al modelo al estilo MCP / function calling:
 * el modelo decide llamarla y la app ejecuta la acción real (crear notas, etc.)
 * sin tener que parsear un formato de texto inventado.
 */
data class AiToolSpec(
    val name: String,
    val description: String,
    /** JSON Schema (tipo objeto) de los argumentos. */
    val parameters: JsonObject
)

data class AiToolCall(
    val name: String,
    val arguments: JsonObject
)

data class AiToolResponse(
    val text: String? = null,
    val toolCalls: List<AiToolCall> = emptyList()
)


/**
 * OpenAI/Groq exige tipos JSON Schema en minúsculas ("string", "object") y
 * Gemini los espera en mayúsculas ("STRING", "OBJECT"). Normaliza el schema
 * entero antes de enviarlo a cada API.
 */
fun JsonObject.normalizeSchemaTypes(upper: Boolean): JsonObject {
    val out = LinkedHashMap<String, JsonElement>()
    for ((key, value) in this) {
        out[key] = when {
            key == "type" && value is JsonPrimitive && value.isString -> {
                JsonPrimitive(if (upper) value.content.uppercase() else value.content.lowercase())
            }
            value is JsonObject -> value.normalizeSchemaTypes(upper)
            value is JsonArray -> JsonArray(value.map { el ->
                if (el is JsonObject) el.normalizeSchemaTypes(upper) else el
            })
            else -> value
        }
    }
    return JsonObject(out)
}


/** Extrae 0..6 consultas de imagen devueltas por la tool `set_image_queries`. */
fun AiToolResponse?.imageQueries(): List<String> {
    val call = this?.toolCalls?.firstOrNull { it.name == "set_image_queries" } ?: return emptyList()
    val array = call.arguments["queries"] as? JsonArray ?: return emptyList()
    return array
        .mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
        .map { raw ->
            raw.replace('|', ' ').replace(';', ' ')
                .replace('<', ' ').replace('>', ' ')
                .replace(Regex("\\s+"), " ").trim()
        }
        .filter { it.isNotEmpty() && it.length <= 80 }
        .distinct()
        .take(6)
}


/** Extrae el emoji elegido por la IA en la tool `set_image_queries` (campo opcional `emoji`). */
fun AiToolResponse?.noteEmoji(): String? {
    val call = this?.toolCalls?.firstOrNull { it.name == "set_image_queries" } ?: return null
    val raw = (call.arguments["emoji"] as? JsonPrimitive)?.contentOrNull?.trim() ?: return null
    if (raw.isEmpty()) return null
    val token = raw.split(Regex("\\s+")).firstOrNull()?.take(12) ?: return null
    if (token.isBlank() || token.any { it.isLetterOrDigit() }) return null
    return token
}
