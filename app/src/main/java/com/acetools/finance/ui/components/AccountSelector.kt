// AccountSelector — общий выпадающий список выбора счёта.
// Используется в форме операции (этап 6) и в диалогах долгов (этап 9.5).

package com.acetools.finance.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.acetools.finance.R
import com.acetools.finance.data.local.entity.AccountEntity
import com.acetools.finance.ui.theme.IconMapper

@Composable
fun AccountSelector(
    label: String,
    selected: AccountEntity?,
    accounts: List<AccountEntity>,
    onSelect: (AccountEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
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