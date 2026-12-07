package com.example.newsapplication.data.repository

import com.example.newsapplication.core.datetime.ArticleDateFormatter
import com.example.newsapplication.core.result.AppResult
import com.example.newsapplication.data.mapper.ArticleMapper
import com.example.newsapplication.data.remote.NewsApi
import com.example.newsapplication.data.remote.dto.ArticleDto
import com.example.newsapplication.data.remote.dto.NewsResponseDto
import com.example.newsapplication.data.remote.dto.SourceDto
import com.example.newsapplication.domain.model.NewsCategory
import com.example.newsapplication.testing.testDispatchers
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class NewsRepositoryImplTest {

    private val api = FakeNewsApi()
    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = NewsRepositoryImpl(
        api,
        ArticleMapper(ArticleDateFormatter(Locale.US)),
        testDispatchers(dispatcher)
    )

    @Nested
    inner class Mapping {
        @Test
        fun mapsAndCachesArticles() = runTest {
            api.everything = NewsResponseDto(
                status = STATUS_OK,
                totalResults = 1,
                articles = listOf(
                    ArticleDto(
                        source = SourceDto(null, SOURCE_WSJ),
                        author = AUTHOR,
                        title = TITLE_MARKETS,
                        description = DESCRIPTION,
                        url = URL_ARTICLE,
                        urlToImage = IMAGE_URL,
                        publishedAt = PUBLISHED_AT,
                        content = CONTENT
                    ),
                    ArticleDto(
                        source = null,
                        author = null,
                        title = REMOVED_TITLE,
                        description = null,
                        url = URL_REMOVED,
                        urlToImage = null,
                        publishedAt = null,
                        content = null
                    )
                ),
                code = null,
                message = null
            )
            val result = repository.load(NewsCategory.WSJ) as AppResult.Success
            assertThat(result.data).hasSize(1)
            assertThat(result.data.first().title).isEqualTo(TITLE_MARKETS)
            assertThat(api.lastDomains).isEqualTo(DOMAIN_WSJ)
            assertThat(repository.cachedArticle(result.data.first().id)).isNotNull()
        }
    }

    @Nested
    inner class Errors {
        @Test
        fun apiErrorBecomesFailure() = runTest {
            api.everything = NewsResponseDto(STATUS_ERROR, null, null, ERROR_CODE, ERROR_MESSAGE)
            val result = repository.load(NewsCategory.APPLE) as AppResult.Failure
            assertThat(result.messageRes).isNotEqualTo(0)
        }
    }

    @Nested
    inner class Endpoints {
        @Test
        fun usBusinessUsesBusinessQuery() = runTest {
            api.everything = NewsResponseDto(STATUS_OK, 0, emptyList(), null, null)
            repository.load(NewsCategory.US_BUSINESS)
            assertThat(api.lastQuery).isEqualTo(QUERY_BUSINESS)
        }
    }

    private inner class FakeNewsApi : NewsApi {
        var everything: NewsResponseDto = NewsResponseDto(STATUS_OK, 0, emptyList(), null, null)
        var headlines: NewsResponseDto = NewsResponseDto(STATUS_OK, 0, emptyList(), null, null)
        var lastQuery: String? = null
        var lastDomains: String? = null
        var lastCountry: String? = null

        override suspend fun getEverything(
            query: String?,
            domains: String?,
            from: String?,
            to: String?,
            language: String?,
            sortBy: String?,
            pageSize: Int
        ): NewsResponseDto {
            lastQuery = query
            lastDomains = domains
            return everything
        }

        override suspend fun getTopHeadlines(
            country: String?,
            category: String?,
            pageSize: Int
        ): NewsResponseDto {
            lastCountry = country
            return headlines
        }
    }

    private companion object {
        const val STATUS_OK = "ok"
        const val STATUS_ERROR = "error"
        const val SOURCE_WSJ = "WSJ"
        const val AUTHOR = "A"
        const val TITLE_MARKETS = "Markets"
        const val DESCRIPTION = "d"
        const val URL_ARTICLE = "https://wsj.com/1"
        const val IMAGE_URL = "https://wsj.com/i.png"
        const val PUBLISHED_AT = "2024-01-15T10:00:00Z"
        const val CONTENT = "c"
        const val REMOVED_TITLE = "[Removed]"
        const val URL_REMOVED = "https://wsj.com/removed"
        const val DOMAIN_WSJ = "wsj.com"
        const val QUERY_BUSINESS = "business"
        const val ERROR_CODE = "apiKeyInvalid"
        const val ERROR_MESSAGE = "bad key"
    }
}
