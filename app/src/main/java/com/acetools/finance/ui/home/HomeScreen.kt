// HomeScreen — главный экран.
// Этап 10: добавлена drag-and-drop монетки со счёта на категорию/счёт.
//   • Long-press на счёте → «отрывается» монетка (CoinOverlay);
//   • Шлейф из полупрозрачных кругов (TrailPoint) затухает при движении;
//   • Hover-подсветка цели (обводка Primary);
//   • Drop на категорию → форма с предзаполненными accountId/categoryId/type;
//   • Drop на счёт → форма с type = TRANSFER и accountId/toAccountId;
//   • Drop мимо → состояние сбрасывается через 280 мс (шлейф успевает растаять).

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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acetools.finance.R
import com.acetools.finance.data.diagnostics.TimelineLogger
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.data.local.entity.TransactionType
import com.acetools.finance.ui.categories.CategoryEditDialog
import com.acetools.finance.ui.categories.CategoryEditViewModel
import com.acetools.finance.ui.components.AccountCell
import com.acetools.finance.ui.components.AddCircleCell
import com.acetools.finance.ui.components.BalanceHeader
import com.acetools.finance.ui.components.CategoryCell
import com.acetools.finance.ui.components.CoinOverlay
import com.acetools.finance.ui.components.DebtSummaryTile
import com.acetools.finance.ui.components.SectionHeader
import kotlinx.coroutines.delay

// Локальное состояние drag&drop
private data class DragState(
    val sourceAccountId: Long,
    val sourceColor: Color,
    val position: Offset,
    val trail: List<TrailPoint>,
    val hoveredTarget: DropTarget?,
    val isDragging: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onMenuClick: () -> Unit,
    onAddClick: () -> Unit,
    onAddAccountClick: () -> Unit,
    onAccountClick: (Long) -> Unit,
    onDebtsClick: () -> Unit,
    onCoinDrop: (sourceAccountId: Long, target: DropTarget) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    categoryEditViewModel: CategoryEditViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Drag-state
    var dragState by remember { mutableStateOf<DragState?>(null) }

    // Bounds ячеек в root-координатах (для hit-test при drag)
    val accountBounds = remember { mutableStateMapOf<Long, Rect>() }
    val categoryBounds = remember { mutableStateMapOf<Long, Rect>() }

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

    // Очистка drag-state через 280 мс после drop (шлейф успевает растаять)
    LaunchedEffect(dragState?.isDragging) {
        if (dragState != null && dragState?.isDragging == false) {
            delay(280)
            if (dragState?.isDragging == false) {
                dragState = null
            }
        }
    }

    // Hit-test: куда попал палец
    fun findTarget(pos: Offset, sourceId: Long): DropTarget? {
        val state = (uiState as? HomeUiState.Content) ?: return null

        // Сначала счета (кроме источника — сам в себя перевести нельзя)
        state.accounts.forEach { acc ->
            if (acc.account.id != sourceId) {
                accountBounds[acc.account.id]?.let { rect ->
                    if (rect.contains(pos)) return DropTarget.Account(acc)
                }
            }
        }
        // Потом категории дохода
        state.incomeCategories.forEach { cat ->
            categoryBounds[cat.id]?.let { rect ->
                if (rect.contains(pos)) return DropTarget.Category(cat, TransactionType.INCOME)
            }
        }
        // Потом категории расхода
        state.expenseCategories.forEach { cat ->
            categoryBounds[cat.id]?.let { rect ->
                if (rect.contains(pos)) return DropTarget.Category(cat, TransactionType.EXPENSE)
            }
        }
        return null
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                                    iOweMinor = state.iOweMinor,
                                    onClick = onDebtsClick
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
                                val isHovered = (dragState?.hoveredTarget as? DropTarget.Category)
                                    ?.category?.id == category.id
                                Box(
                                    modifier = Modifier.onGloballyPositioned { coords ->
                                        categoryBounds[category.id] = coords.boundsInRoot()
                                    }
                                ) {
                                    CategoryCell(
                                        category = category,
                                        totalAmountMinor = state.incomeTotals[category.id] ?: 0L,
                                        onClick = { categoryEditViewModel.openForEdit(category.id) },
                                        isHovered = isHovered
                                    )
                                }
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
                                val isHovered = (dragState?.hoveredTarget as? DropTarget.Account)
                                    ?.account?.account?.id == account.account.id
                                val isSource = dragState?.sourceAccountId == account.account.id
                                Box(
                                    modifier = Modifier.onGloballyPositioned { coords ->
                                        accountBounds[account.account.id] = coords.boundsInRoot()
                                    }
                                ) {
                                    AccountCell(
                                        account = account,
                                        onClick = { onAccountClick(account.account.id) },
                                        isHovered = isHovered,
                                        isDragSource = isSource,
                                        onDragStart = { rootPos ->
                                            dragState = DragState(
                                                sourceAccountId = account.account.id,
                                                sourceColor = Color(account.account.color),
                                                position = rootPos,
                                                trail = listOf(TrailPoint(rootPos, 1f)),
                                                hoveredTarget = null,
                                                isDragging = true
                                            )
                                        },
                                        onDrag = { rootPos ->
                                            val current = dragState ?: return@AccountCell
                                            // Затухание старых точек + добавление новой
                                            val newTrail = buildList {
                                                current.trail.forEach { p ->
                                                    val np = p.progress * 0.85f
                                                    if (np > 0.05f) add(p.copy(progress = np))
                                                }
                                                val last = current.trail.lastOrNull()?.position
                                                if (last == null || (rootPos - last).getDistance() > 6f) {
                                                    add(TrailPoint(rootPos, 1f))
                                                }
                                            }.takeLast(20)

                                            dragState = current.copy(
                                                position = rootPos,
                                                trail = newTrail,
                                                hoveredTarget = findTarget(rootPos, current.sourceAccountId)
                                            )
                                        },
                                        onDragEnd = {
                                            val current = dragState ?: return@AccountCell
                                            current.hoveredTarget?.let { target ->
                                                onCoinDrop(current.sourceAccountId, target)
                                            }
                                            dragState = current.copy(isDragging = false)
                                        },
                                        onDragCancel = {
                                            dragState = dragState?.copy(isDragging = false)
                                        }
                                    )
                                }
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
                                val isHovered = (dragState?.hoveredTarget as? DropTarget.Category)
                                    ?.category?.id == category.id
                                Box(
                                    modifier = Modifier.onGloballyPositioned { coords ->
                                        categoryBounds[category.id] = coords.boundsInRoot()
                                    }
                                ) {
                                    CategoryCell(
                                        category = category,
                                        totalAmountMinor = state.expenseTotals[category.id] ?: 0L,
                                        onClick = { categoryEditViewModel.openForEdit(category.id) },
                                        isHovered = isHovered
                                    )
                                }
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

        // Оверлей монетки с шлейфом (поверх всего экрана)
        dragState?.let { state ->
            CoinOverlay(
                coinPosition = state.position,
                coinColor = state.sourceColor,
                trail = state.trail,
                isDragging = state.isDragging,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    CategoryEditDialog(onDismiss = { })
}