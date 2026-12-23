package com.obinot.core.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

object GeminiModels {
    const val FLASH_LITE = "gemini-3.5-flash-lite"
    const val FLASH = "gemini-3.8-flash"
}

object GroqModels {
    const val GPT_OSS_20B = "openai/gpt-oss-20b"
    const val GPT_OSS_120B = "openai/gpt-oss-120b"
    const val WHISPER = "whisper-large-v3-turbo"
}

@Serializable
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null,
    val tools: List<GeminiTool>? = null
)

@Serializable
data class GeminiTool(
    val functionDeclarations: List<GeminiFunctionDeclaration>
)

@Serializable
data class GeminiFunctionDeclaration(
    val name: String,
    val description: String,
    val parameters: JsonElement? = null
)

@Serializable
data class GeminiFunctionCall(
    val name: String,
    val args: JsonObject? = null
)

@Serializable
data class Content(
    val parts: List<Part>
)

@Serializable
data class Part(
    val text: String? = null,
    val fileData: FileData? = null,
    val functionCall: GeminiFunctionCall? = null
)

@Serializable
data class FileData(
    val mimeType: String,
    val fileUri: String
)

@Serializable
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null,
    val error: GeminiError? = null
)

@Serializable
data class Candidate(
    val content: Content? = null
)

@Serializable
data class GeminiError(
    val message: String? = null
)

@Serializable
data class UploadResponse(
    val file: GeminiFile? = null,
    val error: GeminiError? = null
)

@Serializable
data class GeminiFile(
    val name: String,
    val uri: String,
    val mimeType: String,
    val state: String
)

@Serializable
data class GroqChatRequest(
    val model: String,
    val messages: List<GroqMessage>,
    val tools: List<GroqTool>? = null
)

@Serializable
data class GroqTool(
    val type: String = "function",
    val function: GroqFunctionDefinition
)

@Serializable
data class GroqFunctionDefinition(
    val name: String,
    val description: String,
    val parameters: JsonObject
)

@Serializable
data class GroqMessage(
    val role: String,
    val content: String? = null,
    @SerialName("tool_calls") val toolCalls: List<GroqToolCall>? = null
)

@Serializable
data class GroqToolCall(
    val id: String? = null,
    val type: String? = null,
    val function: GroqFunctionCall? = null
)

@Serializable
data class GroqFunctionCall(
    val name: String,
    val arguments: String? = null
)

@Serializable
data class GroqChatResponse(
    val choices: List<GroqChoice>? = null
)

@Serializable
data class GroqChoice(
    val message: GroqMessage? = null
)

@Serializable
data class GroqAudioResponse(
    val text: String? = null
)

@Serializable
data class GithubRelease(
    val tag_name: String,
    val name: String? = null,
    val body: String? = null,
    val html_url: String? = null,
    val assets: List<GithubAsset>? = null,
    val published_at: String? = null
)

@Serializable
data class GithubAsset(
    val name: String? = null,
    val content_type: String? = null,
    val browser_download_url: String? = null
)

/**
 * Elige el asset Android correcto de un release de GitHub.
 * Los releases también adjuntan el .ipa de iOS (a veces primero): hay que
 * filtrar por extensión/mime .apk para no descargar un IPA como si fuera APK.
 */
fun GithubRelease.androidApkAsset(): GithubAsset? {
    val candidates = assets.orEmpty().filter { a ->
        val url = a.browser_download_url ?: return@filter false
        val name = a.name ?: url.substringAfterLast('/').substringBefore('?')
        val lower = name.lowercase()
        val isIos = lower.endsWith(".ipa") || lower.contains("ios") || lower.contains("-ios")
        val isApk = lower.endsWith(".apk") ||
            a.content_type == "application/vnd.android.package-archive"
        isApk && !isIos
    }
    return candidates.firstOrNull { (it.name ?: it.browser_download_url.orEmpty()).contains("obinot", ignoreCase = true) }
        ?: candidates.firstOrNull()
}

fun GithubRelease.androidApkUrl(): String? = androidApkAsset()?.browser_download_url
