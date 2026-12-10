package com.test.rbapp.data.local

import com.test.rbapp.domain.model.Account
import com.test.rbapp.domain.model.AccountType
import com.test.rbapp.domain.model.Transaction
import java.math.BigDecimal
import javax.inject.Inject

/** JSONPlaceholder has no banking data, so accounts and transactions are mocked locally. */
class MockAccountsDataSource @Inject constructor() {

    fun getAccounts(): List<Account> = listOf(
        Account(
            id = CURRENT_ID,
            type = AccountType.CURRENT,
            lastFourDigits = "1234",
            balance = BigDecimal("5250.00"),
        ),
        Account(
            id = SAVINGS_ID,
            type = AccountType.SAVINGS,
            lastFourDigits = "5678",
            balance = BigDecimal("12750.00"),
        ),
        Account(
            id = CREDIT_ID,
            type = AccountType.CREDIT_CARD,
            lastFourDigits = "9012",
            balance = BigDecimal("1200.00"),
        ),
    )

    fun getTransactions(accountId: String): List<Transaction> = when (accountId) {
        CURRENT_ID -> listOf(
            Transaction("t1", "Salary credit", "2026-12-01", BigDecimal("45000.00")),
            Transaction("t2", "Rent transfer", "2026-12-02", BigDecimal("-30000.00")),
            Transaction("t3", "Electricity bill", "2026-12-05", BigDecimal("-1850.00")),
            Transaction("t4", "Grocery store", "2026-12-07", BigDecimal("-2340.50")),
        )
        SAVINGS_ID -> listOf(
            Transaction("t5", "Transfer", "2026-11-28", BigDecimal("5000.00")),
            Transaction("t6", "Interest credit", "2026-11-30", BigDecimal("312.50")),
        )
        CREDIT_ID -> listOf(
            Transaction("t7", "Card payment received", "2026-11-25", BigDecimal("5000.00")),
            Transaction("t8", "Online shopping", "2026-12-03", BigDecimal("-2499.00")),
            Transaction("t9", "Fuel station", "2026-12-06", BigDecimal("-1200.00")),
        )
        else -> emptyList()
    }

    private companion object {
        const val CURRENT_ID = "current-1234"
        const val SAVINGS_ID = "savings-5678"
        const val CREDIT_ID = "credit-9012"
    }
}
