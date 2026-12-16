// TransactionEditScreen — форма новой операции.
// Этап 8: выбор корневой категории + поле «Подкатегория» (появляется, если есть).

package com.acetools.finance.ui.transaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acetools.finance.R
import com.acetools.finance.data.local.entity.AccountEntity
import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.entity.TransactionType
import com.acetools.finance.ui.components.CircleIcon
import com.acetools.finance.ui.theme.IconMapper
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val MILLIS_PER_DAY = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionEditScreen(
    onDone: () -> Unit,
    viewModel: TransactionEditViewModel = hiltViewModel()
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val subcategories by viewModel.subcategories.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()

    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(form.saved) {
        if (form.saved) onDone()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.transaction_new_title)) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.transaction_action_close)
                        )
                    }
                },
                windowInsets = WindowInsets(0)
            )
        },
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TransactionTypeSwitcher(
                selected = form.type,
                onSelect = viewModel::onTypeChange
            )

            OutlinedTextField(
                value = form.amountText,
                onValueChange = viewModel::onAmountChange,
                label = { Text(stringResource(R.string.transaction_label_amount)) },
                placeholder = { Text(stringResource(R.string.transaction_placeholder_amount)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Категория — только для дохода/расхода
            if (form.type != TransactionType.TRANSFER) {
                val selectedCategory = categories.find { it.id == form.selectedCategoryId }
                CategorySelector(
                    selected = selectedCategory,
                    categories = categories,
                    onSelect = { viewModel.onCategorySelected(it.id) }
                )

                // Подкатегория — только если у выбранной корневой есть подкатегории
                if (subcategories.isNotEmpty()) {
                    val selectedSub = subcategories.find { it.id == form.selectedSubcategoryId }
                    SubcategorySelector(
                        selected = selectedSub,
                        subcategories = subcategories,
                        onSelect = { viewModel.onSubcategorySelected(it?.id) }
                    )
                }
            }

            // Счёт
            if (form.type == TransactionType.TRANSFER) {
                val selectedFrom = accounts.find { it.id == form.selectedAccountId }
                val selectedTo = accounts.find { it.id == form.selectedToAccountId }

                AccountSelector(
                    label = stringResource(R.string.transaction_label_account),
                    selected = selectedFrom,
                    accounts = accounts,
                    onSelect = { viewModel.onAccountSelected(it.id) }
                )
                AccountSelector(
                    label = stringResource(R.string.transaction_label_to_account),
                    selected = selectedTo,
                    accounts = accounts,
                    onSelect = { viewModel.onToAccountSelected(it.id) }
                )
            } else {
                val selectedAccount = accounts.find { it.id == form.selectedAccountId }
                AccountSelector(
                    label = stringResource(R.string.transaction_label_account),
                    selected = selectedAccount,
                    accounts = accounts,
                    onSelect = { viewModel.onAccountSelected(it.id) }
                )
            }

            // Дата
            val dateStr = LocalDate.ofEpochDay(form.dateEpochDay)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "${stringResource(R.string.transaction_label_date)}: $dateStr")
            }

            // Комментарий
            OutlinedTextField(
                value = form.note,
                onValueChange = viewModel::onNoteChange,
                label = { Text(stringResource(R.string.transaction_label_note)) },
                placeholder = { Text(stringResource(R.string.transaction_placeholder_note)) },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = viewModel::save,
                enabled = form.canSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.transaction_action_save))
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = form.dateEpochDay * MILLIS_PER_DAY
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        viewModel.onDateSelected(millis / MILLIS_PER_DAY)
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.transaction_action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.transaction_action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun TransactionTypeSwitcher(
    selected: TransactionType,
    onSelect: (TransactionType) -> Unit
) {
    val types = listOf(
        TransactionType.EXPENSE to R.string.transaction_type_expense,
        TransactionType.INCOME to R.string.transaction_type_income,
        TransactionType.TRANSFER to R.string.transaction_type_transfer
    )
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        types.forEachIndexed { index, (type, labelRes) ->
            SegmentedButton(
                selected = selected == type,
                onClick = { onSelect(type) },
                shape = SegmentedButtonDefaults.itemShape(index, types.size),
                label = { Text(stringResource(labelRes)) }
            )
        }
    }
}

@Composable
private fun CategorySelector(
    selected: CategoryEntity?,
    categories: List<CategoryEntity>,
    onSelect: (CategoryEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.transaction_label_category),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (selected != null) {
                    CircleIcon(
                        icon = IconMapper.get(selected.icon),
                        color = Color(selected.color),
                        size = 24.dp,
                        iconSize = 14.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(selected.name)
                } else {
                    Text(stringResource(R.string.transaction_not_selected))
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircleIcon(
                                    icon = IconMapper.get(cat.icon),
                                    color = Color(cat.color),
                                    size = 24.dp,
                                    iconSize = 14.dp
                                )
                                Text(cat.name)
                            }
                        },
                        onClick = {
                            onSelect(cat)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubcategorySelector(
    selected: CategoryEntity?,
    subcategories: List<CategoryEntity>,
    onSelect: (CategoryEntity?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.transaction_label_subcategory),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (selected != null) {
                    CircleIcon(
                        icon = IconMapper.get(selected.icon),
                        color = Color(selected.color),
                        size = 24.dp,
                        iconSize = 14.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(selected.name)
                } else {
                    Text(stringResource(R.string.subcategory_not_selected))
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                // «Без подкатегории» — операция на корневой
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.subcategory_not_selected)) },
                    onClick = {
                        onSelect(null)
                        expanded = false
                    }
                )
                subcategories.forEach { sub ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircleIcon(
                                    icon = IconMapper.get(sub.icon),
                                    color = Color(sub.color),
                                    size = 24.dp,
                                    iconSize = 14.dp
                                )
                                Text(sub.name)
                            }
                        },
                        onClick = {
                            onSelect(sub)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountSelector(
    label: String,
    selected: AccountEntity?,
    accounts: List<AccountEntity>,
    onSelect: (AccountEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (selected != null) {
                    CircleIcon(
                        icon = IconMapper.get(selected.icon),
                        color = Color(selected.color),
                        size = 24.dp,
                        iconSize = 14.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(selected.name)
                } else {
                    Text(stringResource(R.string.transaction_not_selected))
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                accounts.forEach { acc ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircleIcon(
                                    icon = IconMapper.get(acc.icon),
                                    color = Color(acc.color),
                                    size = 24.dp,
                                    iconSize = 14.dp
                                )
                                Text(acc.name)
                            }
                        },
                        onClick = {
                            onSelect(acc)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}