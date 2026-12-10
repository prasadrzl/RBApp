package com.test.rbapp.domain.model

sealed interface LoginResult {
    data object Success : LoginResult
    data object InvalidCredentials : LoginResult
    data class MissingFields(val username: Boolean, val password: Boolean) : LoginResult
}
