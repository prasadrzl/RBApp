package com.test.rbapp.ui.login

import com.test.rbapp.domain.LoginUseCase
import com.test.rbapp.domain.model.LoginResult
import com.test.rbapp.utils.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()
    private val loginUseCase = mockk<LoginUseCase>()
    private val viewModel = LoginViewModel(loginUseCase)

    @Test
    fun `missing fields show both validation errors`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns
                LoginResult.MissingFields(username = true, password = true)

        viewModel.onLoginClick()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.usernameError)
        assertTrue(state.passwordError)
        assertFalse(state.isLoggedIn)
        assertFalse(state.isLoading)
    }

    @Test
    fun `successful login shows loading then logs the user in`() = runTest {
        coEvery { loginUseCase("testuser", "Password123") } coAnswers {
            delay(800.milliseconds)
            LoginResult.Success
        }
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("Password123")

        viewModel.onLoginClick()
        runCurrent()
        assertTrue(viewModel.uiState.value.isLoading)

        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertTrue(state.isLoggedIn)
        assertFalse(state.isLoading)
        assertEquals("", state.password)
        coVerify(exactly = 1) { loginUseCase("testuser", "Password123") }
    }

    @Test
    fun `invalid credentials show an error and clear the password`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns LoginResult.InvalidCredentials
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("wrong")

        viewModel.onLoginClick()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.showInvalidCredentials)
        assertTrue(state.passwordCleared)
        assertEquals("", state.password)
        assertEquals("testuser", state.username)
        assertFalse(state.isLoggedIn)
    }

    @Test
    fun `typing in a field clears its error`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns
                LoginResult.MissingFields(username = true, password = true)
        viewModel.onLoginClick()
        advanceUntilIdle()

        viewModel.onUsernameChange("t")

        val state = viewModel.uiState.value
        assertFalse(state.usernameError)
        assertTrue(state.passwordError)
    }

    @Test
    fun `tapping login again while loading does not send a second request`() = runTest {
        coEvery { loginUseCase(any(), any()) } coAnswers {
            delay(800.milliseconds)
            LoginResult.Success
        }
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("Password123")

        viewModel.onLoginClick()
        runCurrent()
        viewModel.onLoginClick()
        advanceUntilIdle()

        coVerify(exactly = 1) { loginUseCase(any(), any()) }
    }
}
