package com.test.rbapp.domain

import com.test.rbapp.domain.model.AccountSummary
import com.test.rbapp.domain.repository.AccountsRepository
import com.test.rbapp.domain.repository.CustomerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Combines the cached customer with their accounts. Emits again whenever the
 * customer changes (load, refresh, logout); null means nothing is loaded yet.
 * Loading itself is triggered through [CustomerRepository.getCustomer].
 */
class GetAccountSummaryUseCase @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val accountsRepository: AccountsRepository,
) {
    operator fun invoke(): Flow<AccountSummary?> =
        customerRepository.customer.map { customer ->
            customer?.let { AccountSummary(customer = it, accounts = accountsRepository.getAccounts()) }
        }
}
