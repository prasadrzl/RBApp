package com.test.rbapp.data.repo

import com.test.rbapp.data.session.SessionManager
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryImplTest {
    private val sessionManager: SessionManager = mockk(relaxed = true)
    private val repository = AuthRepositoryImpl(sessionManager)

    @Test
    fun `demo credentials start a session`() = runTest {
        val accepted = repository.login("testuser", "Password123")

        assertTrue(accepted)
        verify(exactly = 1) { sessionManager.start("testuser") }
    }

    @Test
    fun `wrong password is rejected and no session starts`() = runTest {
        val accepted = repository.login("testuser", "password123")

        assertFalse(accepted)
        verify(exactly = 0) { sessionManager.start(any()) }
    }

    @Test
    fun `logout clears the session`() {
        repository.logout()

        verify(exactly = 1) { sessionManager.clear() }
    }
}
