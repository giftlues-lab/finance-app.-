// CategoriesScreen — экран управления категориями (доступен из гамбургер-меню).
// Дерево 2 уровня: корневые категории + их подкатегории с отступом.
// Действия: «+» в TopAppBar → создание; тап по строке → редактирование.

package com.acetools.finance.ui.categories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acetools.finance.R
import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.ui.components.CircleIcon
import com.acetools.finance.ui.theme.IconMapper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel(),
    editViewModel: CategoryEditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.categories_screen_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.Close, contentDescription = null)
                }
            },
            actions = {
                // Кнопка «+» — откроет диалог создания (тип = EXPENSE по умолчанию;
                // тип выбирается внутри диалога — мы добавим переключатель)
                IconButton(onClick = { editViewModel.openForCreate(CategoryType.EXPENSE) }) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.categories_add))
                }
            },
            windowInsets = WindowInsets(0)
        )

        if (uiState.incomeTree.isEmpty() && uiState.expenseTree.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.categories_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                // --- ДОХОДЫ ---
                if (uiState.incomeTree.isNotEmpty()) {
                    item(key = "h_income") {
                        Text(
                            text = stringResource(R.string.section_income).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 6.dp)
                        )
                    }
                    uiState.incomeTree.forEach { node ->
                        item(key = "inc_root_${node.root.id}") {
                            CategoryRow(
                                category = node.root,
                                indent = 0,
                                onClick = { editViewModel.openForEdit(node.root.id) }
                            )
                        }
                        items(
                            items = node.children,
                            key = { "inc_child_${it.id}" }
                        ) { child ->
                            CategoryRow(
                                category = child,
                                indent = 1,
                                onClick = { editViewModel.openForEdit(child.id) }
                            )
                        }
                    }
                }

                // --- РАСХОДЫ ---
                if (uiState.expenseTree.isNotEmpty()) {
                    item(key = "h_expense") {
                        Text(
                            text = stringResource(R.string.section_expense).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 6.dp)
                        )
                    }
                    uiState.expenseTree.forEach { node ->
                        item(key = "exp_root_${node.root.id}") {
                            CategoryRow(
                                category = node.root,
                                indent = 0,
                                onClick = { editViewModel.openForEdit(node.root.id) }
                            )
                        }
                        items(
                            items = node.children,
                            key = { "exp_child_${it.id}" }
                        ) { child ->
                            CategoryRow(
                                category = child,
                                indent = 1,
                                onClick = { editViewModel.openForEdit(child.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Модальный диалог редактирования/создания
    CategoryEditDialog(onDismiss = { /* ViewModel сам сбросит visible */ })
}

@Composable
private fun CategoryRow(
    category: CategoryEntity,
    indent: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                start = 16.dp + (indent * 28).dp,
                end = 16.dp,
                top = 10.dp,
                bottom = 10.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircleIcon(
            icon = IconMapper.get(category.icon),
            color = Color(category.color),
            size = 40.dp
        )
        Text(
            text = category.name,
            style = if (indent == 0) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.bodyLarge
        )
    }
}