package com.test.rbapp.domain

import com.test.rbapp.domain.model.AccountSummary
import com.test.rbapp.domain.repository.AccountsRepository
import com.test.rbapp.domain.repository.CustomerRepository
import com.test.rbapp.util.Result
import javax.inject.Inject

class HomeUseCase @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val accountsRepository: AccountsRepository,
) {
    suspend operator fun invoke(forceRefresh: Boolean = false): Result<AccountSummary> =
        when (val result = customerRepository.getCustomer(forceRefresh)) {
            is Result.Success -> Result.Success(
                AccountSummary(
                    customer = result.data,
                    accounts = accountsRepository.getAccounts(),
                ),
            )
            is Result.Error -> result
        }
}
