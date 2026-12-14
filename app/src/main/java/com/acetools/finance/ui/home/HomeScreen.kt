// HomeScreen.kt — стартовый экран (Routes.HOME).
// Пока заглушка: Scaffold + Box по центру + текстовый плейсхолдер
// из строковых ресурсов. Вызывается из AppNavHost.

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

// @Composable — вызывается из NavHost.
@Composable
fun HomeScreen() {
    // Scaffold — каркас экрана Material 3.
    // Лямбда получает PaddingValues (отступы под системные бары и слоты Scaffold),
    // их обязательно нужно применить к контенту.
    Scaffold { padding ->
        // Box — контейнер с выравниванием.
        //   fillMaxSize() — растянуть на весь экран;
        //   padding(padding) — применить отступы Scaffold (важно для edge-to-edge).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            // Text — плейсхолдер. stringResource берёт строку из strings.xml
            // (для ru — values/, для en — values-en/).
            Text(text = stringResource(R.string.home_placeholder))
        }
    }
}