package com.example.newsapplication.domain.repository

import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.domain.model.Article
import kotlinx.coroutines.flow.Flow

interface BookmarkRepository {
    fun observeBookmarks(userLogin: String): Flow<List<Article>>
    fun observeIsBookmarked(userLogin: String, articleId: String): Flow<Boolean>
    suspend fun toggle(userLogin: String, article: Article): AppResult<Boolean>
    suspend fun find(articleId: String): Article?
}
