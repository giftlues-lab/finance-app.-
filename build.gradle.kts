// build.gradle.kts (корневой) — верхнеуровневый build-скрипт всего проекта.
// Здесь плагины только ОБЪЯВЛЯЮТСЯ (apply false), но НЕ применяются к корню.
// Реальное применение плагинов происходит в build.gradle.kts конкретных модулей
// (например, в app/build.gradle.kts), что позволяет каждому модулю
// подключать только нужные ему плагины.
//
// Синтаксис `alias(libs.plugins.<name>)` берёт координаты плагина
// из version catalog (`gradle/libs.versions.toml`, секция [plugins]).
// Благодаря этому версии плагинов задаются в одном месте для всего проекта.

plugins {
    // Android Gradle Plugin (AGP) — сборка Android-приложения (модуль :app).
    // apply false => плагин зарегистрирован в classpath, но не применён к корню.
    alias(libs.plugins.android.application) apply false

    // Плагин Kotlin для Android — компиляция Kotlin-кода под Android.
    alias(libs.plugins.kotlin.android) apply false

    // Плагин Kotlin Compose Compiler — компилятор Jetpack Compose.
    // Начиная с Kotlin 2.0 поставляется отдельным плагином
    // (раньше настраивался через composeOptions.kotlinCompilerExtensionVersion).
    alias(libs.plugins.kotlin.compose) apply false

    // KSP (Kotlin Symbol Processing) — генерация кода на этапе компиляции.
    // Используется Dagger/Hilt и Room для генерации реализаций и DAO.
    alias(libs.plugins.ksp) apply false

    // Hilt — DI-фреймворк поверх Dagger. Плагин автоматизирует генерацию
    // компонентов и валидацию графа зависимостей.
    alias(libs.plugins.hilt) apply false
}