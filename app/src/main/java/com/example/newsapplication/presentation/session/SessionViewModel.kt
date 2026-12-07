package com.example.newsapplication.presentation.session

import com.example.newsapplication.core.mvi.MviViewModel
import com.example.newsapplication.core.mvi.UiEffect
import com.example.newsapplication.core.mvi.UiIntent
import com.example.newsapplication.core.mvi.UiState
import com.example.newsapplication.domain.model.Session
import com.example.newsapplication.domain.model.ThemeMode
import com.example.newsapplication.domain.usecase.ObserveSessionUseCase
import com.example.newsapplication.domain.usecase.ObserveThemeUseCase
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope

data class SessionUiState(
    val isChecking: Boolean = true,
    val session: Session? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) : UiState {
    val isLoggedIn: Boolean get() = session != null
}

sealed interface SessionIntent : UiIntent {
    data object Observe : SessionIntent
}

sealed interface SessionEffect : UiEffect

class SessionViewModel(
    private val observeSession: ObserveSessionUseCase,
    private val observeTheme: ObserveThemeUseCase
) : MviViewModel<SessionIntent, SessionUiState, SessionEffect>(SessionUiState()) {

    init {
        viewModelScope.launch { handleIntent(SessionIntent.Observe) }
    }

    override suspend fun handleIntent(intent: SessionIntent) {
        when (intent) {
            SessionIntent.Observe -> {
                combine(observeSession(), observeTheme()) { session, theme ->
                    session to theme
                }.collect { (session, theme) ->
                    setState {
                        copy(isChecking = false, session = session, themeMode = theme)
                    }
                }
            }
        }
    }
}
