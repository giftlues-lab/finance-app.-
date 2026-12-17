// CategoryCell — ячейка категории в сетке.
// Этап 10: при isHovered — обводка Primary (без scale, чтобы hit-test не «мигал»).

package com.acetools.finance.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.ui.theme.IconMapper

@Composable
fun CategoryCell(
    category: CategoryEntity,
    totalAmountMinor: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isHovered: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .border(
                    width = if (isHovered) 2.dp else 0.dp,
                    color = if (isHovered) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = CircleShape
                )
                .padding(2.dp)
        ) {
            CircleIcon(
                icon = IconMapper.get(category.icon),
                color = Color(category.color),
                size = 60.dp
            )
        }
        Text(
            text = category.name,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp)
        )
        Text(
            text = MoneyFormatter.format(totalAmountMinor),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}