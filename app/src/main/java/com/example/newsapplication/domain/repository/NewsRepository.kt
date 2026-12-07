package com.example.newsapplication.domain.repository

import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.domain.model.Article
import com.example.newsapplication.domain.model.NewsCategory

interface NewsRepository {
    suspend fun load(category: NewsCategory): AppResult<List<Article>>
    fun cachedArticle(articleId: String): Article?
    fun cacheArticle(article: Article)
}
