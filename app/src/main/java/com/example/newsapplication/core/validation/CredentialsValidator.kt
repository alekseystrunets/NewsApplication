package com.example.newsapplication.core.validation

import androidx.annotation.StringRes
import com.example.newsapplication.R

data class FieldError(
    val field: Field, @StringRes val messageRes: Int
)

enum class Field {
    LOGIN,
    EMAIL,
    PASSWORD
}

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(
        val errors: List<FieldError>
    ) : ValidationResult {
        @StringRes
        fun messageFor(field: Field): Int? = errors.firstOrNull { it.field == field }?.messageRes
        val firstMessageRes: Int get() = errors.first().messageRes
    }
}

class CredentialsValidator {

    fun validateLoginForm(
        login: String,
        password: String,
    ): ValidationResult {
        val errors = buildList {
            addAll(loginErrors(login))
            addAll(passwordErrors(password))
        }
        return if (errors.isEmpty()) ValidationResult.Valid else ValidationResult.Invalid(errors)
    }

    fun validateRegistrationForm(
        login: String,
        email: String,
        password: String,
    ): ValidationResult {
        val errors = buildList {
            addAll(loginErrors(login))
            addAll(emailErrors(email))
            addAll(passwordErrors(password))
        }
        return if (errors.isEmpty()) ValidationResult.Valid else ValidationResult.Invalid(errors)
    }

    fun loginErrors(login: String): List<FieldError> = when {
        login.isBlank() -> listOf(FieldError(Field.LOGIN, R.string.error_empty_login))
        !LOGIN_PATTERN.matches(login) -> listOf(FieldError(Field.LOGIN, R.string.error_invalid_login))
        else -> emptyList()
    }

    fun emailErrors(email: String): List<FieldError> = when {
        email.isBlank() -> listOf(FieldError(Field.EMAIL, R.string.error_empty_email))
        !EMAIL_PATTERN.matches(email) -> listOf(FieldError(Field.EMAIL, R.string.error_invalid_email))
        else -> emptyList()
    }

    fun passwordErrors(password: String): List<FieldError> = when {
        password.isBlank() -> listOf(FieldError(Field.PASSWORD, R.string.error_empty_password))
        !PASSWORD_PATTERN.matches(password) -> listOf(FieldError(Field.PASSWORD, R.string.error_invalid_password))
        else -> emptyList()
    }

    private companion object {
        val LOGIN_PATTERN = Regex("^[a-zA-Z0-9._-]{3,20}$")
        val EMAIL_PATTERN = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        val PASSWORD_PATTERN = Regex("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=\\S+$).{8,}$")
    }
}
