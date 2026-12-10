package com.test.rbapp.ui.profile

import com.test.rbapp.domain.LogoutUseCase
import com.test.rbapp.domain.repository.AuthRepository
import com.test.rbapp.fakes.FakeCustomerRepository
import com.test.rbapp.fakes.TestData
import com.test.rbapp.util.ErrorType
import com.test.rbapp.util.Result
import com.test.rbapp.utils.MainDispatcherRule
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val customerRepository = FakeCustomerRepository()
    private val authRepository: AuthRepository = mockk(relaxed = true)

    // Lazy, so the ViewModel is created after MainDispatcherRule has set up the test dispatcher.
    private val viewModel by lazy {
        ProfileViewModel(
            customerRepository = customerRepository,
            logoutUseCase = LogoutUseCase(authRepository, customerRepository),
        )
    }

    private fun TestScope.collectState() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }

    @Test
    fun `shows the customer once loaded`() = runTest {
        collectState()
        advanceUntilIdle()

        assertEquals(CustomerState.Loaded(TestData.customer), viewModel.uiState.value.customer)
    }

    @Test
    fun `failed load shows the error, retry recovers`() = runTest {
        customerRepository.result = Result.Error(ErrorType.NETWORK)
        collectState()
        advanceUntilIdle()
        assertEquals(CustomerState.Error(ErrorType.NETWORK), viewModel.uiState.value.customer)

        customerRepository.result = Result.Success(TestData.customer)
        viewModel.retry()
        advanceUntilIdle()

        assertEquals(CustomerState.Loaded(TestData.customer), viewModel.uiState.value.customer)
    }

    @Test
    fun `logout clears the session and cache, then signals navigation`() = runTest {
        collectState()
        advanceUntilIdle()

        viewModel.logout()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isLoggedOut)
        assertFalse(state.isLoggingOut)
        assertTrue(customerRepository.cacheCleared)
        verify(exactly = 1) { authRepository.logout() }
        // The last customer stays on screen while navigating away.
        assertEquals(CustomerState.Loaded(TestData.customer), state.customer)
    }

    @Test
    fun `tapping logout twice only logs out once`() = runTest {
        collectState()
        advanceUntilIdle()

        viewModel.logout()
        viewModel.logout()
        advanceUntilIdle()

        verify(exactly = 1) { authRepository.logout() }
    }
}
