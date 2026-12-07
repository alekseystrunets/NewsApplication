package com.example.newsapplication.domain.usecase

import com.example.newsapplication.core.error.ErrorMessageMapper
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.domain.model.NewsCategory
import com.example.newsapplication.domain.model.Session
import com.example.newsapplication.testing.FakeBookmarkRepository
import com.example.newsapplication.testing.FakeNewsRepository
import com.example.newsapplication.testing.FakeSessionRepository
import com.example.newsapplication.testing.TestCredentials
import com.example.newsapplication.testing.sampleArticle
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class NewsUseCasesTest {

    @Nested
    inner class GetNews {
        @Test
        fun forwardsRepositoryResult() = runTest {
            val repo = FakeNewsRepository()
            val article = sampleArticle()
            repo.result = AppResult.Success(listOf(article))
            val result = GetNewsUseCase(repo)(NewsCategory.TESLA) as AppResult.Success
            assertThat(result.data).containsExactly(article)
            assertThat(repo.loadedCategories).containsExactly(NewsCategory.TESLA)
        }
    }

    @Nested
    inner class GetArticle {
        @Test
        fun prefersMemoryCache() = runTest {
            val news = FakeNewsRepository()
            val bookmarks = FakeBookmarkRepository()
            val article = sampleArticle()
            news.cacheArticle(article)
            val result = GetArticleUseCase(news, bookmarks)(article.id) as AppResult.Success
            assertThat(result.data).isEqualTo(article)
        }

        @Test
        fun fallsBackToBookmarksAndCaches() = runTest {
            val news = FakeNewsRepository()
            val bookmarks = FakeBookmarkRepository()
            val article = sampleArticle()
            bookmarks.setBookmarks(listOf(article))
            val result = GetArticleUseCase(news, bookmarks)(article.id) as AppResult.Success
            assertThat(result.data).isEqualTo(article)
            assertThat(news.cachedArticle(article.id)).isEqualTo(article)
        }

        @Test
        fun missingArticle() = runTest {
            val result = GetArticleUseCase(FakeNewsRepository(), FakeBookmarkRepository())(MISSING_ID)
            assertThat((result as AppResult.Failure).messageRes).isEqualTo(ErrorMessageMapper.ARTICLE_NOT_FOUND)
        }
    }

    @Nested
    inner class ToggleBookmark {
        @Test
        fun requiresSession() = runTest {
            val result = ToggleBookmarkUseCase(FakeSessionRepository(), FakeBookmarkRepository())(sampleArticle())
            assertThat((result as AppResult.Failure).messageRes).isEqualTo(ErrorMessageMapper.NOT_SIGNED_IN)
        }

        @Test
        fun togglesForCurrentUser() = runTest {
            val session = FakeSessionRepository().apply { save(Session(LOGIN, EMAIL_SHORT)) }
            val bookmarks = FakeBookmarkRepository()
            val article = sampleArticle()
            val added = ToggleBookmarkUseCase(session, bookmarks)(article) as AppResult.Success
            assertThat(added.data).isTrue()
            val removed = ToggleBookmarkUseCase(session, bookmarks)(article) as AppResult.Success
            assertThat(removed.data).isFalse()
        }
    }

    @Nested
    inner class ObserveBookmarks {
        @Test
        fun emptyWhenLoggedOut() = runTest {
            val session = FakeSessionRepository()
            val bookmarks = FakeBookmarkRepository().apply { setBookmarks(listOf(sampleArticle())) }
            val items = ObserveBookmarksUseCase(session, bookmarks)().first()
            assertThat(items).isEmpty()
        }

        @Test
        fun emitsUserBookmarksWhenLoggedIn() = runTest {
            val session = FakeSessionRepository().apply { save(Session(LOGIN, EMAIL_SHORT)) }
            val article = sampleArticle()
            val bookmarks = FakeBookmarkRepository().apply { setBookmarks(listOf(article)) }
            val items = ObserveBookmarksUseCase(session, bookmarks)().first()
            assertThat(items).containsExactly(article)
        }
    }

    private companion object {
        const val LOGIN = TestCredentials.LOGIN
        const val EMAIL_SHORT = "j@mail.com"
        const val MISSING_ID = "missing"
    }
}
