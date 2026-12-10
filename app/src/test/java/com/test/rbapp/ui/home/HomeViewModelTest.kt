package com.test.rbapp.ui.home

import com.test.rbapp.data.local.MockAccountsDataSource
import com.test.rbapp.data.repo.AccountsRepositoryImpl
import com.test.rbapp.domain.HomeUseCase
import com.test.rbapp.fakes.FakeCustomerRepository
import com.test.rbapp.fakes.TestData
import com.test.rbapp.ui.home.state.HomeUiState
import com.test.rbapp.util.ErrorType
import com.test.rbapp.util.Result
import com.test.rbapp.utils.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val customerRepository = FakeCustomerRepository()

    private fun createViewModel() = HomeViewModel(
        HomeUseCase(customerRepository, AccountsRepositoryImpl(MockAccountsDataSource())),
    )

    @Test
    fun `starts loading then shows customer and accounts`() = runTest {
        val viewModel = createViewModel()
        assertEquals(HomeUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(TestData.customer, state.customer)
        assertEquals(3, state.accounts.size)
    }

    @Test
    fun `failed request shows the error state`() = runTest {
        customerRepository.result = Result.Error(ErrorType.NETWORK)

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(HomeUiState.Error(ErrorType.NETWORK), viewModel.uiState.value)
    }

    @Test
    fun `retry after a failure recovers`() = runTest {
        customerRepository.result = Result.Error(ErrorType.SERVER)
        val viewModel = createViewModel()
        advanceUntilIdle()

        customerRepository.result = Result.Success(TestData.customer)
        viewModel.retry()
        assertEquals(HomeUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is HomeUiState.Success)
    }

    @Test
    fun `failed refresh keeps the existing data on screen`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        customerRepository.result = Result.Error(ErrorType.NETWORK)
        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(TestData.customer, state.customer)
        assertTrue(state.refreshFailed)
        assertFalse(state.isRefreshing)
    }

    @Test
    fun `data is requested once when the screen is created`() = runTest {
        createViewModel()
        advanceUntilIdle()

        assertEquals(1, customerRepository.getCustomerCalls)
    }
}
