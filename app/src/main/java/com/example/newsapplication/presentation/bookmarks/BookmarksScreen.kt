package com.example.newsapplication.presentation.bookmarks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapplication.R
import com.example.newsapplication.designsystem.component.NewsBookmarkRow
import com.example.newsapplication.designsystem.component.NewsBottomBar
import com.example.newsapplication.designsystem.component.NewsDestination
import com.example.newsapplication.designsystem.component.NewsEmptyState
import com.example.newsapplication.designsystem.component.NewsLoading
import com.example.newsapplication.designsystem.component.NewsScaffold
import com.example.newsapplication.designsystem.component.NewsTopBar
import org.koin.androidx.compose.koinViewModel

@Composable
fun BookmarksRoute(
    onOpenArticle: (String) -> Unit,
    onOpenNews: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: BookmarksViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is BookmarksEffect.OpenArticle -> onOpenArticle(effect.articleId)
            }
        }
    }
    BookmarksScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenNews = onOpenNews,
        onOpenProfile = onOpenProfile
    )
}

@Composable
fun BookmarksScreen(
    state: BookmarksState,
    onIntent: (BookmarksIntent) -> Unit,
    onOpenNews: () -> Unit,
    onOpenProfile: () -> Unit
) {
    NewsScaffold(
        topBar = { NewsTopBar(title = stringResource(R.string.bookmarks_title)) },
        bottomBar = {
            NewsBottomBar(selected = NewsDestination.BOOKMARKS) { destination ->
                when (destination) {
                    NewsDestination.NEWS -> onOpenNews()
                    NewsDestination.BOOKMARKS -> Unit
                    NewsDestination.PROFILE -> onOpenProfile()
                }
            }
        }
    ) { padding ->
        when {
            state.isLoading -> NewsLoading(Modifier.padding(padding))
            state.articles.isEmpty() -> NewsEmptyState(
                title = stringResource(R.string.bookmarks_empty_title),
                message = stringResource(R.string.bookmarks_empty_message),
                icon = Icons.Outlined.BookmarkBorder,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.articles, key = { it.id }) { article ->
                    NewsBookmarkRow(
                        article = article,
                        onClick = { onIntent(BookmarksIntent.OpenArticle(article.id)) }
                    )
                }
            }
        }
    }
}
