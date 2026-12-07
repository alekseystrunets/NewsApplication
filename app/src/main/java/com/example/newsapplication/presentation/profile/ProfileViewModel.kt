package com.example.newsapplication.presentation.profile

import androidx.lifecycle.viewModelScope
import com.example.newsapplication.core.mvi.MviViewModel
import com.example.newsapplication.core.mvi.UiEffect
import com.example.newsapplication.core.mvi.UiIntent
import com.example.newsapplication.core.mvi.UiState
import com.example.newsapplication.domain.model.ThemeMode
import com.example.newsapplication.domain.usecase.LogoutUseCase
import com.example.newsapplication.domain.usecase.ObserveSessionUseCase
import com.example.newsapplication.domain.usecase.ObserveThemeUseCase
import com.example.newsapplication.domain.usecase.SetThemeUseCase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class ProfileState(
    val login: String = "",
    val email: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) : UiState

sealed interface ProfileIntent : UiIntent {
    data object CycleTheme : ProfileIntent
    data object Logout : ProfileIntent
}

sealed interface ProfileEffect : UiEffect {
    data object LoggedOut : ProfileEffect
}

class ProfileViewModel(
    private val observeSession: ObserveSessionUseCase,
    private val observeTheme: ObserveThemeUseCase,
    private val setTheme: SetThemeUseCase,
    private val logout: LogoutUseCase
) : MviViewModel<ProfileIntent, ProfileState, ProfileEffect>(ProfileState()) {

    init {
        viewModelScope.launch {
            observeSession().collectLatest { session ->
                setState {
                    copy(
                        login = session?.login.orEmpty(),
                        email = session?.email.orEmpty()
                    )
                }
            }
        }
        viewModelScope.launch {
            observeTheme().collectLatest { mode ->
                setState { copy(themeMode = mode) }
            }
        }
    }

    override suspend fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.CycleTheme -> setTheme(currentState.themeMode.next())
            ProfileIntent.Logout -> {
                logout()
                sendEffect(ProfileEffect.LoggedOut)
            }
        }
    }
}
