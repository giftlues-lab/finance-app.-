// MainActivity — точка входа UI.
// Перед показом AppNavHost проверяет, есть ли сохранённый crash_log.txt.
// Если есть — показывает экран с текстом ошибки вместо обычного интерфейса,
// чтобы приложение не упало снова, пока пользователь читает/копирует лог.

package com.acetools.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.acetools.finance.ui.crash.CrashScreen
import com.acetools.finance.ui.navigation.AppNavHost
import com.acetools.finance.ui.theme.FinanceTheme
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Проверяем наличие сохранённого лога падения
        val crashFile = File(filesDir, "crash_log.txt")
        val crashText = if (crashFile.exists()) crashFile.readText() else null

        setContent {
            FinanceTheme {
                if (!crashText.isNullOrBlank()) {
                    // Показываем экран с ошибкой вместо основного UI
                    CrashScreen(
                        crashText = crashText,
                        onClearAndRestart = {
                            // Удаляем лог и пересоздаём Activity — запустится обычный экран
                            crashFile.delete()
                            recreate()
                        }
                    )
                } else {
                    // Обычный запуск
                    AppNavHost()
                }
            }
        }
    }
}