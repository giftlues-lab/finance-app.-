// Converters.kt — TypeConverter'ы Room для enum-полей.
// Room не умеет хранить enum напрямую — конвертируем в String (имя константы).

package com.acetools.finance.data.local

import androidx.room.TypeConverter
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.data.local.entity.DebtType
import com.acetools.finance.data.local.entity.TransactionType

class Converters {

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromCategoryType(value: CategoryType): String = value.name

    @TypeConverter
    fun toCategoryType(value: String): CategoryType = CategoryType.valueOf(value)

    @TypeConverter
    fun fromDebtType(value: DebtType): String = value.name

    @TypeConverter
    fun toDebtType(value: String): DebtType = DebtType.valueOf(value)
}