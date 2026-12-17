// CategoryEditDialog — модальный диалог создания/редактирования категории.
// Исправлено: вместо AlertDialog используется кастомный Dialog с usePlatformDefaultWidth = false,
// Surface и прокручиваемым Column. Сетка иконок — 5 колонок по 40.dp, цвета — 6 колонок по 32.dp.
// Это исключает обрезание справа и снизу на любых экранах.

package com.acetools.finance.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acetools.finance.R
import com.acetools.finance.ui.theme.IconMapper

// Палитра из 12 неповторяющихся цветов
val CATEGORY_COLORS: List<Long> = listOf(
    0xFF2E7D6B, // тёмно-бирюзовый
    0xFF27AE60, // зелёный
    0xFF2F80ED, // синий
    0xFF2D9CDB, // светло-синий
    0xFF9B51E0, // фиолетовый
    0xFFBB6BD9, // пурпурный
    0xFFEB5757, // красный
    0xFFF2994A, // оранжевый
    0xFFF2C94C, // золотой
    0xFF828282, // серый
    0xFF6FCF97, // мятный
    0xFF56CCF2  // голубой
)

// Набор из 30 иконок (ключи соответствуют IconMapper)
val CATEGORY_ICONS: List<String> = listOf(
    "shopping_cart", "local_cafe", "restaurant", "directions_bus", "directions_car",
    "local_gas_station", "home", "build", "medical_services", "spa",
    "checkroom", "movie", "music_note", "sports_soccer", "fitness_center",
    "school", "flight", "pets", "phone_android", "receipt_long",
    "card_giftcard", "work", "trending_up", "savings", "attach_money",
    "business", "monetization_on", "shopping_bag", "local_grocery_store", "category"
)

@Composable
fun CategoryEditDialog(
    onDismiss: () -> Unit,
    viewModel: CategoryEditViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved, state.deleted) {
        if (state.saved || state.deleted) {
            viewModel.dismiss()
            onDismiss()
        }
    }

    if (!state.visible) return

    // Кастомный Dialog на всю ширину экрана (с отступами) + Surface
    Dialog(
        onDismissRequest = {
            viewModel.dismiss()
            onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .heightIn(max = 600.dp),
            shape = MaterialTheme.shapes.large,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Заголовок
                Text(
                    text = stringResource(
                        if (state.isEdit) R.string.category_edit_title
                        else R.string.category_new_title
                    ),
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(12.dp))

                // Прокручиваемое тело формы
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Название
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = viewModel::onNameChange,
                        label = { Text(stringResource(R.string.category_label_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Родитель
                    if (!state.hasTransactions) {
                        ParentSelector(
                            selectedId = state.parentId,
                            parents = state.availableParents,
                            onSelect = viewModel::onParentChange
                        )
                    }

                    // Иконка
                    Text(
                        text = stringResource(R.string.category_label_icon),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    IconGrid(
                        selected = state.icon,
                        onSelect = viewModel::onIconChange
                    )

                    // Цвет
                    Text(
                        text = stringResource(R.string.category_label_color),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ColorPalette(
                        selected = state.color,
                        onSelect = viewModel::onColorChange
                    )

                    // Удалить (только при редактировании)
                    if (state.isEdit) {
                        OutlinedButton(
                            onClick = viewModel::requestDelete,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text(stringResource(R.string.category_action_delete))
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Кнопки внизу
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {
                        viewModel.dismiss()
                        onDismiss()
                    }) {
                        Text(stringResource(R.string.transaction_action_cancel))
                    }
                    Spacer(Modifier.size(8.dp))
                    Button(
                        onClick = viewModel::save,
                        enabled = state.canSave
                    ) {
                        Text(stringResource(R.string.category_action_save))
                    }
                }
            }
        }
    }

    // Подтверждение удаления
    if (state.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            title = { Text(stringResource(R.string.category_delete_confirm_title)) },
            text = {
                Text(stringResource(R.string.category_delete_confirm_text, state.name))
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDelete) {
                    Text(
                        text = stringResource(R.string.category_action_delete),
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

    // Ошибка удаления
    if (state.deleteBlocked) {
        val msgRes = when {
            state.hasChildren -> R.string.category_delete_error_has_children
            state.hasTransactions -> R.string.category_delete_error_has_transactions
            else -> R.string.category_delete_error_has_transactions
        }
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteBlocked,
            confirmButton = {
                TextButton(onClick = viewModel::dismissDeleteBlocked) {
                    Text(stringResource(R.string.transaction_action_ok))
                }
            },
            title = { Text(stringResource(R.string.category_delete_blocked_title)) },
            text = { Text(stringResource(msgRes)) }
        )
    }
}

// Выпадающий список родительских категорий
@Composable
private fun ParentSelector(
    selectedId: Long?,
    parents: List<com.acetools.finance.data.local.entity.CategoryEntity>,
    onSelect: (Long?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = parents.find { it.id == selectedId }?.name
        ?: stringResource(R.string.category_parent_none)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.category_label_parent),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(selectedName)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.category_parent_none)) },
                    onClick = {
                        onSelect(null)
                        expanded = false
                    }
                )
                parents.forEach { p ->
                    DropdownMenuItem(
                        text = { Text(p.name) },
                        onClick = {
                            onSelect(p.id)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

// Сетка иконок: 5 колонок по 40.dp
@Composable
private fun IconGrid(
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CATEGORY_ICONS.chunked(5).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    val isSel = key == selected
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .then(
                                if (isSel) Modifier.border(
                                    width = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                ) else Modifier
                            )
                            .clickable { onSelect(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = IconMapper.get(key),
                            contentDescription = key,
                            tint = if (isSel) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                repeat(5 - row.size) { Spacer(Modifier.size(40.dp)) }
            }
        }
    }
}

// Палитра цветов: 6 колонок по 32.dp
@Composable
private fun ColorPalette(
    selected: Long,
    onSelect: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CATEGORY_COLORS.chunked(6).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { colorValue ->
                    val isSel = colorValue == selected
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(colorValue))
                            .then(
                                if (isSel) Modifier.border(
                                    width = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                ) else Modifier
                            )
                            .clickable { onSelect(colorValue) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSel) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }
                repeat(6 - row.size) { Spacer(Modifier.size(32.dp)) }
            }
        }
    }
}