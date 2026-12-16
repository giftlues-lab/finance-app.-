// HomeScreen — главный экран.
// Этап 8:
//   • гамбургер-иконка слева в TopAppBar (открывает меню);
//   • «+» в секциях «Доходы» и «Расходы» (создание категории);
//   • тап по категории → редактирование;
//   • секции «Доходы» и «Расходы» показывают кнопку «+» даже если пусты.

package com.acetools.finance.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acetools.finance.R
import com.acetools.finance.data.diagnostics.TimelineLogger
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.ui.categories.CategoryEditDialog
import com.acetools.finance.ui.categories.CategoryEditViewModel
import com.acetools.finance.ui.components.AccountCell
import com.acetools.finance.ui.components.AddCircleCell
import com.acetools.finance.ui.components.BalanceHeader
import com.acetools.finance.ui.components.CategoryCell
import com.acetools.finance.ui.components.DebtSummaryTile
import com.acetools.finance.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onMenuClick: () -> Unit,
    onAddClick: () -> Unit,
    onAddAccountClick: () -> Unit,
    onAccountClick: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    categoryEditViewModel: CategoryEditViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        TimelineLogger.log(context, "HomeScreen.attached")
        onDispose { TimelineLogger.log(context, "HomeScreen.detached") }
    }

    LaunchedEffect(uiState) {
        when (val s = uiState) {
            HomeUiState.Loading -> TimelineLogger.log(context, "uiState: Loading")
            is HomeUiState.Content -> TimelineLogger.log(
                context,
                "uiState: Content(acc=${s.accounts.size}, incCat=${s.incomeCategories.size}, expCat=${s.expenseCategories.size})"
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.app_name)) },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Rounded.Menu, contentDescription = stringResource(R.string.menu_open))
                }
            },
            actions = {
                IconButton(onClick = onAddClick) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.home_fab_add))
                }
            },
            windowInsets = WindowInsets(0)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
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

                        // --- ДОХОДЫ ---
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SectionHeader(textRes = R.string.section_income)
                        }
                        items(
                            items = state.incomeCategories,
                            key = { "inc_${it.id}" }
                        ) { category ->
                            CategoryCell(
                                category = category,
                                totalAmountMinor = state.incomeTotals[category.id] ?: 0L,
                                onClick = { categoryEditViewModel.openForEdit(category.id) }
                            )
                        }
                        item(key = "inc_add") {
                            AddCircleCell(
                                onClick = { categoryEditViewModel.openForCreate(CategoryType.INCOME) },
                                contentDescription = stringResource(R.string.categories_add)
                            )
                        }

                        // --- СЧЕТА ---
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SectionHeader(textRes = R.string.section_accounts)
                        }
                        items(
                            items = state.accounts,
                            key = { "acc_${it.account.id}" }
                        ) { account ->
                            AccountCell(
                                account = account,
                                onClick = { onAccountClick(account.account.id) }
                            )
                        }
                        item(key = "acc_add") {
                            AddCircleCell(
                                onClick = onAddAccountClick,
                                contentDescription = stringResource(R.string.accounts_add)
                            )
                        }

                        // --- РАСХОДЫ ---
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SectionHeader(textRes = R.string.section_expense)
                        }
                        items(
                            items = state.expenseCategories,
                            key = { "exp_${it.id}" }
                        ) { category ->
                            CategoryCell(
                                category = category,
                                totalAmountMinor = state.expenseTotals[category.id] ?: 0L,
                                onClick = { categoryEditViewModel.openForEdit(category.id) }
                            )
                        }
                        item(key = "exp_add") {
                            AddCircleCell(
                                onClick = { categoryEditViewModel.openForCreate(CategoryType.EXPENSE) },
                                contentDescription = stringResource(R.string.categories_add)
                            )
                        }
                    }
                }
            }
        }
    }

    // Модальный диалог редактирования/создания категории
    CategoryEditDialog(onDismiss = { /* ViewModel сам сбросит visible */ })
}