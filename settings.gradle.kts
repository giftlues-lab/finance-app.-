// settings.gradle.kts — корневой файл настроек Gradle.
// Читается в самом начале, до build.gradle.kts.
// Здесь задаются: репозитории для плагинов, репозитории для зависимостей,
// имя проекта и список подключённых модулей.

pluginManagement {
    // Репозитории, из которых Gradle скачивает сами ПЛАГИНЫ
    // (подключаемые через блок plugins {}).
    repositories {
        google()             // Android Gradle Plugin, AndroidX-плагины
        mavenCentral()       // общие плагины и библиотеки (Kotlin, Dagger и т.п.)
        gradlePluginPortal() // официальный портал Gradle-плагинов
    }
}

dependencyResolutionManagement {
    // FAIL_ON_PROJECT_REPOS — запрещает объявлять репозитории в build.gradle.kts
    // отдельных модулей. Все репозитории должны быть перечислены только здесь.
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()       // AndroidX, Compose, Room, Hilt и др.
        mavenCentral() // Kotlin, Coroutines, Dagger и др.
    }
}

// Имя корневого проекта (видно в IDE, используется в именах артефактов).
rootProject.name = "FinanceApp"

// Подключение модулей. Сейчас один модуль: :app.
include(":app")
