# Codex Reset Widget

[![Build Android APK](https://github.com/sunjian37255-hub/codex-reset-widget/actions/workflows/build-apk.yml/badge.svg)](https://github.com/sunjian37255-hub/codex-reset-widget/actions/workflows/build-apk.yml)

[简体中文](README.zh-CN.md)

A lightweight, multilingual Android home-screen widget for the public reset signals published by the Codex Runway community site.

> Unofficial community project. Not affiliated with OpenAI or the upstream website.

![Widget preview](docs/widget-preview.jpg)

## Features

- Reads `https://codexreset.gitcdn.top/api/status.json`
- Native 30-minute Android widget update interval
- Tap-to-refresh for an immediate check
- Converts scheduled times to the phone's local time zone
- Keeps the last successful result when the network or source is unavailable
- Opens the upstream site when the widget body is tapped
- No ads, analytics, accounts, telemetry, or third-party runtime dependencies
- Supports Android 6.0 and newer

## Languages

The interface follows the Android system language:

- English
- Simplified Chinese
- Japanese
- Korean
- Spanish
- French
- German
- Brazilian Portuguese

Unsupported locales fall back to English.

## Install

Download an APK from a GitHub release or a successful Actions build, install it, then either:

1. Open **Codex Reset Widget** and tap **Add to home screen**; or
2. Long-press an empty area of the launcher and add the widget manually.

Android battery optimization may delay automatic updates. Manual refresh is not tied to the 30-minute interval.

## Build

Requirements:

- JDK 17
- Android SDK 35
- Gradle 8.9 or newer

```bash
gradle :app:assembleDebug
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Release signing

The release workflow expects these GitHub Actions secrets:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

The Gradle build reads the corresponding signing values from environment variables. Never commit a signing key or its passwords.

## Privacy and attribution

The app requests only internet access, caches the latest public JSON response locally, and disables Android backup. See [PRIVACY.md](PRIVACY.md).

The feed is maintained independently and may be delayed or incorrect. See [NOTICE.md](NOTICE.md).

## License

MIT License. See [LICENSE](LICENSE).
