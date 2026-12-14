// app/build.gradle.kts — build-скрипт модуля :app (единственный модуль приложения).
// Здесь:
//   • подключаются плагины, объявленные в корневом build.gradle.kts;
//   • настраивается Android-блок (namespace, SDK, Compose, Java/Kotlin-версии);
//   • объявляются зависимости модуля (implementation / ksp).
// Версии библиотек и плагинов приходят из version catalog (gradle/libs.versions.toml)
// через аксессор `libs`.

plugins {
    // Плагин Android Application — превращает модуль в собираемое приложение (APK/AAB).
    alias(libs.plugins.android.application)

    // Плагин Kotlin для Android — компиляция .kt в байткод под Android.
    alias(libs.plugins.kotlin.android)

    // Плагин компилятора Compose — обязателен при использовании Jetpack Compose (Kotlin 2.0+).
    alias(libs.plugins.kotlin.compose)

    // KSP — генерация кода на этапе компиляции (Room DAO, Hilt-компоненты).
    alias(libs.plugins.ksp)

    // Hilt — DI-плагин, автоматизирует генерацию компонентов и проверку графа.
    alias(libs.plugins.hilt)
}

android {
    // Пространство имён (package) для сгенерированного R-класса и BuildConfig.
    // Должно совпадать с пакетами исходников (com.acetools.finance).
    namespace = "com.acetools.finance"

    // Версия Android SDK, с которой компилируется проект (compileSdk).
    // Влияет на доступные API во время компиляции, НЕ на минимальную поддерживаемую ОС.
    compileSdk = 35

    defaultConfig {
        // Уникальный идентификатор приложения в Google Play и на устройстве.
        applicationId = "com.acetools.finance"

        // Минимальная версия Android, на которой запустится приложение (API 28 = Android 9).
        // Ниже — установка невозможна.
        minSdk = 28

        // Целевая версия SDK — на неё ориентируются системные проверки совместимости
        // и поведенческие изменения Android.
        targetSdk = 35

        // Внутренний номер сборки (для обновлений в Google Play, должен монотонно расти).
        versionCode = 1

        // Отображаемая версия для пользователя (semver-подобная строка).
        versionName = "0.1.0"
    }

    buildFeatures {
        // Включает генерацию кода и поддержку Jetpack Compose в модуле.
        // Без этого флага @Composable-функции не скомпилируются.
        compose = true
    }

    compileOptions {
        // Совместимость исходников и байткода с Java 17.
        // Требуется современными AGP и рядом библиотек (Hilt, Room и др.).
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        // Целевая JVM-версия для Kotlin-компилятора. Должна совпадать с compileOptions,
        // иначе возможны ошибки несовместимости байткода.
        jvmTarget = "17"
    }
}

dependencies {
    // --- AndroidX Core / Activity ---
    implementation(libs.androidx.core.ktx)            // базовые расширения Kotlin для Android
    implementation(libs.androidx.activity.compose)   // ComponentActivity + setContent {}

    // --- Jetpack Compose (версии выравниваются через BOM) ---
    // platform(...) — импортирует BOM, который задаёт согласованные версии всех compose-* библиотек.
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)                 // базовые UI-компоненты Compose
    implementation(libs.androidx.material3)          // Material 3 компоненты
    implementation(libs.androidx.material.icons)     // расширенный набор иконок Material

    // --- Навигация и жизненный цикл ---
    implementation(libs.androidx.navigation.compose)             // NavHost, composable()
    implementation(libs.androidx.lifecycle.viewmodel.compose)   // viewModel() в Compose

    // --- DataStore ---
    implementation(libs.androidx.datastore.preferences)         // key-value хранилище настроек

    // --- Hilt (DI) ---
    implementation(libs.hilt.android)                // runtime Hilt/Dagger
    ksp(libs.hilt.compiler)                          // процессор аннотаций Hilt (генерация кода)
    implementation(libs.hilt.navigation.compose)     // интеграция Hilt с Navigation Compose (hiltViewModel())

    // --- Room (SQLite ORM) ---
    implementation(libs.room.runtime)                // runtime Room
    implementation(libs.room.ktx)                    // корутинные расширения (suspend DAO)
    ksp(libs.room.compiler)                          // процессор аннотаций Room (генерация DAO/БД)
}