package com.acetools.finance.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.acetools.finance.data.local.dao.AccountDao
import com.acetools.finance.data.local.dao.CategoryDao
import com.acetools.finance.data.local.dao.DebtDao
import com.acetools.finance.data.local.dao.DebtPaymentDao
import com.acetools.finance.data.local.dao.TransactionDao
import com.acetools.finance.data.local.entity.AccountEntity
import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.entity.DebtEntity
import com.acetools.finance.data.local.entity.DebtPaymentEntity
import com.acetools.finance.data.local.entity.TransactionEntity

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        DebtEntity::class,
        DebtPaymentEntity::class
    ],
    // Этап 9.5: версия 2 — добавили affectsReports, debtId, isDebtCreation, accountId в долги.
    // fallbackToDestructiveMigration() в AppModule пересоздаст БД (старые данные пропадут).
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun debtDao(): DebtDao
    abstract fun debtPaymentDao(): DebtPaymentDao
}