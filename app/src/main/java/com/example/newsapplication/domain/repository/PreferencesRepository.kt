package com.example.newsapplication.domain.repository

import com.example.newsapplication.domain.model.Session
import com.example.newsapplication.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    val session: Flow<Session?>
    suspend fun current(): Session?
    suspend fun save(session: Session)
    suspend fun clear()
}

interface ThemeRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}
