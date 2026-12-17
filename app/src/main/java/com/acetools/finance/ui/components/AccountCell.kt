// AccountCell — ячейка счёта в сетке.
// Этап 10: добавлен long-press → drag. Ячейка сообщает свой root-позишн
// в callback, чтобы HomeScreen мог конвертировать координаты указателя.

package com.acetools.finance.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.acetools.finance.data.local.model.AccountWithBalance
import com.acetools.finance.ui.theme.IconMapper

@Composable
fun AccountCell(
    account: AccountWithBalance,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isHovered: Boolean = false,
    isDragSource: Boolean = false,
    onDragStart: (Offset) -> Unit = {},
    onDrag: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {},
    onDragCancel: () -> Unit = {}
) {
    val scale by animateFloatAsState(
        targetValue = if (isHovered) 1.1f else 1f,
        label = "accountScale"
    )

    // Root-позиция ячейки — для конвертации координат указателя (change.position → root)
    var cellRootPos by remember { mutableStateOf(Offset.Zero) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isDragSource) 0.4f else 1f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onGloballyPositioned { coords ->
                cellRootPos = coords.positionInRoot()
            }
            .pointerInput(account.account.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { offset ->
                        onDragStart(cellRootPos + offset)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        onDrag(cellRootPos + change.position)
                    },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragCancel() }
                )
            }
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
                icon = IconMapper.get(account.account.icon),
                color = Color(account.account.color),
                size = 60.dp
            )
        }
        Text(
            text = account.account.name,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp)
        )
        Text(
            text = MoneyFormatter.format(account.balance),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}