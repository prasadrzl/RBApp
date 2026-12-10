package com.test.rbapp.ui.home

import com.test.rbapp.data.local.MockAccountsDataSource
import com.test.rbapp.data.repo.AccountsRepositoryImpl
import com.test.rbapp.domain.GetAccountSummaryUseCase
import com.test.rbapp.fakes.FakeCustomerRepository
import com.test.rbapp.fakes.TestData
import com.test.rbapp.ui.home.state.HomeUiState
import com.test.rbapp.util.ErrorType
import com.test.rbapp.util.Result
import com.test.rbapp.utils.MainDispatcherRule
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
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val customerRepository = FakeCustomerRepository()

    private fun createViewModel() = HomeViewModel(
        getAccountSummary = GetAccountSummaryUseCase(
            customerRepository,
            AccountsRepositoryImpl(MockAccountsDataSource()),
        ),
        customerRepository = customerRepository,
    )

    // uiState uses WhileSubscribed, so nothing loads until someone collects it,
    // just like on screen. backgroundScope stops the collector when the test ends.
    private fun TestScope.collect(viewModel: HomeViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }

    @Test
    fun `starts loading then shows customer and accounts`() = runTest {
        val viewModel = createViewModel()
        collect(viewModel)
        assertEquals(HomeUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(TestData.customer, state.customer)
        assertEquals(3, state.accounts.size)
    }

    @Test
    fun `nothing is requested until the screen collects the state`() = runTest {
        createViewModel()
        advanceUntilIdle()

        assertEquals(0, customerRepository.getCustomerCalls)
    }

    @Test
    fun `failed request shows the error state`() = runTest {
        customerRepository.result = Result.Error(ErrorType.NETWORK)

        val viewModel = createViewModel()
        collect(viewModel)
        advanceUntilIdle()

        assertEquals(HomeUiState.Error(ErrorType.NETWORK), viewModel.uiState.value)
    }

    @Test
    fun `retry after a failure recovers`() = runTest {
        customerRepository.result = Result.Error(ErrorType.SERVER)
        val viewModel = createViewModel()
        collect(viewModel)
        advanceUntilIdle()

        customerRepository.result = Result.Success(TestData.customer)
        viewModel.retry()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is HomeUiState.Success)
    }

    @Test
    fun `failed refresh keeps the existing data on screen`() = runTest {
        val viewModel = createViewModel()
        collect(viewModel)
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
    fun `data is requested once when the screen starts collecting`() = runTest {
        val viewModel = createViewModel()
        collect(viewModel)
        advanceUntilIdle()

        assertEquals(1, customerRepository.getCustomerCalls)
    }

    @Test
    fun `a refresh from another screen updates Home too`() = runTest {
        val viewModel = createViewModel()
        collect(viewModel)
        advanceUntilIdle()

        // Another screen (e.g. Profile retry) refreshes the shared repository.
        customerRepository.result = Result.Success(TestData.customer.copy(name = "Ervin Howell"))
        customerRepository.getCustomer(forceRefresh = true)
        advanceUntilIdle()

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals("Ervin Howell", state.customer.name)
    }
}
