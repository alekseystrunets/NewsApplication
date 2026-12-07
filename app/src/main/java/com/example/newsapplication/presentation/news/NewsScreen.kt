package com.example.newsapplication.presentation.news

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapplication.R
import com.example.newsapplication.designsystem.component.NewsArticleCard
import com.example.newsapplication.designsystem.component.NewsBottomBar
import com.example.newsapplication.designsystem.component.NewsCategoryChips
import com.example.newsapplication.designsystem.component.NewsDestination
import com.example.newsapplication.designsystem.component.NewsEmptyState
import com.example.newsapplication.designsystem.component.NewsLoading
import com.example.newsapplication.designsystem.component.NewsPrimaryButton
import com.example.newsapplication.designsystem.component.NewsScaffold
import com.example.newsapplication.designsystem.component.NewsTopBar
import org.koin.androidx.compose.koinViewModel

@Composable
fun NewsRoute(
    onOpenArticle: (String) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: NewsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is NewsEffect.OpenArticle -> onOpenArticle(effect.articleId)
            }
        }
    }
    NewsScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenBookmarks = onOpenBookmarks,
        onOpenProfile = onOpenProfile
    )
}

@Composable
fun NewsScreen(
    state: NewsState,
    onIntent: (NewsIntent) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val errorRes = state.error
    NewsScaffold(
        topBar = { NewsTopBar(title = stringResource(R.string.news_title)) },
        bottomBar = {
            NewsBottomBar(selected = NewsDestination.NEWS) { destination ->
                when (destination) {
                    NewsDestination.NEWS -> Unit
                    NewsDestination.BOOKMARKS -> onOpenBookmarks()
                    NewsDestination.PROFILE -> onOpenProfile()
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            NewsCategoryChips(
                categories = state.categories,
                selected = state.selectedCategory,
                onSelect = { onIntent(NewsIntent.SelectCategory(it)) },
                modifier = Modifier.padding(vertical = 12.dp)
            )
            when {
                state.isOffline && state.articles.isEmpty() -> {
                    NewsEmptyState(
                        title = stringResource(R.string.news_offline_title),
                        message = stringResource(R.string.news_offline_message),
                        icon = Icons.Outlined.WifiOff,
                        modifier = Modifier.weight(1f)
                    )
                    NewsPrimaryButton(
                        text = stringResource(R.string.action_try_again),
                        onClick = { onIntent(NewsIntent.Refresh) },
                        modifier = Modifier.padding(24.dp)
                    )
                }
                state.isLoading -> NewsLoading(Modifier.weight(1f))
                errorRes != null && state.articles.isEmpty() -> {
                    NewsEmptyState(
                        title = stringResource(R.string.error_load_news_title),
                        message = stringResource(errorRes),
                        modifier = Modifier.weight(1f)
                    )
                    NewsPrimaryButton(
                        text = stringResource(R.string.action_try_again),
                        onClick = { onIntent(NewsIntent.Refresh) },
                        modifier = Modifier.padding(24.dp)
                    )
                }
                state.articles.isEmpty() -> NewsEmptyState(
                    title = stringResource(R.string.news_empty_title),
                    message = stringResource(R.string.news_empty_message),
                    modifier = Modifier.weight(1f)
                )
                else -> {
                    if (errorRes != null) {
                        Text(
                            text = stringResource(errorRes),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(state.articles, key = { it.id }) { article ->
                            NewsArticleCard(
                                article = article,
                                onClick = { onIntent(NewsIntent.OpenArticle(article.id)) }
                            )
                        }
                    }
                }
            }
        }
    }
}
