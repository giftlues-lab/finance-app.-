// AppModule — Hilt-модуль.
// Этап 8: добавлен fallbackToDestructiveMigration() — для dev-этапа.
// ⚠️ При изменении схемы БД данные будут потеряны (пересоздание БД).
// После этапа 13 (релиз) уберём fallback и начнём писать нормальные миграции.

package com.acetools.finance.di

import android.content.Context
import androidx.room.Room
import com.acetools.finance.data.local.AppDatabase
import com.acetools.finance.data.local.SeedCallback
import com.acetools.finance.data.local.dao.AccountDao
import com.acetools.finance.data.local.dao.CategoryDao
import com.acetools.finance.data.local.dao.DebtDao
import com.acetools.finance.data.local.dao.DebtPaymentDao
import com.acetools.finance.data.local.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "finance.db"
    )
        .addCallback(SeedCallback())
        // Dev-этап: при изменении схемы БД пересоздаётся.
        // После этапа 13 убрать и написать нормальные миграции.
        .fallbackToDestructiveMigration()
        .build()

    @Provides
    fun provideAccountDao(db: AppDatabase): AccountDao = db.accountDao()

    @Provides
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideDebtDao(db: AppDatabase): DebtDao = db.debtDao()

    @Provides
    fun provideDebtPaymentDao(db: AppDatabase): DebtPaymentDao = db.debtPaymentDao()
}