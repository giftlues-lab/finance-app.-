// CategoryEntity — таблица категорий доходов и расходов.
// Лимиты/бюджеты (budgetAmount) осознанно отложены на будущие этапы.

package com.acetools.finance.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [Index(value = ["type", "sortOrder"])]
)
data class CategoryEntity(
    // Автогенерируемый первичный ключ
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    // Название категории (Продукты, Кафе, Зарплата...)
    val name: String,

    // Тип категории: INCOME или EXPENSE
    val type: CategoryType,

    // Цвет круглой иконки в ARGB
    val color: Long = 0xFF2E7D6B,

    // Ключ иконки Material Icons (например, "shopping_cart", "local_cafe")
    val icon: String = "category",

    // Порядок сортировки внутри своего типа
    val sortOrder: Int = 0,

    // Архивная категория (скрыта из сетки, но операции сохраняются)
    val isArchived: Boolean = false
)