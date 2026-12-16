// AccountEditScreen — экран создания/редактирования счёта.
// Поля: название, начальный баланс, выбор иконки (5 вариантов), выбор цвета (7 вариантов).
// Кнопки: Сохранить, Удалить (только для редактирования), подтверждение удаления.
// При попытке удалить счёт с операциями — Snackbar с ошибкой.

package com.acetools.finance.ui.accounts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acetools.finance.R
import com.acetools.finance.ui.theme.IconMapper

// Стандартный набор иконок для счёта
private val ACCOUNT_ICONS = listOf(
    "payments",
    "credit_card",
    "savings",
    "account_balance",
    "wallet"
)

// Стандартный набор цветов для счёта (ARGB)
private val ACCOUNT_COLORS = listOf(
    0xFFF2C94C,  // золотой
    0xFF2F80ED,  // синий
    0xFF27AE60,  // зелёный
    0xFFF2994A,  // оранжевый
    0xFFEB5757,  // красный
    0xFF828282,  // серый
    0xFF9B51E0   // фиолетовый
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountEditScreen(
    onDone: () -> Unit,
    viewModel: AccountEditViewModel = hiltViewModel()
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Закрываем экран при успешном сохранении/удалении
    LaunchedEffect(form.saved, form.deleted) {
        if (form.saved || form.deleted) onDone()
    }

    // Показ ошибки удаления через Snackbar
    LaunchedEffect(form.deleteError) {
        if (form.deleteError) {
            val msg = context.getString(R.string.account_delete_error_has_transactions)
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissDeleteError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (form.isEdit) R.string.account_edit_title
                            else R.string.account_new_title
                        )
                    )
                },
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
            // Название
            OutlinedTextField(
                value = form.name,
                onValueChange = viewModel::onNameChange,
                label = { Text(stringResource(R.string.account_label_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Начальный баланс
            OutlinedTextField(
                value = form.initialBalanceText,
                onValueChange = viewModel::onBalanceChange,
                label = { Text(stringResource(R.string.account_label_initial_balance)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Иконка
            Text(
                text = stringResource(R.string.account_label_icon),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            IconPicker(
                selected = form.icon,
                onSelect = viewModel::onIconChange
            )

            // Цвет
            Text(
                text = stringResource(R.string.account_label_color),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ColorPicker(
                selected = form.color,
                onSelect = viewModel::onColorChange
            )

            // Сохранить
            Button(
                onClick = viewModel::save,
                enabled = form.canSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.account_action_save))
            }

            // Удалить (только при редактировании)
            if (form.isEdit) {
                OutlinedButton(
                    onClick = viewModel::requestDelete,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.account_action_delete))
                }
            }
        }
    }

    // Диалог подтверждения удаления
    if (form.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            title = { Text(stringResource(R.string.account_delete_confirm_title)) },
            text = {
                Text(stringResource(R.string.account_delete_confirm_text, form.name))
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDelete) {
                    Text(
                        text = stringResource(R.string.account_action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelDelete) {
                    Text(stringResource(R.string.transaction_action_cancel))
                }
            }
        )
    }
}

// Выбор иконки (Row из 5 круглых кнопок с иконками)
@Composable
private fun IconPicker(
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ACCOUNT_ICONS.forEach { iconKey ->
            val isSelected = iconKey == selected
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .then(
                        if (isSelected) Modifier.border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        ) else Modifier
                    )
                    .clickable { onSelect(iconKey) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = IconMapper.get(iconKey),
                    contentDescription = iconKey,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

// Выбор цвета (Row из 7 круглых кнопок с цветами)
@Composable
private fun ColorPicker(
    selected: Long,
    onSelect: (Long) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ACCOUNT_COLORS.forEach { colorValue ->
            val isSelected = colorValue == selected
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(colorValue))
                    .then(
                        if (isSelected) Modifier.border(
                            width = 3.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        ) else Modifier
                    )
                    .clickable { onSelect(colorValue) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }
    }
}