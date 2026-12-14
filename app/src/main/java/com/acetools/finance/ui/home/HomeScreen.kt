// HomeScreen — стартовый экран (маршрут Routes.HOME).
// Сейчас заглушка: Scaffold + центрированный текст-плейсхолдер.

package com.acetools.finance.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.acetools.finance.R

@Composable
fun HomeScreen() {
    // Scaffold — каркас экрана; padding — отступы под системные бары
    Scaffold { padding ->
        // Box с выравниванием содержимого по центру
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            // Текст-плейсхолдер из строковых ресурсов (локализуется)
            Text(text = stringResource(R.string.home_placeholder))
        }
    }
}