// DebtSummaryTile — плашка долгов на главном экране.
// Этап 9: кликабельна, тап ведёт на экран долгов.

package com.acetools.finance.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
fun DebtSummaryTile(
    owedToMeMinor: Long,
    iOweMinor: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Если долгов нет — не показываем
    if (owedToMeMinor == 0L && iOweMinor == 0L) return

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Handshake,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.debts_summary_title),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = buildString {
                        if (owedToMeMinor > 0) {
                            append(stringResource(R.string.debts_owed_to_me))
                            append(": ")
                            append(MoneyFormatter.format(owedToMeMinor))
                        }
                        if (owedToMeMinor > 0 && iOweMinor > 0) append("  ·  ")
                        if (iOweMinor > 0) {
                            append(stringResource(R.string.debts_i_owe))
                            append(": ")
                            append(MoneyFormatter.format(iOweMinor))
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}