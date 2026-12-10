package com.test.rbapp.ui.profile

import com.test.rbapp.domain.model.Customer
import com.test.rbapp.util.ErrorType

data class ProfileUiState(
    val customer: CustomerState = CustomerState.Loading,
    val isLoggingOut: Boolean = false,
    /** When this becomes true, the screen goes back to Login. */
    val isLoggedOut: Boolean = false,
)

sealed interface CustomerState {
    data object Loading : CustomerState
    data class Loaded(val customer: Customer) : CustomerState
    data class Error(val type: ErrorType) : CustomerState
}
