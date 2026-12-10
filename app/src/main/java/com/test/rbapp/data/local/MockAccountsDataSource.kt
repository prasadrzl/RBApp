package com.test.rbapp.data.local

import com.test.rbapp.domain.model.Account
import com.test.rbapp.domain.model.AccountType
import java.math.BigDecimal
import javax.inject.Inject

/** JSONPlaceholder has no banking data, so accounts are mocked locally. */
class MockAccountsDataSource @Inject constructor() {

    fun getAccounts(): List<Account> = listOf(
        Account(
            id = "current-1234",
            type = AccountType.CURRENT,
            lastFourDigits = "1234",
            balance = BigDecimal("5250.00"),
        ),
        Account(
            id = "savings-5678",
            type = AccountType.SAVINGS,
            lastFourDigits = "5678",
            balance = BigDecimal("12750.00"),
        ),
        Account(
            id = "credit-9012",
            type = AccountType.CREDIT_CARD,
            lastFourDigits = "9012",
            balance = BigDecimal("1200.00"),
        ),
    )
}
