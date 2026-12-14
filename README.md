# Finance App

Минималистичное Android-приложение для учёта личных финансов.

> **Статус:** этап 3 — каркас (навигация, тема, DI).

## Стек

- Kotlin 2.0.20, Jetpack Compose (BOM 2024.09.02), Material 3
- Navigation Compose 2.8.2, Hilt 2.52, Room 2.6.1, DataStore 1.1.1, KSP
- Gradle 8.9, AGP 8.5.2, JDK 17

## Требования

- JDK 17
- Android Studio Ladybug (2024.2)+
- Android SDK Platform 35

## Сборка

### Через GitHub Actions

Сборка запускается автоматически при push в `main` и при PR.
Ручной запуск: Actions -> Build APK -> Run workflow.
APK — в артефакте `app-debug`.

### Локально

```bash
gradle assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk