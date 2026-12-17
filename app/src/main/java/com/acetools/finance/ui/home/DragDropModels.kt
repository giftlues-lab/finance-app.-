// DragDropModels — модели для drag & drop монетки.
// DropTarget: куда можно бросить монетку (категория или другой счёт).
// TrailPoint: точка шлейфа (позиция + прогресс 0..1 для затухания).

package com.acetools.finance.ui.home

import androidx.compose.ui.geometry.Offset
import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.entity.TransactionType
import com.acetools.finance.data.local.model.AccountWithBalance

sealed interface DropTarget {
    data class Category(
        val category: CategoryEntity,
        val type: TransactionType // INCOME или EXPENSE
    ) : DropTarget

    data class Account(
        val account: AccountWithBalance
    ) : DropTarget
}

data class TrailPoint(
    val position: Offset,
    val progress: Float // 0f — самый старый, 1f — свежий
)