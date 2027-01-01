# Steady in the Storm

A native Android app for conflict coaching. It helps a person stay steady and move through a conflict with a partner.

## Features

- **Works fully offline with AI off.** No account, no network and no AI are needed for the core tools.
- **Built-in memory.** Conversations, memories and insights are stored on the phone in a local database.
- **Optional AI coaching.** Add any OpenAI-compatible provider (OpenAI, Anthropic, Gemini, Ollama and others). The app fetches the model list automatically. You can also type a model ID by hand.
- **On-device small LLM.** Runs small models on the phone (SmolLM 135M, Qwen2.5 0.5B, TinyLlama 1.1B, Qwen2.5 1.5B, or a custom `.task` / `.litertlm` file). In this mode nothing is sent to the network.
- **Six languages.** English, Russian, Hebrew, Arabic, Ukrainian and Georgian, with right-to-left layout for Hebrew and Arabic.
- **Tools.** Tone Gate, One-Shot Fix, 24-Hour Freeze, Reply Lab, Steady Coach, SOS phrasebook, daily morning and evening loop.

## Install

Download the latest APK from the Releases page and open it on an Android 8.0 (API 26) or newer phone.

- Package: `com.steadyinthestorm.app`
- Version: 2.1.0 (version code 3)
- SHA-256 of `SteadyInTheStorm-v2.1.0.apk`:
  `a34b7ba41d6deac215aa350c22d6af82b887454bb78fda47ba77684ec5dd91a4`

## Build

Requirements: JDK 17 and the Android SDK (platform 35, build-tools 35.0.0).

```
./gradlew :app:assembleRelease
```

Release signing reads `signing/keystore.properties` (not included in this repository). Without it, the release build is unsigned.

## Project layout

- `app/src/main/java/com/steadyinthestorm/app/ai/` — AI providers, prompts, local LLM engine, memory database
- `app/src/main/java/com/steadyinthestorm/app/data/` — app settings store
- `app/src/main/java/com/steadyinthestorm/app/i18n/` — translation engine and language data
- `app/src/main/java/com/steadyinthestorm/app/ui/` — Compose screens and components
- `app/src/main/res/` — fonts, launcher icon, localized app name

## Privacy

- Memories and settings stay on the phone.
- The app sends data to an AI provider only when you turn on AI mode and add a provider.
- On-device AI mode sends nothing.

## Status

The app builds and passes Android lint. It has not yet been run on a physical device or emulator in the build environment.
