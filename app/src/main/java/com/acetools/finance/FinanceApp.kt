// FinanceApp — класс Application.
// Исправлено:
//   • wasPreviousSessionUnclosed() вызывается ДО записи нового APP_START;
//   • результат пишется в флаг pending_unclosed.flag для MainActivity.

package com.acetools.finance

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.os.Process
import com.acetools.finance.data.diagnostics.TimelineLogger
import dagger.hilt.android.HiltAndroidApp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@HiltAndroidApp
class FinanceApp : Application() {

    private val heartbeatHandler = Handler(Looper.getMainLooper())
    private val heartbeatRunnable = object : Runnable {
        override fun run() {
            TimelineLogger.log(this@FinanceApp, "♥ heartbeat")
            heartbeatHandler.postDelayed(this, 2_000)
        }
    }

    override fun onCreate() {
        super.onCreate()

        // 1. Сначала проверяем ПРОШЛУЮ сессию (до записи нового APP_START!)
        val previousWasUnclosed = TimelineLogger.wasPreviousSessionUnclosed(this)
        TimelineLogger.setPendingUnclosedFlag(this, previousWasUnclosed)

        // 2. Теперь пишем старт текущей сессии
        TimelineLogger.log(this, "APP_START")

        // 3. Запускаем heartbeat (каждые 2 сек)
        heartbeatHandler.post(heartbeatRunnable)

        // 4. Глобальный обработчик Java-исключений
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            TimelineLogger.log(
                this,
                "UNCAUGHT_EXCEPTION: ${throwable.javaClass.name}: ${throwable.message}"
            )
            try {
                val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                val log = buildString {
                    appendLine("=== CRASH REPORT ===")
                    appendLine("Time: $time")
                    appendLine("Thread: ${thread.name}")
                    appendLine("Exception: ${throwable.javaClass.name}: ${throwable.message}")
                    appendLine()
                    appendLine(throwable.stackTraceToString())
                }
                File(filesDir, "crash_log.txt").writeText(log)
                getExternalFilesDir(null)?.let { dir ->
                    File(dir, "crash_log.txt").writeText(log)
                }
            } catch (_: Throwable) {
            }
            if (defaultHandler != null) {
                defaultHandler.uncaughtException(thread, throwable)
            } else {
                Process.killProcess(Process.myPid())
                System.exit(1)
            }
        }
    }
}