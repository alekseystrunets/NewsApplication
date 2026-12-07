package com.example.newsapplication.presentation.article

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.newsapplication.core.mvi.MviViewModel
import com.example.newsapplication.core.mvi.UiEffect
import com.example.newsapplication.core.mvi.UiIntent
import com.example.newsapplication.core.mvi.UiState
import com.example.newsapplication.R
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.domain.model.Article
import com.example.newsapplication.domain.usecase.GetArticleUseCase
import com.example.newsapplication.domain.usecase.ObserveIsBookmarkedUseCase
import com.example.newsapplication.domain.usecase.ToggleBookmarkUseCase
import com.example.newsapplication.presentation.navigation.Routes
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class ArticleState(
    val article: Article? = null,
    val isLoading: Boolean = true,
    val isBookmarked: Boolean = false,
    val error: Int? = null
) : UiState

sealed interface ArticleIntent : UiIntent {
    data object ToggleBookmark : ArticleIntent
    data object OpenSource : ArticleIntent
    data object Back : ArticleIntent
}

sealed interface ArticleEffect : UiEffect {
    data class OpenUrl(val url: String) : ArticleEffect
    data object NavigateBack : ArticleEffect
    data class Message(val messageRes: Int) : ArticleEffect
}

class ArticleViewModel(
    savedStateHandle: SavedStateHandle,
    private val getArticle: GetArticleUseCase,
    private val observeIsBookmarked: ObserveIsBookmarkedUseCase,
    private val toggleBookmark: ToggleBookmarkUseCase
) : MviViewModel<ArticleIntent, ArticleState, ArticleEffect>(ArticleState()) {

    private val articleId: String = checkNotNull(savedStateHandle[Routes.ARTICLE_ID])

    init {
        viewModelScope.launch {
            when (val result = getArticle(articleId)) {
                is AppResult.Success -> setState {
                    copy(article = result.data, isLoading = false, error = null)
                }
                is AppResult.Failure -> setState {
                    copy(isLoading = false, error = result.messageRes)
                }
            }
        }
        viewModelScope.launch {
            observeIsBookmarked(articleId).collectLatest { bookmarked ->
                setState { copy(isBookmarked = bookmarked) }
            }
        }
    }

    override suspend fun handleIntent(intent: ArticleIntent) {
        when (intent) {
            ArticleIntent.Back -> sendEffect(ArticleEffect.NavigateBack)
            ArticleIntent.OpenSource -> {
                val url = currentState.article?.url
                if (!url.isNullOrBlank()) sendEffect(ArticleEffect.OpenUrl(url))
            }
            ArticleIntent.ToggleBookmark -> {
                val article = currentState.article ?: return
                when (val result = toggleBookmark(article)) {
                    is AppResult.Success -> {
                        val messageRes = if (result.data) {
                            R.string.bookmark_saved
                        } else {
                            R.string.bookmark_removed
                        }
                        sendEffect(ArticleEffect.Message(messageRes))
                    }
                    is AppResult.Failure -> sendEffect(ArticleEffect.Message(result.messageRes))
                }
            }
        }
    }
}
