package com.obinot.app.data.providers

import com.obinot.app.data.local.LocalAiState
import com.obinot.core.data.providers.ProviderCapability
import com.obinot.core.data.providers.ProviderModel
import io.ktor.client.plugins.ResponseException
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.io.IOException
import okio.Path

data class ProviderCandidate(
    val provider: AiProvider,
    val model: ProviderModel
) {
    val providerId: String get() = provider.id
    val modelId: String get() = model.id
}

/**
 * Provider + modelo que REALMENTE respondió (no el que estaba configurado).
 * [preferredProviderId] es lo que se pidió como preferido; si difiere de
 * [providerId] significa que hubo fallback/mismatch de configuración.
 */
data class ProviderUsed(
    val providerId: String,
    val providerName: String,
    val modelId: String,
    val modelName: String,
    val local: Boolean,
    val preferredProviderId: String? = null
) {
    val usedFallback: Boolean
        get() = preferredProviderId != null && preferredProviderId != providerId
}

/** Lee el provider/modelo persistido en el meta tag `<!--BINOT_META:...-->` del summary. */
fun parseProviderFromMeta(summary: String?): ProviderUsed? {
    if (summary.isNullOrBlank()) return null
    val match = Regex("<!--BINOT_META:([^>]*?)-->").find(summary) ?: return null
    val parts = match.groupValues[1].split("|")
    if (parts.size < 5) return null
    val providerId = parts[1].trim()
    val modelId = parts[2].trim()
    val providerName = parts[3].trim()
    val modelName = parts[4].trim()
    if (providerId.isBlank() || providerName.isBlank()) return null
    return ProviderUsed(
        providerId = providerId,
        providerName = providerName,
        modelId = modelId,
        modelName = modelName.ifBlank { modelId },
        local = providerId.startsWith("local"),
        preferredProviderId = null
    )
}

/**
 * Router de providers (Gemini + Groq) con rotación de keys y failover.
 *
 * ROTACIÓN DE KEYS (optimizada):
 *   - Round-robin: cada request empieza por una key distinta entre las
 *     usables, así la cuota se reparte en vez de agotar siempre la primera.
 *   - Cooldown escalonado por key: el primer 429 bloquea la key poco tiempo
 *     (respeta Retry-After si viene, si no 90 s); 429 consecutivos escalan
 *     (90 s → 5 min → 30 min → 2 h). Un éxito resetea el contador.
 *     Antes era un bloqueo fijo de 60 min, que desperdiciaba keys sanas
 *     tras un simple límite por minuto.
 *   - Las keys en cooldown van al final: si todo está bloqueado igual se
 *     intenta la que expire antes, en vez de fallar sin probar.
 *
 * PROTECCIÓN DE CUOTA:
 *   - Espaciado mínimo entre requests por provider (Gemini es el más
 *     sensible a ráfagas de RPM; títulos + procesado seguidos lo agotaban).
 *   - Un 429 nunca se reintenta sobre la misma key: se rota o se hace failover.
 *
 * El estado (cooldowns, round-robin, espaciado) vive en el companion para
 * que todos los ViewModels compartan la misma vista.
 */
class ProviderRouter(private val providers: List<AiProvider>) {

    fun candidatesFor(
        capability: ProviderCapability,
        apiKeys: Map<String, List<String>>,
        forceLocalWhisper: Boolean = false
    ): List<ProviderCandidate> {
        val isTranscription = capability == ProviderCapability.TRANSCRIPTION
        return providers
            .filter { provider ->
                when (provider.id) {
                    // Texto local solo se usa en modo Local y nunca para transcribir.
                    LocalLlmProvider.PROVIDER_ID -> !isTranscription && (
                        LocalAiState.localTextOnly || LocalAiState.fallbackReady
                        )
                    // Whisper local solo si su interruptor está activo y es transcripción.
                    LocalWhisperProvider.PROVIDER_ID -> isTranscription && (LocalAiState.whisperLocalEnabled || forceLocalWhisper)
                    else -> {
                        // En modo Local el texto no debe caer a la nube.
                        val allowedByMode = isTranscription || !LocalAiState.localTextOnly
                        allowedByMode && provider.supports(capability)
                    }
                }
            }
            .filter { provider ->
                if (!provider.requiresApiKey) true
                else apiKeys[provider.id]?.any { it.isNotBlank() } == true
            }
            .flatMap { provider ->
                provider.modelsFor(capability).map { model -> ProviderCandidate(provider, model) }
            }
    }

    /** Los del [preferredProviderId] primero; el resto conserva su orden. */
    private fun orderCandidates(
        candidates: List<ProviderCandidate>,
        preferredProviderId: String?,
        capability: ProviderCapability? = null,
        forceLocalWhisper: Boolean = false
    ): List<ProviderCandidate> {
        val ordered = if (preferredProviderId == null) candidates
        else candidates.sortedBy { if (it.providerId == preferredProviderId) 0 else 1 }
        // Whisper local manda cuando su interruptor está activo, sin importar
        // qué provider de API esté preferido.
        if (capability == ProviderCapability.TRANSCRIPTION && (LocalAiState.whisperLocalEnabled || forceLocalWhisper)) {
            val local = ordered.filter { it.providerId == LocalWhisperProvider.PROVIDER_ID }
            if (local.isNotEmpty()) {
                return local + ordered.filterNot { it.providerId == LocalWhisperProvider.PROVIDER_ID }
            }
        }
        return ordered
    }

    /**
     * Keys usables primero, rotadas round-robin; las que están en cooldown
     * al final, ordenadas por la que expira antes.
     */
    private fun orderKeys(providerId: String, keys: List<String>): List<String> {
        val clean = keys.filter { it.isNotBlank() }
        if (clean.isEmpty()) return emptyList()
        val (usable, cooling) = clean.partition { !isOnCooldown(providerId, it) }
        val rotated = if (usable.size > 1) {
            val start = nextRoundRobinIndex(providerId, usable.size)
            usable.drop(start) + usable.take(start)
        } else usable
        return rotated + cooling.sortedBy { cooldownExpiry(providerId, it) }
    }

    private suspend fun <T> runWithFallback(
        candidates: List<ProviderCandidate>,
        apiKeys: Map<String, List<String>>,
        preferredProviderId: String? = null,
        onUsed: (ProviderUsed) -> Unit = {},
        call: suspend (ProviderCandidate, String) -> T?
    ): T? {
        var lastError: Exception? = null
        for (candidate in candidates) {
            val isLocal = !candidate.provider.requiresApiKey
            val orderedKeys = if (isLocal) listOf("__local__")
                else orderKeys(candidate.providerId, apiKeys[candidate.providerId].orEmpty())
            for (key in orderedKeys) {
                try {
                    if (!isLocal) awaitSlot(candidate.providerId)
                    val result = call(candidate, key)
                    if (result != null && (result !is String || result.isNotBlank())) {
                        if (!isLocal) recordSuccess(candidate.providerId, key)
                        runCatching {
                            onUsed(
                                ProviderUsed(
                                    providerId = candidate.providerId,
                                    providerName = candidate.provider.displayName,
                                    modelId = candidate.modelId,
                                    modelName = candidate.model.displayName,
                                    local = isLocal,
                                    preferredProviderId = preferredProviderId
                                )
                            )
                        }
                        return result
                    }
                } catch (e: ResponseException) {
                    if (e.response.status.value == 429) {
                        recordRateLimit(candidate.providerId, key, retryAfterSeconds(e))
                        lastError = e
                        continue
                    }
                    if (!isRetryable(e)) throw e
                    lastError = e
                } catch (e: Exception) {
                    // Un fallo local (modelo no descargado, OOM, etc.) no debe
                    // bloquear: se intenta el siguiente candidato (p. ej. la API
                    // para transcribir si Whisper local falla).
                    if (isLocal || isRetryable(e)) {
                        lastError = e
                        continue
                    }
                    throw e
                }
            }
        }
        lastError?.let { throw it }
        return null
    }

    suspend fun generateTextWithFallback(
        capability: ProviderCapability,
        apiKeys: Map<String, List<String>>,
        systemPrompt: String,
        userPrompt: String,
        maxOutputTokens: Int? = null,
        temperature: Float? = null,
        preferredProviderId: String? = null,
        onUsed: (ProviderUsed) -> Unit = {}
    ): String? = runWithFallback(
        orderCandidates(candidatesFor(capability, apiKeys), preferredProviderId, capability),
        apiKeys,
        preferredProviderId = preferredProviderId,
        onUsed = onUsed
    ) { c, key ->
        c.provider.generateText(key, c.model, systemPrompt, userPrompt, maxOutputTokens, temperature)
    }

    suspend fun generateWithToolsWithFallback(
        capability: ProviderCapability,
        apiKeys: Map<String, List<String>>,
        systemPrompt: String,
        userPrompt: String,
        tools: List<AiToolSpec>,
        maxOutputTokens: Int? = null,
        temperature: Float? = null,
        preferredProviderId: String? = null,
        onUsed: (ProviderUsed) -> Unit = {}
    ): AiToolResponse? = runWithFallback(
        orderCandidates(candidatesFor(capability, apiKeys), preferredProviderId, capability),
        apiKeys,
        preferredProviderId = preferredProviderId,
        onUsed = onUsed
    ) { c, key ->
        c.provider.generateWithTools(key, c.model, systemPrompt, userPrompt, tools, maxOutputTokens, temperature)
    }

    suspend fun transcribeWithFallback(
        apiKeys: Map<String, List<String>>,
        audioFile: Path,
        preferredProviderId: String? = null,
        forceLocalWhisper: Boolean = false,
        onUsed: (ProviderUsed) -> Unit = {}
    ): String? = runWithFallback(
        orderCandidates(
            candidatesFor(ProviderCapability.TRANSCRIPTION, apiKeys, forceLocalWhisper),
            preferredProviderId,
            ProviderCapability.TRANSCRIPTION,
            forceLocalWhisper
        ),
        apiKeys,
        preferredProviderId = preferredProviderId,
        onUsed = onUsed
    ) { c, key ->
        c.provider.transcribe(key, c.model, audioFile)
    }

    fun firstCandidateFor(
        capability: ProviderCapability,
        apiKeys: Map<String, List<String>>,
        preferredProviderId: String? = null
    ): ProviderCandidate? =
        orderCandidates(candidatesFor(capability, apiKeys), preferredProviderId, capability).firstOrNull()

    fun usableKeyCount(providerId: String, keys: List<String>): Int =
        keys.count { !isOnCooldown(providerId, it) }

    private fun isRetryable(e: Exception): Boolean = when (e) {
        is ResponseException -> e.response.status.value in RETRYABLE_HTTP_CODES
        is IOException -> true
        else -> false
    }

    private fun retryAfterSeconds(e: ResponseException): Long? =
        e.response.headers["Retry-After"]?.trim()?.toLongOrNull()

    companion object {
        private const val TAG = "ProviderRouter"

        /** 413: otro provider puede tener límites más laxos. 429: rotar. 5xx: infra. */
        private val RETRYABLE_HTTP_CODES = setOf(413, 429, 500, 502, 503, 504)

        private val COOLDOWN_STEPS_MS = longArrayOf(
            90_000L, 5L * 60_000L, 30L * 60_000L, 2L * 60L * 60_000L
        )
        private const val MAX_RETRY_AFTER_MS = 2L * 60L * 60_000L

        /** Espaciado mínimo entre requests por provider. */
        private val MIN_SPACING_MS = mapOf("gemini" to 3_500L, "groq" to 600L)

        private data class CooldownState(val expiry: Long, val strikes: Int)

        private val stateLock = PlatformLock()
        private val cooldowns = HashMap<String, CooldownState>()
        private val strikes = HashMap<String, Int>()
        private val rrCounters = HashMap<String, Int>()
        private val slotLocks = HashMap<String, Mutex>()
        private val lastRequestAt = HashMap<String, Long>()

        private fun k(providerId: String, apiKey: String) = "$providerId::$apiKey"

        private fun nextRoundRobinIndex(providerId: String, size: Int): Int =
            stateLock.synchronized {
                val current = rrCounters[providerId] ?: 0
                rrCounters[providerId] = current + 1
                ((current % size) + size) % size
            }

        private suspend fun awaitSlot(providerId: String) {
            val spacing = MIN_SPACING_MS[providerId] ?: return
            val slot = stateLock.synchronized { slotLocks.getOrPut(providerId) { Mutex() } }
            slot.withLock {
                val wait = stateLock.synchronized {
                    (lastRequestAt[providerId] ?: 0L) + spacing - providerNowMillis()
                }
                if (wait > 0) delay(wait)
                stateLock.synchronized { lastRequestAt[providerId] = providerNowMillis() }
            }
        }

        private fun cooldownExpiry(providerId: String, apiKey: String): Long =
            stateLock.synchronized { cooldowns[k(providerId, apiKey)]?.expiry ?: 0L }

        fun isOnCooldown(providerId: String, apiKey: String): Boolean =
            stateLock.synchronized {
                val state = cooldowns[k(providerId, apiKey)] ?: return@synchronized false
                if (providerNowMillis() >= state.expiry) {
                    cooldowns.remove(k(providerId, apiKey))   // los strikes se conservan hasta un éxito
                    return@synchronized false
                }
                true
            }

        /** Marca la key en cooldown escalonado (o según Retry-After). */
        fun recordRateLimit(providerId: String, apiKey: String, retryAfterSec: Long? = null) {
            val key = k(providerId, apiKey)
            var ms = 0L
            var strike = 0
            stateLock.synchronized {
                val n = (strikes[key] ?: 0)
                strikes[key] = n + 1
                val stepMs = COOLDOWN_STEPS_MS[n.coerceAtMost(COOLDOWN_STEPS_MS.lastIndex)]
                ms = if (retryAfterSec != null && retryAfterSec > 0)
                    maxOf(retryAfterSec * 1000L, 5_000L).coerceAtMost(MAX_RETRY_AFTER_MS)
                else stepMs
                cooldowns[key] = CooldownState(providerNowMillis() + ms, n + 1)
                strike = n + 1
            }
            providerLogDebug(TAG, "Key $providerId/${apiKey.take(6)}… cooldown ${ms / 1000}s (strike $strike)")
        }

        fun recordSuccess(providerId: String, apiKey: String) {
            val key = k(providerId, apiKey)
            stateLock.synchronized {
                cooldowns.remove(key)
                strikes.remove(key)
            }
        }

        // Compat con llamadas anteriores.
        fun markOnCooldown(providerId: String, apiKey: String) = recordRateLimit(providerId, apiKey)
        fun clearCooldown(providerId: String, apiKey: String) = recordSuccess(providerId, apiKey)

        /** Providers: Gemini, Groq y los motores locales (Liquid LFM2 + Whisper). */
        fun default(): ProviderRouter = ProviderRouter(
            listOf(GeminiProvider(), GroqProvider(), LocalLlmProvider(), LocalWhisperProvider())
        )
    }
}
