// DebtDao — DAO для таблицы debts.
// Возвращает долги вместе с вычисленным остатком (remainingAmount).

package com.acetools.finance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.acetools.finance.data.local.entity.DebtEntity
import com.acetools.finance.data.local.entity.DebtType
import com.acetools.finance.data.local.model.DebtWithRemaining
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {

    // Все долги с остатком: сначала активные, потом закрытые
    @Query(
        """
        SELECT d.*,
               (d.initialAmount - COALESCE(
                   (SELECT SUM(p.amount) FROM debt_payments p WHERE p.debtId = d.id), 0
               )) AS remainingAmount
        FROM debts d
        ORDER BY d.isClosed ASC, d.createdAt DESC, d.id DESC
        """
    )
    fun observeAllWithRemaining(): Flow<List<DebtWithRemaining>>

    // Долги конкретного типа с остатком
    @Query(
        """
        SELECT d.*,
               (d.initialAmount - COALESCE(
                   (SELECT SUM(p.amount) FROM debt_payments p WHERE p.debtId = d.id), 0
               )) AS remainingAmount
        FROM debts d
        WHERE d.type = :type
        ORDER BY d.isClosed ASC, d.createdAt DESC, d.id DESC
        """
    )
    fun observeByTypeWithRemaining(type: DebtType): Flow<List<DebtWithRemaining>>

    // Долг по ID
    @Query("SELECT * FROM debts WHERE id = :id")
    suspend fun getById(id: Long): DebtEntity?

    // Вставка долга
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(debt: DebtEntity): Long

    // Обновление долга
    @Update
    suspend fun update(debt: DebtEntity)

    // Удаление долга (каскадно удалит платежи)
    @Delete
    suspend fun delete(debt: DebtEntity)

    // Удаление по ID
    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun deleteById(id: Long)
}