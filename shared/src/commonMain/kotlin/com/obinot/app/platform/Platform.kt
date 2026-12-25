package com.obinot.app.platform

import com.obinot.app.data.NoteEntity

/**
 * Android `Context` on androidMain (actual typealias); opaque on other targets.
 * Declared abstract because the Android actuals (`Context`, `Uri`) are abstract classes.
 */
expect abstract class PlatformContext

/**
 * Android `android.net.Uri` on androidMain (actual typealias); opaque on other targets.
 * The explicit abstract `toString()` is needed because `android.net.Uri` declares it abstract
 * (expect/actual modalities must match).
 */
expect abstract class PlatformUri {
    abstract override fun toString(): String
}

/** Resolves user-facing strings without depending on Android resources. */
interface AppStrings {
    fun get(key: String, vararg args: Any?): String
}

/** Strings backed by Android string resources (other targets echo the key). */
expect fun appStrings(context: PlatformContext): AppStrings

// ------------------------------------------------------------
// Recording service (foreground service on Android)
// ------------------------------------------------------------
expect fun startRecordingService(context: PlatformContext)
expect fun stopRecordingService(context: PlatformContext)

// ------------------------------------------------------------
// Audio
// ------------------------------------------------------------

/** Duration in milliseconds of the audio file at [path] (0 when unknown). */
expect suspend fun audioDurationMs(path: String): Long

/** Absolute path of the app-internal `audio_records` directory (created if missing). */
expect fun audioRecordsDirPath(context: PlatformContext): String

class CompressedAudio(
    val outputPath: String,
    val originalSize: Long,
    val newSize: Long
)

/** Compresses the audio at [inputPath] into [outputPath]. Null when compression failed. */
expect suspend fun compressAudio(
    inputPath: String,
    outputPath: String,
    targetBitrate: Int,
    onProgress: (percent: Int) -> Unit,
    trimSilence: Boolean = false
): CompressedAudio?

/** true si la plataforma puede quitar silencios al reencodear audio (Android). */
expect val supportsAudioTrim: Boolean

/** Stateful audio player used by the result screen. */
interface AudioPlayerHandle {
    val isPlaying: Boolean
    val durationMs: Int
    val positionMs: Int
    fun play()
    fun pause()
    fun seekTo(positionMs: Int)
    fun release()
}

/** Creates a player prepared for the local file at [path]. Throws when it can't be opened. */
expect fun createAudioPlayer(path: String, onCompletion: () -> Unit): AudioPlayerHandle

/** True when running on an Android emulator (always false on iOS). */
expect fun platformIsEmulator(): Boolean

/** true si hay una red con internet disponible (solo se usa para ofrecer Whisper local offline). */
expect fun isNetworkAvailable(): Boolean

// ------------------------------------------------------------
// Files / SAF URIs
// ------------------------------------------------------------

/** Copies the content behind [uri] into `cacheDir/[fileName]`, returning its absolute path. */
expect suspend fun copyUriToCacheFile(
    context: PlatformContext,
    uri: PlatformUri,
    fileName: String
): String

/** Copies the content behind [uri] into `filesDir/audio_records/[fileName]` deleting [oldPath]. */
expect suspend fun replaceAudioFile(
    context: PlatformContext,
    uri: PlatformUri,
    fileName: String,
    oldPath: String?
): String

/** Copies the content behind [uri] into `filesDir/avatar.jpg`; returns its path or null. */
expect suspend fun saveAvatarFromUri(context: PlatformContext, uri: PlatformUri): String?

/** Metadata of a picked profile photo, used by the in-app crop dialog. */
data class AvatarSourceInfo(
    val width: Int,
    val height: Int,
    val isAnimatedGif: Boolean
)

/** Square crop rectangle in source pixels. */
data class AvatarCrop(
    val left: Int,
    val top: Int,
    val size: Int
)

/** Reads dimensions and whether the picked image is a GIF (animated-capable). */
expect suspend fun inspectAvatarSource(context: PlatformContext, uri: PlatformUri): AvatarSourceInfo?

/**
 * Saves the picked image as the profile avatar:
 * - GIF with [keepAnimatedGif] = true: copies the original bytes as `avatar.gif`
 *   preserving the animation.
 * - Otherwise: crops [crop] (or a centered square if null), scales to 512×512
 *   and saves as `avatar.jpg`.
 * Returns the saved file path or null.
 */
expect suspend fun saveAvatarFromUriCropped(
    context: PlatformContext,
    uri: PlatformUri,
    crop: AvatarCrop?,
    keepAnimatedGif: Boolean
): String?

/** Deletes `filesDir/avatar.jpg` when present. */
expect suspend fun deleteAvatarFile(context: PlatformContext)

/** Copies the local file [sourcePath] into the SAF [uri]. */
expect suspend fun exportLocalFileToUri(
    context: PlatformContext,
    sourcePath: String,
    uri: PlatformUri
): Boolean

/** Exports [note] as Markdown into the SAF [outputUri]. */
expect suspend fun exportNoteMarkdownToUri(
    context: PlatformContext,
    note: NoteEntity,
    outputUri: PlatformUri
): Boolean

class BinotExportOutcome(
    val shareUri: PlatformUri?,
    val attemptedSaveToDocuments: Boolean,
    val savedToDocuments: Boolean
)

/** Builds the .binot in cache (FileProvider URI) and optionally copies it to Documents (API 29+). */
expect suspend fun exportNoteToBinotFile(
    context: PlatformContext,
    note: NoteEntity,
    colors: Map<String, String>
): BinotExportOutcome
