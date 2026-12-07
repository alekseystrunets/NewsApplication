package com.example.newsapplication.core.error

import com.example.newsapplication.R
import com.example.newsapplication.domain.model.ThemeMode
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.io.IOException

class ErrorMessageMapperTest {

    @Nested
    inner class Mapping {
        @Test
        fun ioException_isConnectionMessage() {
            assertThat(ErrorMessageMapper.from(IOException())).isEqualTo(R.string.error_no_internet)
        }

        @Test
        fun otherThrowable_isGeneric() {
            assertThat(ErrorMessageMapper.from(IllegalStateException(SECRET)))
                .isEqualTo(R.string.error_generic)
        }
    }

    private companion object {
        const val SECRET = "secret"
    }
}

class ThemeModeTest {

    @Nested
    inner class Cycle {
        @Test
        fun advancesThroughAllModes() {
            assertThat(ThemeMode.SYSTEM.next()).isEqualTo(ThemeMode.LIGHT)
            assertThat(ThemeMode.DARK.next()).isEqualTo(ThemeMode.SYSTEM)
        }
    }
}
