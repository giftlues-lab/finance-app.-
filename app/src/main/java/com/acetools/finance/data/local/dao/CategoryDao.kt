// CategoryDao — DAO для таблицы categories.

package com.acetools.finance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.data.local.entity.TransactionType
import com.acetools.finance.data.local.model.CategoryTotal
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    // Все активные категории обоих типов
    @Query("SELECT * FROM categories WHERE isArchived = 0 ORDER BY sortOrder ASC, id ASC")
    fun observeActive(): Flow<List<CategoryEntity>>

    // Активные категории конкретного типа (INCOME или EXPENSE)
    @Query("SELECT * FROM categories WHERE type = :type AND isArchived = 0 ORDER BY sortOrder ASC, id ASC")
    fun observeActiveByType(type: CategoryType): Flow<List<CategoryEntity>>

    // Категория по ID
    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Long): CategoryEntity?

    // Вставка одной категории
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    // Вставка списка категорий (например, при сиде/импорте)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    // Обновление одной категории
    @Update
    suspend fun update(category: CategoryEntity)

    // Обновление списка категорий (например, после drag-and-drop сортировки)
    @Update
    suspend fun updateAll(categories: List<CategoryEntity>)

    // Удаление категории (операции останутся, categoryId станет null)
    @Delete
    suspend fun delete(category: CategoryEntity)

    // Удаление по ID
    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long)

    // Суммы по категориям за период (для сетки главного экрана и отчётов).
    // Возвращает только категории, по которым есть операции.
    @Query(
        """
        SELECT categoryId, SUM(amount) AS totalAmount
        FROM transactions
        WHERE type = :type
          AND categoryId IS NOT NULL
          AND date BETWEEN :fromDay AND :toDay
        GROUP BY categoryId
        """
    )
    fun observeCategoryTotals(
        type: TransactionType,
        fromDay: Long,
        toDay: Long
    ): Flow<List<CategoryTotal>>
}