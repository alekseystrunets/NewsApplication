package com.example.newsapplication.core.security

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class Pbkdf2PasswordHasherTest {

    private val hasher = Pbkdf2PasswordHasher(iterations = 1_000)

    @Nested
    inner class Hash {
        @Test
        fun isNotPlaintext() {
            val hash = hasher.hash(PASSWORD)
            assertThat(hash).isNotEqualTo(PASSWORD)
            assertThat(hash).contains(SEPARATOR)
        }

        @Test
        fun usesUniqueSalt() {
            val first = hasher.hash(PASSWORD)
            val second = hasher.hash(PASSWORD)
            assertThat(first).isNotEqualTo(second)
        }
    }

    @Nested
    inner class Verify {
        @Test
        fun acceptsCorrectPassword() {
            val hash = hasher.hash(PASSWORD)
            assertThat(hasher.verify(PASSWORD, hash)).isTrue()
        }

        @Test
        fun rejectsWrongPassword() {
            val hash = hasher.hash(PASSWORD)
            assertThat(hasher.verify(OTHER_PASSWORD, hash)).isFalse()
        }

        @Test
        fun rejectsMalformedStoredHash() {
            assertThat(hasher.verify(PASSWORD, MALFORMED_HASH)).isFalse()
            assertThat(hasher.verify(PASSWORD, "")).isFalse()
        }
    }

    private companion object {
        const val PASSWORD = "Password1"
        const val OTHER_PASSWORD = "Password2"
        const val SEPARATOR = ":"
        const val MALFORMED_HASH = "not-a-hash"
    }
}
