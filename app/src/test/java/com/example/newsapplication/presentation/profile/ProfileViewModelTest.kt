package com.example.newsapplication.presentation.profile

import app.cash.turbine.test
import com.example.newsapplication.domain.model.Session
import com.example.newsapplication.domain.model.ThemeMode
import com.example.newsapplication.domain.usecase.LogoutUseCase
import com.example.newsapplication.domain.usecase.ObserveSessionUseCase
import com.example.newsapplication.domain.usecase.ObserveThemeUseCase
import com.example.newsapplication.domain.usecase.SetThemeUseCase
import com.example.newsapplication.testing.FakeSessionRepository
import com.example.newsapplication.testing.FakeThemeRepository
import com.example.newsapplication.testing.MainDispatcherTest
import com.example.newsapplication.testing.TestCredentials
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@MainDispatcherTest
class ProfileViewModelTest {

    private val session = FakeSessionRepository()
    private val theme = FakeThemeRepository()

    private fun createViewModel(): ProfileViewModel {
        return ProfileViewModel(
            ObserveSessionUseCase(session),
            ObserveThemeUseCase(theme),
            SetThemeUseCase(theme),
            LogoutUseCase(session)
        )
    }

    @Nested
    inner class SessionDetails {
        @Test
        fun showsSessionDetails() = runTest {
            session.save(Session(LOGIN, EMAIL))
            val viewModel = createViewModel()
            assertThat(viewModel.state.value.login).isEqualTo(LOGIN)
            assertThat(viewModel.state.value.email).isEqualTo(EMAIL)
        }
    }

    @Nested
    inner class Theme {
        @Test
        fun cycleTheme_advancesMode() = runTest {
            val viewModel = createViewModel()
            viewModel.onIntent(ProfileIntent.CycleTheme)
            assertThat(viewModel.state.value.themeMode).isEqualTo(ThemeMode.LIGHT)
            viewModel.onIntent(ProfileIntent.CycleTheme)
            assertThat(viewModel.state.value.themeMode).isEqualTo(ThemeMode.DARK)
        }
    }

    @Nested
    inner class Logout {
        @Test
        fun clearsSessionAndEmitsEffect() = runTest {
            session.save(Session(LOGIN, EMAIL))
            val viewModel = createViewModel()
            viewModel.effects.test {
                viewModel.onIntent(ProfileIntent.Logout)
                assertThat(awaitItem()).isEqualTo(ProfileEffect.LoggedOut)
            }
            assertThat(session.current()).isNull()
        }
    }

    private companion object {
        const val LOGIN = TestCredentials.LOGIN
        const val EMAIL = TestCredentials.EMAIL
    }
}
