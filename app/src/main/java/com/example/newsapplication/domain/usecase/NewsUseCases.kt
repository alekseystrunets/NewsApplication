package com.example.newsapplication.domain.usecase

import com.example.newsapplication.core.error.ErrorMessageMapper
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.domain.model.Article
import com.example.newsapplication.domain.model.NewsCategory
import com.example.newsapplication.domain.repository.BookmarkRepository
import com.example.newsapplication.domain.repository.NewsRepository
import com.example.newsapplication.domain.repository.SessionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class GetNewsUseCase(
    private val newsRepository: NewsRepository
) {
    suspend operator fun invoke(category: NewsCategory): AppResult<List<Article>> {
        return newsRepository.load(category)
    }
}

class GetArticleUseCase(
    private val newsRepository: NewsRepository,
    private val bookmarkRepository: BookmarkRepository
) {
    suspend operator fun invoke(articleId: String): AppResult<Article> {
        val cached = newsRepository.cachedArticle(articleId)
        if (cached != null) return AppResult.Success(cached)
        val bookmarked = bookmarkRepository.find(articleId)
        return if (bookmarked != null) {
            newsRepository.cacheArticle(bookmarked)
            AppResult.Success(bookmarked)
        } else {
            AppResult.Failure(ErrorMessageMapper.ARTICLE_NOT_FOUND)
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveBookmarksUseCase(
    private val sessionRepository: SessionRepository,
    private val bookmarkRepository: BookmarkRepository
) {
    operator fun invoke(): Flow<List<Article>> {
        return sessionRepository.session.flatMapLatest { session ->
            if (session == null) flowOf(emptyList())
            else bookmarkRepository.observeBookmarks(session.login)
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveIsBookmarkedUseCase(
    private val sessionRepository: SessionRepository,
    private val bookmarkRepository: BookmarkRepository
) {
    operator fun invoke(articleId: String): Flow<Boolean> {
        return sessionRepository.session.flatMapLatest { session ->
            if (session == null) flowOf(false)
            else bookmarkRepository.observeIsBookmarked(session.login, articleId)
        }
    }
}

class ToggleBookmarkUseCase(
    private val sessionRepository: SessionRepository,
    private val bookmarkRepository: BookmarkRepository
) {
    suspend operator fun invoke(article: Article): AppResult<Boolean> {
        val session = sessionRepository.current()
            ?: return AppResult.Failure(ErrorMessageMapper.NOT_SIGNED_IN)
        return bookmarkRepository.toggle(session.login, article)
    }
}
