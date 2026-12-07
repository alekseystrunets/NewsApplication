package com.example.newsapplication.presentation.bookmarks

import app.cash.turbine.test
import com.example.newsapplication.domain.model.Session
import com.example.newsapplication.domain.usecase.ObserveBookmarksUseCase
import com.example.newsapplication.testing.FakeBookmarkRepository
import com.example.newsapplication.testing.FakeSessionRepository
import com.example.newsapplication.testing.MainDispatcherTest
import com.example.newsapplication.testing.TestCredentials
import com.example.newsapplication.testing.sampleArticle
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@MainDispatcherTest
class BookmarksViewModelTest {

    @Nested
    inner class Observation {
        @Test
        fun exposesBookmarksForSession() = runTest {
            val session = FakeSessionRepository().apply { save(Session(LOGIN, EMAIL_SHORT)) }
            val article = sampleArticle()
            val bookmarks = FakeBookmarkRepository().apply { setBookmarks(listOf(article)) }
            val viewModel = BookmarksViewModel(ObserveBookmarksUseCase(session, bookmarks))
            assertThat(viewModel.state.value.articles).containsExactly(article)
            assertThat(viewModel.state.value.isLoading).isFalse()
        }
    }

    @Nested
    inner class Navigation {
        @Test
        fun openArticle_emitsEffect() = runTest {
            val session = FakeSessionRepository()
            val viewModel = BookmarksViewModel(
                ObserveBookmarksUseCase(session, FakeBookmarkRepository())
            )
            viewModel.effects.test {
                viewModel.onIntent(BookmarksIntent.OpenArticle(ARTICLE_ID))
                assertThat(awaitItem()).isEqualTo(BookmarksEffect.OpenArticle(ARTICLE_ID))
            }
        }
    }

    private companion object {
        const val LOGIN = TestCredentials.LOGIN
        const val EMAIL_SHORT = "j@mail.com"
        const val ARTICLE_ID = "id-1"
    }
}
