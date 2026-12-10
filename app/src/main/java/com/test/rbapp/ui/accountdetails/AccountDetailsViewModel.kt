package com.test.rbapp.ui.accountdetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.test.rbapp.domain.repository.AccountsRepository
import com.test.rbapp.navigation.AccountDetailsRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AccountDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    accountsRepository: AccountsRepository,
) : ViewModel() {
    private val accountId: String =
        checkNotNull(savedStateHandle[AccountDetailsRoute.ACCOUNT_ID_KEY]) { "accountId is missing" }

    // Loads when the screen starts collecting; nothing runs in init.
    val uiState: StateFlow<AccountDetailsUiState> = flow {
        val account = accountsRepository.getAccount(accountId)
        emit(
            if (account == null) {
                AccountDetailsUiState.NotFound
            } else {
                AccountDetailsUiState.Success(
                    account = account,
                    transactions = accountsRepository.getRecentTransactions(accountId),
                )
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountDetailsUiState.Loading)
}
