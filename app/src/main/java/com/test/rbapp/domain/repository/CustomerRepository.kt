package com.test.rbapp.domain.repository

import com.test.rbapp.domain.model.Customer
import com.test.rbapp.util.Result
import kotlinx.coroutines.flow.StateFlow

interface CustomerRepository {
    /**
     * Single source of truth for the logged-in customer: null until the first
     * successful load and after logout. Every screen that shows the customer
     * observes this, so a refresh on one screen updates the others.
     */
    val customer: StateFlow<Customer?>

    /**
     * Loads the customer (from cache unless [forceRefresh] or nothing is cached yet).
     * On success [customer] is updated too; the result is mainly for error handling.
     */
    suspend fun getCustomer(forceRefresh: Boolean = false): Result<Customer>

    suspend fun clearCache()
}
