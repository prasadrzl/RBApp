package com.test.rbapp.util

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
object DateFormatter {

    private val INDIA: Locale = Locale.forLanguageTag("en-IN")

    /** "2026-12-08" → "8 Dec 2026". Returns the input unchanged if it can't be parsed. */
    fun formatIsoDate(isoDate: String, locale: Locale = INDIA): String {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
        val output = SimpleDateFormat("d MMM yyyy", locale)
        return try {
            parser.parse(isoDate)?.let(output::format) ?: isoDate
        } catch (e: ParseException) {
            isoDate
        }
    }
}
