package com.test.rbapp.domain.model

import java.math.BigDecimal
data class Transaction(
    val id: String,
    val description: String,
    val date: String,
    val amount: BigDecimal,
    val currencyCode: String = "INR",
)
