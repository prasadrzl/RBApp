package com.test.rbapp.data.repo

import com.test.rbapp.data.local.MockAccountsDataSource
import com.test.rbapp.domain.model.Account
import com.test.rbapp.domain.repository.AccountsRepository
import javax.inject.Inject

class AccountsRepositoryImpl @Inject constructor(
    private val dataSource: MockAccountsDataSource,
) : AccountsRepository {

    override fun getAccounts(): List<Account> = dataSource.getAccounts()
}
