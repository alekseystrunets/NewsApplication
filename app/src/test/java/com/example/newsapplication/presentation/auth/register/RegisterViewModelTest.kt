package com.example.newsapplication.presentation.auth.register

import app.cash.turbine.test
import com.example.newsapplication.R
import com.example.newsapplication.core.validation.CredentialsValidator
import com.example.newsapplication.domain.usecase.RegisterUseCase
import com.example.newsapplication.testing.FakeAuthRepository
import com.example.newsapplication.testing.FakeSessionRepository
import com.example.newsapplication.testing.MainDispatcherTest
import com.example.newsapplication.testing.TestCredentials
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@MainDispatcherTest
class RegisterViewModelTest {

    private val auth = FakeAuthRepository()
    private val session = FakeSessionRepository()
    private val viewModel = RegisterViewModel(
        CredentialsValidator(),
        RegisterUseCase(CredentialsValidator(), auth, session)
    )

    @Nested
    inner class Submit {
        @Test
        fun success_navigates() = runTest {
            viewModel.effects.test {
                viewModel.onIntent(RegisterIntent.LoginChanged(LOGIN))
                viewModel.onIntent(RegisterIntent.EmailChanged(EMAIL))
                viewModel.onIntent(RegisterIntent.PasswordChanged(PASSWORD))
                viewModel.onIntent(RegisterIntent.Submit)
                assertThat(awaitItem()).isEqualTo(RegisterEffect.NavigateToNews)
            }
            assertThat(session.current()?.login).isEqualTo(LOGIN)
        }

        @Test
        fun invalidEmail_setsFieldError() = runTest {
            viewModel.onIntent(RegisterIntent.LoginChanged(LOGIN))
            viewModel.onIntent(RegisterIntent.EmailChanged(INVALID_EMAIL))
            viewModel.onIntent(RegisterIntent.PasswordChanged(PASSWORD))
            viewModel.onIntent(RegisterIntent.Submit)
            assertThat(viewModel.state.value.emailError).isEqualTo(R.string.error_invalid_email)
        }
    }

    private companion object {
        const val LOGIN = TestCredentials.LOGIN
        const val EMAIL = TestCredentials.EMAIL
        const val PASSWORD = TestCredentials.PASSWORD
        const val INVALID_EMAIL = "bad"
    }
}
