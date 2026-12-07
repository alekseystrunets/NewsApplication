package com.example.newsapplication.presentation.bookmarks

import androidx.lifecycle.viewModelScope
import com.example.newsapplication.core.mvi.MviViewModel
import com.example.newsapplication.core.mvi.UiEffect
import com.example.newsapplication.core.mvi.UiIntent
import com.example.newsapplication.core.mvi.UiState
import com.example.newsapplication.domain.model.Article
import com.example.newsapplication.domain.usecase.ObserveBookmarksUseCase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class BookmarksState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = true
) : UiState

sealed interface BookmarksIntent : UiIntent {
    data class OpenArticle(val articleId: String) : BookmarksIntent
}

sealed interface BookmarksEffect : UiEffect {
    data class OpenArticle(val articleId: String) : BookmarksEffect
}

class BookmarksViewModel(
    private val observeBookmarks: ObserveBookmarksUseCase
) : MviViewModel<BookmarksIntent, BookmarksState, BookmarksEffect>(BookmarksState()) {

    init {
        viewModelScope.launch {
            observeBookmarks().collectLatest { articles ->
                setState { copy(articles = articles, isLoading = false) }
            }
        }
    }

    override suspend fun handleIntent(intent: BookmarksIntent) {
        when (intent) {
            is BookmarksIntent.OpenArticle -> sendEffect(BookmarksEffect.OpenArticle(intent.articleId))
        }
    }
}
