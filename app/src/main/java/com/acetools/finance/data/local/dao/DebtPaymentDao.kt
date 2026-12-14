// DebtPaymentDao — DAO для таблицы debt_payments (погашения долгов).

package com.acetools.finance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.acetools.finance.data.local.entity.DebtPaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtPaymentDao {

    // Все платежи по конкретному долгу
    @Query("SELECT * FROM debt_payments WHERE debtId = :debtId ORDER BY paidAt DESC, id DESC")
    fun observeByDebt(debtId: Long): Flow<List<DebtPaymentEntity>>

    // Сумма уже выплаченного по долгу
    @Query("SELECT COALESCE(SUM(amount), 0) FROM debt_payments WHERE debtId = :debtId")
    suspend fun getTotalPaid(debtId: Long): Long

    // Вставка платежа
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: DebtPaymentEntity): Long

    // Удаление платежа
    @Delete
    suspend fun delete(payment: DebtPaymentEntity)

    // Удалить все платежи долга
    @Query("DELETE FROM debt_payments WHERE debtId = :debtId")
    suspend fun deleteAllForDebt(debtId: Long)
}