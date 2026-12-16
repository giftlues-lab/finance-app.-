// CategoryRepository — репозиторий категорий.
// Этап 8: методы для дерева (roots, subcategories, countTransactions, countSubcategories).

package com.acetools.finance.data.repository

import com.acetools.finance.data.local.dao.CategoryDao
import com.acetools.finance.data.local.entity.CategoryEntity
import com.acetools.finance.data.local.entity.CategoryType
import com.acetools.finance.data.local.entity.TransactionType
import com.acetools.finance.data.local.model.CategoryTotal
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao
) {
    // Все активные категории (включая подкатегории)
    fun observeActiveCategories(): Flow<List<CategoryEntity>> = categoryDao.observeActive()

    // Только корневые категории заданного типа (главная, выбор корневой в форме)
    fun observeActiveRootsByType(type: CategoryType): Flow<List<CategoryEntity>> =
        categoryDao.observeActiveRootsByType(type)

    // Все активные категории заданного типа (корневые + подкатегории)
    fun observeByType(type: CategoryType): Flow<List<CategoryEntity>> =
        categoryDao.observeActiveByType(type)

    // Подкатегории конкретного родителя
    fun observeSubcategories(parentId: Long): Flow<List<CategoryEntity>> =
        categoryDao.observeSubcategories(parentId)

    // Однократный список корневых категорий (для диалога)
    suspend fun getActiveRootsByType(type: CategoryType): List<CategoryEntity> =
        categoryDao.getActiveRootsByType(type)

    fun observeCategoryTotals(
        type: TransactionType,
        fromDay: Long,
        toDay: Long
    ): Flow<List<CategoryTotal>> = categoryDao.observeCategoryTotals(type, fromDay, toDay)

    suspend fun getById(id: Long): CategoryEntity? = categoryDao.getById(id)

    suspend fun add(category: CategoryEntity): Long = categoryDao.insert(category)

    suspend fun update(category: CategoryEntity) = categoryDao.update(category)

    suspend fun updateAll(categories: List<CategoryEntity>) = categoryDao.updateAll(categories)

    suspend fun delete(category: CategoryEntity) = categoryDao.delete(category)

    suspend fun deleteById(id: Long) = categoryDao.deleteById(id)

    suspend fun countTransactionsForCategory(categoryId: Long): Int =
        categoryDao.countTransactionsForCategory(categoryId)

    suspend fun countSubcategories(parentId: Long): Int =
        categoryDao.countSubcategories(parentId)
}