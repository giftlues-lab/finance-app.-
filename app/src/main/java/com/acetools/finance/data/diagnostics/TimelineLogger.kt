// TimelineLogger — пишет события приложения в timeline.log.
// Исправлено:
//   • проверка «прошлая сессия не закрыта» теперь вызывается ДО записи нового APP_START;
//   • результат сохраняется в файл-флаг pending_unclosed.flag,
//     который читает и удаляет MainActivity.

package com.acetools.finance.data.diagnostics

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimelineLogger {

    private const val FILE_NAME = "timeline.log"
    private const val FLAG_NAME = "pending_unclosed.flag"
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
            } catch (_: Throwable) {
            }
        }
    }

    // Прочитать текущий лог
    fun read(context: Context): String {
        return try {
            val file = File(context.applicationContext.filesDir, FILE_NAME)
            if (file.exists()) file.readText() else ""
        } catch (_: Throwable) {
            ""
        }
    }

    // Проверить, была ли ПРЕДЫДУЩАЯ сессия незавершённой.
    // ВАЖНО: вызывать ДО log(context, "APP_START").
    fun wasPreviousSessionUnclosed(context: Context): Boolean {
        val content = read(context)
        if (content.isBlank()) return false
        val lines = content.lines().filter { it.isNotBlank() }
        val startIndices = lines.mapIndexedNotNull { index, line ->
            if (line.contains("APP_START")) index else null
        }
        if (startIndices.isEmpty()) return false

        val lastStartIndex = startIndices.last()
        val afterLastStart = lines.drop(lastStartIndex + 1)

        // Сессия считается чисто закрытой, если после последнего APP_START
        // был один из маркеров нормального завершения/сворачивания.
        val closedCleanly = afterLastStart.any { line ->
            line.contains("APP_CLEAN_EXIT") ||
                line.contains("MainActivity.onStop") ||
                line.contains("USER_DISMISSED_TIMELINE")
        }
        return !closedCleanly
    }

    // Сохранить флаг для MainActivity (показывать ли Timeline)
    fun setPendingUnclosedFlag(context: Context, unclosed: Boolean) {
        try {
            val flag = File(context.applicationContext.filesDir, FLAG_NAME)
            if (unclosed) flag.writeText("1") else flag.delete()
        } catch (_: Throwable) {
        }
    }

    // Прочитать и сбросить флаг (чтобы экран не показывался повторно)
    fun consumePendingUnclosedFlag(context: Context): Boolean {
        return try {
            val flag = File(context.applicationContext.filesDir, FLAG_NAME)
            if (flag.exists()) {
                val value = flag.readText().trim() == "1"
                flag.delete()
                value
            } else false
        } catch (_: Throwable) {
            false
        }
    }

    // Очистить лог
    fun clear(context: Context) {
        try {
            File(context.applicationContext.filesDir, FILE_NAME).delete()
            File(context.applicationContext.filesDir, FLAG_NAME).delete()
        } catch (_: Throwable) {
        }
    }
}