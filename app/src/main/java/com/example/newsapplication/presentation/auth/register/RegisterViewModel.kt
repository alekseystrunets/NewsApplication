package com.example.newsapplication.presentation.auth.register

import com.example.newsapplication.core.mvi.MviViewModel
import com.example.newsapplication.core.mvi.UiEffect
import com.example.newsapplication.core.mvi.UiIntent
import com.example.newsapplication.core.mvi.UiState
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.core.validation.CredentialsValidator
import com.example.newsapplication.core.validation.Field
import com.example.newsapplication.core.validation.ValidationResult
import com.example.newsapplication.domain.usecase.RegisterUseCase

data class RegisterState(
    val login: String = "",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val loginError: Int? = null,
    val emailError: Int? = null,
    val passwordError: Int? = null,
    val formError: Int? = null,
    val isLoading: Boolean = false
) : UiState

sealed interface RegisterIntent : UiIntent {
    data class LoginChanged(val value: String) : RegisterIntent
    data class EmailChanged(val value: String) : RegisterIntent
    data class PasswordChanged(val value: String) : RegisterIntent
    data object TogglePasswordVisibility : RegisterIntent
    data object Submit : RegisterIntent
    data object BackToLogin : RegisterIntent
}

sealed interface RegisterEffect : UiEffect {
    data object NavigateToNews : RegisterEffect
    data object NavigateBack : RegisterEffect
}

class RegisterViewModel(
    private val validator: CredentialsValidator,
    private val registerUseCase: RegisterUseCase
) : MviViewModel<RegisterIntent, RegisterState, RegisterEffect>(RegisterState()) {

    override suspend fun handleIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.LoginChanged -> setState {
                copy(login = intent.value, loginError = null, formError = null)
            }
            is RegisterIntent.EmailChanged -> setState {
                copy(email = intent.value, emailError = null, formError = null)
            }
            is RegisterIntent.PasswordChanged -> setState {
                copy(password = intent.value, passwordError = null, formError = null)
            }
            RegisterIntent.TogglePasswordVisibility -> setState {
                copy(passwordVisible = !passwordVisible)
            }
            RegisterIntent.BackToLogin -> sendEffect(RegisterEffect.NavigateBack)
            RegisterIntent.Submit -> submit()
        }
    }

    private suspend fun submit() {
        val snapshot = currentState
        when (val validation = validator.validateRegistrationForm(snapshot.login, snapshot.email, snapshot.password)) {
            is ValidationResult.Invalid -> {
                setState {
                    copy(
                        loginError = validation.messageFor(Field.LOGIN),
                        emailError = validation.messageFor(Field.EMAIL),
                        passwordError = validation.messageFor(Field.PASSWORD),
                        isLoading = false
                    )
                }
                return
            }
            ValidationResult.Valid -> Unit
        }
        setState { copy(isLoading = true, formError = null) }
        when (val result = registerUseCase(snapshot.login, snapshot.email, snapshot.password)) {
            is AppResult.Success -> {
                setState { copy(isLoading = false) }
                sendEffect(RegisterEffect.NavigateToNews)
            }
            is AppResult.Failure -> setState {
                copy(isLoading = false, formError = result.messageRes)
            }
        }
    }
}
