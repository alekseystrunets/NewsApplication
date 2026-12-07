package com.example.newsapplication.core.datetime

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class ArticleDateFormatter(
    private val locale: Locale = Locale.US
) {
    private val inputFormats = INPUT_PATTERNS.map { pattern ->
        SimpleDateFormat(pattern, Locale.US).apply {
            timeZone = TimeZone.getTimeZone(
                UTC
            )
        }
    }

    private val outputFormat = SimpleDateFormat(OUTPUT_PATTERN, locale)

    fun format(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return ""
        for (format in inputFormats) {
            try {
                val date = format.parse(isoDate) ?: continue
                return outputFormat.format(date)
            } catch (_: ParseException) {
                continue
            }
        }
        return isoDate
    }

    private companion object {
        const val UTC = "UTC"
        const val OUTPUT_PATTERN = "MMM d, yyyy"
        val INPUT_PATTERNS = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssX",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSX"
        )
    }
}
