package com.test.rbapp.fakes

import com.test.rbapp.domain.model.Customer
import com.test.rbapp.domain.repository.CustomerRepository
import com.test.rbapp.util.Result

class FakeCustomerRepository(
    var result: Result<Customer> = Result.Success(TestData.customer),
) : CustomerRepository {

    var getCustomerCalls = 0
        private set
    var cacheCleared = false
        private set

    override suspend fun getCustomer(forceRefresh: Boolean): Result<Customer> {
        getCustomerCalls++
        return result
    }

    override suspend fun clearCache() {
        cacheCleared = true
    }
}
