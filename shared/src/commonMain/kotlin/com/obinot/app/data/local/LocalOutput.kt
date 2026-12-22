package com.obinot.app.data.local

/**
 * Saneado y validación de salidas de los modelos LFM2.5 locales.
 *
 * Vive en commonMain (sin dependencias de Android) para poder testearlo en
 * host. Lo usan el provider local y el motor; el JNI del AAR devuelve el texto
 * crudo de la plantilla de chat, así que acá se separa el razonamiento de
 * LFM2.5-2.6B, se quitan confirmaciones/preámbulos y se detecta eco.
 */
object LocalOutput {

    /**
     * Temperatura efectiva para el motor. El AAR recarga el GGUF completo cada
     * vez que cambia la temperatura de `LlamaConfig`, así que agrupamos en dos
     * perfiles: 0.1 (tareas deterministas, recomendado por Liquid) y 0.3 (chat).
     */
    fun snapTemperature(requested: Float?): Float {
        if (requested == null) return 0.3f
        return if (requested <= 0.32f) 0.1f else 0.3f
    }

    /** true si el texto tiene una apertura de razonamiento sin cerrar (salida truncada). */
    fun hasUnclosedThinking(raw: String): Boolean {
        val stripped = raw.replace(Regex("(?is)<think>.*?</think>"), "")
        return stripped.contains("<think>")
    }

    /**
     * Separa el razonamiento del contenido útil.
     *
     * - Plantilla de LFM2.5-1.2B-Instruct: no hay `<think>`.
     * - Plantilla de LFM2.5-2.6B: el generation prompt ya abre `<think>`, así
     *   que la salida es "razonamiento…</think>respuesta" (puede no traer la
     *   etiqueta de apertura). Todo lo anterior al último `</think>` se descarta.
     *
     * Devuelve null si quedó un `<think>` sin cerrar: el tope de tokens cortó el
     * razonamiento y no hay respuesta final que guardar.
     */
    fun separateReasoning(raw: String): String? {
        var text = raw.trim()
        if (text.isEmpty()) return ""
        // Bloques completos, con o sin mayúsculas/espacios.
        text = text.replace(Regex("(?is)<think>.*?</think>"), "").trim()
        if (text.contains("</think>")) {
            text = text.substringAfterLast("</think>").trim()
        }
        if (text.contains("<think>")) return null
        return text
    }

    /** Recorta razonamiento, confirmaciones meta, preámbulos y muletillas de cierre. */
    fun clean(raw: String): String {
        var text = separateReasoning(raw) ?: return ""
        // Quitar bloques de código que envuelven TODA la respuesta.
        if (text.startsWith("```") && text.endsWith("```") && text.count { it == '\n' } >= 1) {
            val firstNl = text.indexOf('\n')
            if (firstNl > 0) text = text.substring(firstNl + 1).removeSuffix("```").trim()
        }
        // Quitar confirmaciones iniciales tipo "Se analizó y corrigió el texto."
        val confirmation = Regex(
            "(?is)^\\s*((se|el texto|la nota|ya se|listo)\\s[^\\n.:：]{0,140}[.:：]\\s*)+"
        )
        repeat(3) {
            val next = confirmation.replaceFirst(text, "").trim()
            if (next == text) return@repeat
            text = next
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
            .replace(Regex("\\n{3,}"), "\\n\\n")
            .trim()
        return text
    }

    /** true si la salida es solo una confirmación meta ("Se analizó..."). */
    fun looksLikeConfirmation(output: String): Boolean {
        val t = output.trim()
        if (t.isEmpty() || t.length > 420) return false
        return Regex(
            "^\\s*(se (analiz|corrigi|resum|orden|proces|traduj|revis|limpi|reescrib)|he (analiz|correg|resum|orden|proces|revis)|" +
                "el texto (fue|ha sido|qued)|la nota (fue|ha sido|qued)|ya se (analiz|correg|resum|orden)|" +
                "aquí (está|estan|tienes) el (análisis|resumen|resultado)|te (dejo|paso|muestro)|listo\\b)",
            RegexOption.IGNORE_CASE
        ).containsMatchIn(t)
    }

    /** true si la salida es (casi) exactamente la pregunta del usuario. */
    fun isEcho(output: String, prompt: String): Boolean {
        val o = output.trim()
        val rawQ = prompt.substringAfterLast("Pregunta:").substringAfterLast("User:").trim()
        if (o.isEmpty() || rawQ.isEmpty()) return false
        fun norm(s: String): String = s.lowercase()
            .map { ch -> if (ch.isLetterOrDigit()) ch else ' ' }
            .joinToString("")
            .replace(Regex("\\s+"), " ")
            .trim()
        val no = norm(o)
        val nq = norm(rawQ)
        if (nq.length < 3) return false
        if (no == nq) return true
        return no.length <= (nq.length * 1.35).toInt() && no.contains(nq)
    }

    /** Salida aceptable: no vacía, no eco de la pregunta y no una mera confirmación. */
    fun isUsable(output: String?, prompt: String): Boolean {
        val t = output?.trim().orEmpty()
        if (t.isEmpty()) return false
        if (isEcho(t, prompt)) return false
        if (looksLikeConfirmation(t)) return false
        return true
    }
}
