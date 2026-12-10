package com.test.rbapp.ui.login

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val usernameError: Boolean = false,
    val passwordError: Boolean = false,
    val showInvalidCredentials: Boolean = false,
    val passwordCleared: Boolean = false,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
)
