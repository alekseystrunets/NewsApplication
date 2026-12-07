package com.example.newsapplication.data.repository

import com.example.newsapplication.core.coroutines.AppDispatchers
import com.example.newsapplication.core.error.ErrorMessageMapper
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.core.security.PasswordHasher
import com.example.newsapplication.data.local.db.dao.UserDao
import com.example.newsapplication.data.local.db.entity.UserEntity
import com.example.newsapplication.data.mapper.toDomain
import com.example.newsapplication.domain.model.User
import com.example.newsapplication.domain.repository.AuthRepository
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(
    private val userDao: UserDao,
    private val passwordHasher: PasswordHasher,
    private val dispatchers: AppDispatchers
) : AuthRepository {

    override suspend fun login(login: String, password: String): AppResult<User> {
        return withContext(dispatchers.io) {
            val user = userDao.getByLogin(login)
                ?: return@withContext AppResult.Failure(ErrorMessageMapper.INVALID_CREDENTIALS)
            val matches = withContext(dispatchers.default) {
                passwordHasher.verify(password, user.passwordHash)
            }
            if (!matches) {
                AppResult.Failure(ErrorMessageMapper.INVALID_CREDENTIALS)
            } else {
                AppResult.Success(user.toDomain())
            }
        }
    }

    override suspend fun register(login: String, email: String, password: String): AppResult<User> {
        return withContext(dispatchers.io) {
            if (userDao.getByLogin(login) != null) {
                return@withContext AppResult.Failure(ErrorMessageMapper.USERNAME_TAKEN)
            }
            if (userDao.getByEmail(email) != null) {
                return@withContext AppResult.Failure(ErrorMessageMapper.EMAIL_TAKEN)
            }
            runCatching {
                val passwordHash = withContext(dispatchers.default) {
                    passwordHasher.hash(password)
                }
                val id = userDao.insert(
                    UserEntity(
                        login = login,
                        email = email,
                        passwordHash = passwordHash
                    )
                )
                User(id = id, login = login, email = email)
            }.fold(
                onSuccess = { AppResult.Success(it) },
                onFailure = { AppResult.Failure(ErrorMessageMapper.from(it), it) }
            )
        }
    }
}
