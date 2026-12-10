package com.test.rbapp.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DateFormatterTest {

    @Test
    fun `formats an ISO date for display`() {
        assertEquals("8 Dec 2026", DateFormatter.formatIsoDate("2026-12-08"))
    }

    @Test
    fun `returns invalid input unchanged`() {
        assertEquals("not-a-date", DateFormatter.formatIsoDate("not-a-date"))
    }
}
