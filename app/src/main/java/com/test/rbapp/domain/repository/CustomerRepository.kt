package com.test.rbapp.domain.repository

import com.test.rbapp.domain.model.Customer
import com.test.rbapp.util.Result

interface CustomerRepository {
    /** Returns the cached customer unless [forceRefresh] is true or nothing is cached yet. */
    suspend fun getCustomer(forceRefresh: Boolean = false): Result<Customer>

    suspend fun clearCache()
}
