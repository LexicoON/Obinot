# Obinot v3.2

**Version 3.2 · versionCode 8 · Android + iOS**

### ✨ The big one: local AI models
After building and testing on-device AI in a separate experimental app, we finally brought it into Obinot. Download a compact model that fits your phone and summarize, analyze, organize and chat about your notes **without an API key or internet**. Obinot now has three sensible tiers — LFM2.5 1.2B for 4 GB+ phones, Qwen3.5 2B for 6 GB+ phones and LFM2.5 2.6B for 8 GB+ flagships — and picks the right one for you. Local Whisper transcription (Tiny, Base or Large Turbo) is available on any Android phone. **Honest disclaimer:** cloud API models will always give noticeably better results, and some local models don't support every feature yet. Local AI is Android-only for now.

### 🔧 Fixes & improvements
- **Built-in updater fixed**: it now always downloads the Android APK from GitHub Releases and ignores the iOS IPA.
- **"Analyze" now actually analyzes** in local mode, and local answers no longer repeat the question or keep odd confirmation phrases.
- **Long cloud recordings are sturdier**: Groq falls back to Whisper Large v3 if the Turbo model hits its hourly audio-seconds limit, recordings over 25 minutes get a conservative silence trim (only real dead air, ~-60 dBFS), and cloud transcription now waits up to 10 minutes with a visible seconds counter instead of failing at 90 seconds.
- **Checklists improved**: tap anywhere on the line, and `-`, `*` and `+` markers with `[x]`/`[X]` all work.
- **Related images load again**, with on-device caching; Storage now shows one clean bar for the image & diagram cache (including Wikipedia images and diagrams) plus imported audio covers.
- **Settings are much cleaner**: less text, merged sections, and a new **Fallback to local (beta)** toggle in cloud mode that retries text tasks with your local model if the API fails. Offline-chats-only mode was removed.
- **Duo** (formerly Duo Mode) is now first in the style picker.
- **MySpace & audio polish**: folders scroll with the page, a properly sized No folder tile, and a MySpace-style multi-select picker for importing audio.
- **A real manual**: the website now has a Docs page explaining every feature, model tier and setting in detail.
- **And more**: lighter backups, smaller UI text, natural translations and under-the-hood cleanup.

### 📦 Download
- **Android:** `Obinot-v3.2.0.apk`
- **iOS:** `Obinot-v3.2.0-ios-unsigned.ipa` — install with AltStore or SideStore.
