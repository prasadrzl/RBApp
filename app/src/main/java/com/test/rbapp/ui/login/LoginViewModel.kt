package com.test.rbapp.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.test.rbapp.domain.LoginUseCase
import com.test.rbapp.domain.model.LoginResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,

) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update {
            it.copy(username = value, usernameError = false, showInvalidCredentials = false)
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(password = value, passwordError = false, passwordCleared = false)
        }
    }

    fun onLoginClick() {
        val current = _uiState.value
        if (current.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, showInvalidCredentials = false) }

            val result = loginUseCase(current.username, current.password)

            _uiState.update { state ->
                when (result) {
                    LoginResult.Success -> state.copy(
                        isLoading = false,
                        password = "",
                        isLoggedIn = true,
                    )

                    LoginResult.InvalidCredentials -> state.copy(
                        isLoading = false,
                        password = "",
                        passwordCleared = true,
                        showInvalidCredentials = true,
                    )

                    is LoginResult.MissingFields -> state.copy(
                        isLoading = false,
                        usernameError = result.username,
                        passwordError = result.password,
                    )
                }
            }
        }
    }
}
