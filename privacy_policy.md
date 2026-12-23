# Privacy Policy — Obinot

**Last updated: 2026**

Obinot is a community fork of Binot, an open-source voice notes app. This
document explains what data Obinot handles and how.

## TL;DR

- Obinot does **not** collect any data itself. It has no servers, no accounts,
  and no telemetry.
- All your notes, audio, labels and settings live **on your device only**.
- When you use AI features, the content you send (audio or text) is
  transmitted directly from your device to the AI provider you configured
  (Groq or Google Gemini). Obinot does not see, store, or relay that data.
  What the provider does with it is governed by that provider's own terms and
  privacy policy — see "What your provider does with your data" below.
- Related images and update checks are optional or automatic requests to
  Wikipedia / Wikimedia and GitHub.

## What data Obinot stores on your device

| Data | Where | Purpose |
|---|---|---|
| Notes (title, raw text, summary, labels, highlights) | Room database (`binot_db`) | Core functionality |
| Audio recordings | Internal storage (`files/audio_records/`) | Audio playback and AI transcription |
| App settings (theme, language, provider, API keys, name) | DataStore (`settings.preferences_pb`) | Persistence of user preferences |

You can delete all of it at any time via **Settings → Data & System**, or by
uninstalling the app.

## What data leaves your device

Only when you explicitly use an AI-powered feature (transcription,
summarization, title generation, AI explain). In those cases:

- **Groq (recommended)** — audio files and/or text are sent to Groq's API using
  your personal API key. See [Groq's Privacy Policy](https://groq.com/privacy-policy/)
  and [Your Data in GroqCloud](https://console.groq.com/docs/your-data).
- **Google Gemini** — audio files and/or text are sent to Google's API using
  your personal API key. See [Google's Privacy Policy](https://policies.google.com/privacy)
  and the [Gemini API Additional Terms](https://ai.google.dev/gemini-api/terms).
- **Dynamic mode** — sends Groq first, keeps Gemini only for very long audio or
  text, and uses the same rules as above.

Obinot never sees this traffic. It goes directly from your device to the
provider. You can stop this at any time by not using AI features, or by
removing your API keys from Settings.

## What your provider does with your data

This summarizes each provider's own terms (reviewed 2026; their policies are
the authoritative source and may change):

- **Groq** — by default it does not retain inference requests; it may log
  inputs and outputs up to 30 days for platform reliability and abuse
  monitoring (unless Zero Data Retention is enabled in your Groq account's
  Data Controls). Groq does not train models on your inputs or outputs unless
  you explicitly grant permission. Data is stored in the United States.
- **Google Gemini** — on the **free tier (unpaid quota)** Google uses your
  content and the responses to improve and develop Google products and
  machine learning technologies, and human reviewers may read, annotate and
  process it (disconnected from your account, key and project). Google says
  not to submit sensitive, confidential or personal information to unpaid
  services. On **paid quota** Google does not use your prompts or responses to
  improve its products and logs them only for a limited period to detect abuse
  (55 days). For users in the EEA, UK and Switzerland the paid-tier data rules
  apply even to the free tier.
- **Wikipedia / Wikimedia** — when optional related images are enabled, the
  note title is sent in a query to Wikipedia's API.
- **GitHub** — update checks request public release metadata from GitHub's API.

## Other data flows

- **Crash logs** are saved locally and only shared if you explicitly tap
  "Share".

## Permissions Obinot requests

| Permission | Why |
|---|---|
| `RECORD_AUDIO` | To record voice notes. |
| `POST_NOTIFICATIONS` | To show the ongoing recording notification (Android 13+). |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_MICROPHONE` | To keep recording alive with the screen off. |
| `READ_MEDIA_AUDIO` / `READ_EXTERNAL_STORAGE` | To import audio files (only when the native picker is enabled). |
| `INTERNET` | For AI features. |
| `WRITE_SETTINGS` | To mute system sounds while recording. |
| `REQUEST_INSTALL_PACKAGES` | To install in-app updates. |

## Children's privacy

Obinot is not directed at children. It does not knowingly collect any data
from anyone.

## Open source

Obinot is open source and distributed primarily under the Apache License 2.0
(the original Binot codebase remains under the MIT License). The source code is available at
[github.com/LexicoON/Obinot](https://github.com/LexicoON/Obinot).

## Contact

If you have questions about this policy, open an issue at
[github.com/LexicoON/Obinot/issues](https://github.com/LexicoON/Obinot/issues).