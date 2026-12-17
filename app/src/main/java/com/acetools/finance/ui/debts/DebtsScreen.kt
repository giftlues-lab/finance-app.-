// DebtsScreen — экран долгов.
// Этап 9.5: в строке долга отображается имя счёта (мелко, под контрагентом).

package com.acetools.finance.ui.debts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acetools.finance.R
import com.acetools.finance.data.local.entity.AccountEntity
import com.acetools.finance.data.local.entity.DebtType
import com.acetools.finance.data.local.model.DebtWithRemaining
import com.acetools.finance.ui.components.MoneyFormatter
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtsScreen(
    onBack: () -> Unit,
    viewModel: DebtsViewModel = hiltViewModel(),
    editViewModel: DebtEditViewModel = hiltViewModel(),
    repayViewModel: DebtRepayViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.debts_screen_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.Close, contentDescription = null)
                }
            },
            actions = {
                IconButton(onClick = {
                    val defaultType = when (state.filter) {
                        DebtFilter.OWED_TO_ME -> DebtType.OWED_TO_ME
                        else -> DebtType.I_OWE
                    }
                    editViewModel.openForCreate(defaultType)
                }) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.debts_add))
                }
            },
            windowInsets = WindowInsets(0)
        )

        DebtFilterSwitcher(
            selected = state.filter,
            onSelect = viewModel::setFilter,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DebtTotalCard(
                label = stringResource(R.string.debts_owed_to_me),
                amountMinor = state.owedToMeTotal,
                positive = true,
                modifier = Modifier.weight(1f)
            )
            DebtTotalCard(
                label = stringResource(R.string.debts_i_owe),
                amountMinor = state.iOweTotal,
                positive = false,
                modifier = Modifier.weight(1f)
            )
        }

        if (state.activeDebts.isEmpty() && state.closedDebts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.debts_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(
                    items = state.activeDebts,
                    key = { "active_${it.debt.id}" }
                ) { item ->
                    DebtRow(
                        item = item,
                        closed = false,
                        account = item.debt.accountId?.let { state.accountsById[it] },
                        onEditClick = { editViewModel.openForEdit(item.debt.id) },
                        onRepayClick = { repayViewModel.openForRepay(item.debt.id) }
                    )
                }
                if (state.closedDebts.isNotEmpty()) {
                    item(key = "closed_header") {
                        Text(
                            text = stringResource(R.string.debts_closed_header),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 6.dp)
                        )
                    }
                    items(
                        items = state.closedDebts,
                        key = { "closed_${it.debt.id}" }
                    ) { item ->
                        DebtRow(
                            item = item,
                            closed = true,
                            account = item.debt.accountId?.let { state.accountsById[it] },
                            onEditClick = { editViewModel.openForEdit(item.debt.id) },
                            onRepayClick = { /* закрытые не погашаются */ }
                        )
                    }
                }
            }
        }
    }

    DebtEditDialog(onDismiss = { })
    DebtRepayDialog(onDismiss = { })
}

@Composable
private fun DebtFilterSwitcher(
    selected: DebtFilter,
    onSelect: (DebtFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        DebtFilter.ALL to R.string.debts_filter_all,
        DebtFilter.OWED_TO_ME to R.string.debts_filter_owed_to_me,
        DebtFilter.I_OWE to R.string.debts_filter_i_owe
    )
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { index, (filter, labelRes) ->
            SegmentedButton(
                selected = selected == filter,
                onClick = { onSelect(filter) },
                shape = SegmentedButtonDefaults.itemShape(index, items.size),
                label = { Text(stringResource(labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
        }
    }
}

@Composable
private fun DebtTotalCard(
    label: String,
    amountMinor: Long,
    positive: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = MoneyFormatter.format(amountMinor),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (positive) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun DebtRow(
    item: DebtWithRemaining,
    closed: Boolean,
    account: AccountEntity?,
    onEditClick: () -> Unit,
    onRepayClick: () -> Unit
) {
    val debt = item.debt
    val isIOwe = debt.type == DebtType.I_OWE
    val paid = debt.initialAmount - item.remainingAmount
    val hasPayments = paid > 0L
    val progress = if (debt.initialAmount > 0)
        paid.toFloat() / debt.initialAmount.toFloat() else 0f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .alpha(if (closed) 0.55f else 1f)
            .clickable(onClick = onEditClick),
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isIOwe) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = if (isIOwe) Icons.Rounded.ArrowUpward
                        else Icons.Rounded.ArrowDownward,
                        contentDescription = null,
                        tint = if (isIOwe) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.counterparty,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (hasPayments) {
                            stringResource(
                                R.string.debt_remaining_format,
                                MoneyFormatter.format(item.remainingAmount),
                                MoneyFormatter.format(debt.initialAmount)
                            )
                        } else {
                            MoneyFormatter.format(item.remainingAmount)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // Этап 9.5: имя счёта (если задан)
                    if (account != null) {
                        Text(
                            text = stringResource(R.string.debt_account_format, account.name),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (closed) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = stringResource(R.string.debt_closed_badge),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    OutlinedButton(onClick = onRepayClick) {
                        Text(
                            stringResource(
                                if (isIOwe) R.string.debt_action_repay
                                else R.string.debt_action_repay_receive
                            )
                        )
                    }
                }
            }

            if (hasPayments && !closed) {
                Spacer(Modifier.size(8.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            if (debt.dueDate != null) {
                Text(
                    text = stringResource(
                        R.string.debt_due_format,
                        LocalDate.ofEpochDay(debt.dueDate)
                            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}