package com.example.newsapplication.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: String,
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
