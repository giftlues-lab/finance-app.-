// AppNavHost.kt — корневой навигационный хост приложения (Navigation Compose).
// Здесь:
//   • объявлены маршруты (объект Routes) — строковые идентификаторы экранов;
//   • функция AppNavHost() создаёт NavHostController и NavHost,
//     связывая маршруты с конкретными composable-экранами.
//
// Сейчас в графе один маршрут — HOME, отрисовывающий HomeScreen.
// По мере роста проекта сюда добавляются новые маршруты и вложенные графы
// (например, добавление/редактирование транзакции, настройки, отчёты).

package com.acetools.finance.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.acetools.finance.ui.home.HomeScreen

// Routes — централизованное хранилище строковых маршрутов.
// object => singleton, значения константные (const val), доступны как Routes.HOME.
// Вынесение маршрутов в отдельный объект:
//   • защищает от опечаток (IDE подсказывает, компилятор ловит опечатки);
//   • упрощает навигацию из разных экранов (navController.navigate(Routes.HOME));
//   • позволяет легко переименовать/переструктурировать маршруты в одном месте.
// При необходимости сюда же добавляют маршруты с аргументами
// (например, "transaction/{id}") и хелперы для их формирования.
object Routes {
    // HOME — стартовый экран (главная/дашборд).
    // Значение совпадает с именем константы (принятая практика для простых маршрутов).
    const val HOME = "home"
}

// @Composable — AppNavHost вызывается из MainActivity внутри setContent { FinanceTheme { ... } }.
// Он создаёт граф навигации и держит текущий NavHostController в памяти Compose-дерева.
@Composable
fun AppNavHost() {
    // rememberNavController() — создаёт и запоминает NavHostController.
    // «Запоминает» => контроллер переживает рекомпозиции; при пересоздании Activity
    // (например, поворот экрана) состояние навигации восстанавливается системой.
    // Через navController выполняются navigate(), popBackStack(), navigateUp() и т.д.
    val navController = rememberNavController()

    // NavHost — контейнер графа навигации.
    // Параметры:
    //   navController   — контроллер, которым управляется этот граф;
    //   startDestination — маршрут, который открывается при старте графа
    //                      (здесь — Routes.HOME);
    //   { ... }         — DSL-блок, в котором объявляются все маршруты графа
    //                      через composable(route) { ... }.
    NavHost(navController = navController, startDestination = Routes.HOME) {
        // composable(Routes.HOME) { ... } — регистрирует composable-экран
        // для маршрута "home".
        // Тело лямбды — содержимое экрана; здесь вызывается HomeScreen().
        // Когда текущий маршрут == Routes.HOME, NavHost отрисует этот экран.
        // При добавлении новых экранов сюда добавляются аналогичные блоки:
        //     composable(Routes.SETTINGS) { SettingsScreen() }
        // и т.д.
        composable(Routes.HOME) {
            HomeScreen()
        }
    }
}