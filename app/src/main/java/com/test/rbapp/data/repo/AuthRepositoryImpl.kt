package com.test.rbapp.data.repo

import com.test.rbapp.data.session.SessionManager
import com.test.rbapp.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val sessionManager: SessionManager,
) : AuthRepository {

    override suspend fun login(username: String, password: String): Boolean {
        delay(FAKE_NETWORK_DELAY_MS)
        val isValid = username == DEMO_USERNAME && password == DEMO_PASSWORD
        if (isValid) sessionManager.start(username)
        return isValid
    }

    override fun logout() {
        sessionManager.clear()
    }

    private companion object {
        // Mock credentials from the assignment brief. No real authentication.
        const val DEMO_USERNAME = "testuser"
        const val DEMO_PASSWORD = "Password123"
        const val FAKE_NETWORK_DELAY_MS = 800L
    }
}
