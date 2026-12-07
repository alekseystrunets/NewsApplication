package com.example.newsapplication.data.repository

import android.util.Log
import com.example.newsapplication.R
import com.example.newsapplication.core.coroutines.AppDispatchers
import com.example.newsapplication.core.error.ErrorMessageMapper
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.data.mapper.ArticleMapper
import com.example.newsapplication.data.remote.NewsApi
import com.example.newsapplication.data.remote.dto.NewsResponseDto
import com.example.newsapplication.domain.model.Article
import com.example.newsapplication.domain.model.NewsCategory
import com.example.newsapplication.domain.repository.NewsRepository
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.concurrent.ConcurrentHashMap

class NewsRepositoryImpl(
    private val newsApi: NewsApi,
    private val articleMapper: ArticleMapper,
    private val dispatchers: AppDispatchers
) : NewsRepository {

    private val cache = ConcurrentHashMap<String, Article>()

    override suspend fun load(category: NewsCategory): AppResult<List<Article>> {
        return withContext(dispatchers.io) {
            runCatching {
                val from = utcDate(minusDays = SEARCH_WINDOW_DAYS)
                val to = utcDate(minusDays = PUBLISH_DELAY_DAYS)
                val response = when (category) {
                    NewsCategory.APPLE -> newsApi.getEverything(query = QUERY_APPLE, from = from, to = to)
                    NewsCategory.TESLA -> newsApi.getEverything(query = QUERY_TESLA, from = from, to = to)
                    NewsCategory.US_BUSINESS -> newsApi.getEverything(query = QUERY_BUSINESS, from = from, to = to)
                    NewsCategory.TECHCRUNCH -> newsApi.getEverything(query = QUERY_TECHCRUNCH, from = from, to = to)
                    NewsCategory.WSJ -> newsApi.getEverything(
                        domains = DOMAIN_WSJ,
                        query = null,
                        from = from,
                        to = to
                    )
                }
                mapResponse(response)
            }.fold(
                onSuccess = { AppResult.Success(it) },
                onFailure = { AppResult.Failure(mapLoadError(it), it) }
            )
        }
    }

    override fun cachedArticle(articleId: String): Article? = cache[articleId]

    override fun cacheArticle(article: Article) {
        cache[article.id] = article
    }

    private fun mapLoadError(error: Throwable): Int {
        if (error is HttpException) {
            val body = error.response()?.errorBody()?.string().orEmpty()
            Log.e(LOG_TAG, "NewsAPI HTTP ${error.code()} $body", error)
            return when (error.code()) {
                HTTP_UNAUTHORIZED, HTTP_FORBIDDEN -> R.string.error_invalid_api_key
                HTTP_TOO_MANY_REQUESTS -> R.string.error_news_rate_limit
                else -> ErrorMessageMapper.from(error)
            }
        }
        Log.e(LOG_TAG, "NewsAPI request failed: ${error.message}", error)
        return ErrorMessageMapper.from(error)
    }

    private fun mapResponse(response: NewsResponseDto): List<Article> {
        if (response.status != STATUS_OK) {
            Log.e(LOG_TAG, "NewsAPI status=${response.status} code=${response.code} message=${response.message}")
            error(response.message ?: FALLBACK_ERROR)
        }
        val articles = response.articles.orEmpty()
            .mapNotNull(articleMapper::dtoToDomain)
            .distinctBy { it.id }
        Log.d(
            LOG_TAG,
            "NewsAPI ok total=${response.totalResults} raw=${response.articles?.size ?: 0} mapped=${articles.size}"
        )
        articles.forEach { cache[it.id] = it }
        return articles
    }

    private fun utcDate(minusDays: Long): String =
        LocalDate.now(ZoneOffset.UTC).minusDays(minusDays).toString()

    private companion object {
        const val LOG_TAG = "NewsApi"
        const val QUERY_APPLE = "apple"
        const val QUERY_TESLA = "tesla"
        const val QUERY_TECHCRUNCH = "techcrunch"
        const val QUERY_BUSINESS = "business"
        const val DOMAIN_WSJ = "wsj.com"
        const val STATUS_OK = "ok"
        const val FALLBACK_ERROR = "news_api_error"
        const val HTTP_UNAUTHORIZED = 401
        const val HTTP_FORBIDDEN = 403
        const val HTTP_TOO_MANY_REQUESTS = 429
        const val SEARCH_WINDOW_DAYS = 7L
        const val PUBLISH_DELAY_DAYS = 1L
    }
}
