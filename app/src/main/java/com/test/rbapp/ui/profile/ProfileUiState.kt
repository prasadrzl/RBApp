package com.test.rbapp.ui.profile

import com.test.rbapp.domain.model.Customer
import com.test.rbapp.util.ErrorType

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Success(val customer: Customer) : ProfileUiState
    data class Error(val type: ErrorType) : ProfileUiState
}
