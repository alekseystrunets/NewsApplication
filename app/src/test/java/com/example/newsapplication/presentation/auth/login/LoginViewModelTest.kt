package com.example.newsapplication.presentation.auth.login

import app.cash.turbine.test
import com.example.newsapplication.R
import com.example.newsapplication.core.validation.CredentialsValidator
import com.example.newsapplication.domain.model.User
import com.example.newsapplication.domain.usecase.LoginUseCase
import com.example.newsapplication.testing.FakeAuthRepository
import com.example.newsapplication.testing.FakeSessionRepository
import com.example.newsapplication.testing.MainDispatcherTest
import com.example.newsapplication.testing.TestCredentials
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@MainDispatcherTest
class LoginViewModelTest {

    private val auth = FakeAuthRepository()
    private val session = FakeSessionRepository()
    private val viewModel = LoginViewModel(
        CredentialsValidator(),
        LoginUseCase(CredentialsValidator(), auth, session)
    )

    @Nested
    inner class Validation {
        @Test
        fun submit_withInvalidFields_setsFieldErrors() = runTest {
            viewModel.onIntent(LoginIntent.Submit)
            val state = viewModel.state.value
            assertThat(state.loginError).isNotNull()
            assertThat(state.passwordError).isNotNull()
            assertThat(state.isLoading).isFalse()
        }
    }

    @Nested
    inner class Submit {
        @Test
        fun success_emitsNavigation() = runTest {
            auth.users[LOGIN] = User(1, LOGIN, EMAIL) to PASSWORD
            viewModel.effects.test {
                viewModel.onIntent(LoginIntent.LoginChanged(LOGIN))
                viewModel.onIntent(LoginIntent.PasswordChanged(PASSWORD))
                viewModel.onIntent(LoginIntent.Submit)
                assertThat(awaitItem()).isEqualTo(LoginEffect.NavigateToNews)
            }
            assertThat(viewModel.state.value.isLoading).isFalse()
            assertThat(viewModel.state.value.formError).isNull()
        }

        @Test
        fun invalidCredentials_setsFormErrorWithoutEnumeration() = runTest {
            viewModel.onIntent(LoginIntent.LoginChanged(LOGIN))
            viewModel.onIntent(LoginIntent.PasswordChanged(PASSWORD))
            viewModel.onIntent(LoginIntent.Submit)
            assertThat(viewModel.state.value.formError).isEqualTo(R.string.error_invalid_credentials)
        }
    }

    @Nested
    inner class Navigation {
        @Test
        fun openRegister_emitsEffect() = runTest {
            viewModel.effects.test {
                viewModel.onIntent(LoginIntent.OpenRegister)
                assertThat(awaitItem()).isEqualTo(LoginEffect.NavigateToRegister)
            }
        }
    }

    private companion object {
        const val LOGIN = TestCredentials.LOGIN
        const val EMAIL = TestCredentials.EMAIL
        const val PASSWORD = TestCredentials.PASSWORD
    }
}
