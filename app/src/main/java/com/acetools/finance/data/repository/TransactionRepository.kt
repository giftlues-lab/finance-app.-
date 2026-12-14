// TransactionRepository — репозиторий операций.

package com.acetools.finance.data.repository

import com.acetools.finance.data.local.dao.TransactionDao
import com.acetools.finance.data.local.entity.TransactionEntity
import com.acetools.finance.data.local.model.TypeTotal
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    fun observeAll(): Flow<List<TransactionEntity>> = transactionDao.observeAll()

    fun observeByPeriod(fromDay: Long, toDay: Long): Flow<List<TransactionEntity>> =
        transactionDao.observeByPeriod(fromDay, toDay)

    fun observeRecent(limit: Int = 20): Flow<List<TransactionEntity>> =
        transactionDao.observeRecent(limit)

    fun observeIncomeExpenseTotals(fromDay: Long, toDay: Long): Flow<List<TypeTotal>> =
        transactionDao.observeIncomeExpenseTotals(fromDay, toDay)

    suspend fun getById(id: Long): TransactionEntity? = transactionDao.getById(id)

    suspend fun add(transaction: TransactionEntity): Long = transactionDao.insert(transaction)

    suspend fun update(transaction: TransactionEntity) = transactionDao.update(transaction)

    suspend fun delete(transaction: TransactionEntity) = transactionDao.delete(transaction)

    suspend fun deleteById(id: Long) = transactionDao.deleteById(id)
}