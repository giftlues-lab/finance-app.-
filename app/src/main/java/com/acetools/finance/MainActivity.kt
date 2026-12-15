// MainActivity — точка входа UI.
// Порядок проверок при старте:
//   1) есть crash_log.txt (был Java crash) → CrashScreen с текстом ошибки;
//   2) было аномальное завершение (ANR / native crash / low memory) → DiagnosticsScreen;
//   3) иначе → обычный AppNavHost.

package com.acetools.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.acetools.finance.data.diagnostics.DiagnosticsProvider
import com.acetools.finance.ui.crash.CrashScreen
import com.acetools.finance.ui.diagnostics.DiagnosticsScreen
import com.acetools.finance.ui.navigation.AppNavHost
import com.acetools.finance.ui.theme.FinanceTheme
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Проверяем наличие сохранённого лога Java-падения
        val crashFile = File(filesDir, "crash_log.txt")
        val initialCrashText = if (crashFile.exists()) crashFile.readText() else null

        // Проверяем причину предыдущего завершения (ANR, native crash, low memory...)
        val (shouldShowDiag, previousExits) = DiagnosticsProvider.shouldShowDiagnostics(this)
        val latestAbnormalTs = previousExits.firstOrNull { it.isAbnormal() }?.timestampMs
        val appContext = applicationContext

        setContent {
            // Состояние: показывать ли диагностику / лог
            var showDiagnostics by remember { mutableStateOf(shouldShowDiag) }
            var currentCrashText by remember { mutableStateOf(initialCrashText) }

            FinanceTheme {
                when {
                    !currentCrashText.isNullOrBlank() -> {
                        // Показываем лог Java-падения
                        CrashScreen(
                            crashText = currentCrashText!!,
                            onClearAndRestart = {
                                crashFile.delete()
                                currentCrashText = null
                                showDiagnostics = false
                            }
                        )
                    }
                    showDiagnostics -> {
                        // Показываем диагностику аномального завершения
                        DiagnosticsScreen(
                            exits = previousExits,
                            onContinue = {
                                // Помечаем, что уже показали — на следующем запуске не повторится
                                latestAbnormalTs?.let {
                                    DiagnosticsProvider.markDiagnosticsShown(appContext, it)
                                }
                                showDiagnostics = false
                            }
                        )
                    }
                    else -> {
                        // Обычный запуск
                        AppNavHost()
                    }
                }
            }
        }
    }
}