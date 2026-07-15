# AI Camera

A production-grade Android AI Camera application, built with modern Android best practices.

## Status

**Phase 1 — Foundation** (in progress): multi-module Clean Architecture, CameraX preview
& capture pipeline, Hilt DI, Jetpack Compose UI. No AI processing yet.

## Architecture

Modular Clean Architecture with an MVVM presentation layer and Unidirectional Data Flow.

| Module | Responsibility |
| --- | --- |
| `:app` | Application entry point, Hilt graph, single-activity host. |
| `:core:model` | Pure-Kotlin domain models & state (no Android dependencies). |
| `:core:designsystem` | Compose theme, colors, typography, reusable UI components. |
| `:core:camera` | CameraX preview / image-capture pipeline behind a domain interface. |
| `:feature:camera` | Camera screen UI, permission handling, `CameraViewModel`. |

## Tech stack

- Kotlin, Jetpack Compose (Material 3)
- Jetpack CameraX (`PreviewView` + `ImageCapture`)
- Dagger Hilt for dependency injection
- Kotlin Coroutines & Flow (`StateFlow` / `SharedFlow`)
- Gradle Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`)
- Detekt (+ ktlint formatting) for static analysis

## Build

```bash
./gradlew assembleDebug   # build the debug APK
./gradlew test            # run unit tests
./gradlew detekt          # static analysis
```

Requires JDK 17 and the Android SDK (compileSdk 34, minSdk 26).
