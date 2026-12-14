// AccountDao — DAO для таблицы accounts.
// Содержит запрос observeActiveWithBalance() с вычисленным балансом счёта.

package com.acetools.finance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.acetools.finance.data.local.entity.AccountEntity
import com.acetools.finance.data.local.model.AccountWithBalance
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    // Все счета (включая архивные)
    @Query("SELECT * FROM accounts ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<AccountEntity>>

    // Только активные счета
    @Query("SELECT * FROM accounts WHERE isArchived = 0 ORDER BY sortOrder ASC, id ASC")
    fun observeActive(): Flow<List<AccountEntity>>

    // Активные счета с вычисленным текущим балансом.
    // Баланс = initial + доходы − расходы + входящие переводы − исходящие переводы.
    @Query(
        """
        SELECT a.*,
               (a.initialBalance
                + COALESCE((SELECT SUM(t.amount) FROM transactions t WHERE t.accountId = a.id AND t.type = 'INCOME'), 0)
                - COALESCE((SELECT SUM(t.amount) FROM transactions t WHERE t.accountId = a.id AND t.type = 'EXPENSE'), 0)
                + COALESCE((SELECT SUM(t.amount) FROM transactions t WHERE t.toAccountId = a.id AND t.type = 'TRANSFER'), 0)
                - COALESCE((SELECT SUM(t.amount) FROM transactions t WHERE t.accountId = a.id AND t.type = 'TRANSFER'), 0)
               ) AS balance
        FROM accounts a
        WHERE a.isArchived = 0
        ORDER BY a.sortOrder ASC, a.id ASC
        """
    )
    fun observeActiveWithBalance(): Flow<List<AccountWithBalance>>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getById(id: Long): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: AccountEntity): Long

    @Update
    suspend fun update(account: AccountEntity)

    @Delete
    suspend fun delete(account: AccountEntity)

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun deleteById(id: Long)
}