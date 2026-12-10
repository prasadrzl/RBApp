package com.test.rbapp.domain.model

data class AccountSummary(
    val customer: Customer,
    val accounts: List<Account>,
)
