package com.example.newsapplication.core.datetime

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.Locale

class ArticleDateFormatterTest {

    private val formatter = ArticleDateFormatter(Locale.US)

    @Nested
    inner class ValidDates {
        @Test
        fun formatsIsoUtc() {
            assertThat(formatter.format(ISO_UTC)).isEqualTo(DISPLAY_DATE)
        }
    }

    @Nested
    inner class InvalidDates {
        @Test
        fun emptyReturnsEmpty() {
            assertThat(formatter.format("")).isEmpty()
            assertThat(formatter.format(null)).isEmpty()
        }

        @Test
        fun unknownFormatReturnsOriginal() {
            assertThat(formatter.format(UNKNOWN)).isEqualTo(UNKNOWN)
        }
    }

    private companion object {
        const val ISO_UTC = "2024-01-15T10:00:00Z"
        const val DISPLAY_DATE = "Jan 15, 2024"
        const val UNKNOWN = "not-a-date"
    }
}
