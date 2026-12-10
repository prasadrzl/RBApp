package com.test.rbapp.domain

import com.test.rbapp.domain.repository.AuthRepository
import com.test.rbapp.domain.repository.CustomerRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke() {
        authRepository.logout()
        customerRepository.clearCache()
    }
}
