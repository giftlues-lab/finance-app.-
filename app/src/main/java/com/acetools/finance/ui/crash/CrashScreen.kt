// CrashScreen — экран просмотра лога падения.
// Показывает текст ошибки в моноширинном шрифте, позволяет:
//   • скопировать в буфер обмена;
//   • поделиться через любое приложение (Telegram, почта, заметки);
//   • очистить лог и перезапустить обычный экран.

package com.acetools.finance.ui.crash

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CrashScreen(
    crashText: String,
    onClearAndRestart: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Приложение упало. Текст ошибки ниже:",
                style = MaterialTheme.typography.titleMedium
            )

            // Ряд кнопок: Копировать / Поделиться
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(crashText))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Копировать")
                }

                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, crashText)
                        }
                        context.startActivity(
                            Intent.createChooser(sendIntent, "Отправить лог ошибки")
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Поделиться")
                }
            }

            // Прокручиваемый текст ошибки (можно выделять и копировать вручную)
            SelectionContainer(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Text(
                    text = crashText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                )
            }

            // Кнопка сброса ошибки и перезапуска
            OutlinedButton(
                onClick = onClearAndRestart,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Очистить ошибку и перезапустить")
            }
        }
    }
}