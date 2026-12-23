package com.obinot.app.data

import com.obinot.app.data.local.LocalOutput
import com.obinot.app.data.local.LocalPrompts
import com.obinot.app.data.providers.AiPrompts
import com.obinot.app.data.providers.LocalLlmProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAiQualityTest {

    // ---------- LocalOutput: razonamiento y saneado ----------

    @Test
    fun reasoningWithoutOpeningTagIsStripped() {
        // LFM2.5-2.6B: la plantilla ya abre <think>, la salida es "…</think>respuesta".
        val out = LocalOutput.clean("Pienso paso a paso.\n</think>\n\n## Puntos principales\n- Uno")
        assertEquals("## Puntos principales\n- Uno", out)
    }

    @Test
    fun completeThinkingBlockIsRemoved() {
        assertEquals("Respuesta final", LocalOutput.clean("<think>pienso</think>Respuesta final"))
    }

    @Test
    fun truncatedThinkingIsNotUsable() {
        val raw = "<think>sigo pensando y se acabó el presupuesto"
        assertTrue(LocalOutput.hasUnclosedThinking(raw))
        assertEquals("", LocalOutput.clean(raw))
        assertFalse(LocalOutput.isUsable(LocalOutput.clean(raw), "Nota: hola"))
    }

    @Test
    fun confirmationIsStrippedAndDetected() {
        val raw = "Se analizó y corrigió el texto.\n\n## Puntos principales\n- Idea uno"
        assertEquals("## Puntos principales\n- Idea uno", LocalOutput.clean(raw))
        assertTrue(LocalOutput.looksLikeConfirmation("Se analizó y corrigió el texto."))
        assertTrue(LocalOutput.looksLikeConfirmation("He analizado la nota y esto es lo que encontré."))
        assertFalse(LocalOutput.looksLikeConfirmation("## Puntos principales\n- Se analizó el problema"))
    }

    @Test
    fun preambleIsStripped() {
        val raw = "Claro, aquí tienes el análisis:\n\n## Puntos principales\n- Uno"
        assertEquals("## Puntos principales\n- Uno", LocalOutput.clean(raw))
    }

    @Test
    fun echoOfQuestionIsRejected() {
        val prompt = "Pregunta: ¿Cuáles son las tareas pendientes de la reunión?"
        assertFalse(LocalOutput.isUsable("¿Cuáles son las tareas pendientes de la reunión?", prompt))
        assertTrue(LocalOutput.isUsable("## Tareas\n- Llamar al cliente", prompt))
    }

    @Test
    fun temperatureIsSnappedToTwoProfiles() {
        assertEquals(0.1f, LocalOutput.snapTemperature(0.25f), 0.0001f)
        assertEquals(0.1f, LocalOutput.snapTemperature(0.15f), 0.0001f)
        assertEquals(0.1f, LocalOutput.snapTemperature(0.2f), 0.0001f)
        assertEquals(0.3f, LocalOutput.snapTemperature(0.4f), 0.0001f)
        assertEquals(0.3f, LocalOutput.snapTemperature(null), 0.0001f)
    }

    // ---------- LocalPrompts: contratos por tarea ----------

    @Test
    fun analysisPromptHasExactSectionsAndAnchor() {
        val p = LocalPrompts.process(LocalPrompts.TASK_ANALYZE, 1, "Spanish", reasoning = false)
        assertTrue(p.contains("## Puntos principales"))
        assertTrue(p.contains("## Sentimiento general"))
        assertTrue(p.contains("## Decisiones o tareas pendientes"))
        assertTrue(p.contains("Comenzá directamente con \"## Puntos principales\""))
        assertTrue(p.contains("Devolvé solo el resultado final"))
        assertTrue("prompt debe ser compacto (${p.length} chars)", p.length < 800)
        assertFalse(p.contains("</think>"))
    }

    @Test
    fun promptsDifferPerTaskAndIncludeLanguage() {
        val tidy = LocalPrompts.process(LocalPrompts.TASK_TIDY, 0, "Spanish", false)
        val summary = LocalPrompts.process(LocalPrompts.TASK_SUMMARY, 1, "Spanish", false)
        assertTrue(tidy.contains("sin resumir"))
        assertTrue(tidy.contains("Comenzá directamente con el texto corregido"))
        assertTrue(summary.contains("3 a 5 frases"))
        assertTrue(summary.contains("Comenzá directamente con el resumen"))
        assertTrue(tidy != summary)
        assertTrue(tidy.contains("Spanish"))
    }

    @Test
    fun reasoningTierGetsLowThinkingHint() {
        val p = LocalPrompts.process(LocalPrompts.TASK_ANALYZE, 0, "Spanish", reasoning = true)
        assertTrue(p.contains("</think>"))
        assertEquals(1, Regex("</think>").findAll(p).count())
        assertFalse(LocalPrompts.process(LocalPrompts.TASK_ANALYZE, 0, "Spanish", false).contains("</think>"))
    }

    @Test
    fun outputBudgetsAreShortForLocalPhones() {
        // Nota de 302 palabras ≈ 1520 chars (como el audio 69 de prueba).
        val note = "palabra ".repeat(190)
        val tidy = LocalPrompts.processMaxTokens(LocalPrompts.TASK_TIDY, note, reasoning = false)
        assertTrue("tidy=$tidy", tidy in 500..580)
        // Ordenar no debe truncar: el tope supera la estimación de tokens de entrada.
        assertTrue(tidy > note.length / 3)
        assertEquals(300, LocalPrompts.processMaxTokens(LocalPrompts.TASK_SUMMARY, note, false))
        assertEquals(320, LocalPrompts.processMaxTokens(LocalPrompts.TASK_ANALYZE, note, false))
        // 2.6B: por debajo de ~1.024 tokens devuelve vacío cuando razona.
        assertTrue(LocalPrompts.processMaxTokens(LocalPrompts.TASK_ANALYZE, note, true) >= 1100)
        assertTrue(LocalPrompts.processMaxTokens(LocalPrompts.TASK_SUMMARY, note, true) >= 1100)
        assertTrue(LocalPrompts.processMaxTokens(LocalPrompts.TASK_TIDY, note, true) >= 1100)
        assertTrue(LocalPrompts.processMaxTokens(LocalPrompts.TASK_ANALYZE, note, true) <= 2300)
    }

    @Test
    fun chatPromptAlwaysCarriesTheNote() {
        val p = LocalPrompts.chat(
            language = "Spanish",
            title = "Reunión",
            summary = "Resumen breve",
            noteText = "Texto completo de la nota sobre presupuestos.",
            reasoning = false
        )
        assertTrue(p.contains("Reunión"))
        assertTrue(p.contains("Resumen breve"))
        assertTrue(p.contains("Texto completo de la nota sobre presupuestos."))
        assertTrue(p.contains("Respondé directo"))
        assertTrue(p.length < 600)
        assertEquals(450, LocalPrompts.chatMaxTokens(false))
        assertEquals(1250, LocalPrompts.chatMaxTokens(true))
    }

    @Test
    fun chatUserKeepsQuestionMarkerForEchoDetection() {
        assertEquals("Pregunta: ¿Qué dice la nota?", LocalPrompts.chatUser("¿Qué dice la nota?", ""))
        val withHistory = LocalPrompts.chatUser("¿Y el presupuesto?", "Usuario: hola\nAsistente: hola")
        assertTrue(withHistory.contains("Conversación previa:"))
        assertTrue(withHistory.contains("Pregunta: ¿Y el presupuesto?"))
    }

    @Test
    fun analysisMetaAlwaysUsesTaskTwo() {
        assertEquals("<!--BINOT_META:Spanish_2_1-->", LocalPrompts.analysisMeta("Spanish", 1))
        assertTrue(LocalPrompts.analysisMeta("English", 0).contains("_2_0"))
    }

    @Test
    fun localPromptAndOutputFitTheContextWindow() {
        // Simula el cálculo de LocalAiEngine.generateLlm: (sys+user)/3 + 24 tokens
        // de prompt y tope de salida; debe entrar en el contexto con margen.
        val note = "palabra ".repeat(190)
        for (task in listOf(LocalPrompts.TASK_TIDY, LocalPrompts.TASK_SUMMARY, LocalPrompts.TASK_ANALYZE)) {
            for (reasoning in listOf(false, true)) {
                val sys = AiPrompts.forProvider(
                    LocalLlmProvider.PROVIDER_ID,
                    LocalPrompts.process(task, 1, "Spanish", reasoning)
                )
                val estPrompt = (sys.length + note.length) / 3 + 24
                val maxTok = LocalPrompts.processMaxTokens(task, note, reasoning)
                val context = if (reasoning) 3072 else 4096
                assertTrue(
                    "task=$task reasoning=$reasoning prompt=$estPrompt out=$maxTok",
                    estPrompt + maxTok + 16 < context
                )
            }
        }
    }

    // ---------- AiPrompts: guard local sin duplicar ----------

    @Test
    fun localProviderDoesNotDuplicateGuardOnOwnPrompts() {
        val own = LocalPrompts.process(LocalPrompts.TASK_ANALYZE, 0, "Spanish", false)
        val guarded = AiPrompts.forProvider(LocalLlmProvider.PROVIDER_ID, own)
        assertEquals(own, guarded)
    }

    @Test
    fun localProviderCompactsApiPrompts() {
        val api = "You process text for a note-taking app.\n\nCRITICAL STRICT RULES YOU MUST OBEY:\n1. NO YAPPING"
        val guarded = AiPrompts.forProvider(LocalLlmProvider.PROVIDER_ID, api)
        assertTrue(guarded.contains("You process text for a note-taking app."))
        assertFalse(guarded.contains("CRITICAL STRICT RULES"))
        assertTrue(guarded.contains("Respondé solo con el contenido final"))
        assertNotNull(guarded)
    }
}
