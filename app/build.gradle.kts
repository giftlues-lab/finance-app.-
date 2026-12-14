// app/build.gradle.kts — build-скрипт модуля :app.
// Плагины, Android-блок, зависимости модуля.
// ВАЖНО: содержит фиксы для checkDebugDuplicateClasses и META-INF.

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

// ФИКС дублирующихся классов ListenableFuture:
// одна из зависимостей тянет com.google.guava:listenablefuture:1.0,
// а AndroidX ожидает com.google.guava:listenablefuture:9999.0-empty-to-avoid-conflict-with-guava.
// Принудительно выбираем пустую заглушку — конфликт Duplicate class исчезает.
configurations.all {
    resolutionStrategy {
        force("com.google.guava:listenablefuture:9999.0-empty-to-avoid-conflict-with-guava")
    }
}

android {
    // Пространство имён для R-класса и BuildConfig
    namespace = "com.acetools.finance"

    // Версия SDK, с которой компилируется проект
    compileSdk = 35

    defaultConfig {
        // Уникальный идентификатор приложения
        applicationId = "com.acetools.finance"

        // Минимальная версия Android (API 28 = Android 9)
        minSdk = 28

        // Целевая версия SDK
        targetSdk = 35

        // Внутренний номер сборки (для обновлений)
        versionCode = 1

        // Отображаемая версия
        versionName = "0.1.0"
    }

    // Типы сборки
    buildTypes {
        debug {
            // Суффикс к applicationId — можно ставить debug и release рядом
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
        }
        release {
            // R8 отключён на этапе каркаса, чтобы не было сюрпризов с ProGuard
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        // Включает поддержку Jetpack Compose
        compose = true
    }

    compileOptions {
        // Java 17
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        // Целевая JVM-версия для Kotlin
        jvmTarget = "17"
    }

    // ФИКС конфликтов файлов метаданных в META-INF
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.0}"
            excludes += "/META-INF/LICENSE*"
        }
    }
}

dependencies {
    // --- AndroidX Core / Activity ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // --- Jetpack Compose (BOM выравнивает версии) ---
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons)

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
}