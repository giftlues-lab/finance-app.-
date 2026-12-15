// DiagnosticsProvider — читает информацию о предыдущих завершениях процесса.
// Использует ApplicationExitInfo (API 30+) — система сама хранит причины
// последних kill/crash/ANR без root и без разрешений.
// На Android < 11 возвращает пустой список (ApplicationExitInfo недоступен).

package com.acetools.finance.data.diagnostics

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Описание одного предыдущего завершения процесса
data class ExitRecord(
    val reasonCode: Int,
    val reasonLabel: String,
    val description: String,
    val timestampMs: Long,
    val timestampFormatted: String,
    val status: Int,
    val pssKb: Long,
    val rssKb: Long
) {
    // "Нормальные" завершения — не интересны для диагностики
    fun isNormal(): Boolean {
        return reasonLabel in listOf("USER_REQUESTED", "USER_STOPPED", "EXIT_SELF")
    }

    // Аномальные — интересны (CRASH, ANR, LOW_MEMORY, SIGNALED, ...)
    fun isAbnormal(): Boolean = !isNormal()
}

object DiagnosticsProvider {

    // Читаем последние N завершений процесса (только API 30+)
    fun readPreviousExits(context: Context, maxCount: Int = 5): List<ExitRecord> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return emptyList()
        }

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val list = try {
            am.getHistoricalProcessExitReasons(context.packageName, 0, maxCount)
        } catch (_: Throwable) {
            return emptyList()
        }

        return list.map { info ->
            val ts = info.timestamp
            ExitRecord(
                reasonCode = info.reason,
                reasonLabel = reasonToString(info.reason),
                description = info.description?.toString() ?: "",
                timestampMs = ts,
                timestampFormatted = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(ts)),
                status = info.status,
                pssKb = info.pss,
                rssKb = info.rss
            )
        }
    }

    // Проверить, надо ли показать экран диагностики на этом запуске.
    // Показываем, если последнее завершение было аномальным и мы ещё не показывали его пользователю.
    fun shouldShowDiagnostics(context: Context): Pair<Boolean, List<ExitRecord>> {
        val exits = readPreviousExits(context)
        val latestAbnormal = exits.firstOrNull { it.isAbnormal() } ?: return false to exits

        val markerFile = File(context.filesDir, "last_shown_exit_ts.txt")
        val lastShown = if (markerFile.exists()) {
            markerFile.readText().trim().toLongOrNull() ?: 0L
        } else 0L

        val shouldShow = latestAbnormal.timestampMs > lastShown
        return shouldShow to exits
    }

    // Запомнить, что мы показали диагностику для этого времени
    fun markDiagnosticsShown(context: Context, timestampMs: Long) {
        try {
            File(context.filesDir, "last_shown_exit_ts.txt").writeText(timestampMs.toString())
        } catch (_: Throwable) {
        }
    }

    // Расшифровка reason-кода Android (API 30+)
    @RequiresApi(Build.VERSION_CODES.R)
    private fun reasonToString(reason: Int): String {
        return when (reason) {
            ApplicationExitInfo.REASON_EXIT_SELF -> "EXIT_SELF"
            ApplicationExitInfo.REASON_SIGNALED -> "SIGNALED"
            ApplicationExitInfo.REASON_LOW_MEMORY -> "LOW_MEMORY"
            ApplicationExitInfo.REASON_CRASH -> "CRASH"
            ApplicationExitInfo.REASON_CRASH_NATIVE -> "CRASH_NATIVE"
            ApplicationExitInfo.REASON_ANR -> "ANR"
            ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "INIT_FAILURE"
            ApplicationExitInfo.REASON_PERMISSION_CHANGE -> "PERMISSION_CHANGE"
            ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "EXCESSIVE_RESOURCE_USAGE"
            ApplicationExitInfo.REASON_USER_REQUESTED -> "USER_REQUESTED"
            ApplicationExitInfo.REASON_USER_STOPPED -> "USER_STOPPED"
            ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "DEPENDENCY_DIED"
            ApplicationExitInfo.REASON_OTHER -> "OTHER"
            else -> "UNKNOWN($reason)"
        }
    }
}