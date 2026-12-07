package com.example.newsapplication.domain.model

data class User(
    val id: Long,
    val login: String,
    val email: String
)

data class Session(
    val login: String,
    val email: String
)

