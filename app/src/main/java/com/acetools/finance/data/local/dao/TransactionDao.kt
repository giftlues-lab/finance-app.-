// TransactionDao — DAO для таблицы transactions.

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

    // Все операции (по убыванию даты и времени создания)
    @Query("SELECT * FROM transactions ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    // Операции за период [fromDay, toDay] включительно
    @Query(
        """
        SELECT * FROM transactions
        WHERE date BETWEEN :fromDay AND :toDay
        ORDER BY date DESC, createdAt DESC
        """
    )
    fun observeByPeriod(fromDay: Long, toDay: Long): Flow<List<TransactionEntity>>

    // Последние N операций (для блока «Последние операции» на главной)
    @Query("SELECT * FROM transactions ORDER BY date DESC, createdAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<TransactionEntity>>

    // Операция по ID
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    // Вставка операции
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    // Обновление операции
    @Update
    suspend fun update(transaction: TransactionEntity)

    // Удаление операции
    @Delete
    suspend fun delete(transaction: TransactionEntity)

    // Удаление по ID
    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    // Итоги доходов и расходов за период.
    // TRANSFER исключён — переводы не считаются доходом/расходом.
    @Query(
        """
        SELECT type, SUM(amount) AS totalAmount
        FROM transactions
        WHERE date BETWEEN :fromDay AND :toDay
          AND type IN ('INCOME', 'EXPENSE')
        GROUP BY type
        """
    )
    fun observeIncomeExpenseTotals(fromDay: Long, toDay: Long): Flow<List<TypeTotal>>
}