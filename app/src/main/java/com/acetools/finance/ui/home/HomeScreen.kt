// HomeScreen — главный экран (с логированием в timeline).
// Изменения: добавлены LaunchedEffect для логирования composed/detached/uiState.

package com.acetools.finance.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acetools.finance.R
import com.acetools.finance.data.diagnostics.TimelineLogger
import com.acetools.finance.ui.components.AccountCell
import com.acetools.finance.ui.components.BalanceHeader
import com.acetools.finance.ui.components.CategoryCell
import com.acetools.finance.ui.components.DebtSummaryTile
import com.acetools.finance.ui.components.SectionHeader

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Логируем факт композиции и снятия экрана
    DisposableEffect(Unit) {
        TimelineLogger.log(context, "HomeScreen.attached")
        onDispose {
            TimelineLogger.log(context, "HomeScreen.detached")
        }
    }

    // Логируем каждую эмиссию uiState
    LaunchedEffect(uiState) {
        when (val s = uiState) {
            HomeUiState.Loading -> TimelineLogger.log(context, "uiState: Loading")
            is HomeUiState.Content -> TimelineLogger.log(
                context,
                "uiState: Content(acc=${s.accounts.size}, incCat=${s.incomeCategories.size}, expCat=${s.expenseCategories.size})"
            )
        }
    }

    when (val state = uiState) {
        HomeUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is HomeUiState.Content -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    BalanceHeader(
                        totalBalanceMinor = state.totalBalanceMinor,
                        periodIncomeMinor = state.periodIncomeMinor,
                        periodExpenseMinor = state.periodExpenseMinor,
                        selectedPeriod = state.selectedPeriod,
                        onPeriodSelect = viewModel::setPeriod
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    DebtSummaryTile(
                        owedToMeMinor = state.owedToMeMinor,
                        iOweMinor = state.iOweMinor
                    )
                }

                if (state.incomeCategories.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SectionHeader(textRes = R.string.section_income)
                    }
                    items(
                        items = state.incomeCategories,
                        key = { "inc_${it.id}" }
                    ) { category ->
                        CategoryCell(
                            category = category,
                            totalAmountMinor = state.incomeTotals[category.id] ?: 0L
                        )
                    }
                }

                if (state.accounts.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SectionHeader(textRes = R.string.section_accounts)
                    }
                    items(
                        items = state.accounts,
                        key = { "acc_${it.account.id}" }
                    ) { account ->
                        AccountCell(account = account)
                    }
                }

                if (state.expenseCategories.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SectionHeader(textRes = R.string.section_expense)
                    }
                    items(
                        items = state.expenseCategories,
                        key = { "exp_${it.id}" }
                    ) { category ->
                        CategoryCell(
                            category = category,
                            totalAmountMinor = state.expenseTotals[category.id] ?: 0L
                        )
                    }
                }
            }
        }
    }
}