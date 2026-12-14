// settings.gradle.kts — корневой файл настроек Gradle-проекта.
// Здесь задаётся: откуда брать плагины Gradle, откуда брать зависимости модулей,
// режим разрешения репозиториев и состав проекта (какие модули в него включены).

// Блок pluginManagement отвечает за репозитории, из которых Gradle
// разрешает (скачивает) сами плагины, подключаемые через блок plugins {}.
pluginManagement {
    repositories {
        google()             // Google Maven — Android Gradle Plugin (AGP) и AndroidX-плагины
        mavenCentral()       // Maven Central — общие библиотеки и плагины (Kotlin, Dagger и т.п.)
        gradlePluginPortal() // официальный портал Gradle-плагинов (community plugins)
    }
}

// Блок dependencyResolutionManagement отвечает за репозитории, из которых
// разрешаются зависимости модулей (implementation, api, ksp, testImplementation и т.д.).
dependencyResolutionManagement {
    // FAIL_ON_PROJECT_REPOS запрещает объявлять репозитории в build.gradle.kts
    // отдельных модулей. Все репозитории должны быть перечислены только здесь —
    // это централизует управление источниками зависимостей и исключает разнобой.
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()       // Google Maven — AndroidX, Compose, Room, Hilt и др.
        mavenCentral() // Maven Central — Kotlin, Kotlinx Coroutines, Dagger и др.
    }
}

// Имя корневого проекта — используется Gradle/IDE в отображении и в именах артефактов.
rootProject.name = "FinanceApp"

// Подключение модулей проекта.
// ":app" — единственный модуль приложения на старте.
// При добавлении новых модулей (например, ":core", ":feature:home")
// их нужно перечислить здесь через include(...), иначе Gradle их не увидит.
include(":app")
