package com.example.newsapplication.di

import androidx.room.Room
import com.example.newsapplication.BuildConfig
import com.example.newsapplication.core.coroutines.AppDispatchers
import com.example.newsapplication.core.datetime.ArticleDateFormatter
import com.example.newsapplication.core.network.AndroidConnectivityObserver
import com.example.newsapplication.core.network.ConnectivityObserver
import com.example.newsapplication.core.security.PasswordHasher
import com.example.newsapplication.core.security.Pbkdf2PasswordHasher
import com.example.newsapplication.core.validation.CredentialsValidator
import com.example.newsapplication.data.local.datastore.SessionDataStore
import com.example.newsapplication.data.local.datastore.ThemeDataStore
import com.example.newsapplication.data.local.db.NewsDatabase
import com.example.newsapplication.data.mapper.ArticleMapper
import com.example.newsapplication.data.remote.NewsApi
import com.example.newsapplication.data.remote.interceptor.ApiKeyInterceptor
import com.example.newsapplication.data.remote.interceptor.NewsApiLoggingInterceptor
import com.example.newsapplication.data.remote.interceptor.UserAgentInterceptor
import com.example.newsapplication.data.repository.AuthRepositoryImpl
import com.example.newsapplication.data.repository.BookmarkRepositoryImpl
import com.example.newsapplication.data.repository.NewsRepositoryImpl
import com.example.newsapplication.domain.repository.AuthRepository
import com.example.newsapplication.domain.repository.BookmarkRepository
import com.example.newsapplication.domain.repository.NewsRepository
import com.example.newsapplication.domain.repository.SessionRepository
import com.example.newsapplication.domain.repository.ThemeRepository
import com.example.newsapplication.domain.usecase.GetArticleUseCase
import com.example.newsapplication.domain.usecase.GetNewsUseCase
import com.example.newsapplication.domain.usecase.LoginUseCase
import com.example.newsapplication.domain.usecase.LogoutUseCase
import com.example.newsapplication.domain.usecase.ObserveBookmarksUseCase
import com.example.newsapplication.domain.usecase.ObserveConnectivityUseCase
import com.example.newsapplication.domain.usecase.ObserveIsBookmarkedUseCase
import com.example.newsapplication.domain.usecase.ObserveSessionUseCase
import com.example.newsapplication.domain.usecase.ObserveThemeUseCase
import com.example.newsapplication.domain.usecase.RegisterUseCase
import com.example.newsapplication.domain.usecase.SetThemeUseCase
import com.example.newsapplication.domain.usecase.ToggleBookmarkUseCase
import com.example.newsapplication.presentation.article.ArticleViewModel
import com.example.newsapplication.presentation.auth.login.LoginViewModel
import com.example.newsapplication.presentation.auth.register.RegisterViewModel
import com.example.newsapplication.presentation.bookmarks.BookmarksViewModel
import com.example.newsapplication.presentation.news.NewsViewModel
import com.example.newsapplication.presentation.profile.ProfileViewModel
import com.example.newsapplication.presentation.session.SessionViewModel
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

private class KoinConfig {
    companion object {
        const val NEWS_API_BASE_URL = "https://newsapi.org/v2/"
        const val DATABASE_NAME = "news_app.db"
        const val TIMEOUT_SECONDS = 30L
    }
}

val appModule = module {
    single { AppDispatchers.default() }
    single<PasswordHasher> { Pbkdf2PasswordHasher() }
    single { CredentialsValidator() }
    single { ArticleDateFormatter() }
    single { ArticleMapper(get()) }
    single<ConnectivityObserver> { AndroidConnectivityObserver(androidContext()) }
}

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            NewsDatabase::class.java,
            KoinConfig.DATABASE_NAME
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<NewsDatabase>().userDao() }
    single { get<NewsDatabase>().bookmarkDao() }
    single<SessionRepository> { SessionDataStore(androidContext(), get()) }
    single<ThemeRepository> { ThemeDataStore(androidContext(), get()) }
}

val networkModule = module {
    single { ApiKeyInterceptor(BuildConfig.NEWS_API_KEY) }
    single { NewsApiLoggingInterceptor(BuildConfig.DEBUG) }
    single {
        OkHttpClient.Builder()
            .connectTimeout(KoinConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(KoinConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(UserAgentInterceptor())
            .addInterceptor(get<ApiKeyInterceptor>())
            .addInterceptor(get<NewsApiLoggingInterceptor>())
            .build()
    }
    single {
        Retrofit.Builder()
            .baseUrl(KoinConfig.NEWS_API_BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NewsApi::class.java)
    }
}

val repositoryModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
    single<NewsRepository> { NewsRepositoryImpl(get(), get(), get()) }
    single<BookmarkRepository> { BookmarkRepositoryImpl(get(), get(), get()) }
}

val useCaseModule = module {
    factory { LoginUseCase(get(), get(), get()) }
    factory { RegisterUseCase(get(), get(), get()) }
    factory { LogoutUseCase(get()) }
    factory { ObserveSessionUseCase(get()) }
    factory { GetNewsUseCase(get()) }
    factory { GetArticleUseCase(get(), get()) }
    factory { ObserveBookmarksUseCase(get(), get()) }
    factory { ObserveIsBookmarkedUseCase(get(), get()) }
    factory { ToggleBookmarkUseCase(get(), get()) }
    factory { ObserveThemeUseCase(get()) }
    factory { SetThemeUseCase(get()) }
    factory { ObserveConnectivityUseCase(get()) }
}

val viewModelModule = module {
    viewModelOf(::SessionViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::NewsViewModel)
    viewModelOf(::ArticleViewModel)
    viewModelOf(::BookmarksViewModel)
    viewModelOf(::ProfileViewModel)
}

val allModules = listOf(
    appModule,
    databaseModule,
    networkModule,
    repositoryModule,
    useCaseModule,
    viewModelModule
)
