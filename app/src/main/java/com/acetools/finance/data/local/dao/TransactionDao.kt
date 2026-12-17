package com.acetools.finance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.acetools.finance.data.local.entity.TransactionEntity
import com.acetools.finance.data.local.model.TypeTotal
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE date BETWEEN :fromDay AND :toDay ORDER BY date DESC, createdAt DESC")
    fun observeByPeriod(fromDay: Long, toDay: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY date DESC, createdAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update suspend fun update(transaction: TransactionEntity)
    @Delete suspend fun delete(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    // Этап 9.5: фильтруем долговые операции — они не входят в «Доходы/Расходы».
    @Query(
        """
        SELECT type, SUM(amount) AS totalAmount
        FROM transactions
        WHERE date BETWEEN :fromDay AND :toDay
          AND type IN ('INCOME', 'EXPENSE')
          AND affectsReports = 1
        GROUP BY type
        """
    )
    fun observeIncomeExpenseTotals(fromDay: Long, toDay: Long): Flow<List<TypeTotal>>

    // Этап 9.5: удалить транзакцию создания долга (при редактировании долга).
    // Погашения (isDebtCreation = 0) остаются.
    @Query("DELETE FROM transactions WHERE debtId = :debtId AND isDebtCreation = 1")
    suspend fun deleteCreationTransaction(debtId: Long)
}