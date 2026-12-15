// FinanceApp — класс Application.
// Устанавливает глобальный обработчик необработанных исключений:
// при любом падении сохраняет стек-трейс в файл crash_log.txt
// во внутренней памяти приложения (filesDir) и во внешней папке приложения.

package com.acetools.finance

import android.app.Application
import android.os.Process
import dagger.hilt.android.HiltAndroidApp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@HiltAndroidApp
class FinanceApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Запоминаем стандартный обработчик Android (вызывается в конце)
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

        // Перехватываем любые необработанные исключения в любом потоке
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                // Формируем читаемый текст лога
                val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                val log = buildString {
                    appendLine("=== CRASH REPORT ===")
                    appendLine("Time: $time")
                    appendLine("Thread: ${thread.name}")
                    appendLine("Exception: ${throwable.javaClass.name}: ${throwable.message}")
                    appendLine()
                    appendLine(throwable.stackTraceToString())
                }

                // 1. Сохраняем во внутреннюю память приложения (гарантированно доступна)
                File(filesDir, "crash_log.txt").writeText(log)

                // 2. Дублируем во внешнюю папку приложения (на случай доступа через файловый менеджер)
                getExternalFilesDir(null)?.let { dir ->
                    File(dir, "crash_log.txt").writeText(log)
                }
            } catch (_: Throwable) {
                // Если логгер сам упал — игнорируем, главное не зациклиться
            }

            // Передаём управление стандартному обработчику (он завершит процесс)
            if (defaultHandler != null) {
                defaultHandler.uncaughtException(thread, throwable)
            } else {
                Process.killProcess(Process.myPid())
                System.exit(1)
            }
        }
    }
}