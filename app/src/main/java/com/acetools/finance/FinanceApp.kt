// FinanceApp — класс Application для всего приложения.
// Первая точка входа при старте процесса.
// Ссылка на класс задана в AndroidManifest.xml: android:name=".FinanceApp".

package com.acetools.finance

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// @HiltAndroidApp — поднимает DI-контейнер Hilt при старте приложения.
// Без неё @AndroidEntryPoint в MainActivity упадёт с ошибкой компиляции.
@HiltAndroidApp
class FinanceApp : Application()