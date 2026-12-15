// FinanceApp — класс Application.
// Изменения:
//   • пишет APP_START в timeline.log;
//   • запускает heartbeat каждые 2 сек (Handler на главном потоке);
//   • сохраняет Java-исключения в crash_log.txt (как раньше);
//   • дублирует всё в timeline.log.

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
        TimelineLogger.log(this, "APP_START")

        // Запускаем heartbeat (каждые 2 сек)
        heartbeatHandler.post(heartbeatRunnable)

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