package com.test.rbapp.domain.repository

import com.test.rbapp.domain.model.Customer
import com.test.rbapp.util.Result
import kotlinx.coroutines.flow.StateFlow

interface CustomerRepository {
    /**
     * The logged-in customer, or null before the first load and after logout.
     * Screens watch this to stay up to date.
     */
    val customer: StateFlow<Customer?>

    /** Loads the customer, using the saved copy unless [forceRefresh] is true. Success also updates [customer]. */
    suspend fun getCustomer(forceRefresh: Boolean = false): Result<Customer>

    suspend fun clearCache()
}
