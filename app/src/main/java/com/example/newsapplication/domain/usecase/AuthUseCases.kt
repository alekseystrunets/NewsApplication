package com.example.newsapplication.domain.usecase

import com.example.newsapplication.core.error.ErrorMessageMapper
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.core.validation.CredentialsValidator
import com.example.newsapplication.core.validation.ValidationResult
import com.example.newsapplication.domain.model.Session
import com.example.newsapplication.domain.model.User
import com.example.newsapplication.domain.repository.AuthRepository
import com.example.newsapplication.domain.repository.SessionRepository

class LoginUseCase(
    private val validator: CredentialsValidator,
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke(login: String, password: String): AppResult<User> {
        when (val validation = validator.validateLoginForm(login, password)) {
            is ValidationResult.Invalid -> return AppResult.Failure(validation.firstMessageRes)
            ValidationResult.Valid -> Unit
        }
        return when (val result = authRepository.login(login.trim(), password)) {
            is AppResult.Success -> {
                sessionRepository.save(
                    com.example.newsapplication.domain.model.Session(
                        login = result.data.login,
                        email = result.data.email
                    )
                )
                result
            }
            is AppResult.Failure -> result
        }
    }
}

class RegisterUseCase(
    private val validator: CredentialsValidator,
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke(login: String, email: String, password: String): AppResult<User> {
        when (val validation = validator.validateRegistrationForm(login, email, password)) {
            is ValidationResult.Invalid -> return AppResult.Failure(validation.firstMessageRes)
            ValidationResult.Valid -> Unit
        }
        return when (val result = authRepository.register(login.trim(), email.trim(), password)) {
            is AppResult.Success -> {
                sessionRepository.save(
                    Session(
                        login = result.data.login,
                        email = result.data.email
                    )
                )
                result
            }
            is AppResult.Failure -> result
        }
    }
}

class LogoutUseCase(
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke() {
        sessionRepository.clear()
    }
}

class ObserveSessionUseCase(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke() = sessionRepository.session
}

class RequireSessionUseCase(
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke(): AppResult<Session> {
        val session = sessionRepository.current()
        return if (session == null) {
            AppResult.Failure(ErrorMessageMapper.NOT_SIGNED_IN)
        } else {
            AppResult.Success(session)
        }
    }
}
