package com.example.newsapplication.domain.usecase

import com.example.newsapplication.R
import com.example.newsapplication.core.validation.CredentialsValidator
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.domain.model.Session
import com.example.newsapplication.domain.model.User
import com.example.newsapplication.testing.FakeAuthRepository
import com.example.newsapplication.testing.FakeSessionRepository
import com.example.newsapplication.testing.TestCredentials
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class AuthUseCasesTest {

    @Nested
    inner class Login {
        private val auth = FakeAuthRepository()
        private val session = FakeSessionRepository()
        private val useCase = LoginUseCase(CredentialsValidator(), auth, session)

        @Test
        fun success_savesSession() = runTest {
            auth.users[LOGIN] = User(1, LOGIN, EMAIL) to PASSWORD
            val result = useCase(LOGIN, PASSWORD)
            assertThat(result.isSuccess).isTrue()
            assertThat(session.current()).isEqualTo(Session(LOGIN, EMAIL))
        }

        @Test
        fun invalidInput_doesNotCallAuth() = runTest {
            val result = useCase("", PASSWORD) as AppResult.Failure
            assertThat(result.messageRes).isEqualTo(R.string.error_empty_login)
            assertThat(session.current()).isNull()
        }

        @Test
        fun invalidCredentials_doesNotSaveSession() = runTest {
            val result = useCase(LOGIN, PASSWORD) as AppResult.Failure
            assertThat(result.messageRes).isEqualTo(R.string.error_invalid_credentials)
            assertThat(session.current()).isNull()
        }
    }

    @Nested
    inner class Register {
        private val auth = FakeAuthRepository()
        private val session = FakeSessionRepository()
        private val useCase = RegisterUseCase(CredentialsValidator(), auth, session)

        @Test
        fun success_savesSession() = runTest {
            val result = useCase(LOGIN, EMAIL, PASSWORD)
            assertThat(result.isSuccess).isTrue()
            assertThat(session.current()?.login).isEqualTo(LOGIN)
        }

        @Test
        fun duplicateUsername() = runTest {
            auth.users[LOGIN] = User(1, LOGIN, EMAIL_A) to PASSWORD
            val result = useCase(LOGIN, EMAIL, PASSWORD) as AppResult.Failure
            assertThat(result.messageRes).isEqualTo(R.string.error_username_taken)
        }

        @Test
        fun invalidEmail_rejected() = runTest {
            val result = useCase(LOGIN, INVALID_EMAIL, PASSWORD) as AppResult.Failure
            assertThat(result.messageRes).isEqualTo(R.string.error_invalid_email)
        }
    }

    @Nested
    inner class Logout {
        @Test
        fun clearsSession() = runTest {
            val session = FakeSessionRepository()
            session.save(Session(LOGIN, EMAIL))
            LogoutUseCase(session)()
            assertThat(session.current()).isNull()
        }
    }

    private companion object {
        const val LOGIN = TestCredentials.LOGIN
        const val EMAIL = TestCredentials.EMAIL
        const val EMAIL_A = "a@mail.com"
        const val PASSWORD = TestCredentials.PASSWORD
        const val INVALID_EMAIL = "bad"
    }
}
