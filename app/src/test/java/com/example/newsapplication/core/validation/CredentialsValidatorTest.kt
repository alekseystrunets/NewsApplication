package com.example.newsapplication.core.validation

import com.example.newsapplication.R
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class CredentialsValidatorTest {

    private val validator = CredentialsValidator()

    @Nested
    inner class LoginForm {
        @Test
        fun valid() {
            val result = validator.validateLoginForm(LOGIN, PASSWORD)
            assertThat(result).isEqualTo(ValidationResult.Valid)
        }

        @Test
        fun emptyLogin() {
            val result = validator.validateLoginForm("", PASSWORD) as ValidationResult.Invalid
            assertThat(result.messageFor(Field.LOGIN)).isEqualTo(R.string.error_empty_login)
        }

        @Test
        fun invalidLoginPattern() {
            val result = validator.validateLoginForm(SHORT_LOGIN, PASSWORD) as ValidationResult.Invalid
            assertThat(result.messageFor(Field.LOGIN)).isEqualTo(R.string.error_invalid_login)
        }

        @Test
        fun weakPassword() {
            val result = validator.validateLoginForm(LOGIN, WEAK_PASSWORD) as ValidationResult.Invalid
            assertThat(result.messageFor(Field.PASSWORD)).isEqualTo(R.string.error_invalid_password)
        }

        @Test
        fun passwordWithSpaces() {
            val result = validator.validateLoginForm(LOGIN, PASSWORD_WITH_SPACE) as ValidationResult.Invalid
            assertThat(result.messageFor(Field.PASSWORD)).isEqualTo(R.string.error_invalid_password)
        }

        @Test
        fun allowsDotDashUnderscore() {
            assertThat(validator.validateLoginForm(LOGIN_WITH_SEPARATORS, PASSWORD))
                .isEqualTo(ValidationResult.Valid)
        }
    }

    @Nested
    inner class RegistrationForm {
        @Test
        fun valid() {
            val result = validator.validateRegistrationForm(SHORT_VALID_LOGIN, EMAIL, PASSWORD)
            assertThat(result).isEqualTo(ValidationResult.Valid)
        }

        @Test
        fun invalidEmail() {
            val result = validator.validateRegistrationForm(SHORT_VALID_LOGIN, INVALID_EMAIL, PASSWORD)
                as ValidationResult.Invalid
            assertThat(result.messageFor(Field.EMAIL)).isEqualTo(R.string.error_invalid_email)
        }
    }

    private companion object {
        const val LOGIN = "john_doe"
        const val SHORT_VALID_LOGIN = "john"
        const val SHORT_LOGIN = "ab"
        const val LOGIN_WITH_SEPARATORS = "user.name-1"
        const val EMAIL = "john@mail.com"
        const val INVALID_EMAIL = "not-an-email"
        const val PASSWORD = "Password1"
        const val WEAK_PASSWORD = "short"
        const val PASSWORD_WITH_SPACE = "Pass word1"
    }
}
