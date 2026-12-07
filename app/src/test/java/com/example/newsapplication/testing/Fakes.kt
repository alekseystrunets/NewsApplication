package com.example.newsapplication.testing

import com.example.newsapplication.R
import com.example.newsapplication.core.coroutines.AppDispatchers
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.domain.model.Article
import com.example.newsapplication.domain.model.NewsCategory
import com.example.newsapplication.domain.model.Session
import com.example.newsapplication.domain.model.ThemeMode
import com.example.newsapplication.domain.model.User
import com.example.newsapplication.domain.repository.AuthRepository
import com.example.newsapplication.domain.repository.BookmarkRepository
import com.example.newsapplication.domain.repository.NewsRepository
import com.example.newsapplication.domain.repository.SessionRepository
import com.example.newsapplication.domain.repository.ThemeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher

class FakeAuthRepository : AuthRepository {
    val users = mutableMapOf<String, Pair<User, String>>()
    var loginResult: AppResult<User>? = null
    var registerResult: AppResult<User>? = null

    override suspend fun login(login: String, password: String): AppResult<User> {
        loginResult?.let { return it }
        val stored = users[login] ?: return AppResult.Failure(R.string.error_invalid_credentials)
        return if (stored.second == password) AppResult.Success(stored.first)
        else AppResult.Failure(R.string.error_invalid_credentials)
    }

    override suspend fun register(login: String, email: String, password: String): AppResult<User> {
        registerResult?.let { return it }
        if (users.containsKey(login)) return AppResult.Failure(R.string.error_username_taken)
        if (users.values.any { it.first.email == email }) return AppResult.Failure(R.string.error_email_taken)
        val user = User(id = users.size + 1L, login = login, email = email)
        users[login] = user to password
        return AppResult.Success(user)
    }
}

class FakeSessionRepository : SessionRepository {
    private val state = MutableStateFlow<Session?>(null)
    override val session: Flow<Session?> = state
    override suspend fun current(): Session? = state.value
    override suspend fun save(session: Session) {
        state.value = session
    }

    override suspend fun clear() {
        state.value = null
    }

    fun emit(session: Session?) {
        state.value = session
    }
}

class FakeNewsRepository : NewsRepository {
    var result: AppResult<List<Article>> = AppResult.Success(emptyList())
    val cache = mutableMapOf<String, Article>()
    val loadedCategories = mutableListOf<NewsCategory>()

    override suspend fun load(category: NewsCategory): AppResult<List<Article>> {
        loadedCategories += category
        if (result is AppResult.Success) {
            (result as AppResult.Success).data.forEach { cache[it.id] = it }
        }
        return result
    }

    override fun cachedArticle(articleId: String): Article? = cache[articleId]
    override fun cacheArticle(article: Article) {
        cache[article.id] = article
    }
}

class FakeBookmarkRepository : BookmarkRepository {
    private val bookmarks = MutableStateFlow<List<Article>>(emptyList())
    var toggleResult: AppResult<Boolean> = AppResult.Success(true)

    override fun observeBookmarks(userLogin: String): Flow<List<Article>> = bookmarks
    override fun observeIsBookmarked(userLogin: String, articleId: String): Flow<Boolean> {
        return bookmarks.map { list -> list.any { it.id == articleId } }
    }

    override suspend fun toggle(userLogin: String, article: Article): AppResult<Boolean> {
        val current = bookmarks.value.toMutableList()
        val exists = current.any { it.id == article.id }
        if (exists) current.removeAll { it.id == article.id } else current += article
        bookmarks.value = current
        return if (toggleResult is AppResult.Failure) toggleResult else AppResult.Success(!exists)
    }

    override suspend fun find(articleId: String): Article? = bookmarks.value.firstOrNull { it.id == articleId }

    fun setBookmarks(articles: List<Article>) {
        bookmarks.value = articles
    }
}

class FakeThemeRepository : ThemeRepository {
    private val state = MutableStateFlow(ThemeMode.SYSTEM)
    override val themeMode: Flow<ThemeMode> = state
    override suspend fun setThemeMode(mode: ThemeMode) {
        state.value = mode
    }
}

fun sampleArticle(
    id: String = SampleArticle.ID,
    title: String = SampleArticle.TITLE,
    url: String = SampleArticle.URL
): Article = Article(
    id = id,
    title = title,
    author = SampleArticle.AUTHOR,
    publishedAt = SampleArticle.PUBLISHED_AT,
    displayDate = SampleArticle.DISPLAY_DATE,
    imageUrl = SampleArticle.IMAGE_URL,
    description = SampleArticle.DESCRIPTION,
    content = SampleArticle.CONTENT,
    source = SampleArticle.SOURCE,
    url = url
)

object SampleArticle {
    const val ID = "article-1"
    const val TITLE = "Title"
    const val URL = "https://example.com/a"
    const val AUTHOR = "Author"
    const val PUBLISHED_AT = "2024-01-15T10:00:00Z"
    const val DISPLAY_DATE = "Jan 15, 2024"
    const val IMAGE_URL = "https://example.com/img.png"
    const val DESCRIPTION = "Description"
    const val CONTENT = "Content"
    const val SOURCE = "Example"
}

object TestCredentials {
    const val LOGIN = "john"
    const val EMAIL = "john@mail.com"
    const val PASSWORD = "Password1"
    const val WRONG_PASSWORD = "WrongPass1"
}

@OptIn(ExperimentalCoroutinesApi::class)
fun testDispatchers(dispatcher: TestDispatcher = UnconfinedTestDispatcher()) = AppDispatchers(
    io = dispatcher,
    default = dispatcher,
    main = dispatcher
)
