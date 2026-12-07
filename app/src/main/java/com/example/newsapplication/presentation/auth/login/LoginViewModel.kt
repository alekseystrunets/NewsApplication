package com.example.newsapplication.presentation.auth.login

import com.example.newsapplication.core.mvi.MviViewModel
import com.example.newsapplication.core.mvi.UiEffect
import com.example.newsapplication.core.mvi.UiIntent
import com.example.newsapplication.core.mvi.UiState
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.core.validation.CredentialsValidator
import com.example.newsapplication.core.validation.Field
import com.example.newsapplication.core.validation.ValidationResult
import com.example.newsapplication.domain.usecase.LoginUseCase

data class LoginState(
    val login: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val loginError: Int? = null,
    val passwordError: Int? = null,
    val formError: Int? = null,
    val isLoading: Boolean = false
) : UiState

sealed interface LoginIntent : UiIntent {
    data class LoginChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object TogglePasswordVisibility : LoginIntent
    data object Submit : LoginIntent
    data object OpenRegister : LoginIntent
}

sealed interface LoginEffect : UiEffect {
    data object NavigateToNews : LoginEffect
    data object NavigateToRegister : LoginEffect
}

class LoginViewModel(
    private val validator: CredentialsValidator,
    private val loginUseCase: LoginUseCase
) : MviViewModel<LoginIntent, LoginState, LoginEffect>(LoginState()) {

    override suspend fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.LoginChanged -> setState {
                copy(login = intent.value, loginError = null, formError = null)
            }
            is LoginIntent.PasswordChanged -> setState {
                copy(password = intent.value, passwordError = null, formError = null)
            }
            LoginIntent.TogglePasswordVisibility -> setState {
                copy(passwordVisible = !passwordVisible)
            }
            LoginIntent.OpenRegister -> sendEffect(LoginEffect.NavigateToRegister)
            LoginIntent.Submit -> submit()
        }
    }

    private suspend fun submit() {
        val snapshot = currentState
        when (val validation = validator.validateLoginForm(snapshot.login, snapshot.password)) {
            is ValidationResult.Invalid -> {
                setState {
                    copy(
                        loginError = validation.messageFor(Field.LOGIN),
                        passwordError = validation.messageFor(Field.PASSWORD),
                        isLoading = false
                    )
                }
                return
            }
            ValidationResult.Valid -> Unit
        }
        setState { copy(isLoading = true, formError = null) }
        when (val result = loginUseCase(snapshot.login, snapshot.password)) {
            is AppResult.Success -> {
                setState { copy(isLoading = false) }
                sendEffect(LoginEffect.NavigateToNews)
            }
            is AppResult.Failure -> setState {
                copy(isLoading = false, formError = result.messageRes)
            }
        }
    }
}
