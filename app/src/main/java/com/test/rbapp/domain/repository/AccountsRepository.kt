package com.test.rbapp.domain.repository

import com.test.rbapp.domain.model.Account
import com.test.rbapp.domain.model.Transaction

/** Suspend functions so nothing needs to change when the mock data is replaced by a real API. */
interface AccountsRepository {
    suspend fun getAccounts(): List<Account>

    suspend fun getAccount(accountId: String): Account?

    /** Newest first. */
    suspend fun getRecentTransactions(accountId: String): List<Transaction>
}
