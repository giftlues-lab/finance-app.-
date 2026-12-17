// DebtRepayDialog — модальный диалог погашения долга.
// Этап 9.5: добавлен обязательный выбор счёта (по умолчанию — счёт долга).

package com.acetools.finance.ui.debts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.acetools.finance.ui.components.MoneyFormatter
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val MILLIS_PER_DAY = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtRepayDialog(
    onDismiss: () -> Unit,
    viewModel: DebtRepayViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) {
            viewModel.dismiss()
            onDismiss()
        }
    }

    if (!state.visible) return

    var showDatePicker by remember { mutableStateOf(false) }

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
                        if (state.type == DebtType.I_OWE) R.string.debt_repay_title
                        else R.string.debt_repay_title_receive
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = state.counterparty,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.debt_remaining_format,
                        MoneyFormatter.format(state.remainingMinor),
                        MoneyFormatter.format(state.initialAmountMinor)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.amountText,
                        onValueChange = viewModel::onAmountChange,
                        label = { Text(stringResource(R.string.debt_repay_label_amount)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = viewModel::fillAll,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            stringResource(
                                if (state.type == DebtType.I_OWE) R.string.debt_repay_action_all
                                else R.string.debt_repay_action_all_receive
                            )
                        )
                    }

                    // Этап 9.5: выбор счёта (по умолчанию — счёт долга)
                    val selectedAccount = state.accounts.find { it.id == state.accountId }
                    AccountSelector(
                        label = stringResource(R.string.debt_repay_label_account),
                        selected = selectedAccount,
                        accounts = state.accounts,
                        onSelect = { viewModel.onAccountSelected(it.id) }
                    )

                    val dateStr = LocalDate.ofEpochDay(state.paidAtEpochDay)
                        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${stringResource(R.string.debt_repay_label_date)}: $dateStr")
                    }

                    OutlinedTextField(
                        value = state.note,
                        onValueChange = viewModel::onNoteChange,
                        label = { Text(stringResource(R.string.debt_repay_label_note)) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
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

    if (showDatePicker) {
        val st = rememberDatePickerState(
            initialSelectedDateMillis = state.paidAtEpochDay * MILLIS_PER_DAY
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    st.selectedDateMillis?.let {
                        viewModel.onDateChange(it / MILLIS_PER_DAY)
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.transaction_action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.transaction_action_cancel))
                }
            }
        ) { DatePicker(state = st) }
    }
}