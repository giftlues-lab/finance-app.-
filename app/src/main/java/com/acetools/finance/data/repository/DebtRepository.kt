// DebtRepository — репозиторий долгов.
// Этап 9.5: при создании/погашении/редактировании долга синхронно создаются
// или пересоздаются долговые TransactionEntity с affectsReports = false.
// Баланс счёта меняется, а «Доходы/Расходы» и отчёты — нет.

package com.acetools.finance.data.repository

import com.acetools.finance.data.local.dao.DebtDao
import com.acetools.finance.data.local.dao.DebtPaymentDao
import com.acetools.finance.data.local.dao.TransactionDao
import com.acetools.finance.data.local.entity.DebtEntity
import com.acetools.finance.data.local.entity.DebtPaymentEntity
import com.acetools.finance.data.local.entity.DebtType
import com.acetools.finance.data.local.entity.TransactionEntity
import com.acetools.finance.data.local.entity.TransactionType
import com.acetools.finance.data.local.model.DebtWithRemaining
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DebtRepository @Inject constructor(
    private val debtDao: DebtDao,
    private val debtPaymentDao: DebtPaymentDao,
    private val transactionDao: TransactionDao
) {

    fun observeAllWithRemaining(): Flow<List<DebtWithRemaining>> =
        debtDao.observeAllWithRemaining()

    fun observeByTypeWithRemaining(type: DebtType): Flow<List<DebtWithRemaining>> =
        debtDao.observeByTypeWithRemaining(type)

    suspend fun getById(id: Long): DebtEntity? = debtDao.getById(id)

    fun observePayments(debtId: Long): Flow<List<DebtPaymentEntity>> =
        debtPaymentDao.observeByDebt(debtId)

    suspend fun getTotalPaid(debtId: Long): Long =
        debtPaymentDao.getTotalPaid(debtId)

    suspend fun hasPayments(debtId: Long): Boolean =
        debtPaymentDao.getTotalPaid(debtId) > 0

    // Создать долг + долговую транзакцию (если задан счёт).
    // I_OWE (я должен)        → деньги пришли на счёт → INCOME
    // OWED_TO_ME (мне должны) → деньги ушли со счёта → EXPENSE
    suspend fun addDebt(debt: DebtEntity): Long {
        val id = debtDao.insert(debt)
        createInitialTransaction(debt.copy(id = id))
        return id
    }

    // Обновить долг: удаляем старую транзакцию создания и создаём новую
    // с актуальными параметрами. Погашения (isDebtCreation = false) не трогаются —
    // они уже привязаны к своим счетам.
    suspend fun updateDebt(debt: DebtEntity) {
        transactionDao.deleteCreationTransaction(debt.id)
        debtDao.update(debt)
        createInitialTransaction(debt)
    }

    suspend fun deleteDebt(debt: DebtEntity) = debtDao.delete(debt)

    // При удалении долга FK CASCADE удалит связанные транзакции и платежи.
    suspend fun deleteDebtById(id: Long) = debtDao.deleteById(id)

    // Погашение долга: добавляет платёж и (если задан счёт платежа) транзакцию.
    // I_OWE (я возвращаю)         → деньги ушли со счёта → EXPENSE
    // OWED_TO_ME (мне возвращают) → деньги пришли на счёт → INCOME
    // Если сумма погашений >= исходной — долг закрывается.
    suspend fun repay(debt: DebtEntity, payment: DebtPaymentEntity) {
        debtPaymentDao.insert(payment)

        val accountId = payment.accountId
        if (accountId != null) {
            val txType = when (debt.type) {
                DebtType.I_OWE -> TransactionType.EXPENSE
                DebtType.OWED_TO_ME -> TransactionType.INCOME
            }
            transactionDao.insert(
                TransactionEntity(
                    type = txType,
                    amount = payment.amount,
                    accountId = accountId,
                    date = payment.paidAt,
                    note = payment.note ?: debt.counterparty,
                    affectsReports = false,
                    debtId = debt.id,
                    isDebtCreation = false
                )
            )
        }

        val totalPaid = debtPaymentDao.getTotalPaid(debt.id)
        if (totalPaid >= debt.initialAmount) {
            debtDao.update(debt.copy(isClosed = true))
        }
    }

    // Создать транзакцию «создания долга» (одна на долг, affectsReports = false).
    // Если счёт не задан — транзакция не создаётся (например, старые долги без счёта).
    private suspend fun createInitialTransaction(debt: DebtEntity) {
        val accountId = debt.accountId ?: return
        val txType = when (debt.type) {
            DebtType.I_OWE -> TransactionType.INCOME
            DebtType.OWED_TO_ME -> TransactionType.EXPENSE
        }
        transactionDao.insert(
            TransactionEntity(
                type = txType,
                amount = debt.initialAmount,
                accountId = accountId,
                date = debt.createdAt,
                note = debt.counterparty,
                affectsReports = false,
                debtId = debt.id,
                isDebtCreation = true
            )
        )
    }
}