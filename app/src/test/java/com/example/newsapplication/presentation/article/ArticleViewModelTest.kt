package com.example.newsapplication.presentation.article

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.newsapplication.R
import com.example.newsapplication.domain.model.Session
import com.example.newsapplication.domain.usecase.GetArticleUseCase
import com.example.newsapplication.domain.usecase.ObserveIsBookmarkedUseCase
import com.example.newsapplication.domain.usecase.ToggleBookmarkUseCase
import com.example.newsapplication.presentation.navigation.Routes
import com.example.newsapplication.testing.FakeBookmarkRepository
import com.example.newsapplication.testing.FakeNewsRepository
import com.example.newsapplication.testing.FakeSessionRepository
import com.example.newsapplication.testing.MainDispatcherTest
import com.example.newsapplication.testing.TestCredentials
import com.example.newsapplication.testing.sampleArticle
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@MainDispatcherTest
class ArticleViewModelTest {

    private val article = sampleArticle()
    private val news = FakeNewsRepository().apply { cacheArticle(article) }
    private val bookmarks = FakeBookmarkRepository()
    private val session = FakeSessionRepository().apply {
        emit(Session(LOGIN, EMAIL_SHORT))
    }

    private fun createViewModel(articleId: String = article.id): ArticleViewModel {
        return ArticleViewModel(
            SavedStateHandle(mapOf(Routes.ARTICLE_ID to articleId)),
            GetArticleUseCase(news, bookmarks),
            ObserveIsBookmarkedUseCase(session, bookmarks),
            ToggleBookmarkUseCase(session, bookmarks)
        )
    }

    @Nested
    inner class Loading {
        @Test
        fun loadsArticleFromCache() {
            val viewModel = createViewModel()
            assertThat(viewModel.state.value.article).isEqualTo(article)
            assertThat(viewModel.state.value.isLoading).isFalse()
        }

        @Test
        fun missingArticle_setsError() {
            val viewModel = ArticleViewModel(
                SavedStateHandle(mapOf(Routes.ARTICLE_ID to MISSING_ID)),
                GetArticleUseCase(FakeNewsRepository(), FakeBookmarkRepository()),
                ObserveIsBookmarkedUseCase(session, bookmarks),
                ToggleBookmarkUseCase(session, bookmarks)
            )
            assertThat(viewModel.state.value.error).isNotNull()
            assertThat(viewModel.state.value.article).isNull()
        }
    }

    @Nested
    inner class Actions {
        @Test
        fun toggleBookmark_emitsMessage() = runTest {
            val viewModel = createViewModel()
            viewModel.effects.test {
                viewModel.onIntent(ArticleIntent.ToggleBookmark)
                assertThat((awaitItem() as ArticleEffect.Message).messageRes)
                    .isEqualTo(R.string.bookmark_saved)
                assertThat(viewModel.state.value.isBookmarked).isTrue()
            }
        }

        @Test
        fun openSource_emitsUrl() = runTest {
            val viewModel = createViewModel()
            viewModel.effects.test {
                viewModel.onIntent(ArticleIntent.OpenSource)
                assertThat(awaitItem()).isEqualTo(ArticleEffect.OpenUrl(article.url))
            }
        }
    }

    private companion object {
        const val LOGIN = TestCredentials.LOGIN
        const val EMAIL_SHORT = "j@mail.com"
        const val MISSING_ID = "missing"
    }
}
