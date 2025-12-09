<div align="center">
  <img src="icon.png" alt="AI Text Tool Logo" width="120" height="120">
  
  # AI Text Tool
  
  **A smart Android text assistant powered by AI**
  
  [![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://android.com)
  [![API](https://img.shields.io/badge/API-24%2B-brightgreen.svg)](https://android-arsenal.com/api?level=24)
  [![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-blue.svg)](https://kotlinlang.org)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
</div>

---

## ✨ Features

- 📝 **Text Selection Integration** - Select text anywhere, invoke AI assistant from system menu
- 🌐 **Translation** - Translate between Chinese and English instantly
- 💡 **Explanation** - Get concise explanations for any concept or term
- 🔍 **AI Search** - Search and summarize information with AI
- 📋 **Quick Copy** - Copy selected text or AI results with one tap
- 🎨 **Floating Window** - Non-intrusive overlay UI that doesn't interrupt your workflow
- ⚙️ **Multi-Provider Support** - Works with OpenAI, Claude, DeepSeek, and 10+ other AI providers

## 📱 Screenshots

<!-- Add your screenshots here -->
| Settings | Floating Menu | AI Response |
|:--------:|:-------------:|:-----------:|
| Screenshot 1 | Screenshot 2 | Screenshot 3 |

## 🚀 Getting Started

### Prerequisites

- Android 7.0 (API 24) or higher
- An API key from any supported AI provider

### Installation

1. Download the latest APK from [Releases](https://github.com/yourusername/ai-text-tool/releases)
2. Install the APK on your Android device
3. Open the app and configure your API settings
4. Grant overlay permission when prompted

### Supported AI Providers

| Provider | Base URL | Models |
|----------|----------|--------|
| DeepSeek | `api.deepseek.com` | deepseek-chat, deepseek-coder |
| OpenAI | `api.openai.com` | gpt-4o, gpt-3.5-turbo |
| Claude | `api.anthropic.com` | claude-3-5-sonnet |
| Google Gemini | `generativelanguage.googleapis.com` | gemini-1.5-pro |
| Moonshot | `api.moonshot.cn` | moonshot-v1-128k |
| And more... | | |

## 🛠️ Building from Source

### Requirements

- Android Studio Hedgehog or later
- JDK 17
- Android SDK 34

### Build Steps

```bash
# Clone the repository
git clone https://github.com/yourusername/ai-text-tool.git
cd ai-text-tool

# Set JAVA_HOME (if not set)
# Windows:
set JAVA_HOME=D:\Android Studio\jbr

# Build debug APK
./gradlew assembleDebug

# Build release APK (requires signing config)
./gradlew assembleRelease
```

The APK will be generated at `app/build/outputs/apk/`

## 🏗️ Tech Stack

- **Language**: Kotlin 1.9.24
- **UI Framework**: Jetpack Compose
- **Dependency Injection**: Hilt
- **Networking**: Retrofit + OkHttp
- **Local Storage**: DataStore
- **Architecture**: MVVM

## 📁 Project Structure

```
app/src/main/
├── java/com/example/aitexttool/
│   ├── MainActivity.kt          # Settings screen
│   ├── SplashActivity.kt         # Splash animation
│   ├── ProcessTextActivity.kt    # Text selection handler
│   ├── FloatingWindowService.kt  # Floating window service
│   ├── data/
│   │   ├── AiRepository.kt       # AI API calls
│   │   ├── UserPreferencesRepository.kt
│   │   └── network/              # API models
│   ├── di/
│   │   └── AppModule.kt          # Hilt modules
│   └── ui/
│       ├── FloatingMenu.kt       # Floating UI
│       └── SettingsScreen.kt     # Settings UI
├── assets/
│   └── splash.html               # Splash animation
└── res/
    └── ...
```

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the project
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Hilt](https://dagger.dev/hilt/)
- [Retrofit](https://square.github.io/retrofit/)
- All the amazing AI providers

---

<div align="center">
  Made with ❤️ by AI Text Tool Team
</div>
