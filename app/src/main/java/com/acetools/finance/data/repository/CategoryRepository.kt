// CategoryRepository — репозиторий категорий.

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
    fun observeActiveCategories(): Flow<List<CategoryEntity>> = categoryDao.observeActive()

    fun observeByType(type: CategoryType): Flow<List<CategoryEntity>> =
        categoryDao.observeActiveByType(type)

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
}