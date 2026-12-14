// FinanceApp.kt — класс Application для всего приложения.
// Это первая точка входа при старте процесса: Android создаёт экземпляр
// этого класса ДО любой Activity/Service/Receiver. Здесь удобно размещать
// глобальную инициализацию (DI, логирование, аналитика и т.п.).
//
// Ссылка на этот класс задана в AndroidManifest.xml:
//     android:name=".FinanceApp"
// Поэтому система при старте создаст именно его.

package com.acetools.finance

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// @HiltAndroidApp — ключевая аннотация Hilt для Application-класса.
// Что она делает:
//   • генерирует базовый Hilt-компонент (SingletonComponent) — корневой граф зависимостей;
//   • создаёт Hilt_FinanceApp (суперкласс) и подставляет его как реальный класс приложения;
//   • делает возможным использование @AndroidEntryPoint в Activity/Fragment/Composable-хостах
//     и @Inject в любых классах, участвующих в графе;
//   • при старте приложения поднимает DI-контейнер и валидирует граф.
// Без неё Hilt не работает: @AndroidEntryPoint в MainActivity упадёт с ошибкой компиляции.
@HiltAndroidApp
class FinanceApp : Application()
// Наследуемся от android.app.Application.
// Пустое тело класса (=> скобки без содержимого) — на этом этапе инициализация
// полностью выполняется через аннотацию @HiltAndroidApp.
// По мере роста проекта сюда можно добавлять onCreate() с инициализацией
// (например, Timber, WorkManager, Crashlytics), но для DI обычно ничего не нужно:
// Hilt сам поднимает граф через сгенерированный Hilt_FinanceApp.