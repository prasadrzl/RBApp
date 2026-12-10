package com.test.rbapp.ui.accountdetails

import com.test.rbapp.domain.model.Account
import com.test.rbapp.domain.model.Transaction

sealed interface AccountDetailsUiState {
    data object Loading : AccountDetailsUiState

    data class Success(
        val account: Account,
        val transactions: List<Transaction>,
    ) : AccountDetailsUiState

    /** The id in the route doesn't match any account (e.g. a stale deep link). */
    data object NotFound : AccountDetailsUiState
}
