package com.example.newsapplication.presentation.article

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapplication.R
import com.example.newsapplication.designsystem.component.NewsAsyncImage
import com.example.newsapplication.designsystem.component.NewsEmptyState
import com.example.newsapplication.designsystem.component.NewsLoading
import com.example.newsapplication.designsystem.component.NewsPrimaryButton
import com.example.newsapplication.designsystem.component.NewsScaffold
import com.example.newsapplication.designsystem.component.NewsSectionLabel
import com.example.newsapplication.designsystem.component.NewsTopBar
import org.koin.androidx.compose.koinViewModel
import androidx.core.net.toUri

@Composable
fun ArticleRoute(
    onBack: () -> Unit,
    viewModel: ArticleViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ArticleEffect.NavigateBack -> onBack()

                is ArticleEffect.OpenUrl -> {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW, effect.url.toUri(),
                        )
                    )
                }

                is ArticleEffect.Message -> snackbarHostState.showSnackbar(
                    context.getString(effect.messageRes),
                )
            }
        }
    }

    ArticleScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun ArticleScreen(
    state: ArticleState,
    snackbarHostState: SnackbarHostState,
    onIntent: (ArticleIntent) -> Unit,
) {
    val article = state.article
    NewsScaffold(
        topBar = {
            NewsTopBar(
                title = article?.source?.ifBlank { null } ?: stringResource(R.string.article_title),
                onBack = { onIntent(ArticleIntent.Back) },
                actions = {
                    IconButton(
                        onClick = { onIntent(ArticleIntent.ToggleBookmark) },
                        enabled = article != null
                    ) {
                        Icon(
                            imageVector = if (state.isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_bookmark)
                        )
                    }
                }
            )
        },
        snackbarHostState = snackbarHostState
    ) { padding ->
        when {
            state.isLoading -> NewsLoading(Modifier.padding(padding))
            state.error != null || article == null -> NewsEmptyState(
                title = stringResource(R.string.error_article_unavailable_title),
                message = state.error?.let { stringResource(it) }
                    ?: stringResource(R.string.error_article_unavailable_message),
                modifier = Modifier.padding(padding)
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                NewsAsyncImage(
                    url = article.imageUrl,
                    contentDescription = article.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Column(Modifier.padding(20.dp)) {
                    NewsSectionLabel(
                        article.source.ifBlank { stringResource(R.string.article_unknown_source) }
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(text = article.title, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = stringResource(
                            R.string.article_meta,
                            article.author.ifBlank { stringResource(R.string.article_unknown_author) },
                            article.displayDate
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                    )
                    if (article.description.isNotBlank()) {
                        Text(text = article.description, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(12.dp))
                    }
                    if (article.content.isNotBlank()) {
                        Text(text = article.content, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(20.dp))
                    }
                    NewsPrimaryButton(
                        text = stringResource(R.string.article_open_original),
                        onClick = { onIntent(ArticleIntent.OpenSource) }
                    )
                }
            }
        }
    }
}
