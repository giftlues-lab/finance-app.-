// BalanceHeader — верхняя панель главного экрана.
// Показывает три показателя в строку: Баланс (общий), Доходы (за период), Расходы (за период).
// + под ними — переключатель периода.

package com.acetools.finance.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.acetools.finance.R

@Composable
fun BalanceHeader(
    totalBalanceMinor: Long,
    periodIncomeMinor: Long,
    periodExpenseMinor: Long,
    selectedPeriod: Period,
    onPeriodSelect: (Period) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Три показателя в строку
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            BalanceColumn(
                label = stringResource(R.string.label_balance),
                value = MoneyFormatter.format(totalBalanceMinor),
                modifier = Modifier.weight(1f)
            )
            BalanceColumn(
                label = stringResource(R.string.label_income_short),
                value = "+${MoneyFormatter.format(periodIncomeMinor)}",
                valueColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            BalanceColumn(
                label = stringResource(R.string.label_expense_short),
                value = "−${MoneyFormatter.format(periodExpenseMinor)}",
                valueColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )
        }

        // Переключатель периода
        PeriodSwitcher(
            selected = selectedPeriod,
            onSelect = onPeriodSelect,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

// Один столбец верхней панели: подпись + сумма
@Composable
private fun BalanceColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}