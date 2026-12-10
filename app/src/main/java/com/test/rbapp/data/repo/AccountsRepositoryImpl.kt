package com.test.rbapp.data.repo

import com.test.rbapp.data.local.MockAccountsDataSource
import com.test.rbapp.domain.model.Account
import com.test.rbapp.domain.model.Transaction
import com.test.rbapp.domain.repository.AccountsRepository
import javax.inject.Inject

class AccountsRepositoryImpl @Inject constructor(
    private val dataSource: MockAccountsDataSource,
) : AccountsRepository {

    override suspend fun getAccounts(): List<Account> = dataSource.getAccounts()

    override suspend fun getAccount(accountId: String): Account? =
        dataSource.getAccounts().firstOrNull { it.id == accountId }

    override suspend fun getRecentTransactions(accountId: String): List<Transaction> =
        dataSource.getTransactions(accountId).sortedByDescending { it.date }
}
