// AccountRepository — репозиторий счетов.
// Содержит метод observeActiveAccountsWithBalance() для главного экрана.

package com.acetools.finance.data.repository

import com.acetools.finance.data.local.dao.AccountDao
import com.acetools.finance.data.local.entity.AccountEntity
import com.acetools.finance.data.local.model.AccountWithBalance
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountRepository @Inject constructor(
    private val accountDao: AccountDao
) {
    // Активные счета без вычисленного баланса
    fun observeActiveAccounts(): Flow<List<AccountEntity>> = accountDao.observeActive()

    // Активные счета с вычисленным текущим балансом (используется на главной)
    fun observeActiveAccountsWithBalance(): Flow<List<AccountWithBalance>> =
        accountDao.observeActiveWithBalance()

    // Все счета (включая архивные)
    fun observeAllAccounts(): Flow<List<AccountEntity>> = accountDao.observeAll()

    suspend fun getById(id: Long): AccountEntity? = accountDao.getById(id)

    suspend fun add(account: AccountEntity): Long = accountDao.insert(account)

    suspend fun update(account: AccountEntity) = accountDao.update(account)

    suspend fun delete(account: AccountEntity) = accountDao.delete(account)

    suspend fun deleteById(id: Long) = accountDao.deleteById(id)
}