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
        maxTokens: Int
    ): String? = withContext(Dispatchers.IO) {
        engineMutex.withLock {
            if (!isModelDownloaded(fileName)) {
                throw IllegalStateException("Local model not downloaded: $fileName")
            }
            val path = File(modelsDir(), fileName).absolutePath
            val contextSize = if (fileName.contains("350M")) 2048 else 4096
            val model = ensureLlama(path, contextSize)
            val threads = Runtime.getRuntime().availableProcessors().coerceIn(2, 6)
            val result = Llama.complete(model, userPrompt, systemPrompt, maxTokens)
            result.text.trim().takeIf { it.isNotEmpty() }
        }
    }

    private suspend fun ensureLlama(path: String, contextSize: Int): LlamaModel {
        val current = llmModel
        if (current != null && llmPath == path && llmContextSize == contextSize) return current
        if (current != null) {
            try { Llama.releaseModel(current) } catch (_: Exception) {}
            llmModel = null
            llmPath = null
        }
        val threads = Runtime.getRuntime().availableProcessors().coerceIn(2, 6)
        val config = LlamaConfig(contextSize = contextSize, threads = threads, gpuLayers = 0)
        val loaded = Llama.loadModel(path, config)
        llmModel = loaded
        llmPath = path
        llmContextSize = contextSize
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
            try {
                decodeToWav16kMono(source, wav)
                val threads = Runtime.getRuntime().availableProcessors().coerceIn(2, 6)
                val cfg = WhisperConfig(
                    language = language?.takeIf { it.isNotBlank() } ?: "auto",
                    threads = threads
                )
                val res = Whisper.transcribe(model, wav.absolutePath, cfg)
                res.text.trim().takeIf { it.isNotEmpty() }
            } finally {
                try { wav.delete() } catch (_: Exception) {}
            }
        }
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
