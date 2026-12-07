package com.example.newsapplication.domain.model

data class Article(
    val id: String,
    val title: String,
    val author: String,
    val publishedAt: String,
    val displayDate: String,
    val imageUrl: String?,
    val description: String,
    val content: String,
    val source: String,
    val url: String
)
