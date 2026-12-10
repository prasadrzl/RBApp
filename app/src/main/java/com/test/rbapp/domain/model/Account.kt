package com.test.rbapp.domain.model

import java.math.BigDecimal

data class Account(
    val id: String,
    val type: AccountType,
    val lastFourDigits: String,
    val balance: BigDecimal,
    val currencyCode: String = "INR",
)
