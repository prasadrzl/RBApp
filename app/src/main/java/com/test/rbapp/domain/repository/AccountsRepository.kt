package com.test.rbapp.domain.repository

import com.test.rbapp.domain.model.Account
import com.test.rbapp.domain.model.Transaction

interface AccountsRepository {
    fun getAccounts(): List<Account>

    fun getAccount(accountId: String): Account?

    /** Newest first. */
    fun getRecentTransactions(accountId: String): List<Transaction>
}
