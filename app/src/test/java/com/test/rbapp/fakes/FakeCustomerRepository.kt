package com.test.rbapp.fakes

import com.test.rbapp.domain.model.Customer
import com.test.rbapp.domain.repository.CustomerRepository
import com.test.rbapp.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Behaves like the real repository (success updates [customer]) without any network. */
class FakeCustomerRepository(
    var result: Result<Customer> = Result.Success(TestData.customer),
) : CustomerRepository {

    private val _customer = MutableStateFlow<Customer?>(null)
    override val customer: StateFlow<Customer?> = _customer.asStateFlow()

    var getCustomerCalls = 0
        private set
    var cacheCleared = false
        private set

    override suspend fun getCustomer(forceRefresh: Boolean): Result<Customer> {
        getCustomerCalls++
        val current = result
        if (current is Result.Success) _customer.value = current.data
        return current
    }

    override suspend fun clearCache() {
        cacheCleared = true
        _customer.value = null
    }
}
