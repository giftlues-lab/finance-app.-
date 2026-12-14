// app/build.gradle.kts — build-скрипт модуля :app.
// Здесь: плагины модуля, настройки Android, buildTypes и зависимости.

plugins {
    alias(libs.plugins.android.application)  // сборка APK/AAB
    alias(libs.plugins.kotlin.android)       // компиляция Kotlin
    alias(libs.plugins.kotlin.compose)       // компилятор Compose
    alias(libs.plugins.ksp)                  // генерация кода (Room, Hilt)
    alias(libs.plugins.hilt)                 // DI
}

android {
    // Пространство имён для сгенерированного R и BuildConfig.
    namespace = "com.acetools.finance"

    // Версия SDK для компиляции.
    compileSdk = 35

    defaultConfig {
        // Уникальный ID приложения (Google Play, устройство).
        applicationId = "com.acetools.finance"

        // Минимальная поддерживаемая версия Android (API 28 = Android 9).
        minSdk = 28

        // Целевая версия SDK.
        targetSdk = 35

        // Внутренний номер сборки (для обновлений в Play).
        versionCode = 1

        // Отображаемая версия для пользователя.
        versionName = "0.1.0"

        // Раннер для инструментальных тестов (androidTest).
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // Debug-сборка без минификации — быстрее, удобнее отлаживать.
            isMinifyEnabled = false
        }

        release {
            // R8: сжатие, оптимизация и обфускация кода.
            isMinifyEnabled = true

            // Удаление неиспользуемых ресурсов (требует isMinifyEnabled = true).
            isShrinkResources = true

            // Файлы правил R8/ProGuard.
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            // Подпись release-сборки настраивается позже (keystore в GitHub Secrets).
        }
    }

    buildFeatures {
        // Включает генерацию кода и поддержку Jetpack Compose.
        compose = true
    }

    compileOptions {
        // Java 17 — требуется AGP 8.x и рядом библиотек.
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        // Целевая JVM-версия Kotlin (должна совпадать с compileOptions).
        jvmTarget = "17"
    }
}

dependencies {
    // --- Core / Activity ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // --- Compose (версии выравниваются BOM) ---
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons)

    // @Preview-совместимость (лёгкая зависимость, нужна и в release).
    implementation(libs.androidx.ui.tooling.preview)

    // --- Navigation / Lifecycle ---
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // --- DataStore ---
    implementation(libs.androidx.datastore.preferences)

    // --- Hilt ---
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // --- Room ---
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // --- Debug-инструменты Compose (тяжёлые, только в debug) ---
    debugImplementation(libs.androidx.ui.tooling)

    // --- Unit-тесты (JVM) ---
    testImplementation(libs.junit)

    // --- Instrumentation-тесты (на устройстве/эмуляторе) ---
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.test.manifest)
}
