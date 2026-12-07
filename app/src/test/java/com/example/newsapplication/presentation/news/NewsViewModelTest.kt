package com.example.newsapplication.presentation.news

import app.cash.turbine.test
import com.example.newsapplication.R
import com.example.newsapplication.core.network.ConnectivityObserver
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.domain.model.NewsCategory
import com.example.newsapplication.domain.usecase.GetNewsUseCase
import com.example.newsapplication.domain.usecase.ObserveConnectivityUseCase
import com.example.newsapplication.testing.FakeNewsRepository
import com.example.newsapplication.testing.MainDispatcherTest
import com.example.newsapplication.testing.sampleArticle
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@MainDispatcherTest
class NewsViewModelTest {

    private val news = FakeNewsRepository()
    private val connectivity = FakeConnectivityObserver()

    private fun createViewModel(): NewsViewModel {
        return NewsViewModel(
            GetNewsUseCase(news),
            ObserveConnectivityUseCase(connectivity)
        )
    }

    @Nested
    inner class Loading {
        @Test
        fun loadsAppleOnStart() = runTest {
            val article = sampleArticle()
            news.result = AppResult.Success(listOf(article))
            val viewModel = createViewModel()
            assertThat(viewModel.state.value.articles).containsExactly(article)
            assertThat(viewModel.state.value.isLoading).isFalse()
            assertThat(news.loadedCategories.first()).isEqualTo(NewsCategory.APPLE)
        }

        @Test
        fun selectCategory_reloads() = runTest {
            news.result = AppResult.Success(listOf(sampleArticle(id = TESLA_ID, url = TESLA_URL)))
            val viewModel = createViewModel()
            viewModel.onIntent(NewsIntent.SelectCategory(NewsCategory.TESLA))
            assertThat(viewModel.state.value.selectedCategory).isEqualTo(NewsCategory.TESLA)
            assertThat(news.loadedCategories.last()).isEqualTo(NewsCategory.TESLA)
        }

        @Test
        fun failure_setsError() = runTest {
            news.result = AppResult.Failure(R.string.error_news_unavailable)
            val viewModel = createViewModel()
            assertThat(viewModel.state.value.error).isEqualTo(R.string.error_news_unavailable)
            assertThat(viewModel.state.value.articles).isEmpty()
        }
    }

    @Nested
    inner class Navigation {
        @Test
        fun openArticle_emitsEffect() = runTest {
            news.result = AppResult.Success(emptyList())
            val viewModel = createViewModel()
            viewModel.effects.test {
                viewModel.onIntent(NewsIntent.OpenArticle(ARTICLE_ID))
                assertThat(awaitItem()).isEqualTo(NewsEffect.OpenArticle(ARTICLE_ID))
            }
        }
    }

    @Nested
    inner class Connectivity {
        @Test
        fun offlineFlagFollowsConnectivity() = runTest {
            news.result = AppResult.Success(emptyList())
            val viewModel = createViewModel()
            connectivity.setOnline(false)
            assertThat(viewModel.state.value.isOffline).isTrue()
        }
    }

    private inner class FakeConnectivityObserver(
        initiallyOnline: Boolean = true
    ) : ConnectivityObserver {
        private val state = MutableStateFlow(initiallyOnline)
        override val isOnline: Flow<Boolean> = state
        override fun current(): Boolean = state.value
        fun setOnline(value: Boolean) {
            state.value = value
        }
    }

    private companion object {
        const val TESLA_ID = "t"
        const val TESLA_URL = "https://ex.com/t"
        const val ARTICLE_ID = "id-1"
    }
}
