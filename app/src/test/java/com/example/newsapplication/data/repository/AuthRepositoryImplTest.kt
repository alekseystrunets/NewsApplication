package com.example.newsapplication.data.repository

import com.example.newsapplication.core.error.ErrorMessageMapper
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.core.security.Pbkdf2PasswordHasher
import com.example.newsapplication.data.local.db.dao.UserDao
import com.example.newsapplication.data.local.db.entity.UserEntity
import com.example.newsapplication.testing.TestCredentials
import com.example.newsapplication.testing.testDispatchers
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryImplTest {

    private val dao = InMemoryUserDao()
    private val hasher = Pbkdf2PasswordHasher(iterations = 1_000)
    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = AuthRepositoryImpl(dao, hasher, testDispatchers(dispatcher))

    @Nested
    inner class Register {
        @Test
        fun hashesPassword() = runTest {
            val result = repository.register(LOGIN, EMAIL, PASSWORD) as AppResult.Success
            assertThat(result.data.login).isEqualTo(LOGIN)
            val stored = dao.getByLogin(LOGIN)!!
            assertThat(stored.passwordHash).isNotEqualTo(PASSWORD)
            assertThat(hasher.verify(PASSWORD, stored.passwordHash)).isTrue()
        }

        @Test
        fun rejectsDuplicateLogin() = runTest {
            repository.register(LOGIN, EMAIL_A, PASSWORD)
            val result = repository.register(LOGIN, EMAIL_B, PASSWORD) as AppResult.Failure
            assertThat(result.messageRes).isEqualTo(ErrorMessageMapper.USERNAME_TAKEN)
        }

        @Test
        fun rejectsDuplicateEmail() = runTest {
            repository.register(LOGIN, EMAIL_A, PASSWORD)
            val result = repository.register(OTHER_LOGIN, EMAIL_A, PASSWORD) as AppResult.Failure
            assertThat(result.messageRes).isEqualTo(ErrorMessageMapper.EMAIL_TAKEN)
        }
    }

    @Nested
    inner class Login {
        @Test
        fun success() = runTest {
            repository.register(LOGIN, EMAIL, PASSWORD)
            val result = repository.login(LOGIN, PASSWORD) as AppResult.Success
            assertThat(result.data.email).isEqualTo(EMAIL)
        }

        @Test
        fun sameMessageForUnknownUserAndWrongPassword() = runTest {
            repository.register(LOGIN, EMAIL, PASSWORD)
            val unknown = repository.login(UNKNOWN_LOGIN, PASSWORD) as AppResult.Failure
            val wrong = repository.login(LOGIN, WRONG_PASSWORD) as AppResult.Failure
            assertThat(unknown.messageRes).isEqualTo(ErrorMessageMapper.INVALID_CREDENTIALS)
            assertThat(wrong.messageRes).isEqualTo(ErrorMessageMapper.INVALID_CREDENTIALS)
        }
    }

    private inner class InMemoryUserDao : UserDao {
        private val users = mutableListOf<UserEntity>()
        private var nextId = 1L

        override suspend fun insert(user: UserEntity): Long {
            if (users.any { it.login == user.login || it.email == user.email }) {
                error(UNIQUE_CONSTRAINT)
            }
            val stored = user.copy(id = nextId++)
            users += stored
            return stored.id
        }

        override suspend fun getByLogin(login: String): UserEntity? = users.firstOrNull { it.login == login }
        override suspend fun getByEmail(email: String): UserEntity? = users.firstOrNull { it.email == email }
    }

    private companion object {
        const val LOGIN = TestCredentials.LOGIN
        const val OTHER_LOGIN = "jane"
        const val UNKNOWN_LOGIN = "ghost"
        const val EMAIL = TestCredentials.EMAIL
        const val EMAIL_A = "a@mail.com"
        const val EMAIL_B = "b@mail.com"
        const val PASSWORD = TestCredentials.PASSWORD
        const val WRONG_PASSWORD = TestCredentials.WRONG_PASSWORD
        const val UNIQUE_CONSTRAINT = "unique constraint"
    }
}
