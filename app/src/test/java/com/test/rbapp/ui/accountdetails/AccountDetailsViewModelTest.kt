package com.test.rbapp.ui.accountdetails

import androidx.lifecycle.SavedStateHandle
import com.test.rbapp.data.local.MockAccountsDataSource
import com.test.rbapp.data.repo.AccountsRepositoryImpl
import com.test.rbapp.domain.model.AccountType
import com.test.rbapp.navigation.AccountDetailsRoute
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountDetailsViewModelTest {

    private val repository = AccountsRepositoryImpl(MockAccountsDataSource())

    private fun createViewModel(accountId: String) = AccountDetailsViewModel(
        savedStateHandle = SavedStateHandle(mapOf(AccountDetailsRoute.ACCOUNT_ID_KEY to accountId)),
        accountsRepository = repository,
    )

    @Test
    fun `known account shows its details and transactions`() {
        val state = createViewModel("savings-5678").uiState.value as AccountDetailsUiState.Success

        assertEquals(AccountType.SAVINGS, state.account.type)
        assertEquals("5678", state.account.lastFourDigits)
        assertEquals(2, state.transactions.size)
    }

    @Test
    fun `transactions are newest first`() {
        val state = createViewModel("current-1234").uiState.value as AccountDetailsUiState.Success

        val dates = state.transactions.map { it.date }
        assertEquals(dates.sortedDescending(), dates)
    }

    @Test
    fun `unknown account id shows not found`() {
        val viewModel = createViewModel("does-not-exist")

        assertEquals(AccountDetailsUiState.NotFound, viewModel.uiState.value)
    }
}
