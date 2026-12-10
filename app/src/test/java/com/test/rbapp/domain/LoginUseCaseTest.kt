package com.test.rbapp.domain

import com.test.rbapp.domain.model.LoginResult
import com.test.rbapp.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LoginUseCaseTest {

    private val authRepository: AuthRepository = mockk()
    private val loginUseCase = LoginUseCase(authRepository)

    @Test
    fun `blank username and password are reported without calling the repository`() = runTest {
        val result = loginUseCase(username = "  ", password = "")

        assertEquals(LoginResult.MissingFields(username = true, password = true), result)
        coVerify(exactly = 0) { authRepository.login(any(), any()) }
    }

    @Test
    fun `only the missing field is flagged`() = runTest {
        val result = loginUseCase(username = "testuser", password = "")

        assertEquals(LoginResult.MissingFields(username = false, password = true), result)
    }

    @Test
    fun `valid credentials return success`() = runTest {
        coEvery { authRepository.login("testuser", "Password123") } returns true

        val result = loginUseCase(username = "testuser", password = "Password123")

        assertEquals(LoginResult.Success, result)
    }

    @Test
    fun `rejected credentials return invalid credentials`() = runTest {
        coEvery { authRepository.login(any(), any()) } returns false

        val result = loginUseCase(username = "testuser", password = "wrong")

        assertEquals(LoginResult.InvalidCredentials, result)
    }

    @Test
    fun `username is trimmed before it reaches the repository`() = runTest {
        coEvery { authRepository.login(any(), any()) } returns true

        loginUseCase(username = "  testuser ", password = "Password123")

        coVerify { authRepository.login("testuser", "Password123") }
    }
}
