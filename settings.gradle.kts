// settings.gradle.kts — корневой файл настроек Gradle-проекта.
// Задаёт: репозитории для плагинов и зависимостей, имя проекта, состав модулей.

// Репозитории для разрешения Gradle-плагинов
pluginManagement {
    repositories {
        google()             // Android Gradle Plugin и AndroidX-плагины
        mavenCentral()       // общие библиотеки и плагины
        gradlePluginPortal() // community-плагины Gradle
    }
}

// Репозитории для разрешения зависимостей модулей
dependencyResolutionManagement {
    // Запрет объявлять репозитории в build.gradle.kts модулей —
    // все репозитории должны быть только здесь.
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Имя корневого проекта
rootProject.name = "FinanceApp"

// Подключение модулей проекта (сейчас один модуль :app)
include(":app")