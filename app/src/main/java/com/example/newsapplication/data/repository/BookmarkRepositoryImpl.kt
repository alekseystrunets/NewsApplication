package com.example.newsapplication.data.repository

import com.example.newsapplication.core.coroutines.AppDispatchers
import com.example.newsapplication.core.error.ErrorMessageMapper
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.data.local.db.dao.BookmarkDao
import com.example.newsapplication.data.mapper.ArticleMapper
import com.example.newsapplication.domain.model.Article
import com.example.newsapplication.domain.repository.BookmarkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class BookmarkRepositoryImpl(
    private val bookmarkDao: BookmarkDao,
    private val articleMapper: ArticleMapper,
    private val dispatchers: AppDispatchers
) : BookmarkRepository {

    override fun observeBookmarks(userLogin: String): Flow<List<Article>> {
        return bookmarkDao.observeUserBookmarks(userLogin)
            .map { entities -> entities.map(articleMapper::entityToDomain) }
            .flowOn(dispatchers.io)
    }

    override fun observeIsBookmarked(userLogin: String, articleId: String): Flow<Boolean> {
        return bookmarkDao.observeIsBookmarked(userLogin, articleId)
            .map { it > 0 }
            .flowOn(dispatchers.io)
    }

    override suspend fun toggle(userLogin: String, article: Article): AppResult<Boolean> {
        return withContext(dispatchers.io) {
            runCatching {
                bookmarkDao.toggleBookmark(userLogin, articleMapper.domainToEntity(article))
            }.fold(
                onSuccess = { AppResult.Success(it) },
                onFailure = { AppResult.Failure(ErrorMessageMapper.from(it), it) }
            )
        }
    }

    override suspend fun find(articleId: String): Article? {
        return withContext(dispatchers.io) {
            bookmarkDao.getArticle(articleId)?.let(articleMapper::entityToDomain)
        }
    }
}
