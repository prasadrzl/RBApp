package com.test.rbapp.ui.accountdetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.test.rbapp.domain.repository.AccountsRepository
import com.test.rbapp.navigation.AccountDetailsRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AccountDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    accountsRepository: AccountsRepository,
) : ViewModel() {
    private val accountId: String =
        checkNotNull(savedStateHandle[AccountDetailsRoute.ACCOUNT_ID_KEY]) { "accountId is missing" }

    // Accounts are local mock data, so the lookup is synchronous and there is
    // no loading or network-error state to show.
    private val _uiState = MutableStateFlow(
        accountsRepository.getAccount(accountId)
            ?.let { account ->
                AccountDetailsUiState.Success(
                    account = account,
                    transactions = accountsRepository.getRecentTransactions(accountId),
                )
            }
            ?: AccountDetailsUiState.NotFound,
    )
    val uiState: StateFlow<AccountDetailsUiState> = _uiState.asStateFlow()
}
