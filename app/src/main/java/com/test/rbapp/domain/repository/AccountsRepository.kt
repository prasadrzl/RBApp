package com.test.rbapp.domain.repository

import com.test.rbapp.domain.model.Account
import com.test.rbapp.domain.model.Transaction

/**
 * Suspend functions even though the data is mocked locally: a real accounts API
 * would be asynchronous, and callers shouldn't change when it's swapped in.
 */
interface AccountsRepository {
    suspend fun getAccounts(): List<Account>

    suspend fun getAccount(accountId: String): Account?

    /** Newest first. */
    suspend fun getRecentTransactions(accountId: String): List<Transaction>
}
