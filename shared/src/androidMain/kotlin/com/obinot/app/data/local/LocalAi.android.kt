package com.obinot.app.data.local

import android.app.ActivityManager
import android.content.Context
import android.media.MediaCodec
import android.media.MediaFormat
import android.media.MediaExtractor
import android.os.Build
import com.obinot.app.platform.AndroidAppContext
import dev.ffmpegkit.llama.Llama
import dev.ffmpegkit.llama.LlamaConfig
import dev.ffmpegkit.llama.LlamaModel
import dev.ffmpegkit.whisper.Whisper
import dev.ffmpegkit.whisper.WhisperConfig
import dev.ffmpegkit.whisper.WhisperModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteBuffer
import java.nio.ByteOrder

actual object LocalAiEngine {

    private const val MIN_MODEL_BYTES = 1_000_000L
    private val engineMutex = Mutex()

    private var llmModel: LlamaModel? = null
    private var llmPath: String? = null
    private var llmContextSize: Int = 0
    private var llmTemperature: Float = -1f
    private var whisperModel: WhisperModel? = null
    private var whisperPath: String? = null

    private fun ctx(): Context =
        AndroidAppContext.appContext ?: error("Local AI is not ready yet")

    actual val supported: Boolean
        get() = Build.SUPPORTED_ABIS?.contains("arm64-v8a") == true

    actual val deviceRamGb: Float
        get() {
            return try {
                val am = ctx().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                val info = ActivityManager.MemoryInfo()
                am.getMemoryInfo(info)
                info.totalMem / (1024f * 1024f * 1024f)
            } catch (_: Exception) {
                0f
            }
        }

    actual val deviceCpuCores: Int
        get() = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)

    /** Núcleos de alto rendimiento (big/prime) leídos de las frecuencias máximas de cada CPU. */
    actual val devicePerfCores: Int
        get() {
            return try {
                val freqs = (0 until 32).mapNotNull { i ->
                    val f = File("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq")
                    if (!f.exists()) return@mapNotNull null
                    f.readText().trim().toLongOrNull()
                }.filter { it > 0L }
                if (freqs.isEmpty()) return deviceCpuCores
                val max = freqs.max()
                // Los núcleos de rendimiento suelen compartir la frecuencia tope
                // (mientras los little quedan bastante por debajo).
                freqs.count { it >= (max * 0.85).toLong() }.coerceAtLeast(1)
            } catch (_: Exception) {
                deviceCpuCores
            }
        }

    actual val deviceIsLowRam: Boolean
        get() = try {
            val am = ctx().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            am.isLowRamDevice
        } catch (_: Exception) { false }

    actual val deviceHasNpu: Boolean
        get() = try {
            ctx().packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_NEURAL_PROCESSING_UNIT)
        } catch (_: Exception) { false }

    actual fun trimMemory(releaseModels: Boolean) {
        if (!releaseModels) return
        // No bloquear si hay una inferencia en curso: solo liberar en reposo.
        if (!engineMutex.tryLock()) return
        try {
            llmModel?.let { runCatching { Llama.releaseModel(it) } }
            llmModel = null; llmPath = null; llmContextSize = 0; llmTemperature = -1f
            whisperModel?.let { runCatching { Whisper.releaseModel(it) } }
            whisperModel = null; whisperPath = null
        } finally {
            engineMutex.unlock()
        }
    }

    actual val deviceSocName: String
        get() {
            val raw = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL else Build.HARDWARE
            } catch (_: Exception) { "" }
            val s = raw?.takeIf { it.isNotBlank() } ?: "CPU"
            return when {
                s.equals("s5e8825", true) -> "Exynos 1280"
                s.equals("s5e8835", true) -> "Exynos 1380"
                s.equals("s5e8845", true) -> "Exynos 1480"
                s.equals("s5e8855", true) -> "Exynos 1580"
                s.equals("s5e9925", true) -> "Exynos 2200"
                s.equals("s5e9945", true) -> "Exynos 2400"
                s.equals("s5e9965", true) -> "Exynos 2500"
                else -> s.uppercase()
            }
        }

    /** Puntuación combinada de RAM + CPU/SoC (0 = gama baja, 5+ = gama alta). */
    private fun deviceScore(): Int {
        val ram = deviceRamGb
        val cores = deviceCpuCores
        val perf = devicePerfCores
        val soc = (try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL else Build.HARDWARE
        } catch (_: Exception) { "" }).lowercase()
        var score = 0
        if (deviceIsLowRam) score -= 2
        if (ram >= 8f) score += 2 else if (ram >= 6f) score += 1
        if (cores >= 8) score += 1
        when {
            perf >= 4 -> score += 2          // 4+ núcleos grandes (flagship / high-end)
            perf <= 2 -> score -= 1          // 2 grandes + 6 little (gama baja/media-baja)
        }
        if (soc.startsWith("sm8") || soc.contains("tensor g") || soc.startsWith("s5e99") ||
            soc.startsWith("mt69")) {
            score += 2
        } else if (soc.startsWith("sm7") || soc.startsWith("s5e88") || soc.startsWith("mt68")) {
            score += 1
        }
        return score
    }

    actual fun recommendedLlmTierIndex(): Int {
        // Los modelos chicos (230M/350M) no daban respuestas coherentes: el
        // piso es LFM2.5 1.2B QAD. 2.6B es un modelo de razonamiento (gasta
        // ~1.000+ tokens pensando), así que solo se recomienda en equipos de
        // gama alta: 4+ núcleos grandes y RAM suficiente (totalMem real suele
        // reportar ~0,5 GB menos que la nominal).
        val score = deviceScore()
        val ram = deviceRamGb
        fun fits(tier: LocalLlmTier): Boolean = ram <= 0f || ram + 0.5f >= tier.minRamGb
        return when {
            // Gama alta 8 GB+: LFM2.5 2.6B (razonamiento).
            score >= 6 && fits(LocalLlmTier.CAPABLE) -> LocalLlmTier.CAPABLE.index
            // Gama media 6 GB+: Qwen3.5 2B; no se recomienda en 4-5 GB.
            score >= 3 && fits(LocalLlmTier.BALANCED) -> LocalLlmTier.BALANCED.index
            else -> LocalLlmTier.LIGHT.index
        }
    }

    actual fun recommendedWhisperSizeIndex(): Int = when {
        deviceScore() >= 5 -> LocalWhisperSize.HIGH.index
        deviceScore() >= 3 -> LocalWhisperSize.MID.index
        else -> LocalWhisperSize.LOW.index
    }

    /**
     * Hilos para el LLM: solo núcleos grandes. En big.LITTLE cada token hace
     * barrera entre hilos: si un hilo cae en un little, los grandes esperan y
     * el modelo va mucho más lento (y calienta más).
     */
    private fun llmThreads(): Int = devicePerfCores.coerceIn(2, 4)

    /** Hilos para Whisper: igual criterio, núcleos de rendimiento. */
    private fun whisperThreads(): Int = devicePerfCores.coerceIn(2, 4)

    private fun modelsDir(): File = File(ctx().filesDir, "models").apply { mkdirs() }

    actual fun isModelDownloaded(fileName: String): Boolean {
        return try {
            val f = File(modelsDir(), fileName)
            f.exists() && f.length() >= MIN_MODEL_BYTES
        } catch (_: Exception) {
            false
        }
    }

    actual suspend fun downloadModel(
        url: String,
        fileName: String,
        onProgress: (Float) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        val dir = modelsDir()
        val dest = File(dir, fileName)
        val part = File(dir, "$fileName.part")
        if (dest.exists() && dest.length() >= MIN_MODEL_BYTES) {
            onProgress(1f)
            return@withContext true
        }
        var conn: HttpURLConnection? = null
        return@withContext try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 30_000
                readTimeout = 60_000
                setRequestProperty("User-Agent", "Obinot/3.1")
            }
            var code = conn!!.responseCode
            if (code in 300..399) {
                val loc = conn!!.getHeaderField("Location")
                if (!loc.isNullOrBlank()) {
                    conn!!.disconnect()
                    conn = (URL(loc).openConnection() as HttpURLConnection).apply {
                        instanceFollowRedirects = true
                        connectTimeout = 30_000
                        readTimeout = 60_000
                        setRequestProperty("User-Agent", "Obinot/3.1")
                    }
                    code = conn!!.responseCode
                }
            }
            if (code != 200) return@withContext false
            val total = conn!!.contentLengthLong
            part.delete()
            var written = 0L
            var lastReport = 0L
            conn!!.inputStream.use { input ->
                FileOutputStream(part).use { out ->
                    val buf = ByteArray(256 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n == -1) break
                        out.write(buf, 0, n)
                        written += n
                        if (total > 0) {
                            val now = System.currentTimeMillis()
                            if (now - lastReport > 250) {
                                lastReport = now
                                onProgress((written.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                    out.flush()
                }
            }
            if (part.length() < MIN_MODEL_BYTES) {
                part.delete()
                return@withContext false
            }
            if (dest.exists()) dest.delete()
            val ok = part.renameTo(dest)
            if (ok) onProgress(1f)
            ok
        } catch (_: Exception) {
            try { part.delete() } catch (_: Exception) {}
            false
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    actual fun deleteModel(fileName: String) {
        try {
            File(modelsDir(), fileName).delete()
        } catch (_: Exception) {
        }
    }

    actual suspend fun generateLlm(
        fileName: String,
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int,
        temperature: Float?
    ): String? = withContext(Dispatchers.IO) {
        engineMutex.withLock {
            if (!isModelDownloaded(fileName)) {
                throw IllegalStateException("Local model not downloaded: $fileName")
            }
            val path = File(modelsDir(), fileName).absolutePath
            // Contexto reducido en modelos pequeños: menos RAM y menos tiempo por token.
            val contextSize = when {
                fileName.contains("2.6B") || fileName.contains("Qwen") -> 3072
                else -> 4096
            }
            val temp = LocalOutput.snapTemperature(temperature)
            val model = ensureLlama(path, contextSize, temp)
            val wanted = maxTokens.coerceIn(32, 2400)
            // Recorta prompts que no quepan en el contexto del modelo local.
            val maxPromptChars = ((contextSize - wanted - 96).coerceAtLeast(192)) * 3
            var sys = systemPrompt
            var usr = userPrompt
            if (sys.length + usr.length > maxPromptChars) {
                // En los chats el contexto de la nota (título/resumen/texto) va al
                // FINAL del system prompt: cortar solo por delante lo dejaba vacío.
                // Preservamos inicio (instrucciones) + final (nota) del system.
                val sysBudget = (maxPromptChars * 0.78).toInt().coerceAtLeast(192)
                if (sys.length > sysBudget) {
                    val head = (sysBudget * 0.35).toInt().coerceAtLeast(1)
                    val tail = (sysBudget - head - 1).coerceAtLeast(1)
                    sys = sys.take(head) + "…" + sys.takeLast(tail)
                }
                val userBudget = (maxPromptChars - sys.length).coerceAtLeast(64)
                if (usr.length > userBudget) {
                    val head = (userBudget * 0.6).toInt()
                    val tail = userBudget - head - 2
                    usr = usr.take(head) + "…" + if (tail > 0) usr.takeLast(tail) else ""
                }
            }
            // Aprovecha el contexto restante para la salida sin recortar
            // información con un límite artificial demasiado bajo.
            val estPromptTokens = (sys.length + usr.length) / 3 + 24
            val safeMax = minOf(wanted, contextSize - estPromptTokens - 16).coerceAtLeast(64)
            val result = Llama.complete(model, usr, sys, safeMax)
            result.text.trim().takeIf { it.isNotEmpty() }
        }
    }

    private suspend fun ensureLlama(path: String, contextSize: Int, temperature: Float): LlamaModel {
        val current = llmModel
        if (current != null && llmPath == path && llmContextSize == contextSize &&
            kotlin.math.abs(llmTemperature - temperature) < 0.01f) return current
        if (current != null) {
            try { Llama.releaseModel(current) } catch (_: Exception) {}
            llmModel = null
            llmPath = null
        }
        // Muestreo según tarea. Liquid recomienda temp 0.1 y top_k 50 para
        // LFM2.5 (el AAR no expone repeat_penalty/min_p). Tareas deterministas
        // (análisis, resumen, títulos) usan 0.1; el chat usa 0.3.
        val deterministic = temperature <= 0.15f
        val config = LlamaConfig(
            contextSize,
            llmThreads(),
            0,
            temperature,
            if (deterministic) 0.95f else 0.9f,
            50,
            42
        )
        val loaded = Llama.loadModel(path, config)
        llmModel = loaded
        llmPath = path
        llmContextSize = contextSize
        llmTemperature = temperature
        return loaded
    }

    actual suspend fun transcribeAudio(
        fileName: String,
        audioPath: String,
        language: String?
    ): String? = withContext(Dispatchers.IO) {
        engineMutex.withLock {
            if (!isModelDownloaded(fileName)) {
                throw IllegalStateException("Local whisper model not downloaded: $fileName")
            }
            val modelPath = File(modelsDir(), fileName).absolutePath
            val model = ensureWhisper(modelPath)
            val source = File(audioPath)
            if (!source.exists() || source.length() == 0L) {
                throw IllegalArgumentException("Audio file is empty: $audioPath")
            }
            // whisper-android decodifica WAV/MP3/FLAC; los audios de la app son
            // MP4/AAC, así que los pasamos a WAV 16 kHz mono con MediaCodec.
            val wav = File(ctx().cacheDir, "whisper_${System.nanoTime()}.wav")
            LocalAiState.whisperProgress.value = 0f
            try {
                decodeToWav16kMono(source, wav)
                val threads = whisperThreads()
                // Si la app no fijó idioma (p. ej. "device" sin mapear), usar el
                // locale del teléfono en vez de "auto": la autodetección corre
                // un paso extra por bloque y puede fallar en bloques cortos.
                val lang = language?.takeIf { it.isNotBlank() }
                    ?: java.util.Locale.getDefault().language.takeIf { it.isNotBlank() && it != "und" }
                    ?: "auto"
                val cfg = WhisperConfig(
                    language = lang,
                    threads = threads,
                    printTimestamps = false
                )
                transcribeWavChunked(model, wav, cfg).trim().takeIf { it.isNotEmpty() }
            } finally {
                LocalAiState.whisperProgress.value = null
                try { wav.delete() } catch (_: Exception) {}
            }
        }
    }

    /**
     * Transcribe un WAV 16 kHz mono por bloques de 30 s:
     * - reporta progreso real (LocalAiState.whisperProgress),
     * - permite cancelar entre bloques (ensureActive),
     * - salta bloques casi silenciosos (VAD por energía) para ahorrar CPU.
     */
    private suspend fun transcribeWavChunked(model: WhisperModel, wav: File, cfg: WhisperConfig): String {
        val totalBytes = wav.length() - 44L
        if (totalBytes <= 0L) return ""
        val chunkBytes = 16_000 * 2 * 30 // 30 s, PCM16 mono
        val chunks = ((totalBytes + chunkBytes - 1) / chunkBytes).toInt().coerceAtLeast(1)
        val header = ByteArray(44)
        RandomAccessFile(wav, "r").use { raf ->
            raf.readFully(header)
            if (chunks == 1) {
                LocalAiState.whisperProgress.value = 0.4f
                kotlinx.coroutines.currentCoroutineContext().ensureActive()
                val res = Whisper.transcribe(model, wav.absolutePath, cfg)
                LocalAiState.whisperProgress.value = 1f
                return res.text.trim()
            }
            val texts = StringBuilder()
            val outTmp = File(ctx().cacheDir, "whisper_chunk_${System.nanoTime()}.wav")
            try {
                for (i in 0 until chunks) {
                    kotlinx.coroutines.currentCoroutineContext().ensureActive()
                    val start = i.toLong() * chunkBytes
                    val len = minOf(chunkBytes.toLong(), totalBytes - start).toInt()
                    if (len <= 1) break
                    val pcm = ByteArray(len)
                    raf.seek(44L + start)
                    raf.readFully(pcm, 0, len)
                    // VAD simple: si el bloque no tiene voz, no gastar CPU.
                    if (hasVoice(pcm)) {
                        val h = header.copyOf()
                        val bb = java.nio.ByteBuffer.wrap(h).order(java.nio.ByteOrder.LITTLE_ENDIAN)
                        bb.putInt(4, 36 + len)
                        bb.putInt(40, len)
                        java.io.FileOutputStream(outTmp).use { out ->
                            out.write(h)
                            out.write(pcm)
                        }
                        val res = Whisper.transcribe(model, outTmp.absolutePath, cfg)
                        val t = res.text.trim()
                        if (t.isNotEmpty()) {
                            if (texts.isNotEmpty()) texts.append(' ')
                            texts.append(t)
                        }
                    }
                    LocalAiState.whisperProgress.value = (i + 1).toFloat() / chunks.toFloat()
                }
            } finally {
                try { outTmp.delete() } catch (_: Exception) {}
            }
            return texts.toString()
        }
    }

    /**
     * VAD por energía en frames de 20 ms (16 kHz mono PCM16 = 640 bytes).
     *
     * Un bloque de 30 s cuenta como voz si al menos el 4 % de sus frames supera
     * RMS 0.004 (~-48 dBFS). El umbral anterior (RMS global 0.0015, ~-56 dBFS)
     * quedaba por debajo del piso de ruido típico de un micrófono de teléfono,
     * así que casi ningún bloque se saltaba; los bloques de ruido además
     * disparan el fallback de temperatura de whisper.cpp (hasta 5 pasadas).
     */
    private fun hasVoice(pcm: ByteArray): Boolean {
        val frameBytes = 640
        val frames = pcm.size / frameBytes
        if (frames <= 0) return false
        val samplesPerFrame = frameBytes / 2
        var voiced = 0
        for (f in 0 until frames) {
            val start = f * frameBytes
            var sum = 0.0
            var i = start
            val end = start + frameBytes
            while (i + 1 < end) {
                val lo = pcm[i].toInt() and 0xFF
                val hi = pcm[i + 1].toInt()
                val s = ((hi shl 8) or lo).toShort().toDouble() / 32768.0
                sum += s * s
                i += 2
            }
            if (kotlin.math.sqrt(sum / samplesPerFrame) >= 0.004) voiced++
        }
        val minFrames = maxOf(1, (frames * 0.04).toInt())
        return voiced >= minFrames
    }

    private suspend fun ensureWhisper(path: String): WhisperModel {
        val current = whisperModel
        if (current != null && whisperPath == path) return current
        if (current != null) {
            try { Whisper.releaseModel(current) } catch (_: Exception) {}
            whisperModel = null
            whisperPath = null
        }
        val loaded = Whisper.loadModel(ctx(), path)
        whisperModel = loaded
        whisperPath = path
        return loaded
    }

    // ============================================================
    // Decodificación de audio a WAV 16 kHz mono (MediaCodec, sin librerías)
    // ============================================================

    private fun decodeToWav16kMono(input: File, output: File) {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        var out: BufferedOutputStream? = null
        try {
            extractor.setDataSource(input.absolutePath)
            val trackIndex = (0 until extractor.trackCount).firstOrNull { i ->
                extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
            } ?: error("No audio track in ${input.name}")
            extractor.selectTrack(trackIndex)
            val format = extractor.getTrackFormat(trackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: error("No mime")
            val sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
            val channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
            val pcmEncoding = if (format.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                format.getInteger(MediaFormat.KEY_PCM_ENCODING)
            } else 2 // ENCODING_PCM_16BIT

            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val targetRate = 16_000
            val step = sampleRate.toDouble() / targetRate.toDouble()
            val bytesPerSample = if (pcmEncoding == 4) 4 else 2 // 4 = ENCODING_PCM_FLOAT
            val frameSize = bytesPerSample * channels

            var carry = FloatArray(0)
            var carryStart = 0L          // índice absoluto (en frames) de carry[0]
            var nextChunkStart = 0L      // índice absoluto del próximo frame decodificado
            var outCount = 0L            // frames de salida ya escritos (16 kHz)
            val writeBuf = ByteArray(4096 * 2)
            var writePos = 0

            val stream = BufferedOutputStream(FileOutputStream(output))
            out = stream
            stream.write(ByteArray(44)) // header placeholder; se parchea al final

            fun flushWriteBuf() {
                if (writePos > 0) {
                    stream.write(writeBuf, 0, writePos)
                    writePos = 0
                }
            }

            fun emit(sample: Float) {
                val v = (sample.coerceIn(-1f, 1f) * 32767f).toInt().toShort()
                writeBuf[writePos++] = (v.toInt() and 0xFF).toByte()
                writeBuf[writePos++] = ((v.toInt() shr 8) and 0xFF).toByte()
                if (writePos >= writeBuf.size) flushWriteBuf()
            }

            fun drain(combined: FloatArray, base: Long, isLast: Boolean) {
                val maxAbs = base + combined.size
                while (true) {
                    val srcPos = outCount * step
                    val idx = kotlin.math.floor(srcPos).toLong()
                    if (isLast) {
                        if (idx >= maxAbs) break
                        val a = combined[(idx - base).toInt().coerceIn(0, combined.size - 1)]
                        val b = if (idx + 1 < maxAbs) combined[(idx + 1 - base).toInt().coerceIn(0, combined.size - 1)] else a
                        val frac = (srcPos - idx).toFloat()
                        emit(a * (1f - frac) + b * frac)
                        outCount++
                    } else {
                        if (idx + 1 >= maxAbs) break
                        val a = combined[(idx - base).toInt()]
                        val b = combined[(idx + 1 - base).toInt()]
                        val frac = (srcPos - idx).toFloat()
                        emit(a * (1f - frac) + b * frac)
                        outCount++
                    }
                }
            }

            fun handlePcm(raw: ByteArray, size: Int) {
                val frames = size / frameSize
                if (frames <= 0) return
                val mono = FloatArray(frames)
                for (f in 0 until frames) {
                    val baseOff = f * frameSize
                    var sum = 0f
                    for (c in 0 until channels) {
                        val off = baseOff + c * bytesPerSample
                        sum += if (bytesPerSample == 4) {
                            ByteBuffer.wrap(raw, off, 4).order(ByteOrder.LITTLE_ENDIAN).float
                        } else {
                            val lo = raw[off].toInt() and 0xFF
                            val hi = raw[off + 1].toInt()
                            ((hi shl 8) or lo).toShort().toFloat() / 32768f
                        }
                    }
                    mono[f] = sum / channels
                }
                val combined: FloatArray
                val base: Long
                if (carry.isEmpty()) {
                    combined = mono
                    base = nextChunkStart
                } else {
                    combined = FloatArray(carry.size + mono.size)
                    System.arraycopy(carry, 0, combined, 0, carry.size)
                    System.arraycopy(mono, 0, combined, carry.size, mono.size)
                    base = carryStart
                }
                nextChunkStart += frames
                drain(combined, base, isLast = false)
                // Conservar solo lo que todavía se necesita para la siguiente
                // interpolación (memoria acotada por chunk, sin PCM gigante).
                val nextSrc = kotlin.math.floor(outCount * step).toLong()
                val drop = (nextSrc - base).toInt().coerceIn(0, combined.size)
                carry = combined.copyOfRange(drop, combined.size)
                carryStart = base + drop
            }

            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var guard = 0
            while (!outputDone && guard < 4_000_000) {
                guard++
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val buf = codec.getInputBuffer(inIdx)
                        val inSize = extractor.readSampleData(buf ?: ByteBuffer.allocate(0), 0)
                        if (inSize < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            codec.queueInputBuffer(inIdx, 0, inSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }
                val outIdx = codec.dequeueOutputBuffer(info, 10_000L)
                if (outIdx >= 0) {
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && info.size > 0) {
                        val bytes = ByteArray(info.size)
                        outBuf.position(info.offset)
                        outBuf.limit(info.offset + info.size)
                        outBuf.get(bytes)
                        handlePcm(bytes, info.size)
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                }
            }
            if (nextChunkStart == 0L) error("Decoded audio is empty")
            drain(carry, carryStart, isLast = true)
            flushWriteBuf()
            stream.flush()
            stream.close()
            out = null

            val dataBytes = (outCount * 2L).toInt()
            val header = wavHeader(dataBytes, targetRate, 1, 16)
            RandomAccessFile(output, "rw").use { raf ->
                raf.seek(0)
                raf.write(header)
            }
        } finally {
            try { out?.close() } catch (_: Exception) {}
            try { codec?.stop() } catch (_: Exception) {}
            try { codec?.release() } catch (_: Exception) {}
            try { extractor.release() } catch (_: Exception) {}
        }
    }

    private fun wavHeader(dataSize: Int, sampleRate: Int, channels: Int, bitsPerSample: Int): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val totalSize = dataSize + 36
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray())
        header.putInt(totalSize)
        header.put("WAVE".toByteArray())
        header.put("fmt ".toByteArray())
        header.putInt(16)
        header.putShort(1) // PCM
        header.putShort(channels.toShort())
        header.putInt(sampleRate)
        header.putInt(byteRate)
        header.putShort(blockAlign.toShort())
        header.putShort(bitsPerSample.toShort())
        header.put("data".toByteArray())
        header.putInt(dataSize)
        return header.array()
    }
}
