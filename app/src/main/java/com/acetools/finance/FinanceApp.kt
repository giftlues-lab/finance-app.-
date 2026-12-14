// FinanceApp.kt — класс Application для всего приложения.
// Первая точка входа при старте процесса (создаётся до любой Activity).
// Ссылка на класс задана в AndroidManifest.xml: android:name=".FinanceApp".

package com.acetools.finance

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// @HiltAndroidApp — ключевая аннотация Hilt для Application.
// Генерирует SingletonComponent (корневой граф зависимостей),
// создаёт суперкласс Hilt_FinanceApp и поднимает DI-контейнер при старте.
// Без неё @AndroidEntryPoint в MainActivity не скомпилируется.
@HiltAndroidApp
class FinanceApp : Application()