// CategoryEntity — таблица категорий доходов и расходов.
// Этап 8: добавлено поле parentId (2-уровневое дерево).
// parentId = null → корневая категория; parentId != null → подкатегория.

package com.acetools.finance.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["type", "sortOrder"]),
        Index(value = ["parentId"])
    ]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val name: String,

    val type: CategoryType,

    val color: Long = 0xFF2E7D6B,

    val icon: String = "category",

    val sortOrder: Int = 0,

    val isArchived: Boolean = false,

    // Родительская категория (null = корневая). 2 уровня: родитель → подкатегория.
    val parentId: Long? = null
)