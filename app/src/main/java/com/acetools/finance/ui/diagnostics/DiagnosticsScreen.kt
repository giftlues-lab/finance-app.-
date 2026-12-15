// DiagnosticsScreen — экран диагностики предыдущего завершения.
// Показывает причину последнего падения/убийства процесса.
// Можно поделиться текстом (Telegram, заметки и т.п.) и продолжить работу.

package com.acetools.finance.ui.diagnostics

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.acetools.finance.data.diagnostics.ExitRecord

@Composable
fun DiagnosticsScreen(
    exits: List<ExitRecord>,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val abnormalExits = exits.filter { it.isAbnormal() }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Диагностика предыдущего запуска",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Приложение ранее завершилось аномально. Ниже — возможные причины.",
                style = MaterialTheme.typography.bodyMedium
            )

            // Список аномальных завершений
            abnormalExits.forEachIndexed { index, exit ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${index + 1}. ${exit.reasonLabel}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = "Время: ${exit.timestampFormatted}")
                        Text(text = "Status: ${exit.status}")
                        Text(text = "PSS: ${exit.pssKb / 1024} MB, RSS: ${exit.rssKb / 1024} MB")
                        if (exit.description.isNotBlank()) {
                            Text(text = "Описание: ${exit.description}")
                        }
                        val hint = hintForReason(exit.reasonLabel)
                        if (hint.isNotEmpty()) {
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Если список пуст (Android < 11) — сообщаем
            if (abnormalExits.isEmpty()) {
                Text(
                    text = "На этом устройстве недоступен API диагностики (нужен Android 11+).",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Кнопка «Поделиться»
            Button(
                onClick = {
                    val text = buildDiagnosticsText(exits)
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(
                        Intent.createChooser(sendIntent, "Отправить диагностику")
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Поделиться диагностикой")
            }

            // Кнопка «Продолжить»
            OutlinedButton(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Продолжить работу приложения")
            }
        }
    }
}

// Подсказка по причине завершения
private fun hintForReason(label: String): String = when (label) {
    "CRASH" -> "Java-исключение в приложении. Если был сохранён crash_log.txt — покажется отдельным экраном."
    "ANR" -> "Приложение не отвечало >5 сек. Возможно тяжёлая операция на главном потоке или зависание в Compose."
    "CRASH_NATIVE" -> "Native crash (C/C++). Например, Skia/Room native/Compose native."
    "SIGNALED" -> "Процесс убит сигналом ОС (SIGSEGV/SIGABRT и т.п.). Часто — native crash."
    "LOW_MEMORY" -> "Система убила приложение из-за нехватки памяти (LMK)."
    "EXCESSIVE_RESOURCE_USAGE" -> "Превышен лимит ресурсов (CPU/память/сеть)."
    else -> ""
}

// Текст для шаринга
private fun buildDiagnosticsText(exits: List<ExitRecord>): String = buildString {
    appendLine("=== Finance App Diagnostics ===")
    appendLine()
    exits.forEachIndexed { idx, exit ->
        appendLine("#${idx + 1}: ${exit.reasonLabel}")
        appendLine("  Time: ${exit.timestampFormatted}")
        appendLine("  Status: ${exit.status}")
        appendLine("  PSS: ${exit.pssKb / 1024} MB, RSS: ${exit.rssKb / 1024} MB")
        if (exit.description.isNotBlank()) {
            appendLine("  Description: ${exit.description}")
        }
        appendLine()
    }
}