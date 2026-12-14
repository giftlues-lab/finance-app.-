// HomeScreen.kt — стартовый экран приложения (маршрут Routes.HOME).
// На текущем этапе это заглушка: Scaffold + Box по центру с текстом-плейсхолдером
// из строковых ресурсов. Экран вызывается из AppNavHost при старте приложения.
//
// Структура:
//   • Scaffold — Material 3-каркас экрана (отвечает за отступы под системные бары,
//     слоты topBar/bottomBar/fab и т.д.; сейчас используется только padding);
//   • Box      — контейнер, центрирующий дочерний контент;
//   • Text     — текстовый плейсхолдер, локализованный через stringResource.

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

// @Composable — HomeScreen вызывается из NavHost (composable(Routes.HOME) { HomeScreen() }).
// Пока не принимает параметров; при появлении ViewModel/навигации сюда добавят
// hiltViewModel(), navController и т.п.
@Composable
fun HomeScreen() {
    // Scaffold { padding -> ... } — Material 3-каркас экрана.
    // Лямбда получает PaddingValues — отступы, которые нужно учесть,
    // чтобы контент не перекрывался системными барами/слотами Scaffold.
    // Сейчас слоты topBar/bottomBar/fab не заданы, но padding всё равно
    // нужно применять — Scaffold резервирует место под системные insets.
    Scaffold { padding ->
        // Box — контейнер с выравниванием дочерних элементов.
        // Modifier:
        //   • fillMaxSize()    — растянуть Box на весь доступный размер экрана;
        //   • padding(padding) — применить отступы, полученные от Scaffold
        //                        (важно для edge-to-edge: контент не залезет под бары).
        // contentAlignment = Alignment.Center — центрировать содержимое
        // по горизонтали и вертикали.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            // Text — простой текстовый composable.
            // stringResource(R.string.home_placeholder) — берёт строку из
            // res/values/strings.xml (или values-en/strings.xml для английской локали).
            // R импортирован из com.acetools.finance.R (namespace из app/build.gradle.kts).
            Text(text = stringResource(R.string.home_placeholder))
        }
    }
}