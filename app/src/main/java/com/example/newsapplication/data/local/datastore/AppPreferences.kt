package com.example.newsapplication.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.newsapplication.core.coroutines.AppDispatchers
import com.example.newsapplication.domain.model.Session
import com.example.newsapplication.domain.model.ThemeMode
import com.example.newsapplication.domain.repository.SessionRepository
import com.example.newsapplication.domain.repository.ThemeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = DataStoreConfig.SESSION_NAME)
private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = DataStoreConfig.THEME_NAME)

private class DataStoreConfig {
    companion object {
        const val SESSION_NAME = "secure_session"
        const val THEME_NAME = "ui_prefs"
    }
}

class SessionDataStore(
    private val context: Context,
    private val dispatchers: AppDispatchers
) : SessionRepository {

    private val dataStore get() = context.sessionDataStore

    override val session: Flow<Session?> = dataStore.data.map { prefs ->
        val login = prefs[LOGIN_KEY]
        val email = prefs[EMAIL_KEY]
        if (login.isNullOrBlank() || email.isNullOrBlank()) null
        else Session(login = login, email = email)
    }.flowOn(dispatchers.io)

    override suspend fun current(): Session? = withContext(dispatchers.io) { session.first() }

    override suspend fun save(session: Session) {
        withContext(dispatchers.io) {
            dataStore.edit { prefs ->
                prefs[LOGIN_KEY] = session.login
                prefs[EMAIL_KEY] = session.email
            }
        }
    }

    override suspend fun clear() {
        withContext(dispatchers.io) {
            dataStore.edit { it.clear() }
        }
    }

    private companion object {
        val LOGIN_KEY = stringPreferencesKey(KEY_LOGIN)
        val EMAIL_KEY = stringPreferencesKey(KEY_EMAIL)
        const val KEY_LOGIN = "login"
        const val KEY_EMAIL = "email"
    }
}

class ThemeDataStore(
    private val context: Context,
    private val dispatchers: AppDispatchers
) : ThemeRepository {

    private val dataStore get() = context.themeDataStore

    override val themeMode: Flow<ThemeMode> = dataStore.data.map { prefs ->
        runCatching { ThemeMode.valueOf(prefs[THEME_KEY] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }.flowOn(dispatchers.io)

    override suspend fun setThemeMode(mode: ThemeMode) {
        withContext(dispatchers.io) {
            dataStore.edit { it[THEME_KEY] = mode.name }
        }
    }

    private companion object {
        val THEME_KEY = stringPreferencesKey(KEY_THEME)
        const val KEY_THEME = "theme_mode"
    }
}
