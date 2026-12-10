package com.test.rbapp.ui.home.state

import com.test.rbapp.domain.model.Account
import com.test.rbapp.domain.model.Customer
import com.test.rbapp.util.ErrorType

sealed interface HomeUiState {

    data object Loading : HomeUiState

    data class Success(
        val customer: Customer,
        val accounts: List<Account>,
        val isRefreshing: Boolean = false,
        val refreshFailed: Boolean = false,
    ) : HomeUiState

    data class Error(val type: ErrorType) : HomeUiState
}
