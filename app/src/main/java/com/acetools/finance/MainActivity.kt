// MainActivity — точка входа UI.
// Исправлено:
//   • hasUnclosedSession берётся из consumePendingUnclosedFlag() (уже вычислен до APP_START);
//   • остальная логика без изменений.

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
import com.acetools.finance.data.diagnostics.TimelineLogger
import com.acetools.finance.ui.crash.CrashScreen
import com.acetools.finance.ui.diagnostics.DiagnosticsScreen
import com.acetools.finance.ui.diagnostics.TimelineScreen
import com.acetools.finance.ui.navigation.AppNavHost
import com.acetools.finance.ui.theme.FinanceTheme
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        TimelineLogger.log(this, "MainActivity.onCreate")

        val crashFile = File(filesDir, "crash_log.txt")
        val initialCrashText = if (crashFile.exists()) crashFile.readText() else null

        val (shouldShowDiag, previousExits) = DiagnosticsProvider.shouldShowDiagnostics(this)
        val latestAbnormalTs = previousExits.firstOrNull { it.isAbnormal() }?.timestampMs

        val timelineText = TimelineLogger.read(this)
        // Читаем флаг, который FinanceApp выставил ДО записи нового APP_START
        val hasUnclosedSession = TimelineLogger.consumePendingUnclosedFlag(this)
        val appContext = applicationContext

        setContent {
            var showDiagnostics by remember { mutableStateOf(shouldShowDiag) }
            var currentCrashText by remember { mutableStateOf(initialCrashText) }
            var showTimeline by remember { mutableStateOf(hasUnclosedSession) }

            FinanceTheme {
                when {
                    !currentCrashText.isNullOrBlank() -> {
                        CrashScreen(
                            crashText = currentCrashText!!,
                            onClearAndRestart = {
                                crashFile.delete()
                                currentCrashText = null
                                showDiagnostics = false
                                showTimeline = false
                            }
                        )
                    }
                    showTimeline -> {
                        TimelineScreen(
                            timelineText = timelineText,
                            onContinue = {
                                showTimeline = false
                            }
                        )
                    }
                    showDiagnostics -> {
                        DiagnosticsScreen(
                            exits = previousExits,
                            onContinue = {
                                latestAbnormalTs?.let {
                                    DiagnosticsProvider.markDiagnosticsShown(appContext, it)
                                }
                                showDiagnostics = false
                            }
                        )
                    }
                    else -> {
                        AppNavHost()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        TimelineLogger.log(this, "MainActivity.onResume")
    }

    override fun onPause() {
        TimelineLogger.log(this, "MainActivity.onPause")
        super.onPause()
    }

    override fun onStop() {
        TimelineLogger.log(this, "MainActivity.onStop")
        super.onStop()
    }

    override fun onDestroy() {
        TimelineLogger.log(this, "MainActivity.onDestroy")
        if (isFinishing) {
            TimelineLogger.log(this, "APP_CLEAN_EXIT")
        }
        super.onDestroy()
    }
}