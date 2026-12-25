package com.obinot.app.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    companion object {
        val USER_NAME_KEY = stringPreferencesKey("user_name")

        // --- API KEYS (listas, separadas por \n) ---
        // A partir de 2.2 soportamos rotación: cada provider puede tener
        // hasta N keys. La primera es la "principal". Las listas se serializan
        // como strings con separator \n (las API keys no contienen \n).
        val GEMINI_API_KEYS = stringPreferencesKey("gemini_api_keys")
        val GROQ_API_KEYS = stringPreferencesKey("groq_api_keys")

        // --- API KEYS (singular, retrocompat con <=2.1.1) ---
        // Se leen si las listas nuevas no existen. Se limpian cuando el user
        // guarda algo con la UI nueva (evita duplicaciones).
        val API_KEY = stringPreferencesKey("api_key")
        val GROQ_API_KEY = stringPreferencesKey("groq_api_key")

        // --- KEY ROTATION (Release 2) ---
        val KEY_ROTATION_ENABLED = booleanPreferencesKey("key_rotation_enabled")
        // Alpha unlock: permite más de 3 keys por provider (hasta 6).
        val ALPHA_UNLOCKED = booleanPreferencesKey("alpha_unlocked")


        // --- GLOBAL AI PREFERENCES ---
        val THEME_MODE_KEY = intPreferencesKey("theme_mode")
        val AMOLED_ENABLED_KEY = booleanPreferencesKey("amoled_enabled")
        val DESERT_ENABLED_KEY = booleanPreferencesKey("desert_enabled")
        val RECORD_MODE_KEY = intPreferencesKey("record_mode")
        val AI_PROVIDER_KEY = intPreferencesKey("ai_provider")

        // --- IA local (on-device): 0 = API, 1 = modelos locales ---
        val AI_PROCESSING_MODE_KEY = intPreferencesKey("ai_processing_mode") // 0 API, 1 Local
        val LOCAL_LLM_TIER_KEY = intPreferencesKey("local_llm_tier_v2") // 0 Qwen3.5 2B, 1 LFM2.5 2.6B
        val LOCAL_WHISPER_ENABLED_KEY = booleanPreferencesKey("local_whisper_enabled")
        val LOCAL_WHISPER_SIZE_KEY = intPreferencesKey("local_whisper_size") // 0 tiny, 1 base, 2 small
        // En modo API, si la nube falla, intentar con el modelo local (beta).
        val LOCAL_FALLBACK_KEY = booleanPreferencesKey("local_fallback")
        /** IDs de notas a las que ya se les ofreció re-transcribir con Whisper local sin conexión. */
        val LOCAL_WHISPER_OFFERED_KEY = stringPreferencesKey("local_whisper_offered_notes")

        val AI_LANGUAGE_KEY = stringPreferencesKey("ai_language")
        val AI_TASK_KEY = intPreferencesKey("ai_task")
        val AI_FORMAT_KEY = intPreferencesKey("ai_format")
        val BACKGROUND_RECORDING_KEY = booleanPreferencesKey("background_recording_enabled")

        val LIVE_TRANSCRIPT_KEY = booleanPreferencesKey("live_transcript_enabled")
        /** Migración: el texto en vivo (alpha) quedó activo solo en algunas instalaciones; se apaga una vez. */
        val LIVE_TRANSCRIPT_ALPHA_RESET = booleanPreferencesKey("live_transcript_alpha_reset")

        val AUTO_COMPRESSION_MODE_KEY = intPreferencesKey("auto_compression_mode")

        val MIX_COUNTER_KEY = intPreferencesKey("mix_counter")

        val BLUR_ENABLED_KEY = booleanPreferencesKey("frosted_blur_enabled")
        val REDUCE_MOTION_KEY = booleanPreferencesKey("reduce_motion")

        val NATIVE_PICKER_KEY = booleanPreferencesKey("native_audio_picker_enabled")
        val NATIVE_PICKER_MIGRATED_KEY = booleanPreferencesKey("native_picker_migrated")

        val COLOR_STYLE_KEY = intPreferencesKey("color_style")
        val DUO_MODE_MIGRATION_PROMPTED_KEY = booleanPreferencesKey("duo_mode_migration_prompted")

        /** Ruta local app-internal de la foto de perfil (filesDir/avatar.jpg). */
        val PROFILE_AVATAR_PATH_KEY = stringPreferencesKey("profile_avatar_path")

        /** Default nuevo (fresh installs): Duo Mode, último índice del enum ColorStyle. */
        const val COLOR_STYLE_DUO_MODE = 7

        /** Default histórico previo a Duo Mode (Tonal Spot), usado para "Keep Current Theme". */
        const val COLOR_STYLE_LEGACY_DEFAULT = 0

        val APP_LANGUAGE_KEY = stringPreferencesKey("app_language")

        val AUTO_PROCESS_KEY = booleanPreferencesKey("auto_process_enabled")

        /** Muestra un carrusel opcional de imágenes de Wikipedia al final de la nota. */
        val NOTE_IMAGES_ENABLED_KEY = booleanPreferencesKey("note_images_enabled")

        val READING_FONT_KEY = intPreferencesKey("reading_font")
        val MYSPACE_FONT_KEY = intPreferencesKey("myspace_font")

        val AI_CHAT_TOOLTIP_SHOWN_KEY = booleanPreferencesKey("ai_chat_tooltip_shown")

        val MYSPACE_INTRO_SEEN_KEY = booleanPreferencesKey("myspace_intro_seen")

        val BINOT_TAB_PERMISSION_PROMPTED_KEY = booleanPreferencesKey("binot_tab_permission_prompted")

        /** Separator para serializar listas de API keys en DataStore. */
        private const val KEY_LIST_SEPARATOR = "\n"

        /**
         * Valor especial para el idioma de procesamiento IA: usar el del
         * sistema en el momento de la request. El nombre se resuelve al
         * idioma soportado más cercano (ISO code → nombre). Va acá como
         * constante pública para que el ViewModel y la UI lo usen sin
         * duplicar el literal.
         */
        const val AI_LANGUAGE_SYSTEM = "System"

        /** Convierte una lista de keys a string para persistir. */
        fun joinKeys(keys: List<String>): String =
            keys.map { it.trim() }.filter { it.isNotBlank() }
                .joinToString(KEY_LIST_SEPARATOR)

        /** Convierte un string persistido a lista de keys. */
        fun splitKeys(stored: String?): List<String> =
            stored?.split(KEY_LIST_SEPARATOR)
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?: emptyList()

        /**
         * Resuelve el valor almacenado al nombre de idioma real que se manda
         * al modelo. Si el valor es AI_LANGUAGE_SYSTEM, mapea el locale del
         * sistema a un idioma soportado. Ej: es-PA → "Spanish", pt-BR →
         * "Portuguese", de-AT → "German". Si el idioma del sistema no está
         * en la lista soportada, cae a English.
         */
        fun resolveAiLanguage(stored: String): String {
            if (stored != AI_LANGUAGE_SYSTEM) return stored
            val iso = platformDefaultLanguage().lowercase()
            return ISO_TO_AI_LANGUAGE[iso] ?: "English"
        }

        private val ISO_TO_AI_LANGUAGE = mapOf(
            "en" to "English",
            "es" to "Spanish",
            "de" to "German",
            "fr" to "French",
            "pt" to "Portuguese",
            "it" to "Italian",
            "ja" to "Japanese",
            "ko" to "Korean",
            "zh" to "Chinese (Simplified)",
            "ar" to "Arabic",
            "ru" to "Russian",
            "hi" to "Hindi",
            "bn" to "Bengali",
            "ur" to "Urdu",
            "tr" to "Turkish",
            "vi" to "Vietnamese",
            "th" to "Thai",
            "nl" to "Dutch",
            "pl" to "Polish",
            "sv" to "Swedish",
            "ms" to "Malay",
            "id" to "Indonesia"
        )
    }

    // ============================================================
    // API KEYS (nuevas, listas)
    // ============================================================

    /**
     * Lista completa de API keys de Gemini. Retrocompat: si la lista nueva
     * no existe pero la key singular vieja sí, la devuelve como lista de 1.
     */
    val geminiApiKeysFlow: Flow<List<String>> = dataStore.data.map { prefs ->
        val fromList = splitKeys(prefs[GEMINI_API_KEYS])
        if (fromList.isNotEmpty()) fromList
        else prefs[API_KEY]?.takeIf { it.isNotBlank() }?.let { listOf(it) } ?: emptyList()
    }

    val groqApiKeysFlow: Flow<List<String>> = dataStore.data.map { prefs ->
        val fromList = splitKeys(prefs[GROQ_API_KEYS])
        if (fromList.isNotEmpty()) fromList
        else prefs[GROQ_API_KEY]?.takeIf { it.isNotBlank() }?.let { listOf(it) } ?: emptyList()
    }

    // --- Retrocompat: singular flows. Devuelven la primera key, o "". ---

    val geminiApiKeyFlow: Flow<String> = geminiApiKeysFlow.map { it.firstOrNull() ?: "" }
    val groqApiKeyFlow: Flow<String> = groqApiKeysFlow.map { it.firstOrNull() ?: "" }

    // ============================================================
    // Otros flows
    // ============================================================

    val userNameFlow: Flow<String> = dataStore.data.map { it[USER_NAME_KEY] ?: "" }
    // Normaliza valores legacy: 3 (AMOLED como modo) -> 2 (oscuro) y
    // 4 (Desértico como modo) -> 1 (claro). Los interruptores van aparte.
    val themeModeFlow: Flow<Int> = dataStore.data.map { prefs ->
        when (val raw = prefs[THEME_MODE_KEY] ?: 0) {
            3 -> 2
            4 -> 1
            else -> raw.coerceIn(0, 2)
        }
    }
    val amoledEnabledFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[AMOLED_ENABLED_KEY] ?: (prefs[THEME_MODE_KEY] == 3)
    }
    val desertEnabledFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[DESERT_ENABLED_KEY] ?: (prefs[THEME_MODE_KEY] == 4)
    }
    // 1 = Accurate (preciso) por defecto; 0 = Fast solo si el usuario lo elige.
    val recordModeFlow: Flow<Int> = dataStore.data.map { it[RECORD_MODE_KEY] ?: 1 }
    // 0 = Gemini, 1 = Groq, 2 = Dynamic. Groq es el default recomendado.
    // Migración: el viejo 2 (NVIDIA) y el viejo 3 (Dynamic) pasan a 2.
    val aiProviderFlow: Flow<Int> = dataStore.data.map {
        when (val p = it[AI_PROVIDER_KEY] ?: 1) { 2, 3 -> 2; else -> p.coerceIn(0, 2) }
    }
    /** 0 = procesar con API (Gemini/Groq/Dinámico), 1 = procesar local con Liquid AI LFM2. */
    val aiProcessingModeFlow: Flow<Int> = dataStore.data.map { it[AI_PROCESSING_MODE_KEY]?.coerceIn(0, 1) ?: 0 }
    val localLlmTierFlow: Flow<Int> = dataStore.data.map { it[LOCAL_LLM_TIER_KEY]?.coerceIn(0, 1) ?: 0 }
    val localWhisperEnabledFlow: Flow<Boolean> = dataStore.data.map { it[LOCAL_WHISPER_ENABLED_KEY] ?: false }
    val localWhisperSizeFlow: Flow<Int> = dataStore.data.map { it[LOCAL_WHISPER_SIZE_KEY]?.coerceIn(0, 2) ?: 1 }
    val localFallbackEnabledFlow: Flow<Boolean> = dataStore.data.map { it[LOCAL_FALLBACK_KEY] ?: false }
    val backgroundRecordingFlow: Flow<Boolean> = dataStore.data.map { it[BACKGROUND_RECORDING_KEY] ?: false }
    val liveTranscriptFlow: Flow<Boolean> = dataStore.data.map { it[LIVE_TRANSCRIPT_KEY] ?: false }

    val aiLanguageFlow: Flow<String> = dataStore.data.map { it[AI_LANGUAGE_KEY] ?: AI_LANGUAGE_SYSTEM }
    val aiTaskFlow: Flow<Int> = dataStore.data.map { it[AI_TASK_KEY] ?: 0 }
    val aiFormatFlow: Flow<Int> = dataStore.data.map { it[AI_FORMAT_KEY] ?: 0 }

    val autoCompressionModeFlow: Flow<Int> = dataStore.data.map { it[AUTO_COMPRESSION_MODE_KEY] ?: 1 }
    val mixCounterFlow: Flow<Int> = dataStore.data.map { it[MIX_COUNTER_KEY] ?: 0 }
    val colorStyleFlow: Flow<Int> = dataStore.data.map { it[COLOR_STYLE_KEY] ?: COLOR_STYLE_DUO_MODE }
    /** Valor realmente persistido (null si nunca eligió estilo). Para la migración a Duo Mode. */
    val storedColorStyleFlow: Flow<Int?> = dataStore.data.map { it[COLOR_STYLE_KEY] }
    val duoModeMigrationPromptedFlow: Flow<Boolean> = dataStore.data.map { it[DUO_MODE_MIGRATION_PROMPTED_KEY] ?: false }
    val appLanguageFlow: Flow<String> = dataStore.data.map { it[APP_LANGUAGE_KEY] ?: "device" }
    val autoProcessFlow: Flow<Boolean> = dataStore.data.map { it[AUTO_PROCESS_KEY] ?: true }
    val noteImagesEnabledFlow: Flow<Boolean> = dataStore.data.map { it[NOTE_IMAGES_ENABLED_KEY] ?: false }
    val mySpaceIntroSeenFlow: Flow<Boolean> = dataStore.data.map { it[MYSPACE_INTRO_SEEN_KEY] ?: false }
    val readingFontFlow: Flow<Int> = dataStore.data.map { it[READING_FONT_KEY] ?: 0 }
    val mySpaceFontFlow: Flow<Int> = dataStore.data.map { it[MYSPACE_FONT_KEY] ?: 0 }
    val profileAvatarPathFlow: Flow<String?> = dataStore.data.map { it[PROFILE_AVATAR_PATH_KEY] }

    // --- Key rotation flags ---
    val keyRotationEnabledFlow: Flow<Boolean> = dataStore.data.map { it[KEY_ROTATION_ENABLED] ?: false }
    val alphaUnlockedFlow: Flow<Boolean> = dataStore.data.map { it[ALPHA_UNLOCKED] ?: false }


    /**
     * Native picker: default ON desde 2.2. Para usuarios que actualizan desde
     * versiones anteriores, forzamos la activación una sola vez vía
     * NATIVE_PICKER_MIGRATED_KEY. Si el usuario después lo desactiva
     * manualmente (saveNativePicker), el flag queda seteado y respetamos su
     * elección.
     */
    val nativePickerFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        val migrated = prefs[NATIVE_PICKER_MIGRATED_KEY] ?: false
        if (!migrated) {
            true
        } else {
            prefs[NATIVE_PICKER_KEY] ?: true
        }
    }

    val aiChatTooltipShownFlow: Flow<Boolean> = dataStore.data.map { it[AI_CHAT_TOOLTIP_SHOWN_KEY] ?: false }
    val binotTabPermissionPromptedFlow: Flow<Boolean> = dataStore.data.map { it[BINOT_TAB_PERMISSION_PROMPTED_KEY] ?: false }

    // ============================================================
    // Setters — API keys (nuevos, listas)
    // ============================================================

    suspend fun saveGeminiApiKeys(keys: List<String>) {
        dataStore.edit { prefs ->
            prefs[GEMINI_API_KEYS] = joinKeys(keys)
            // Limpiamos la key singular vieja para evitar duplicaciones
            // cuando el user guarda desde la UI nueva.
            prefs.remove(API_KEY)
        }
    }

    suspend fun saveGroqApiKeys(keys: List<String>) {
        dataStore.edit { prefs ->
            prefs[GROQ_API_KEYS] = joinKeys(keys)
            prefs.remove(GROQ_API_KEY)
        }
    }

    // --- Retrocompat: los setters viejos guardan lista de 1. ---

    suspend fun saveGeminiApiKey(key: String) = saveGeminiApiKeys(listOf(key))
    suspend fun saveGroqApiKey(key: String) = saveGroqApiKeys(listOf(key))

    // ============================================================
    // Setters — key rotation
    // ============================================================

    suspend fun saveKeyRotationEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_ROTATION_ENABLED] = enabled }
    }

    suspend fun saveAlphaUnlocked(enabled: Boolean) {
        dataStore.edit { it[ALPHA_UNLOCKED] = enabled }
    }

    // ============================================================
    // Setters — resto
    // ============================================================

    suspend fun saveUserName(name: String) {
        dataStore.edit { it[USER_NAME_KEY] = name }
    }

    suspend fun saveProfileAvatarPath(path: String?) {
        dataStore.edit { prefs ->
            if (path.isNullOrBlank()) prefs.remove(PROFILE_AVATAR_PATH_KEY)
            else prefs[PROFILE_AVATAR_PATH_KEY] = path
        }
    }

    suspend fun saveThemeMode(mode: Int) {
        dataStore.edit { prefs ->
            when (mode) {
                // compat: 3 y 4 eran modos completos en versiones anteriores
                3 -> {
                    prefs[THEME_MODE_KEY] = 2
                    prefs[AMOLED_ENABLED_KEY] = true
                }
                4 -> {
                    prefs[THEME_MODE_KEY] = 1
                    prefs[DESERT_ENABLED_KEY] = true
                }
                else -> prefs[THEME_MODE_KEY] = mode.coerceIn(0, 2)
            }
        }
    }

    suspend fun saveAmoledEnabled(enabled: Boolean) {
        dataStore.edit { it[AMOLED_ENABLED_KEY] = enabled }
    }

    suspend fun saveDesertEnabled(enabled: Boolean) {
        dataStore.edit { it[DESERT_ENABLED_KEY] = enabled }
    }

    suspend fun saveRecordMode(mode: Int) {
        dataStore.edit { it[RECORD_MODE_KEY] = mode }
    }

    suspend fun saveAiProvider(provider: Int) {
        dataStore.edit { it[AI_PROVIDER_KEY] = provider.coerceIn(0, 2) }
    }

    suspend fun saveAiProcessingMode(mode: Int) {
        dataStore.edit { it[AI_PROCESSING_MODE_KEY] = mode.coerceIn(0, 1) }
    }

    suspend fun saveLocalLlmTier(tier: Int) {
        dataStore.edit { it[LOCAL_LLM_TIER_KEY] = tier.coerceIn(0, 2) }
    }

    suspend fun saveLocalWhisperEnabled(enabled: Boolean) {
        dataStore.edit { it[LOCAL_WHISPER_ENABLED_KEY] = enabled }
    }

    suspend fun saveLocalFallbackEnabled(enabled: Boolean) {
        dataStore.edit { it[LOCAL_FALLBACK_KEY] = enabled }
    }

    suspend fun wasLocalWhisperOfferShown(noteId: Int): Boolean {
        val stored = dataStore.data.first()[LOCAL_WHISPER_OFFERED_KEY].orEmpty()
        return stored.split(',').any { it.trim() == noteId.toString() }
    }

    suspend fun markLocalWhisperOfferShown(noteId: Int) {
        dataStore.edit { prefs ->
            val list = prefs[LOCAL_WHISPER_OFFERED_KEY].orEmpty()
                .split(',').map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
            if (noteId.toString() !in list) list.add(noteId.toString())
            prefs[LOCAL_WHISPER_OFFERED_KEY] = list.takeLast(500).joinToString(",")
        }
    }

    suspend fun saveLocalWhisperSize(size: Int) {
        dataStore.edit { it[LOCAL_WHISPER_SIZE_KEY] = size.coerceIn(0, 2) }
    }

    suspend fun saveAiLanguage(language: String) {
        dataStore.edit { it[AI_LANGUAGE_KEY] = language }
    }

    suspend fun saveAiTask(task: Int) {
        dataStore.edit { it[AI_TASK_KEY] = task }
    }

    suspend fun saveAiFormat(format: Int) {
        dataStore.edit { it[AI_FORMAT_KEY] = format }
    }

    suspend fun saveBackgroundRecording(enabled: Boolean) {
        dataStore.edit { it[BACKGROUND_RECORDING_KEY] = enabled }
    }

    /** Apaga el texto en vivo (alpha) una sola vez; si el usuario lo quiere, lo activa a mano después. */
    suspend fun enforceLiveTranscriptAlphaOffOnce() {
        dataStore.edit { prefs ->
            if (prefs[LIVE_TRANSCRIPT_ALPHA_RESET] != true) {
                prefs[LIVE_TRANSCRIPT_KEY] = false
                prefs[LIVE_TRANSCRIPT_ALPHA_RESET] = true
            }
        }
    }

    suspend fun saveLiveTranscript(enabled: Boolean) {
        dataStore.edit { it[LIVE_TRANSCRIPT_KEY] = enabled }
    }

    suspend fun saveAutoCompressionMode(mode: Int) {
        dataStore.edit { it[AUTO_COMPRESSION_MODE_KEY] = mode.coerceIn(0, 2) }
    }

    /**
     * Persiste la elección del native picker y marca la migración como hecha.
     */
    suspend fun saveNativePicker(enabled: Boolean) {
        dataStore.edit {
            it[NATIVE_PICKER_KEY] = enabled
            it[NATIVE_PICKER_MIGRATED_KEY] = true
        }
    }

    /**
     * Migración one-time: activa el native picker para todos los usuarios
     * existentes. Idempotente.
     */
    suspend fun migrateNativePickerIfNeeded() {
        dataStore.edit { prefs ->
            val alreadyMigrated = prefs[NATIVE_PICKER_MIGRATED_KEY] ?: false
            if (!alreadyMigrated) {
                prefs[NATIVE_PICKER_KEY] = true
                prefs[NATIVE_PICKER_MIGRATED_KEY] = true
            }
        }
    }

    suspend fun saveColorStyle(style: Int) {
        dataStore.edit { it[COLOR_STYLE_KEY] = style.coerceIn(0, COLOR_STYLE_DUO_MODE) }
    }

    /**
     * Onboarding de usuario nuevo: guarda el nombre y marca la migración a Duo
     * Mode como resuelta en una sola transacción (evita que el modal de
     * migración aparezca para usuarios recién instalados).
     */
    suspend fun saveUserNameAndMarkDuoMigrationPrompted(name: String) {
        dataStore.edit { prefs ->
            prefs[USER_NAME_KEY] = name
            prefs[DUO_MODE_MIGRATION_PROMPTED_KEY] = true
        }
    }

    /**
     * Resuelve la elección única de tema para usuarios existentes:
     * - switchToDuo = true: persiste Duo Mode (índice 7).
     * - switchToDuo = false: conserva el estilo guardado; si nunca hubo uno,
     *   persiste el default histórico (Tonal Spot, índice 0).
     */
    suspend fun completeDuoModeMigration(switchToDuo: Boolean) {
        dataStore.edit { prefs ->
            if (switchToDuo) {
                prefs[COLOR_STYLE_KEY] = COLOR_STYLE_DUO_MODE
            } else if (prefs[COLOR_STYLE_KEY] == null) {
                prefs[COLOR_STYLE_KEY] = COLOR_STYLE_LEGACY_DEFAULT
            }
            prefs[DUO_MODE_MIGRATION_PROMPTED_KEY] = true
        }
    }

    suspend fun incrementMixCounter(): Int {
        var result = 0
        dataStore.edit { prefs ->
            result = ((prefs[MIX_COUNTER_KEY] ?: 0) + 1) % 1000
            prefs[MIX_COUNTER_KEY] = result
        }
        return result
    }

    suspend fun resetMixCounter() {
        dataStore.edit { it[MIX_COUNTER_KEY] = 0 }
    }

    val blurEnabledFlow: Flow<Boolean> = dataStore.data.map { it[BLUR_ENABLED_KEY] ?: true }

    suspend fun saveBlurEnabled(enabled: Boolean) {
        dataStore.edit { it[BLUR_ENABLED_KEY] = enabled }
    }

    val reduceMotionFlow: Flow<Boolean> = dataStore.data.map { it[REDUCE_MOTION_KEY] ?: false }

    suspend fun saveReduceMotion(enabled: Boolean) {
        dataStore.edit { it[REDUCE_MOTION_KEY] = enabled }
    }

    suspend fun saveAppLanguage(lang: String) {
        dataStore.edit { it[APP_LANGUAGE_KEY] = lang }
    }

    suspend fun saveAutoProcess(enabled: Boolean) {
        dataStore.edit { it[AUTO_PROCESS_KEY] = enabled }
    }

    suspend fun saveNoteImagesEnabled(enabled: Boolean) {
        dataStore.edit { it[NOTE_IMAGES_ENABLED_KEY] = enabled }
    }

    suspend fun saveReadingFont(mode: Int) {
        dataStore.edit { it[READING_FONT_KEY] = mode.coerceIn(0, 2) }
    }

    suspend fun saveMySpaceFont(index: Int) {
        dataStore.edit { it[MYSPACE_FONT_KEY] = index.coerceIn(0, 6) }
    }

    suspend fun saveMySpaceIntroSeen(seen: Boolean) {
        dataStore.edit { it[MYSPACE_INTRO_SEEN_KEY] = seen }
    }

    suspend fun saveAiChatTooltipShown(shown: Boolean) {
        dataStore.edit { it[AI_CHAT_TOOLTIP_SHOWN_KEY] = shown }
    }

    suspend fun saveBinotTabPermissionPrompted(shown: Boolean) {
        dataStore.edit { it[BINOT_TAB_PERMISSION_PROMPTED_KEY] = shown }
    }
}