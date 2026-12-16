// AccountRepository — репозиторий счетов.
// Этап 7: добавлен метод countTransactionsForAccount для проверки перед удалением.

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
    fun observeActiveAccounts(): Flow<List<AccountEntity>> = accountDao.observeActive()

    fun observeActiveAccountsWithBalance(): Flow<List<AccountWithBalance>> =
        accountDao.observeActiveWithBalance()

    fun observeAllAccounts(): Flow<List<AccountEntity>> = accountDao.observeAll()

    suspend fun getById(id: Long): AccountEntity? = accountDao.getById(id)

    suspend fun add(account: AccountEntity): Long = accountDao.insert(account)

    suspend fun update(account: AccountEntity) = accountDao.update(account)

    suspend fun delete(account: AccountEntity) = accountDao.delete(account)

    suspend fun deleteById(id: Long) = accountDao.deleteById(id)

    // Количество операций, связанных со счётом (для проверки перед удалением)
    suspend fun countTransactionsForAccount(accountId: Long): Int =
        accountDao.countTransactionsForAccount(accountId)
}