<div align="center">
  <img src="icon.png" alt="AI Text Tool Logo" width="120" height="120">

  # AI Text Tool

  **A smart Android text assistant powered by AI**

  [![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://android.com)
  [![API](https://img.shields.io/badge/API-24%2B-brightgreen.svg)](https://android-arsenal.com/api?level=24)
  [![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-blue.svg)](https://kotlinlang.org)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

  [English](README_EN.md) | [简体中文](README_CN.md)
</div>

---

AI Text Tool is an Android floating text assistant. Select text in any app, open the system text action menu, and send that text to an AI provider for translation, explanation, search, or quick rewriting without leaving the current workflow.

## Features

- **Text selection integration**: invoke the assistant from Android's selected-text action flow.
- **Chinese and English translation**: translate selected content quickly.
- **Concept explanation**: turn a highlighted term, sentence, or paragraph into a concise explanation.
- **AI search and summary**: use the configured model to search or summarize selected content.
- **Quick copy**: copy the original selection or model response with one tap.
- **Floating window UI**: keep the assistant visible without forcing a full app switch.
- **Multi-provider configuration**: connect OpenAI-compatible providers, DeepSeek, Claude, Gemini, Moonshot, and other hosted models.

## Screenshots

| Settings | Floating Menu | AI Response |
|:--------:|:-------------:|:-----------:|
| Add screenshot | Add screenshot | Add screenshot |

## Getting Started

### Requirements

- Android 7.0 (API 24) or newer
- Android overlay permission
- An API key from at least one supported AI provider

### Install

1. Download the latest APK from the repository releases.
2. Install the APK on your Android device.
3. Open AI Text Tool and configure your provider settings.
4. Grant overlay permission when Android asks for it.
5. Select text in another app and launch the assistant from the text action menu.

## Supported Providers

| Provider | Example base URL | Example models |
|----------|------------------|----------------|
| DeepSeek | `api.deepseek.com` | `deepseek-chat`, `deepseek-coder` |
| OpenAI | `api.openai.com` | `gpt-4o`, `gpt-3.5-turbo` |
| Anthropic Claude | `api.anthropic.com` | `claude-3-5-sonnet` |
| Google Gemini | `generativelanguage.googleapis.com` | `gemini-1.5-pro` |
| Moonshot | `api.moonshot.cn` | `moonshot-v1-128k` |
| OpenAI-compatible providers | custom base URL | provider-specific models |

Provider keys are configured by the user inside the app. Do not commit real API keys into the repository.

## Build From Source

### Requirements

- Android Studio Hedgehog or newer
- JDK 17
- Android SDK 34

### Build

```bash
git clone https://github.com/DrPei12/AITextTool.git
cd AITextTool

# Windows example when Android Studio's bundled JDK is used:
set JAVA_HOME=D:\Android Studio\jbr

./gradlew assembleDebug
```

The APK output is generated under:

```text
app/build/outputs/apk/
```

Release builds require a valid signing setup for your local environment.

## Tech Stack

- **Language**: Kotlin 1.9.24
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM
- **Dependency injection**: Hilt
- **Networking**: Retrofit + OkHttp
- **Local storage**: DataStore
- **Async runtime**: Kotlin Coroutines

## Project Structure

```text
app/src/main/
├── java/com/example/aitexttool/
│   ├── MainActivity.kt
│   ├── SplashActivity.kt
│   ├── ProcessTextActivity.kt
│   ├── FloatingWindowService.kt
│   ├── data/
│   │   ├── AiRepository.kt
│   │   ├── UserPreferencesRepository.kt
│   │   └── network/
│   ├── di/
│   │   └── AppModule.kt
│   └── ui/
│       ├── FloatingMenu.kt
│       └── SettingsScreen.kt
├── assets/
│   └── splash.html
└── res/
```

## Development Notes

- Keep provider configuration generic so new OpenAI-compatible services can be added without rewriting the UI.
- Keep the floating-window flow lightweight; the assistant should support reading and writing without interrupting the user's current app.
- Treat API keys and model endpoints as user-owned runtime configuration.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

