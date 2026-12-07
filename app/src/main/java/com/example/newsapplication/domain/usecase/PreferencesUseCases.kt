package com.example.newsapplication.domain.usecase

import com.example.newsapplication.core.network.ConnectivityObserver
import com.example.newsapplication.domain.model.ThemeMode
import com.example.newsapplication.domain.repository.ThemeRepository

class ObserveThemeUseCase(
    private val themeRepository: ThemeRepository
) {
    operator fun invoke() = themeRepository.themeMode
}

class SetThemeUseCase(
    private val themeRepository: ThemeRepository
) {
    suspend operator fun invoke(mode: ThemeMode) {
        themeRepository.setThemeMode(mode)
    }
}

class ObserveConnectivityUseCase(
    private val connectivityObserver: ConnectivityObserver
) {
    operator fun invoke() = connectivityObserver.isOnline
}
