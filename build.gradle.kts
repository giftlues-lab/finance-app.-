// build.gradle.kts (корневой) — объявление плагинов для всего проекта.
// Здесь плагины только ОБЪЯВЛЯЮТСЯ (apply false), но НЕ применяются.
// Реально применяются в app/build.gradle.kts.
//
// alias(libs.plugins.<alias>) берёт координаты плагина из version catalog
// (gradle/libs.versions.toml, секция [plugins]).

plugins {
    // Android Gradle Plugin — сборка Android-модуля :app.
    alias(libs.plugins.android.application) apply false

    // Плагин Kotlin для Android — компиляция .kt в байткод под Android.
    alias(libs.plugins.kotlin.android) apply false

    // Компилятор Jetpack Compose (с Kotlin 2.0 поставляется отдельным плагином).
    alias(libs.plugins.kotlin.compose) apply false

    // KSP — генерация кода на этапе компиляции (Room DAO, Hilt-компоненты).
    alias(libs.plugins.ksp) apply false

    // Hilt — DI-плагин поверх Dagger.
    alias(libs.plugins.hilt) apply false
}
