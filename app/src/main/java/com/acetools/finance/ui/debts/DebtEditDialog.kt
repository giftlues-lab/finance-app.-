// DebtEditDialog — модальный диалог создания/редактирования долга.
// Этап 9.5: добавлен обязательный выбор счёта (AccountSelector).

package com.acetools.finance.ui.debts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acetools.finance.R
import com.acetools.finance.data.local.entity.DebtType
import com.acetools.finance.ui.components.AccountSelector
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val MILLIS_PER_DAY = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtEditDialog(
    onDismiss: () -> Unit,
    viewModel: DebtEditViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved, state.deleted) {
        if (state.saved || state.deleted) {
            viewModel.dismiss()
            onDismiss()
        }
    }

    if (!state.visible) return

    var showCreatedPicker by remember { mutableStateOf(false) }
    var showDuePicker by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { viewModel.dismiss(); onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = MaterialTheme.shapes.large,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(
                        if (state.isEdit) R.string.debt_edit_title
                        else R.string.debt_new_title
                    ),
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SegmentedButtonTypeSwitcher(
                        selected = state.type,
                        enabled = !state.hasPayments,
                        onSelect = viewModel::onTypeChange
                    )

                    OutlinedTextField(
                        value = state.counterparty,
                        onValueChange = viewModel::onCounterpartyChange,
                        label = { Text(stringResource(R.string.debt_label_counterparty)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Этап 9.5: выбор счёта (обязателен). Счёт можно менять даже при погашениях.
                    val selectedAccount = state.accounts.find { it.id == state.accountId }
                    AccountSelector(
                        label = stringResource(R.string.debt_label_account),
                        selected = selectedAccount,
                        accounts = state.accounts,
                        onSelect = { viewModel.onAccountSelected(it.id) }
                    )

                    OutlinedTextField(
                        value = state.initialAmountText,
                        onValueChange = viewModel::onAmountChange,
                        label = { Text(stringResource(R.string.debt_label_amount)) },
                        singleLine = true,
                        enabled = !state.hasPayments,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.hasPayments) {
                        Text(
                            text = stringResource(R.string.debt_edit_amount_locked),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    val createdStr = LocalDate.ofEpochDay(state.createdAtEpochDay)
                        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                    OutlinedButton(
                        onClick = { showCreatedPicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${stringResource(R.string.debt_label_created_at)}: $createdStr")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val dueStr = state.dueDateEpochDay?.let {
                            LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                        } ?: stringResource(R.string.debt_label_due_date_none)
                        OutlinedButton(
                            onClick = { showDuePicker = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("${stringResource(R.string.debt_label_due_date)}: $dueStr")
                        }
                        if (state.dueDateEpochDay != null) {
                            IconButton(onClick = { viewModel.onDueDateChange(null) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.debt_due_clear)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.note,
                        onValueChange = viewModel::onNoteChange,
                        label = { Text(stringResource(R.string.debt_label_note)) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (state.isEdit) {
                        OutlinedButton(
                            onClick = viewModel::requestDelete,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text(stringResource(R.string.debt_action_delete))
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { viewModel.dismiss(); onDismiss() }) {
                        Text(stringResource(R.string.transaction_action_cancel))
                    }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = viewModel::save, enabled = state.canSave) {
                        Text(stringResource(R.string.debt_action_save))
                    }
                }
            }
        }
    }

    if (showCreatedPicker) {
        val st = rememberDatePickerState(
            initialSelectedDateMillis = state.createdAtEpochDay * MILLIS_PER_DAY
        )
        DatePickerDialog(
            onDismissRequest = { showCreatedPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    st.selectedDateMillis?.let {
                        viewModel.onCreatedAtChange(it / MILLIS_PER_DAY)
                    }
                    showCreatedPicker = false
                }) { Text(stringResource(R.string.transaction_action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showCreatedPicker = false }) {
                    Text(stringResource(R.string.transaction_action_cancel))
                }
            }
        ) { DatePicker(state = st) }
    }

    if (showDuePicker) {
        val st = rememberDatePickerState(
            initialSelectedDateMillis = (state.dueDateEpochDay ?: state.createdAtEpochDay) * MILLIS_PER_DAY
        )
        DatePickerDialog(
            onDismissRequest = { showDuePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    st.selectedDateMillis?.let {
                        viewModel.onDueDateChange(it / MILLIS_PER_DAY)
                    }
                    showDuePicker = false
                }) { Text(stringResource(R.string.transaction_action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDuePicker = false }) {
                    Text(stringResource(R.string.transaction_action_cancel))
                }
            }
        ) { DatePicker(state = st) }
    }

    if (state.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            title = { Text(stringResource(R.string.debt_delete_confirm_title)) },
            text = { Text(stringResource(R.string.debt_delete_confirm_text, state.counterparty)) },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDelete) {
                    Text(
                        text = stringResource(R.string.debt_action_delete),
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

    if (state.deleteBlocked) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteBlocked,
            title = { Text(stringResource(R.string.debt_delete_blocked_title)) },
            text = { Text(stringResource(R.string.debt_delete_error_has_payments)) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissDeleteBlocked) {
                    Text(stringResource(R.string.transaction_action_ok))
                }
            }
        )
    }
}

@Composable
private fun SegmentedButtonTypeSwitcher(
    selected: DebtType,
    enabled: Boolean,
    onSelect: (DebtType) -> Unit
) {
    val items = listOf(
        DebtType.I_OWE to R.string.debt_type_i_owe,
        DebtType.OWED_TO_ME to R.string.debt_type_owed_to_me
    )
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        items.forEachIndexed { index, (type, labelRes) ->
            SegmentedButton(
                selected = selected == type,
                onClick = { if (enabled) onSelect(type) },
                enabled = enabled,
                shape = SegmentedButtonDefaults.itemShape(index, items.size),
                label = { Text(stringResource(labelRes)) }
            )
        }
    }
}