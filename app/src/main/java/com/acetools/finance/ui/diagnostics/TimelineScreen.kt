// TimelineScreen — показывает timeline.log пользователю.
// Появляется на следующем запуске после аномального завершения.

package com.acetools.finance.ui.diagnostics

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.acetools.finance.data.diagnostics.TimelineLogger

@Composable
fun TimelineScreen(
    timelineText: String,
    onContinue: () -> Unit
) {
    val context = LocalContext.current

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Timeline предыдущего запуска",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Последние строки — то, на чём всё оборвалось. Если после ♥ heartbeat нет onStop — процесс убит резко.",
                style = MaterialTheme.typography.bodySmall
            )

            SelectionContainer(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Text(
                    text = timelineText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, timelineText)
                        }
                        context.startActivity(
                            Intent.createChooser(send, "Отправить timeline")
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Поделиться")
                }
                OutlinedButton(
                    onClick = {
                        TimelineLogger.log(context, "USER_DISMISSED_TIMELINE")
                        onContinue()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Продолжить")
                }
            }
        }
    }
}