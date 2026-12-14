// PeriodSwitcher — переключатель периода (День/Неделя/Месяц/Год).
// Использует SingleChoiceSegmentedButtonRow из Material 3.

package com.acetools.finance.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.acetools.finance.R

@Composable
fun PeriodSwitcher(
    selected: Period,
    onSelect: (Period) -> Unit,
    modifier: Modifier = Modifier
) {
    val periods = Period.entries
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        periods.forEachIndexed { index, period ->
            SegmentedButton(
                selected = selected == period,
                onClick = { onSelect(period) },
                shape = SegmentedButtonDefaults.itemShape(index, periods.size),
                label = {
                    Text(text = stringResource(period.labelRes()))
                }
            )
        }
    }
}

// Маппинг Period -> string resource
private fun Period.labelRes(): Int = when (this) {
    Period.DAY -> R.string.period_day
    Period.WEEK -> R.string.period_week
    Period.MONTH -> R.string.period_month
    Period.YEAR -> R.string.period_year
}