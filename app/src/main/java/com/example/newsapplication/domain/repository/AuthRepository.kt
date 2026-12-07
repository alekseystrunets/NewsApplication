package com.example.newsapplication.domain.repository

import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.domain.model.User

interface AuthRepository {
    suspend fun login(login: String, password: String): AppResult<User>
    suspend fun register(login: String, email: String, password: String): AppResult<User>
}
