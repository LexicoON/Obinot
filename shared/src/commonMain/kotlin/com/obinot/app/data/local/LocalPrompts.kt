package com.obinot.app.data.local

/**
 * Prompts compactos y contratos de salida para los LFM2.5 locales.
 *
 * Reglas que siguen (respaldadas por la guía de prompting de Liquid y pruebas
 * de la comunidad):
 *  - instrucciones cortas (los modelos chicos se pierden con prompts largos),
 *  - la nota siempre en el turno `user`, nunca mezclada con instrucciones,
 *  - contrato de salida explícito y "ancla" de primera palabra para evitar
 *    preámbulos ("Claro, aquí tienes…") y confirmaciones ("Se analizó…"),
 *  - presupuestos de salida cortos: en teléfonos el decode es ~98 % del tiempo.
 */
object LocalPrompts {

    const val TASK_TIDY = 0
    const val TASK_SUMMARY = 1
    const val TASK_ANALYZE = 2

    private const val OUTPUT_CONTRACT =
        "Devolvé solo el resultado final en el idioma pedido; sin saludos, preámbulos, confirmaciones, explicaciones ni cierres."

    /** Instrucción para LFM2.5-2.6B, que siempre abre un bloque <think>. */
    private const val LOW_REASONING_HINT =
        "Razoná lo mínimo: cerrá el razonamiento con </think> de inmediato y respondé directo."

    /** System prompt de procesamiento de nota (tarea 0 ordenar, 1 resumir, 2 analizar). */
    fun process(task: Int, format: Int, language: String, reasoning: Boolean): String = buildString {
        when (task) {
            TASK_TIDY -> {
                appendLine(
                    "Corregí este texto dictado en $language, sin resumir: quitá muletillas, repeticiones y errores de dictado; " +
                        "mantené todas las ideas, ejemplos y el tono natural; no inventes datos."
                )
                if (format == 1) {
                    appendLine("Formato: subtítulos con ## (sin título principal) y viñetas con -. Una idea por viñeta.")
                } else {
                    appendLine("Formato: subtítulos con ## (sin título principal) y párrafos cortos, sin viñetas.")
                }
                appendLine("Comenzá directamente con el texto corregido.")
            }
            TASK_SUMMARY -> {
                appendLine(
                    "Resumí las ideas esenciales de este texto en $language en 3 a 5 frases (máximo 110 palabras). No inventes datos."
                )
                if (format == 1) {
                    appendLine("Formato: viñetas con - (sin título principal).")
                } else {
                    appendLine("Formato: párrafos cortos (sin título principal, sin viñetas).")
                }
                appendLine("Comenzá directamente con el resumen.")
            }
            else -> {
                appendLine("Analizá esta nota en $language y devolvé exactamente estas secciones:")
                appendLine("## Puntos principales")
                appendLine("- 2 a 5 puntos breves")
                appendLine("## Sentimiento general")
                appendLine("- 1 o 2 frases")
                appendLine("## Decisiones o tareas pendientes")
                appendLine("- Las que aparezcan, o \"Ninguna\"")
                appendLine("Comenzá directamente con \"## Puntos principales\".")
            }
        }
        if (reasoning) appendLine(LOW_REASONING_HINT)
        append(OUTPUT_CONTRACT)
    }.trimEnd()

    /**
     * Tope de tokens de salida para procesamiento local.
     * - Ordenar ≈ 0,75 tokens por cada 3 caracteres de la nota.
     * - Resumen/análisis: 300/320 (fueron 500/700; 700 tokens eran ~70-90 s).
     * - Con razonamiento (2.6B) se suma presupuesto y nunca baja de 1.100:
     *   por debajo de ~1.024 tokens el 2.6B devuelve respuestas vacías.
     */
    fun processMaxTokens(task: Int, noteText: String, reasoning: Boolean): Int {
        val base = when (task) {
            // Ordenar reescribe el texto completo: ~1,05 × la estimación de
            // tokens de entrada (chars/3), con margen para no truncar.
            TASK_TIDY -> (noteText.length / 3 * 1.05f).toInt().coerceIn(240, 1600)
            TASK_SUMMARY -> 300
            else -> 320
        }
        return if (reasoning) maxOf(base + 900, 1100).coerceAtMost(2300) else base
    }

    /** System prompt del chat sobre una nota: la nota siempre presente. */
    fun chat(
        language: String,
        title: String,
        summary: String,
        noteText: String,
        reasoning: Boolean
    ): String = buildString {
        appendLine(
            "Respondé preguntas sobre esta nota personal en $language. Usá solo el contenido de la nota; " +
                "si el dato no está, decilo claramente."
        )
        appendLine("--- NOTA: ${title.ifBlank { "(sin título)" }} ---")
        if (summary.isNotBlank()) {
            appendLine("--- RESUMEN ---")
            appendLine(summary)
        }
        appendLine("--- TEXTO ---")
        appendLine(noteText)
        appendLine("--- FIN DE LA NOTA ---")
        if (reasoning) appendLine(LOW_REASONING_HINT)
        append(
            "Respondé directo, en Markdown, en párrafos cortos o listas. No repitas la pregunta, no saludes, " +
                "no anuncies el idioma y no ofrezcas ayuda. No uses tablas ni diagramas Mermaid."
        )
    }.trimEnd()

    /** Turno user del chat local; mantiene la palabra "Pregunta:" para detectar ecos. */
    fun chatUser(question: String, history: String): String =
        if (history.isBlank()) "Pregunta: $question"
        else "Conversación previa:\n$history\n\nPregunta: $question"

    /** Tope de salida del chat local (el 2.6B necesita margen para su razonamiento). */
    fun chatMaxTokens(reasoning: Boolean): Int = if (reasoning) 1250 else 450

    /** System prompt para títulos cortos. */
    fun title(): String =
        "Escribí un título de 3 a 5 palabras en el mismo idioma de la nota. " +
            "Devolvé solo el título, sin comillas, sin punto final y sin explicaciones."

    /** System prompt para elegir un solo emoji representativo (tarea local corta). */
    fun emoji(): String =
        "Elegí un solo emoji que represente el tema de esta nota. " +
            "Devolvé solo el emoji, sin texto, sin comillas ni explicaciones."

    /** System prompt para explicar un término seleccionado. */
    fun explain(language: String): String =
        "Explicá breve y claramente el término o frase en $language, con Markdown simple. " +
            "No uses tablas. Devolvé solo la explicación."

    /** Meta tag que marca análisis (task=2) para que la UI y el debug sepan qué se ejecutó. */
    fun analysisMeta(language: String, format: Int): String =
        "<!--BINOT_META:${language}_${TASK_ANALYZE}_${format}-->"
}
