package com.example.newsapplication.presentation.auth.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapplication.R
import com.example.newsapplication.designsystem.component.NewsCard
import com.example.newsapplication.designsystem.component.NewsPasswordField
import com.example.newsapplication.designsystem.component.NewsPrimaryButton
import com.example.newsapplication.designsystem.component.NewsScaffold
import com.example.newsapplication.designsystem.component.NewsSecondaryButton
import com.example.newsapplication.designsystem.component.NewsTextField
import com.example.newsapplication.designsystem.component.stringResourceOrNull
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginRoute(
    onLoggedIn: () -> Unit,
    onRegister: () -> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                LoginEffect.NavigateToNews -> onLoggedIn()
                LoginEffect.NavigateToRegister -> onRegister()
            }
        }
    }
    LoginScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun LoginScreen(
    state: LoginState,
    onIntent: (LoginIntent) -> Unit
) {
    NewsScaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )
            NewsCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(24.dp)) {
                    NewsTextField(
                        value = state.login,
                        onValueChange = { onIntent(LoginIntent.LoginChanged(it)) },
                        label = stringResource(R.string.field_username),
                        error = stringResourceOrNull(state.loginError),
                        leadingIcon = Icons.Outlined.Person,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                    Spacer(Modifier.height(12.dp))
                    NewsPasswordField(
                        value = state.password,
                        onValueChange = { onIntent(LoginIntent.PasswordChanged(it)) },
                        visible = state.passwordVisible,
                        onToggleVisibility = { onIntent(LoginIntent.TogglePasswordVisibility) },
                        error = stringResourceOrNull(state.passwordError),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = { onIntent(LoginIntent.Submit) }
                        )
                    )
                    stringResourceOrNull(state.formError)?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    NewsPrimaryButton(
                        text = stringResource(R.string.login_sign_in),
                        onClick = { onIntent(LoginIntent.Submit) },
                        loading = state.isLoading
                    )
                    Spacer(Modifier.height(12.dp))
                    NewsSecondaryButton(
                        text = stringResource(R.string.register_submit),
                        onClick = { onIntent(LoginIntent.OpenRegister) },
                        enabled = !state.isLoading
                    )
                }
            }
            Text(
                text = stringResource(R.string.login_privacy_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
        }
    }
}
