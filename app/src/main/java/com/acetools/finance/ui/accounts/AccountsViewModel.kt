// AccountsViewModel — ViewModel экрана «Счета».
// Подписан на список активных счетов с вычисленными балансами.

package com.acetools.finance.ui.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acetools.finance.data.local.model.AccountWithBalance
import com.acetools.finance.data.repository.AccountRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AccountsViewModel @Inject constructor(
    accountRepository: AccountRepository
) : ViewModel() {

    val accounts: StateFlow<List<AccountWithBalance>> = accountRepository
        .observeActiveAccountsWithBalance()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
}