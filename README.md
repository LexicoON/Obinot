<p align="center">
  <img src="https://raw.githubusercontent.com/LexicoON/Obinot/dev/store-assets/icon.png" width="120" height="120" alt="Obinot" />
</p>

<h1 align="center">Obinot</h1>

<p align="center">
  <strong>A modern, actively-maintained community fork of Binot — rebuilt for the Material 3 Expressive + AI era.</strong>
</p>

<p align="center">
  <a href="https://github.com/DENSLnetion/Binot"><img src="https://img.shields.io/badge/upstream-DENSLnetion%2FBinot-2ea44f?style=for-the-badge&logo=github&logoColor=white" alt="Upstream" /></a>
  <img src="https://img.shields.io/badge/fork-LexicoON%2FObinot-blue?style=for-the-badge&logo=github&logoColor=white" alt="Fork" />
  <img src="https://img.shields.io/github/v/release/LexicoON/Obinot?style=for-the-badge&color=blue" alt="Release" />
  <img src="https://img.shields.io/badge/license-Apache--2.0%20%2B%20MIT-blue?style=for-the-badge" alt="License: Apache 2.0 (upstream Binot code under MIT)" />
</p>

<p align="center">
  <em>👉 Please support the original creator of Binot: <a href="https://github.com/DENSLnetion/Binot">github.com/DENSLnetion/Binot</a></em>
</p>

## Screenshots

<p align="center">
  <img src="https://raw.githubusercontent.com/LexicoON/Obinot/dev/store-assets/readme/cover.png" width="780" alt="Obinot — voice notes, structured by AI" />
</p>

<p align="center">
  <img src="https://raw.githubusercontent.com/LexicoON/Obinot/dev/store-assets/readme/features.png" width="780" alt="Dark mode, colored labels, and offline diagrams" />
</p>

## What is Obinot?

Obinot is a native Android and iOS app (Kotlin Multiplatform + Compose Multiplatform) that turns spoken words into clean, structured Markdown notes. Speak naturally and let AI tidy, summarize, analyze, or translate the result — all stored locally, all under your control.

It is a community-maintained fork of [Binot](https://github.com/DENSLnetion/Binot), originally created by **[@DENSLnetion](https://github.com/DENSLnetion)** and released under the MIT License. The original stopped working when AI providers retired the hardcoded model names. This fork migrates to current models, adopts Material 3 Expressive, and adds quality-of-life features.

Obinot is distributed as a **completely independent app** (`com.obinot.app`) so both Binot and Obinot can coexist on the same device. Data portability is preserved: `.binot` notes and `.binotbak` backups are fully cross-compatible.

## Features

- 🎙️ **Voice capture** — Fast mode (on-device) or Accurate mode (full audio + AI transcription). Background recording, live waveform, optional live transcript.
- 🤖 **Multi-provider AI** — Bring your own API key. Groq is the recommended default: it’s fast, doesn’t train on your content and doesn’t retain requests by default. Dynamic mode sends only very long audio or text to Gemini and everything else to Groq, and stretches free quotas by rotating keys.
- 🧠 **Local AI models (beta)** — After being built and tested in a separate experimental app, on-device AI is now integrated into Obinot (Android; iOS local AI is coming later). Download a compact model sized to your phone — **LFM2.5 1.2B QAD** (4 GB+), **Qwen3.5 2B Q4** (6 GB+) or **LFM2.5 2.6B QAD** (8 GB+) — and/or local Whisper transcription (Tiny, Base or Large Turbo Q5, for any phone), then summarize, analyze, chat and transcribe completely offline. In cloud mode, **Fallback to local (beta)** automatically retries with your downloaded local model if the API fails. **Honest disclaimer:** cloud API models will always deliver noticeably better results, and some local models don’t support every feature yet.
- 🔁 **API key rotation (Alpha)** — Add up to 3 keys per provider and Obinot rotates through them automatically when one hits a rate limit. The Alpha unlock raises the ceiling to 6. Supported on both Gemini and Groq.
- 🧭 **Capability-based routing** — Providers declare what they can do, so a task is never sent somewhere that can't handle it.
- 🧠 **Tidy · Summary · Analyze** — Clean up rough transcripts, extract key points, or identify sentiments and action items. 23 output languages.
- 💬 **Chat about any note** — Long-press the menu to ask follow-up questions. Spring-animated bubbles, a "thinking" indicator, a clear-chat button, and a first-run tooltip. The conversation is saved with the note and travels in backups. With **Fallback to local (beta)** enabled in cloud mode, chats and other text tasks fall back to your downloaded local model if the API fails.
- 📖 **Custom Markdown reader** — Headers, lists, tables, code blocks, blockquotes, links, offline RaTeX math (block + inline) and native Mermaid diagrams. Long-press any formula block to copy its LaTeX source.
- 🧜 **Native Mermaid diagrams** — Flowcharts, sequence, class, state, ER, pie, gantt, mindmap and more are parsed and rendered to SVG on-device by a Rust core (`rust/obinot-diagrams`, via UniFFI) and drawn with Coil — fully offline, with no WebView or JavaScript runtime. Includes a fullscreen viewer with pinch-zoom and pan.
- ✏️ **Markdown summary editor** — Edit AI-processed summaries in raw Markdown with a live preview toggle.
- ✅ **Interactive checkboxes** — Tappable Markdown checklists that persist.
- ✏️ **Highlights with notes** — Select any text to highlight it and attach a personal note.
- 🎨 **Color spans** — Render Material-role colored text inside a note, for emphasizing specific fragments.
- 🔍 **Full-text search** — Room FTS4 with prefix matching, instant across the entire database.
- 🏷️ **Colored labels** — Assign a color to each label for easy scanning.
- 🗂️ **Local-first organization** — Custom labels, multi-select, pin, duplicate, trash with recovery.
- 📦 **Export & backup** — `.binot` notes, `.obinotbak` full backups, legacy Binot 1.x backups, Markdown export.
- 🗓️ **Context-aware greetings** — The home screen picks its greeting from time of day, month, and holiday. Four time windows with five variants each, twelve seasonal month lines, and six holidays (Christmas Eve, Christmas, New Year's Eve, New Year's Day, Halloween, Valentine's).
- 🧊 **Frosted glass** — Real blur (not a scrim) on modals, sheets, and surfaces, driven by a `GraphicsLayer` backdrop. Toggleable in Settings.
- 🖼️ **Related images (optional)** — Turn on a Wikipedia/Wikimedia gallery at the end of a summary. Images are downloaded with the app's own Ktor client and cached on disk for faster reloads, never saved in notes or backups.
- ✨ **Material 3 Expressive** — Spring physics, a floating bottom bar, animated bouncy components, wavy audio progress bar, **Duo** (black-and-white default) plus 8 color palettes, dark + AMOLED themes, adaptive layouts for phone and tablet.
- 🌍 **English, Spanish & German** — Language picker in onboarding, plus system-level per-app locale on Android 13+.

## Local AI (beta)

Local AI runs entirely on your phone (Android for now; iOS keeps cloud AI):

- **Text models (pick one):**
  - **LFM2.5 1.2B QAD** — light tier, 4 GB+ RAM (~696 MB). Coherent everyday model for low-end and mid-range phones.
  - **Qwen3.5 2B Q4_K_M** — balanced tier, 6 GB+ RAM (~1.3 GB). Non-thinking 2B model with stronger instruction following and reasoning; fits 6–8 GB phones.
  - **LFM2.5 2.6B QAD** — capable tier, 8 GB+ RAM (~1.6 GB). A reasoning model: it thinks before answering, so it is slower; meant for 8 GB+ flagships.
  - Downloaded on demand and recommended automatically from your phone's RAM, CPU cores and chipset. The 230M/350M models and the 2.6B Q5 were retired to keep memory use sane on real phones.
- **Local transcription:** Whisper **Tiny Q5** (32 MB), **Base Q5** (60 MB) or **Large v3 Turbo Q5** (574 MB), with chunked processing, progress and cancel. Available on any Android phone; Local mode enables Whisper automatically.
- **Fallback to local (beta):** in cloud mode, enable **Settings → AI → Fallback to local (beta)** to retry text tasks with your downloaded local model when the API fails. No API key, no internet — for text tasks only; transcription fallback still uses the Whisper switch above.

These models are small enough for phones but far from a frontier model: for the best quality keep using Groq/Gemini, and remember that some local models don't support every feature (for example, agent-style tools are only available with API providers). Model credits: Liquid AI LFM2.5 (LFM Open License), Qwen3.5 2B (Apache 2.0), Whisper (MIT).

## Onboarding

The first-run flow was rebuilt from scratch in 2.2. It's multi-page, picks your language before anything else, and the background reacts to where you are — calm while you're reading, active while you're making choices, and a different tone if you reach the API key step without one configured. A real introduction to the app instead of a settings form with dropdowns.

## Migrating from Binot 1.x

Obinot installs as a **separate app** from Binot 1.x. To bring your data over:

1. Open Binot 1.x → **Settings → Data & System → Backup**.
2. Save the `.binotbak` file.
3. Open Obinot → **Settings → Data & System → Import**.
4. Select the backup.

Notes, audio, labels, preferences, and any AI chat history saved with notes are restored. API keys are not included (re-enter once in Obinot).

> **What's in a backup vs. a `.binot` export?**
> Full backups (`.obinotbak`) include everything: notes, audio, labels, preferences, and the AI chat history attached to each note. Single-note `.binot` exports include only the note's content, audio, and labels — **not** the chat history. This is intentional: `.binot` is a portable note format, not a conversation archive.

## Download

Latest APK: [github.com/LexicoON/Obinot/releases](https://github.com/LexicoON/Obinot/releases) — ships as `Obinot-vX.Y.Z.apk`.

iOS: same Releases page, `Obinot-vX.Y.Z-ios-unsigned.ipa` (unsigned — install with AltStore, SideStore or your sideload tool; updates are manual).

Some options are Android-only for now and stay hidden on iOS: Fast mode, live transcript, background recording, the custom picker sheet and the in-app language override.

Website: [lexicoon.github.io/Obinot](https://lexicoon.github.io/Obinot/) · Detailed manual: [lexicoon.github.io/Obinot/manual.html](https://lexicoon.github.io/Obinot/manual.html)

For the original Binot: [DENSLnetion/Binot/releases](https://github.com/DENSLnetion/Binot/releases).

## Building from source

Requires JDK 21, an Android SDK with API 37, and a Rust toolchain with [`cargo-ndk`](https://github.com/bbqsrc/cargo-ndk) — Gradle's `cargoNdkBuild` task compiles the native Mermaid renderer (`rust/obinot-diagrams`) into `build/generated/jniLibs`.

```bash
git clone https://github.com/LexicoON/Obinot.git
cd Obinot
./gradlew assembleDebug
```

The native diagram renderer can also be tested on its own:

```bash
cd rust/obinot-diagrams
cargo test
```

Release builds need signing keys via environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`). CI injects them from GitHub Secrets.

### Project structure (Kotlin Multiplatform)

The Kotlin codebase is a Kotlin Multiplatform project (`:shared`) plus a thin Android application shell (`:app`):

| Path | Contents |
| --- | --- |
| `app/` | Android application shell only: `AndroidManifest.xml`, signing config, `cargoNdkBuild` (compiles `rust/obinot-diagrams` into `build/generated/jniLibs`) and the dependency on `:shared`. |
| `shared/src/commonMain/` | Platform-independent Kotlin: AI providers (`ProviderRouter`, Gemini/Groq over Ktor), repositories (Room KMP + DataStore KMP), all four ViewModels (`History`, `Record`, `Result`, `Settings`), shared core (`TextChunker`, `AudioMarkers`, `ColorSpans`, `AudioCompressor` math) and the `com.obinot.app.platform` `expect` declarations. |
| `shared/src/androidMain/` | Jetpack Compose UI (`ui/`), `MainActivity`, `BinotApplication`, `actual` implementations of the platform layer (`Context`/`Uri` typealiases, strings, audio, files, backup ZIP, APK update), Android audio recorder/service, crash handler, diagram renderer (JNA/UniFFI) and app resources. |
| `shared/src/iosMain/` | `actual` implementations for iOS: Room KMP (`BundledSQLiteDriver`) + migrations, DataStore settings, `PlatformLock` (`NSRecursiveLock`), Coil 3 `ImageLoader` (Ktor Darwin + User-Agent), `IosAppContainer`, `IosAudioRecorder`, platform file pickers/share sheet and `MainViewController` (`ComposeUIViewController { IosComposeApp() }`). |
| `shared/src/iosSimulatorArm64Test/` | iOS simulator tests: Room + FTS4 search, `BackupCodec` round-trips, BM25 ranking and `AudioCompressor` math. Run with `./gradlew :shared:iosSimulatorArm64Test`. |
| `iosApp/` | Thin SwiftUI/UIKit host that embeds the shared Compose UI via `UIViewControllerRepresentable` and handles incoming `.binot` files. Project generated with XcodeGen from `iosApp/project.yml`. |
| `shared/src/androidHostTest/` | Robolectric/JUnit host tests. |
| `rust/obinot-diagrams/` | Rust Mermaid-to-SVG core (UniFFI) used by the diagram renderer. |

Android builds with `assembleRelease`/`assembleDebug`; iOS builds and tests run in CI on Apple Silicon macOS runners via Codemagic (`codemagic.yaml`) or GitHub Actions (`ios-dev.yml`) — only `iosArm64` and `iosSimulatorArm64` targets exist because Compose Multiplatform 1.13 has no `iosX64` artifacts.

## Privacy

Obinot has no servers, no accounts, and no telemetry. Notes, audio and settings stay on your device — except when you use a cloud AI feature: then the audio or text goes directly from your device to the provider you configured, with your own API key. Obinot never sees or stores that traffic. If you download and use a local AI model (beta), processing stays entirely on your device and nothing is sent to any provider.

- **Groq (recommended):** doesn't train on your content and doesn't retain inference requests by default (it may keep logs up to 30 days for reliability and abuse monitoring).
- **Google Gemini:** the free tier may use what you send to improve Google products, and human reviewers may read it; paid plans aren't used for product improvement. Best kept for very long recordings.
- **Other requests:** related images (optional) are fetched from Wikipedia / Wikimedia using the note title, update checks contact GitHub, and crash logs stay local unless you tap "Share".

Read the providers' policies before sending sensitive content. Full policy: [privacy_policy.md](privacy_policy.md). Play Store data safety notes: [data_safety.md](data_safety.md).

## License & Attribution

Obinot is **primarily distributed under the Apache License 2.0** — this is the license GitHub shows for the repository and the one covering Obinot's own code: new features, modifications, and everything added on top of the original Binot project. Copyright © 2026 LexicoON. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

The **original Binot codebase** remains under the **MIT License** (Copyright © 2026 DENSLnetion; fork additions Copyright © 2026 LexicoON). That license is preserved in full in [LICENSE-MIT](LICENSE-MIT) and is not superseded by the Apache License.

Obinot also bundles third-party libraries under their own permissive licenses:
- **[RaTeX](https://github.com/erweixin/RaTeX)** — MIT License. Native LaTeX rendering engine (Rust core + Android JNI bindings), used for block and inline math.
- **[mermaid-svg](https://github.com/xmiksay/mermaid)** — MIT License. Native Rust Mermaid → SVG renderer used by `rust/obinot-diagrams`, so diagrams are rendered on-device without a WebView or JavaScript runtime.
- **Ktor, kotlinx.serialization, Compose Multiplatform, Room, DataStore, Coil 3, MaterialKolor, and other AndroidX / Kotlin libraries** — Apache License 2.0 or MIT, as declared by their respective maintainers.

This project is a fork of [Binot](https://github.com/DENSLnetion/Binot), originally created by [DENSLnetion](https://github.com/DENSLnetion). The original was released under MIT, and that license is preserved in full. We are deeply grateful to DENSLnetion for creating Binot and releasing it under an open license, which made this fork possible.

**If you enjoy Obinot, please also consider starring and supporting the original project:**
👉 [github.com/DENSLnetion/Binot](https://github.com/DENSLnetion/Binot)
