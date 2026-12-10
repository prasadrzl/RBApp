package com.test.rbapp.ui.accountdetails

import androidx.lifecycle.SavedStateHandle
import com.test.rbapp.data.local.MockAccountsDataSource
import com.test.rbapp.data.repo.AccountsRepositoryImpl
import com.test.rbapp.domain.model.AccountType
import com.test.rbapp.navigation.AccountDetailsRoute
import com.test.rbapp.utils.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountDetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = AccountsRepositoryImpl(MockAccountsDataSource())

    /** Creates the ViewModel, collects its state like the screen does, and returns the loaded state. */
    private fun TestScope.loadState(accountId: String): AccountDetailsUiState {
        val viewModel = AccountDetailsViewModel(
            savedStateHandle = SavedStateHandle(mapOf(AccountDetailsRoute.ACCOUNT_ID_KEY to accountId)),
            accountsRepository = repository,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        advanceUntilIdle()
        return viewModel.uiState.value
    }

    @Test
    fun `known account shows its details and transactions`() = runTest {
        val state = loadState("savings-5678") as AccountDetailsUiState.Success

        assertEquals(AccountType.SAVINGS, state.account.type)
        assertEquals("5678", state.account.lastFourDigits)
        assertEquals(2, state.transactions.size)
    }

    @Test
    fun `transactions are newest first`() = runTest {
        val state = loadState("current-1234") as AccountDetailsUiState.Success

        val dates = state.transactions.map { it.date }
        assertEquals(dates.sortedDescending(), dates)
    }

    @Test
    fun `unknown account id shows not found`() = runTest {
        assertEquals(AccountDetailsUiState.NotFound, loadState("does-not-exist"))
    }
}
