package com.obinot.app.data

import com.obinot.app.data.providers.AiPrompts
import com.obinot.app.data.providers.normalizeSchemaTypes
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiToolsTest {

    @Test
    fun saveNotesToolSchemaCanNormalizeForOpenAiAndGemini() {
        val schema = AiPrompts.saveNotesTool(4).parameters
        val lower = schema.normalizeSchemaTypes(upper = false)
        val upper = schema.normalizeSchemaTypes(upper = true)

        fun typeOf(obj: JsonObject, key: String): String =
            ((obj[key] as? JsonObject)?.get("type") as? JsonPrimitive)?.content ?: ""

        assertEquals("lowercase type for Groq/OpenAI", "object", lower["type"].let { (it as? JsonPrimitive)?.content })
        assertEquals("uppercase type for Gemini", "OBJECT", upper["type"].let { (it as? JsonPrimitive)?.content })
        val lowerProps = lower["properties"] as JsonObject
        assertEquals("array", typeOf(lowerProps, "notes"))
        val upperProps = upper["properties"] as JsonObject
        assertEquals("ARRAY", typeOf(upperProps, "notes"))
        val lowerItems = (lowerProps["notes"] as JsonObject)["items"] as JsonObject
        assertEquals("object", typeOf(lowerItems, "properties").takeIf { false } ?: ((lowerItems["type"] as? JsonPrimitive)?.content ?: ""))
    }

    @Test
    fun parseNotesArgumentsReadsTitleAndContent() {
        val args = buildJsonObject {
            putJsonArray("notes") {
                add(buildJsonObject {
                    put("title", "Plantas")
                    put("content", "## Fotosíntesis\n- Proceso")
                })
                add(buildJsonObject {
                    put("title", "Hongos")
                    put("content", "## Esporas\n- Reproducción")
                })
            }
        }
        val parsed = AiPrompts.parseNotesArgs(args)
        assertEquals(2, parsed.size)
        assertEquals("Plantas", parsed[0].first)
        assertTrue(parsed[0].second.contains("Fotosíntesis"))
        assertEquals("Hongos", parsed[1].first)
    }

    @Test
    fun parseTopicsArgumentsTrimsAndDropsBlanks() {
        val args = buildJsonObject {
            putJsonArray("topics") {
                add(JsonPrimitive("  Plantas "))
                add(JsonPrimitive(""))
                add(JsonPrimitive("Hongos"))
            }
        }
        val topics = AiPrompts.parseTopicsArgs(args)
        assertEquals(listOf("Plantas", "Hongos"), topics)
    }

    @Test
    fun toolSchemasHaveUniqueNames() {
        val names = listOf(
            AiPrompts.saveNotesTool().name,
            AiPrompts.setTopicsTool().name,
            AiPrompts.createNoteTool().name
        )
        assertEquals(names.size, names.distinct().size)
    }
}
