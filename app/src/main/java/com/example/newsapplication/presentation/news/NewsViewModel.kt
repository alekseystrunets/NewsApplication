package com.example.newsapplication.presentation.news

import androidx.lifecycle.viewModelScope
import com.example.newsapplication.core.mvi.MviViewModel
import com.example.newsapplication.core.mvi.UiEffect
import com.example.newsapplication.core.mvi.UiIntent
import com.example.newsapplication.core.mvi.UiState
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.domain.model.Article
import com.example.newsapplication.domain.model.NewsCategory
import com.example.newsapplication.domain.usecase.GetNewsUseCase
import com.example.newsapplication.domain.usecase.ObserveConnectivityUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class NewsState(
    val categories: List<NewsCategory> = NewsCategory.entries,
    val selectedCategory: NewsCategory = NewsCategory.APPLE,
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = true,
    val error: Int? = null,
    val isOffline: Boolean = false
) : UiState

sealed interface NewsIntent : UiIntent {
    data class SelectCategory(val category: NewsCategory) : NewsIntent
    data object Refresh : NewsIntent
    data class OpenArticle(val articleId: String) : NewsIntent
}

sealed interface NewsEffect : UiEffect {
    data class OpenArticle(val articleId: String) : NewsEffect
}

class NewsViewModel(
    private val getNews: GetNewsUseCase,
    private val observeConnectivity: ObserveConnectivityUseCase
) : MviViewModel<NewsIntent, NewsState, NewsEffect>(NewsState()) {

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            var wasOffline = false
            observeConnectivity().collectLatest { online ->
                setState { copy(isOffline = !online) }
                if (online && wasOffline) {
                    load(currentState.selectedCategory)
                }
                wasOffline = !online
            }
        }
        onIntent(NewsIntent.Refresh)
    }

    override suspend fun handleIntent(intent: NewsIntent) {
        when (intent) {
            is NewsIntent.SelectCategory -> {
                setState { copy(selectedCategory = intent.category) }
                load(intent.category)
            }
            NewsIntent.Refresh -> load(currentState.selectedCategory)
            is NewsIntent.OpenArticle -> sendEffect(NewsEffect.OpenArticle(intent.articleId))
        }
    }

    private fun load(category: NewsCategory) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            when (val result = getNews(category)) {
                is AppResult.Success -> setState {
                    copy(articles = result.data, isLoading = false, error = null)
                }
                is AppResult.Failure -> setState {
                    copy(isLoading = false, error = result.messageRes)
                }
            }
        }
    }
}
