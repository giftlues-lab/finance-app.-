// DebtDao — DAO долгов.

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

    @Query("SELECT * FROM debts WHERE id = :id")
    suspend fun getById(id: Long): DebtEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(debt: DebtEntity): Long

    @Update suspend fun update(debt: DebtEntity)
    @Delete suspend fun delete(debt: DebtEntity)

    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun deleteById(id: Long)
}