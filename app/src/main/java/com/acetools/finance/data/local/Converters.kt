// Converters.kt — TypeConverter для enum-полей Room.

package com.acetools.finance.data.local

import androidx.room.TypeConverter
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.data.local.entity.DebtType
import com.acetools.finance.data.local.entity.TransactionType

class Converters {
    @TypeConverter fun fromTransactionType(v: TransactionType): String = v.name
    @TypeConverter fun toTransactionType(v: String): TransactionType = TransactionType.valueOf(v)
    @TypeConverter fun fromCategoryType(v: CategoryType): String = v.name
    @TypeConverter fun toCategoryType(v: String): CategoryType = CategoryType.valueOf(v)
    @TypeConverter fun fromDebtType(v: DebtType): String = v.name
    @TypeConverter fun toDebtType(v: String): DebtType = DebtType.valueOf(v)
}