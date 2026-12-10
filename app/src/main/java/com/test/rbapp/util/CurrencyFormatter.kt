package com.test.rbapp.util

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object CurrencyFormatter {

    // en-IN gives the ₹ symbol; on Android it also uses Indian grouping (₹1,25,000.00).
    private val INDIA: Locale = Locale.forLanguageTag("en-IN")

    fun format(amount: BigDecimal, currencyCode: String, locale: Locale = INDIA): String {
        val formatter = NumberFormat.getCurrencyInstance(locale)
        formatter.currency = Currency.getInstance(currencyCode)
        return formatter.format(amount)
    }
}
