# Steady in the Storm

A native Android app for conflict coaching. It helps a person stay steady and move through a conflict with a partner.

## Features

- **Works fully offline with AI off.** No account, no network and no AI are needed for the core tools.
- **Built-in memory.** Conversations, memories and insights are stored on the phone in a local database.
- **Optional AI coaching.** Add any OpenAI-compatible provider (OpenAI, Anthropic, Gemini, Ollama and others). The provider editor includes a searchable catalog of nearly 400 presets drawn from ZCode and OpenCode models.dev, covering OpenAI-compatible, Anthropic and Gemini endpoints. The app fetches the model list automatically, and you can type a model ID by hand.
- **On-device small LLM.** Runs small models on the phone (SmolLM 135M, Qwen2.5 0.5B, TinyLlama 1.1B, Qwen2.5 1.5B, or a custom `.task` / `.litertlm` file). In this mode nothing is sent to the network.
- **Six languages.** English, Russian, Hebrew, Arabic, Ukrainian and Georgian, with right-to-left layout for Hebrew and Arabic.
- **Tools.** Tone Gate, One-Shot Fix, 24-Hour Freeze, Reply Lab, Steady Coach, SOS phrasebook, and a simple 2-minute daily loop that shows one step at a time with one tap to save.
- **Therapist personas and Roundtable.** Five built-in therapists (Steady, Marcus, Mira, Noor, Elias) each carry their own role, description and persona prompt. Edit them or add your own. Every therapist shares a human-voice prompt layer distilled from public humanization skills, so replies sound like a grounded person rather than a manual. Turn on Roundtable to hear two or more therapists answer the same situation one after another, then read a single chair summary that pulls the panel into one plan.
- **Self-building toolbox.** A growing library of ready-to-send replies, practical suggestions and if-then plans for likely upcoming situations. Add items by hand, tap Grow with AI for a batch, or let the app quietly add one useful item after a cloud chat when Auto Toolbox is on.
- **Simple, low-friction flows.** One clear action per screen, larger tap targets, and optional details tucked away until you ask for them.
- **Speak to Therapist (on-demand live voice call).** Tap once in Coach for a call-style session with any therapist. Talk or type about anything, at any time. The therapist uses your saved memories, recent chats, insights, toolbox, daily checks and morning plans for context, speaks back aloud, and listens again automatically. A compact orb and scrollable transcript stay above the keyboard. No audio is recorded.
- **Generative UI cards (A2UI-inspired).** Coach replies can end with native one-tap cards: ready-to-send lines, interactive checklists, if-then plans and a reset launcher. Built from a strict allowlisted catalog, so no code or HTML is executed.
- **First-run magic setup.** Four one-tap screens adapt language, starting tool and tone before you type anything. No account, skippable anytime, and existing installs never see it.
- **Tactile, calm polish.** Spring-press buttons, subtle haptics, bouncing thinking dots, animated step transitions and a gentle check halo when both daily steps are done.
- **Voice input.** Tap the mic in chat, Quick SOS, Reply Lab, Debrief, Memory or the evening check. Uses Android speech recognition for the app language, with offline recognition preferred.
- **30-second reset.** A full-screen animated breathing circle from SOS when you need to stop and regulate. Nothing to type, nothing to decide.
- **Steady streak and pattern mirror.** Daily Loop shows your check-in streak, Tone Gate wins over the last 7 days, and a recurring trigger pulled from your saved memory. Computed on the phone, no AI needed.
- **Humanized replies.** Every AI answer is cleaned of chatbot tells (canned openers, em dashes, leaked catalogs, bold spam) using rules distilled from the best public humanization skills.
- **Listen to replies.** Tap Listen on any AI answer or coach bubble to hear it read aloud in your language.
- **File attachments in Coach.** Tap the paperclip to attach up to 3 files (10 MB each): text, DOCX, PDF, image or voice recording. Text and DOCX are read on the phone. Voice recordings are decoded to WAV on the phone and transcribed by Z.AI, OpenAI or Groq. Gemini and Anthropic can read PDFs and audio directly.
- **Backup and restore.** Export everything (chats, messages, memories, saved guidance, therapists, toolbox, daily loop progress and settings) to a single JSON file on the phone, or push and pull it through a private GitHub or GitLab repository with a personal access token. Import previews the contents and offers merge or replace. Provider API keys are excluded unless you opt in, and remote tokens never leave the phone.

## Install

Download the latest APK from the Releases page and open it on an Android 8.0 (API 26) or newer phone.

Updating from 2.2.0 or newer keeps your settings, AI providers and keys, chats, memories, therapists and toolbox. Android blocks an in-place update from 2.1.0 because the signing key changed; see `docs/UPGRADES.md` for what that means and how to back up first.

- Package: `com.steadyinthestorm.app`
- Version: 2.20.0 (version code 22)
- Release APK: `dist/SteadyInTheStorm-v2.20.0.apk`
- SHA-256 of `SteadyInTheStorm-v2.20.0.apk`:
  `be1dea2e93ecb69850baa54e866eed58a5571c25e37fc8e3ba988c345c4fbb0d`

## Build

Requirements: JDK 17 and the Android SDK (platform 35, build-tools 35.0.0).

```
./gradlew :app:assembleRelease
```

Run the proof tests for prompts, provider request building, retry behavior and toolbox parsing with:

```
./gradlew :app:testDebugUnitTest
```

Release signing reads `signing/keystore.properties` (not included in this repository). Without it, the release build is unsigned. For a quick installable test build with the debug key:

```
./gradlew :app:assembleDebug
```

## Project layout

- `app/src/main/java/com/steadyinthestorm/app/ai/` — AI providers, prompts, local LLM engine, memory database
- `app/src/main/java/com/steadyinthestorm/app/data/` — settings store, backup manager and GitHub/GitLab remote backup client
- `app/src/main/java/com/steadyinthestorm/app/i18n/` — translation engine and language data
- `app/src/main/java/com/steadyinthestorm/app/ui/` — Compose screens and components
- `app/src/main/res/` — fonts, launcher icon, localized app name
- `docs/HUMAN_VOICE.md` — humanization skill sources and the voice rules used by every therapist
- `docs/UPGRADES.md` — storage, migration and signature rules for app updates
- `docs/GENERATIVE_UI.md` — generative UI research and the safe native catalog

## Privacy

- Memories and settings stay on the phone.
- The app sends data to an AI provider only when you turn on AI mode and add a provider.
- On-device AI mode sends nothing.
- Backup files stay wherever you save them. Remote backup tokens are stored only in the app's private preferences on this phone and are never written into the backup JSON.
- Voice input uses Android's system speech recognizer with offline recognition preferred. Audio is handled by the system service, and only the transcribed text is placed in the text box. If the offline language pack is missing, Android may use its online speech service.
- Attached files are decoded and text-extracted on the phone. When you send a message, the extracted text, transcript or file itself goes only to the AI provider you selected.
- Listen to replies uses Android TextToSpeech in your app language. It runs on the phone when the language voice pack is installed.

## Status

Full Android lint (`./gradlew :app:lint`), `lintVitalRelease` and 47 JVM tests in debug and release pass. The signed APK is verified. It has not yet been run on a physical device or emulator in the build environment, so visual and haptic checks on a real phone are still needed.
