// HomeScreen — главный экран приложения (маршрут "home").
// Верхняя панель с балансом и периодами, плашка долгов,
// три секции (Доходы → Счета → Расходы) в виде сетки 4 колонки.

package com.acetools.finance.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.acetools.finance.R
import com.acetools.finance.ui.components.AccountCell
import com.acetools.finance.ui.components.BalanceHeader
import com.acetools.finance.ui.components.CategoryCell
import com.acetools.finance.ui.components.DebtSummaryTile
import com.acetools.finance.ui.components.SectionHeader

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        when (val state = uiState) {
            HomeUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is HomeUiState.Content -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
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
                            key = { "cat_inc_${it.id}" }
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
                            key = { "cat_exp_${it.id}" }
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
}