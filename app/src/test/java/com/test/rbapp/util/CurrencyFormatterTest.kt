package com.test.rbapp.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class CurrencyFormatterTest {

    @Test
    fun `formats rupees with symbol and two decimals`() {
        assertEquals("₹5,250.00", CurrencyFormatter.format(BigDecimal("5250"), "INR"))
    }
}
