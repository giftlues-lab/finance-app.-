// TimelineLogger — пишет события приложения в файл timeline.log
// с метками времени. Ограничение — 500 последних строк.
// Используется для диагностики: после вылета на следующем запуске
// показываем этот лог пользователю.

package com.acetools.finance.data.diagnostics

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimelineLogger {

    private const val FILE_NAME = "timeline.log"
    private const val MAX_LINES = 500
    private val formatter = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
    private val lock = Any()

    // Записать событие в лог (thread-safe)
    fun log(context: Context, event: String) {
        synchronized(lock) {
            try {
                val file = File(context.applicationContext.filesDir, FILE_NAME)
                val newLine = "${formatter.format(Date())} | $event"
                val existing = if (file.exists()) file.readLines() else emptyList()
                val combined = (existing + newLine).takeLast(MAX_LINES)
                file.writeText(combined.joinToString("\n"))
            } catch (_: Throwable) { /* игнорируем */ }
        }
    }

    // Прочитать текущий лог
    fun read(context: Context): String {
        return try {
            val file = File(context.applicationContext.filesDir, FILE_NAME)
            if (file.exists()) file.readText() else ""
        } catch (_: Throwable) { "" }
    }

    // Очистить лог
    fun clear(context: Context) {
        try {
            File(context.applicationContext.filesDir, FILE_NAME).delete()
        } catch (_: Throwable) {}
    }

    // Проверить, был ли предыдущий запуск незавершённым (без onStop/APP_CLEAN_EXIT).
    // Возвращает true, если после последнего APP_START не было явного завершения —
    // значит, процесс, скорее всего, был убит.
    fun hasUnclosedSession(context: Context): Boolean {
        val content = read(context)
        if (content.isBlank()) return false
        val lines = content.lines().filter { it.isNotBlank() }
        val lastStartIdx = lines.indexOfLast { it.contains("APP_START") }
        if (lastStartIdx < 0) return false
        val afterStart = lines.drop(lastStartIdx + 1)
        val hasCleanExit = afterStart.any { line ->
            line.contains("APP_CLEAN_EXIT") ||
                line.contains("MainActivity.onStop") ||
                line.contains("USER_DISMISSED_TIMELINE")
        }
        return !hasCleanExit
    }
}