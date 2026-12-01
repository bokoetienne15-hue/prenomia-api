# FORGIX IA

FORGIX IA is a native Android application built with Kotlin and Jetpack Compose. It is designed as an AI-powered workshop for creating Android apps and Godot games.

## Current MVP foundation
- Native Android app (no WebView)
- Lightweight Compose interface
- System-language UI resources: English (default), French, Spanish and Portuguese
- Chat-first onboarding; account creation is requested when the user sends their first prompt
- Gemini integration is planned through a secure backend (API keys must never be embedded in the app)
- GitHub Actions builds a debug APK and an unsigned release AAB

## Build
Requires JDK 17 and Gradle 8.9.

```bash
gradle assembleDebug
gradle bundleRelease
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`  
Release AAB: `app/build/outputs/bundle/release/app-release.aab`

The release AAB produced by CI is not Play Store signed. Configure secure signing secrets before publishing.

## Project identity
Application name: **FORGIX IA**  
Package: `com.forgix.ai`
