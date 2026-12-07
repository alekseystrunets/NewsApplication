package com.example.newsapplication.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapplication.R
import com.example.newsapplication.designsystem.component.NewsBottomBar
import com.example.newsapplication.designsystem.component.NewsCard
import com.example.newsapplication.designsystem.component.NewsDestination
import com.example.newsapplication.designsystem.component.NewsPrimaryButton
import com.example.newsapplication.designsystem.component.NewsScaffold
import com.example.newsapplication.designsystem.component.NewsSecondaryButton
import com.example.newsapplication.designsystem.component.NewsTopBar
import com.example.newsapplication.domain.model.ThemeMode
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProfileRoute(
    onOpenNews: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProfileEffect.LoggedOut -> onLoggedOut()
            }
        }
    }
    ProfileScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenNews = onOpenNews,
        onOpenBookmarks = onOpenBookmarks
    )
}

@Composable
fun ProfileScreen(
    state: ProfileState,
    onIntent: (ProfileIntent) -> Unit,
    onOpenNews: () -> Unit,
    onOpenBookmarks: () -> Unit
) {
    NewsScaffold(
        topBar = { NewsTopBar(title = stringResource(R.string.profile_title)) },
        bottomBar = {
            NewsBottomBar(selected = NewsDestination.PROFILE) { destination ->
                when (destination) {
                    NewsDestination.NEWS -> onOpenNews()
                    NewsDestination.BOOKMARKS -> onOpenBookmarks()
                    NewsDestination.PROFILE -> Unit
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .border(3.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(20.dp)
            )
            Text(
                text = state.login.ifBlank { stringResource(R.string.profile_guest) },
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = state.email.ifBlank { stringResource(R.string.profile_no_email) },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))
            NewsSecondaryButton(
                text = stringResource(R.string.profile_theme, stringResource(state.themeMode.labelRes())),
                onClick = { onIntent(ProfileIntent.CycleTheme) }
            )
            Spacer(Modifier.height(12.dp))
            NewsPrimaryButton(
                text = stringResource(R.string.profile_logout),
                onClick = { onIntent(ProfileIntent.Logout) }
            )
            Spacer(Modifier.height(24.dp))
            NewsCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.profile_description),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
    }
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}
