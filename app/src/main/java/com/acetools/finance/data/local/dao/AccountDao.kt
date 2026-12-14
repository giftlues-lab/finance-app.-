// AccountDao — DAO для таблицы accounts.

package com.acetools.finance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.acetools.finance.data.local.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    // Все счета (включая архивные), отсортированные по sortOrder
    @Query("SELECT * FROM accounts ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<AccountEntity>>

    // Только активные счета (не архивные) — для секции «Счета» на главной
    @Query("SELECT * FROM accounts WHERE isArchived = 0 ORDER BY sortOrder ASC, id ASC")
    fun observeActive(): Flow<List<AccountEntity>>

    // Получить счёт по ID (для редактирования/переводов)
    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getById(id: Long): AccountEntity?

    // Вставка нового счёта; возвращает сгенерированный id
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: AccountEntity): Long

    // Обновление счёта
    @Update
    suspend fun update(account: AccountEntity)

    // Удаление счёта (каскадно удалит его операции благодаря ForeignKey CASCADE)
    @Delete
    suspend fun delete(account: AccountEntity)

    // Удаление по ID
    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun deleteById(id: Long)
}