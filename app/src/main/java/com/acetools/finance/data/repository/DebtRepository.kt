// DebtRepository — репозиторий долгов.
// Этап 9: добавлены deleteDebtById, getTotalPaid, hasPayments.

package com.acetools.finance.data.repository

import com.acetools.finance.data.local.dao.DebtDao
import com.acetools.finance.data.local.dao.DebtPaymentDao
import com.acetools.finance.data.local.entity.DebtEntity
import com.acetools.finance.data.local.entity.DebtPaymentEntity
import com.acetools.finance.data.local.entity.DebtType
import com.acetools.finance.data.local.model.DebtWithRemaining
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DebtRepository @Inject constructor(
    private val debtDao: DebtDao,
    private val debtPaymentDao: DebtPaymentDao
) {
    fun observeAllWithRemaining(): Flow<List<DebtWithRemaining>> =
        debtDao.observeAllWithRemaining()

    fun observeByTypeWithRemaining(type: DebtType): Flow<List<DebtWithRemaining>> =
        debtDao.observeByTypeWithRemaining(type)

    suspend fun getById(id: Long): DebtEntity? = debtDao.getById(id)

    suspend fun addDebt(debt: DebtEntity): Long = debtDao.insert(debt)

    suspend fun updateDebt(debt: DebtEntity) = debtDao.update(debt)

    suspend fun deleteDebt(debt: DebtEntity) = debtDao.delete(debt)

    suspend fun deleteDebtById(id: Long) = debtDao.deleteById(id)

    fun observePayments(debtId: Long): Flow<List<DebtPaymentEntity>> =
        debtPaymentDao.observeByDebt(debtId)

    suspend fun getTotalPaid(debtId: Long): Long =
        debtPaymentDao.getTotalPaid(debtId)

    suspend fun hasPayments(debtId: Long): Boolean =
        debtPaymentDao.getTotalPaid(debtId) > 0

    // Погашение долга: добавляет платёж и при полном погашении закрывает долг
    suspend fun repay(debt: DebtEntity, payment: DebtPaymentEntity) {
        debtPaymentDao.insert(payment)
        val totalPaid = debtPaymentDao.getTotalPaid(debt.id)
        if (totalPaid >= debt.initialAmount) {
            debtDao.update(debt.copy(isClosed = true))
        }
    }
}