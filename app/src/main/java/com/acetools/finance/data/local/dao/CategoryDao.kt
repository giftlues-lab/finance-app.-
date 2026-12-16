// CategoryDao — DAO для таблицы categories.
// Этап 8: добавлены запросы для дерева (только корневые, подкатегории по родителю),
// обновлён observeCategoryTotals для агрегата по родителю.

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

    // Все активные категории (включая подкатегории) — для экрана управления и агрегации
    @Query("SELECT * FROM categories WHERE isArchived = 0 ORDER BY sortOrder ASC, id ASC")
    fun observeActive(): Flow<List<CategoryEntity>>

    // Только корневые категории заданного типа (для главной и выбора корневой в форме операции)
    @Query("SELECT * FROM categories WHERE type = :type AND isArchived = 0 AND parentId IS NULL ORDER BY sortOrder ASC, id ASC")
    fun observeActiveRootsByType(type: CategoryType): Flow<List<CategoryEntity>>

    // Все активные категории заданного типа (корневые + подкатегории) — для экрана управления
    @Query("SELECT * FROM categories WHERE type = :type AND isArchived = 0 ORDER BY sortOrder ASC, id ASC")
    fun observeActiveByType(type: CategoryType): Flow<List<CategoryEntity>>

    // Подкатегории конкретного родителя (реактивно — для выпадающего списка в форме операции)
    @Query("SELECT * FROM categories WHERE parentId = :parentId AND isArchived = 0 ORDER BY sortOrder ASC, id ASC")
    fun observeSubcategories(parentId: Long): Flow<List<CategoryEntity>>

    // Категория по ID
    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Long): CategoryEntity?

    // Корневые категории заданного типа (одноразово — для диалога редактирования)
    @Query("SELECT * FROM categories WHERE type = :type AND isArchived = 0 AND parentId IS NULL ORDER BY sortOrder ASC, id ASC")
    suspend fun getActiveRootsByType(type: CategoryType): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)

    @Update
    suspend fun updateAll(categories: List<CategoryEntity>)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long)

    // Количество операций по категории (для запрета удаления)
    @Query("SELECT COUNT(*) FROM transactions WHERE categoryId = :categoryId")
    suspend fun countTransactionsForCategory(categoryId: Long): Int

    // Количество подкатегорий у родителя (для запрета удаления)
    @Query("SELECT COUNT(*) FROM categories WHERE parentId = :parentId")
    suspend fun countSubcategories(parentId: Long): Int

    // Суммы по КОРНЕВЫМ категориям за период.
    // Для подкатегории SUM попадает в её родителя (COALESCE(parentId, id)).
    // Для корневой без подкатегорий — в саму себя.
    @Query(
        """
        SELECT COALESCE(c.parentId, c.id) AS categoryId, SUM(t.amount) AS totalAmount
        FROM transactions t
        JOIN categories c ON t.categoryId = c.id
        WHERE t.type = :type
          AND t.categoryId IS NOT NULL
          AND t.date BETWEEN :fromDay AND :toDay
        GROUP BY COALESCE(c.parentId, c.id)
        """
    )
    fun observeCategoryTotals(
        type: TransactionType,
        fromDay: Long,
        toDay: Long
    ): Flow<List<CategoryTotal>>
}