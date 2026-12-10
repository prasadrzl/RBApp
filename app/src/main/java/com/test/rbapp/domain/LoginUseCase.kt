package com.test.rbapp.domain

import com.test.rbapp.domain.model.LoginResult
import com.test.rbapp.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(username: String, password: String): LoginResult {
        val missingUsername = username.isBlank()
        val missingPassword = password.isBlank()
        if (missingUsername || missingPassword) {
            return LoginResult.MissingFields(username = missingUsername, password = missingPassword)
        }

        return if (authRepository.login(username.trim(), password)) {
            LoginResult.Success
        } else {
            LoginResult.InvalidCredentials
        }
    }
}
