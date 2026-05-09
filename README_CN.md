<div align="center">
  <img src="icon.png" alt="AI Text Tool Logo" width="120" height="120">

  # AI Text Tool

  **由 AI 驱动的 Android 文本助手**

  [![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://android.com)
  [![API](https://img.shields.io/badge/API-24%2B-brightgreen.svg)](https://android-arsenal.com/api?level=24)
  [![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-blue.svg)](https://kotlinlang.org)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

  [English](README_EN.md) | [简体中文](README_CN.md)
</div>

---

AI Text Tool 是一个 Android 悬浮文本助手。你可以在任意 App 中选中文字，通过系统文本操作菜单唤起 AI 助手，对选中文本进行翻译、解释、搜索总结或快速改写，而不需要离开当前工作流。

## 功能特性

- **系统选中文本集成**：从 Android 选中文本菜单直接唤起助手。
- **中英文翻译**：快速翻译选中的句子、段落或词组。
- **概念解释**：把陌生术语、长句或段落整理成简明解释。
- **AI 搜索与总结**：使用已配置模型对选中文本进行搜索、归纳和摘要。
- **快速复制**：一键复制原文或 AI 返回结果。
- **悬浮窗界面**：不强制切换到完整 App，尽量减少对当前阅读或输入场景的打断。
- **多 Provider 配置**：支持 OpenAI 兼容接口、DeepSeek、Claude、Gemini、Moonshot 等模型服务。

## 截图

| 设置页 | 悬浮菜单 | AI 返回结果 |
|:------:|:--------:|:-----------:|
| 待补充截图 | 待补充截图 | 待补充截图 |

## 快速开始

### 运行要求

- Android 7.0（API 24）或更高版本
- Android 悬浮窗权限
- 至少一个可用的 AI Provider API Key

### 安装使用

1. 从仓库 Releases 下载最新 APK。
2. 在 Android 设备上安装 APK。
3. 打开 AI Text Tool，配置 Provider、Base URL、模型和 API Key。
4. 按系统提示授予悬浮窗权限。
5. 在其他 App 中选中文字，通过文本操作菜单启动 AI 助手。

## 支持的模型服务

| Provider | 示例 Base URL | 示例模型 |
|----------|---------------|----------|
| DeepSeek | `api.deepseek.com` | `deepseek-chat`, `deepseek-coder` |
| OpenAI | `api.openai.com` | `gpt-4o`, `gpt-3.5-turbo` |
| Anthropic Claude | `api.anthropic.com` | `claude-3-5-sonnet` |
| Google Gemini | `generativelanguage.googleapis.com` | `gemini-1.5-pro` |
| Moonshot | `api.moonshot.cn` | `moonshot-v1-128k` |
| OpenAI 兼容服务 | 自定义 Base URL | Provider 对应模型 |

Provider Key 由用户在 App 内配置。不要把真实 API Key 提交到仓库。

## 从源码构建

### 环境要求

- Android Studio Hedgehog 或更新版本
- JDK 17
- Android SDK 34

### 构建命令

```bash
git clone https://github.com/DrPei12/AITextTool.git
cd AITextTool

# 如果使用 Android Studio 自带 JDK，Windows 示例：
set JAVA_HOME=D:\Android Studio\jbr

./gradlew assembleDebug
```

APK 输出目录：

```text
app/build/outputs/apk/
```

Release 构建需要在本地准备有效的签名配置。

## 技术栈

- **语言**：Kotlin 1.9.24
- **界面**：Jetpack Compose + Material 3
- **架构**：MVVM
- **依赖注入**：Hilt
- **网络请求**：Retrofit + OkHttp
- **本地存储**：DataStore
- **异步运行时**：Kotlin Coroutines

## 项目结构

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

## 开发说明

- Provider 配置应保持通用，便于继续接入新的 OpenAI 兼容服务。
- 悬浮窗流程应尽量轻量，优先保证“阅读、选中、询问、复制”的连续体验。
- API Key、模型 ID 和接口地址都应视为用户侧运行时配置，不应写死进代码仓库。

## 许可证

本项目使用 MIT License。详见 [LICENSE](LICENSE)。

